package com.carousis.carbuddy.prototype

import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.content.Context
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ReminderSchedulerTest {
    private val context = RuntimeEnvironment.getApplication()
    private val prefs = ReminderPreferences(context)
    private val delivery = context.getSharedPreferences("reminder_delivery", Context.MODE_PRIVATE)

    @Before fun prepare() {
        context.deleteDatabase("carbuddy.sqlite")
        context.getSharedPreferences("reminder_settings", Context.MODE_PRIVATE).edit().clear().commit()
        delivery.edit().clear().commit()
    }

    @After fun cleanup() {
        prefs.save(ReminderSettings())
        ReminderScheduler.reconcile(context)
        context.deleteDatabase("carbuddy.sqlite")
    }

    @Test fun mileageReminderReconcilesSnoozeAndCompletionWithoutDuplicates() {
        prefs.save(ReminderSettings(enabled = true, odometer = false))
        val date = today()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadow = shadowOf(manager)
        val (car, id) = Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004), 1000L, date)
            val car = store.activeId()!!
            car to store.maintenance.saveSchedule(car, MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
        }
        ReminderScheduler.reconcile(context)
        val tag = "maintenance:$id"
        assertEquals(2, shadow.allNotifications.size)
        val sent = delivery.getString(tag, null)
        assertNotNull(sent)
        ReminderScheduler.reconcile(context)
        assertEquals(sent, delivery.getString(tag, null))
        assertEquals(2, shadow.allNotifications.size)

        Store(context).use { store ->
            val detail = store.maintenance.scheduleDetail(car, id)
            store.maintenance.snooze(car, id, reminderCycle(detail), System.currentTimeMillis() / 1000 + 86400)
        }
        ReminderScheduler.reconcile(context)
        assertTrue(shadow.allNotifications.isEmpty())
        assertFalse(delivery.contains(tag))
        Store(context).use { store ->
            val detail = store.maintenance.scheduleDetail(car, id)
            store.maintenance.cancelSnooze(car, id, reminderCycle(detail))
        }
        ReminderScheduler.reconcile(context)
        assertEquals(2, shadow.allNotifications.size)
        Store(context).use { store -> store.maintenance.saveCompletion(car, id, date, 1000L, null) }
        ReminderScheduler.reconcile(context)
        assertTrue(shadow.allNotifications.isEmpty())
        assertFalse(delivery.contains(tag))
    }

    @Test fun dateAndOdometerRemindersWaitUntilConfiguredTime() {
        prefs.save(ReminderSettings(enabled = true))
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 7); set(Calendar.MINUTE, 0)
        }
        Store(context).use { store ->
            store.addCar(VehicleDetails("B", "Two", 2010), 1000L, addCalendarInterval(today(), -20, "day"))
            val id = store.activeId()!!
            store.maintenance.saveSchedule(id, MaintenancePlan("Oil", intervalValue = 20, intervalUnit = "day",
                initialDate = addCalendarInterval(today(), -20, "day")))
        }
        ReminderScheduler.reconcile(context, now)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertEquals(0, shadowOf(manager).allNotifications.size)
        now.set(Calendar.HOUR_OF_DAY, 8)
        ReminderScheduler.reconcile(context, now)
        assertEquals(3, shadowOf(manager).allNotifications.size)
        prefs.save(ReminderSettings())
        ReminderScheduler.reconcile(context, now)
        assertEquals(0, shadowOf(manager).allNotifications.size)
    }

    @Test fun groupsAndRoutesAreIsolatedByVehicleAndDismissalDoesNotRepost() {
        prefs.save(ReminderSettings(enabled = true, odometer = false))
        val (a, b, oil) = Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004), 1000L, today())
            val a = store.activeId()!!
            val oil = store.maintenance.saveSchedule(a, MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
            store.maintenance.saveSchedule(a, MaintenancePlan("Filter", intervalKm = 1000L, initialKm = 0L))
            store.addCar(VehicleDetails("B", "Two", 2010), 1000L, today())
            Triple(a, store.activeId()!!.also {
                store.maintenance.saveSchedule(it, MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
            }, oil)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ReminderScheduler.reconcile(context)
        fun summaries() = manager.activeNotifications.filter { it.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0 }
        assertEquals(setOf("reminders:$a", "reminders:$b"), summaries().map { it.tag }.toSet())
        assertEquals(5, manager.activeNotifications.size)
        val child = manager.activeNotifications.single { it.tag == "maintenance:$oil" }
        val route = ReminderRoute(a, oil)
        assertEquals("reminders:$a", child.notification.group)
        assertEquals(route, ReminderRoute.from(shadowOf(child.notification.contentIntent).savedIntent))
        val summary = summaries().single { it.tag == "reminders:$a" }
        assertEquals(ReminderRoute(a), ReminderRoute.from(shadowOf(summary.notification.contentIntent).savedIntent))
        manager.cancel(child.tag, child.id)
        ReminderScheduler.reconcile(context)
        assertEquals(4, manager.activeNotifications.size)
        assertFalse(manager.activeNotifications.any { it.tag == child.tag })
        Store(context).use { it.archiveCar(a) }
        ReminderScheduler.reconcile(context)
        assertEquals(listOf("reminders:$b"), summaries().map { it.tag })
        assertEquals(2, manager.activeNotifications.size)
    }

    @Test fun supportedSystemBroadcastsAndClockRollbackPreserveDeduplication() {
        assertTrue(acceptsReminderBroadcast(null))
        assertTrue(acceptsReminderBroadcast(Intent.ACTION_BOOT_COMPLETED))
        assertTrue(acceptsReminderBroadcast(Intent.ACTION_TIME_CHANGED))
        assertTrue(acceptsReminderBroadcast(Intent.ACTION_TIMEZONE_CHANGED))
        assertTrue(acceptsReminderBroadcast(Intent.ACTION_MY_PACKAGE_REPLACED))
        assertFalse(acceptsReminderBroadcast("unrelated"))
        prefs.save(ReminderSettings(enabled = true, odometer = false))
        val id = Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004), 2000L, today())
            store.maintenance.saveSchedule(store.activeId()!!,
                MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
        }
        ReminderScheduler.reconcile(context)
        val tag = "maintenance:$id"
        val sent = ReminderDelivery.decode(delivery.getString(tag, null))!!
        delivery.edit().putString(tag, sent.copy(date = addCalendarInterval(today(), 30, "day")).encode()).commit()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancelAll()
        ReminderScheduler.reconcile(context)
        assertEquals(sent.date, ReminderDelivery.decode(delivery.getString(tag, null))!!.date)
        assertTrue(manager.activeNotifications.isEmpty())
    }
}

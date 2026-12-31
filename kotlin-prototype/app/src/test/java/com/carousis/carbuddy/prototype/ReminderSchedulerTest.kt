package com.carousis.carbuddy.prototype

import android.app.NotificationManager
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
        assertEquals(1, shadow.allNotifications.size)
        val sent = delivery.getString(tag, null)
        assertNotNull(sent)
        ReminderScheduler.reconcile(context)
        assertEquals(sent, delivery.getString(tag, null))
        assertEquals(1, shadow.allNotifications.size)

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
        assertEquals(1, shadow.allNotifications.size)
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
        assertEquals(2, shadowOf(manager).allNotifications.size)
        prefs.save(ReminderSettings())
        ReminderScheduler.reconcile(context, now)
        assertEquals(0, shadowOf(manager).allNotifications.size)
    }
}

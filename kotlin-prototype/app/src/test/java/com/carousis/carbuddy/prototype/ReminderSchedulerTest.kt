package com.carousis.carbuddy.prototype

import android.app.AlarmManager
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
import java.util.TimeZone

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
        context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After fun cleanup() {
        prefs.save(ReminderSettings())
        ReminderScheduler.reconcile(context)
        context.deleteDatabase("carbuddy.sqlite")
        context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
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
        RegionalPreferences(context).apply {
            setLanguage("id")
            setDistance(DistanceUnit.MI)
        }
        Store(context).use { store ->
            val candidate = store.reminderCandidates(date, prefs.load(), true).single()
            assertTrue(candidate.message.contains("1000 mi"))
        }
        ReminderScheduler.reconcile(context)
        assertEquals(sent, delivery.getString(tag, null))
        assertEquals(2, shadow.allNotifications.size)
        assertEquals(2, manager.activeNotifications.size)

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

    @Test fun personalRemindersGroupActiveVehicleAndDismissalDoesNotRepost() {
        prefs.save(ReminderSettings(enabled = true, odometer = false))
        val (a, b, oil) = Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004), 1000L, today())
            val a = store.activeId()!!
            val oil = store.maintenance.saveSchedule(a, MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
            store.maintenance.saveSchedule(a, MaintenancePlan("Filter", intervalKm = 1000L, initialKm = 0L))
            store.addCar(VehicleDetails("B", "Two", 2010), 1000L, today())
            val b = store.activeId()!!
            store.maintenance.saveSchedule(b, MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
            store.selectCar(a)
            Triple(a, b, oil)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ReminderScheduler.reconcile(context)
        fun summaries() = manager.activeNotifications.filter { it.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0 }
        assertEquals(setOf("reminders:$a"), summaries().map { it.tag }.toSet())
        assertEquals(3, manager.activeNotifications.size)
        val child = manager.activeNotifications.single { it.tag == "maintenance:$oil" }
        val route = ReminderRoute(a, oil)
        assertEquals("reminders:$a", child.notification.group)
        assertEquals(route, ReminderRoute.from(shadowOf(child.notification.contentIntent).savedIntent))
        val summary = summaries().single { it.tag == "reminders:$a" }
        assertEquals(ReminderRoute(a), ReminderRoute.from(shadowOf(summary.notification.contentIntent).savedIntent))
        manager.cancel(child.tag, child.id)
        ReminderScheduler.reconcile(context)
        assertEquals(2, manager.activeNotifications.size)
        assertFalse(manager.activeNotifications.any { it.tag == child.tag })
        Store(context).use { it.archiveCar(a) }
        ReminderScheduler.reconcile(context)
        assertEquals(listOf("reminders:$b"), summaries().map { it.tag })
        assertEquals(2, manager.activeNotifications.size)
    }

    @Test fun templateIconsFollowIndividualRemindersAndGroupSize() {
        prefs.save(ReminderSettings(enabled = true, odometer = false))
        val (car, oil, tire) = Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004), 1000L, today())
            val car = store.activeId()!!
            val templates = store.maintenance.templates()
            val oilTemplate = templates.single { it.plan.name == "Engine oil" }
            val tireTemplate = templates.single { it.plan.name == "Tire pressure check" }
            val oil = store.maintenance.saveSchedule(car, MaintenancePlan("Renamed oil", intervalKm = 1000L,
                initialKm = 0L), templateId = oilTemplate.id)
            val tire = store.maintenance.saveSchedule(car, MaintenancePlan("Renamed tire", intervalKm = 1000L,
                initialKm = 0L), templateId = tireTemplate.id)
            assertEquals(R.drawable.ic_oil, maintenanceIcon(store.maintenance.scheduleDetail(car, oil).entry.templateId))
            assertEquals(R.drawable.ic_tire, maintenanceIcon(store.maintenance.dashboard(car).entries.single { it.id == tire }.templateId))
            Triple(car, oil, tire)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ReminderScheduler.reconcile(context)
        fun notification(tag: String) = manager.activeNotifications.single { it.tag == tag }.notification
        val oilTag = "maintenance:$oil"
        val tireTag = "maintenance:$tire"
        val summaryTag = "reminders:$car"
        assertEquals(R.drawable.ic_oil, notification(oilTag).smallIcon.resId)
        assertEquals(R.drawable.ic_tire, notification(tireTag).smallIcon.resId)
        assertEquals(R.drawable.ic_maintenance, notification(summaryTag).smallIcon.resId)
        assertEquals(R.drawable.ic_maintenance, maintenanceIcon(null))
        val sent = delivery.getString(oilTag, null)
        // An existing visible child from an older version gets its icon refreshed
        // without creating a new delivery or reviving a dismissed sibling.
        val old = Notification.Builder.recoverBuilder(context, notification(oilTag))
            .setSmallIcon(R.drawable.ic_maintenance).build()
        manager.notify(oilTag, ReminderNotifications.AUTOMATIC_ID, old)
        ReminderScheduler.reconcile(context)
        assertEquals(R.drawable.ic_oil, notification(oilTag).smallIcon.resId)
        assertEquals(sent, delivery.getString(oilTag, null))
        manager.cancel(tireTag, ReminderNotifications.AUTOMATIC_ID)
        ReminderScheduler.reconcile(context)
        assertFalse(manager.activeNotifications.any { it.tag == tireTag })
        assertEquals(R.drawable.ic_oil, notification(summaryTag).smallIcon.resId)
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

    @Test fun dailyAlarmReschedulesAcrossClockAndZoneChangesAndMasterOffCancelsEverything() {
        val settings = ReminderSettings(enabled = true, hour = 8, minute = 15)
        prefs.save(settings)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val alarms = shadowOf(alarm)
        val clock = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta")).apply {
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 2)
        }
        ReminderScheduler.reconcile(context, clock)
        val first = alarms.scheduledAlarms.single()
        assertEquals(nextReminderTime(clock, settings), first.getTriggerAtMs())
        assertEquals(AlarmManager.RTC_WAKEUP, first.getType())
        assertEquals(0L, first.getIntervalMs())
        assertTrue(first.isAllowWhileIdle())
        // Reconciliation replaces the same PendingIntent, not a second alarm.
        ReminderScheduler.reconcile(context, clock)
        assertEquals(1, alarms.scheduledAlarms.size)
        val changed = (clock.clone() as Calendar).apply {
            timeZone = TimeZone.getTimeZone("America/Los_Angeles")
        }
        ReminderScheduler.reconcile(context, changed)
        assertEquals(nextReminderTime(changed, settings), alarms.scheduledAlarms.single().getTriggerAtMs())
        assertNotEquals(first.getTriggerAtMs(), alarms.scheduledAlarms.single().getTriggerAtMs())
        changed.add(Calendar.DAY_OF_MONTH, 1)
        ReminderScheduler.reconcile(context, changed)
        assertEquals(nextReminderTime(changed, settings), alarms.scheduledAlarms.single().getTriggerAtMs())

        val notifications = ReminderNotifications(context)
        assertTrue(notifications.sendTest())
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertTrue(manager.activeNotifications.any { it.id == ReminderNotifications.TEST_ID })
        // Android can block notifications without altering CarBuddy's master preference.
        shadowOf(manager).setNotificationsEnabled(false)
        ReminderScheduler.reconcile(context, changed)
        assertTrue(manager.activeNotifications.isEmpty())
        assertTrue(prefs.load().enabled)
        shadowOf(manager).setNotificationsEnabled(true)
        assertTrue(notifications.sendTest())
        // Even without going through the Settings view, master-off reconciliation clears the test.
        prefs.save(settings.copy(enabled = false))
        ReminderScheduler.reconcile(context, changed)
        assertTrue(alarms.scheduledAlarms.isEmpty())
        assertTrue(manager.activeNotifications.isEmpty())
        assertTrue(delivery.all.isEmpty())
        assertEquals(settings.copy(enabled = false), prefs.load())
    }
}

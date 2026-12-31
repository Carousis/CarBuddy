package com.carousis.carbuddy.prototype

import android.app.NotificationManager
import android.content.Context
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ReminderSettingsTest {
    private val context = RuntimeEnvironment.getApplication()

    @Before fun clearPreferences() {
        context.getSharedPreferences("reminder_settings", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test fun defaultsAndPreferencesRoundTrip() {
        val prefs = ReminderPreferences(context)
        assertEquals(ReminderSettings(), prefs.load())
        val custom = ReminderSettings(enabled = true, upcoming = false, due = false,
            overdue = false, upcomingDays = 14, upcomingKm = 1000,
            overdueRepeatDays = 3, hour = 17, minute = 30, odometer = false, odometerDays = 30)
        prefs.save(custom)
        assertEquals(custom, ReminderPreferences(context).load())
        prefs.save(custom.copy(enabled = false))
        assertEquals(custom.copy(enabled = false), ReminderPreferences(context).load())
        assertThrows(IllegalArgumentException::class.java) { prefs.save(custom.copy(hour = 24)) }
        assertThrows(IllegalArgumentException::class.java) { prefs.save(custom.copy(upcomingKm = -1)) }
        assertFalse(prefs.load().enabled)
    }

    @Test fun testNotificationRequiresEnableAndReplacesPreviousTest() {
        val prefs = ReminderPreferences(context)
        val notifications = ReminderNotifications(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val posted = shadowOf(manager)
        notifications.createChannels()
        assertNotNull(manager.getNotificationChannel(ReminderNotifications.MAINTENANCE_CHANNEL))
        assertNotNull(manager.getNotificationChannel(ReminderNotifications.ODOMETER_CHANNEL))
        assertFalse(notifications.sendTest())
        assertTrue(posted.allNotifications.isEmpty())
        prefs.save(ReminderSettings(enabled = true))
        assertTrue(notifications.sendTest())
        assertTrue(notifications.sendTest())
        assertEquals(1, posted.allNotifications.size)
        prefs.save(ReminderSettings(enabled = false))
        notifications.cancelTest()
        assertTrue(posted.allNotifications.isEmpty())
        assertFalse(notifications.sendTest())
    }
}

package com.carousis.carbuddy.prototype

import android.content.Context

// Global reminder preferences; maintenance schedule data stays in SQLite.
internal data class ReminderSettings(
    val enabled: Boolean = false,
    val upcoming: Boolean = true,
    val due: Boolean = true,
    val overdue: Boolean = true,
    val upcomingDays: Int = 7,
    val upcomingKm: Int = 500,
    val overdueRepeatDays: Int = 7,
    val hour: Int = 8,
    val minute: Int = 0,
    val odometer: Boolean = true,
    val odometerDays: Int = 14
)

internal class ReminderPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("reminder_settings", Context.MODE_PRIVATE)

    fun load() = ReminderSettings(
        enabled = prefs.getBoolean("enabled", false),
        upcoming = prefs.getBoolean("upcoming", true),
        due = prefs.getBoolean("due", true),
        overdue = prefs.getBoolean("overdue", true),
        upcomingDays = prefs.getInt("upcoming_days", 7),
        upcomingKm = prefs.getInt("upcoming_km", 500),
        overdueRepeatDays = prefs.getInt("overdue_repeat_days", 7),
        hour = prefs.getInt("hour", 8),
        minute = prefs.getInt("minute", 0),
        odometer = prefs.getBoolean("odometer", true),
        odometerDays = prefs.getInt("odometer_days", 14)
    )

    fun save(value: ReminderSettings, sync: Boolean = false) {
        validateReminderSettings(value)
        val edit = prefs.edit()
            .putBoolean("enabled", value.enabled)
            .putBoolean("upcoming", value.upcoming)
            .putBoolean("due", value.due)
            .putBoolean("overdue", value.overdue)
            .putInt("upcoming_days", value.upcomingDays)
            .putInt("upcoming_km", value.upcomingKm)
            .putInt("overdue_repeat_days", value.overdueRepeatDays)
            .putInt("hour", value.hour)
            .putInt("minute", value.minute)
            .putBoolean("odometer", value.odometer)
            .putInt("odometer_days", value.odometerDays)
        if (sync) check(edit.commit()) { "Could not save reminder settings." } else edit.apply()
    }

    companion object {
        val DAY_OPTIONS = listOf(3, 7, 14, 30)
        val KM_OPTIONS = listOf(100, 250, 500, 1000)
        val REPEAT_OPTIONS = listOf(1, 3, 7, 14)
        val ODOMETER_OPTIONS = listOf(7, 14, 30)
    }
}

internal fun validateReminderSettings(value: ReminderSettings) {
    require(value.upcomingDays in ReminderPreferences.DAY_OPTIONS && value.upcomingKm in ReminderPreferences.KM_OPTIONS)
    require(value.overdueRepeatDays in ReminderPreferences.REPEAT_OPTIONS && value.odometerDays in ReminderPreferences.ODOMETER_OPTIONS)
    require(value.hour in 0..23 && value.minute in 0..59)
}

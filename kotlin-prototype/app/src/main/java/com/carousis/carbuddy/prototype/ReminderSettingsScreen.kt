package com.carousis.carbuddy.prototype

import android.Manifest
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.Toast
import java.util.Locale

internal class ReminderSettingsScreen(private val activity: MainActivity, private val refresh: () -> Unit) {
    private val prefs = ReminderPreferences(activity)
    private val notifications = ReminderNotifications(activity)
    private var expanded = false
    private val ui get() = activity.ui

    fun render(parent: LinearLayout) {
        val card = ui.card(parent)
        val value = prefs.load()
        ui.label(card, "Notifications", 20f, medium = true)
        toggle(card, "Enable notifications", value.enabled) { enabled ->
            prefs.save(value.copy(enabled = enabled))
            if (enabled) {
                notifications.createChannels()
                if (Build.VERSION.SDK_INT >= 33 && !notifications.hasPermission()) {
                    activity.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), PERMISSION_REQUEST)
                }
            } else notifications.cancelTest()
            ReminderScheduler.request(activity)
            refresh()
        }
        if (!value.enabled) return

        notifications.createChannels()
        val maintenanceAllowed = notifications.canPost(ReminderNotifications.MAINTENANCE_CHANNEL)
        val odometerAllowed = notifications.canPost(ReminderNotifications.ODOMETER_CHANNEL)
        ui.label(card, when {
            !notifications.hasPermission() -> "Android notification permission is not granted."
            !maintenanceAllowed && !odometerAllowed -> "Notifications are blocked in Android settings."
            !maintenanceAllowed -> "Maintenance notifications are blocked in Android settings."
            !odometerAllowed -> "Odometer notifications are blocked in Android settings."
            else -> "Android notifications are allowed."
        }, 14f, ui.muted)
        if (!maintenanceAllowed || !odometerAllowed) {
            ui.action(card, "Android notification settings", icon = R.drawable.ic_settings) { openSystemSettings() }
        }
        ui.action(card, if (expanded) "Hide notification options" else "Notification options") {
            expanded = !expanded; refresh()
        }
        if (!expanded) return
        ui.label(card, "Android may delay background notifications.", 14f, ui.muted)
        if (maintenanceAllowed) ui.action(card, "Send test notification", icon = R.drawable.ic_bell) {
            val posted = notifications.sendTest()
            Toast.makeText(activity, if (posted) "Test notification sent." else "Notifications are blocked.",
                Toast.LENGTH_SHORT).show()
            if (!posted) refresh()
        }

        toggle(card, "Upcoming maintenance", value.upcoming) { save(value.copy(upcoming = it)) }
        if (value.upcoming) {
            ui.label(card, "Global notification lead times (do not change schedule warning thresholds).", 14f, ui.muted)
            choice(card, "Remind before", value.upcomingDays, ReminderPreferences.DAY_OPTIONS, "days") {
                save(value.copy(upcomingDays = it))
            }
            choice(card, "Remaining distance", value.upcomingKm, ReminderPreferences.KM_OPTIONS, "km") {
                save(value.copy(upcomingKm = it))
            }
        }
        toggle(card, "Due maintenance", value.due) { save(value.copy(due = it)) }
        toggle(card, "Overdue maintenance", value.overdue) { save(value.copy(overdue = it)) }
        if (value.overdue) choice(card, "Repeat overdue reminder", value.overdueRepeatDays,
            ReminderPreferences.REPEAT_OPTIONS, "days") { save(value.copy(overdueRepeatDays = it)) }
        ui.action(card, "Reminder time: " + String.format(Locale.US, "%02d:%02d", value.hour, value.minute)) {
            TimePickerDialog(activity, { _, hour, minute -> save(value.copy(hour = hour, minute = minute)) },
                value.hour, value.minute, true).show()
        }
        toggle(card, "Odometer update reminder", value.odometer) { save(value.copy(odometer = it)) }
        if (value.odometer) choice(card, "Remind after no update", value.odometerDays,
            ReminderPreferences.ODOMETER_OPTIONS, "days") { save(value.copy(odometerDays = it)) }
    }

    private fun save(value: ReminderSettings) {
        prefs.save(value)
        ReminderScheduler.request(activity)
        refresh()
    }

    private fun toggle(parent: LinearLayout, label: String, checked: Boolean, change: (Boolean) -> Unit) {
        parent.addView(Switch(activity).apply {
            text = label
            textSize = 16f
            setTextColor(ui.primaryText)
            minHeight = ui.dp(48)
            isChecked = checked
            setOnCheckedChangeListener { _, next -> change(next) }
        }, LinearLayout.LayoutParams(-1, -2))
    }

    private fun choice(parent: LinearLayout, label: String, value: Int, options: List<Int>, unit: String,
                       change: (Int) -> Unit) {
        ui.action(parent, "$label: $value $unit") {
            AlertDialog.Builder(activity).setTitle(label)
                .setSingleChoiceItems(options.map { "$it $unit" }.toTypedArray(), options.indexOf(value)) { dialog, index ->
                    dialog.dismiss()
                    change(options[index])
                }.setNegativeButton("Cancel", null).show()
        }
    }

    private fun openSystemSettings() {
        val intent = if (Build.VERSION.SDK_INT >= 26) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName)
        } else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + activity.packageName))
        try {
            activity.startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(activity, "Open CarBuddy in Android app settings.", Toast.LENGTH_LONG).show()
        }
    }

    companion object { const val PERMISSION_REQUEST = 101 }
}

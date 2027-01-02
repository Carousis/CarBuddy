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
        ui.label(card, activity.getString(R.string.text_notifications_753a2), 20f, medium = true)
        toggle(card, activity.getString(R.string.text_enable_notifications_da396), value.enabled) { enabled ->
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
            !notifications.hasPermission() -> activity.getString(R.string.text_android_notification_permission_is_not_gra_85adf)
            !maintenanceAllowed && !odometerAllowed -> activity.getString(R.string.text_notifications_are_blocked_in_android_setti_d2dad)
            !maintenanceAllowed -> activity.getString(R.string.text_maintenance_notifications_are_blocked_in_a_b84f6)
            !odometerAllowed -> activity.getString(R.string.text_odometer_notifications_are_blocked_in_andr_3cdaf)
            else -> activity.getString(R.string.text_android_notifications_are_allowed_67880)
        }, 14f, ui.muted)
        if (!maintenanceAllowed || !odometerAllowed) {
            ui.action(card, activity.getString(R.string.text_android_notification_settings_b9e03), icon = R.drawable.ic_settings) { openSystemSettings() }
        }
        toggle(card, activity.getString(R.string.text_upcoming_maintenance_7c4a3), value.upcoming) { save(value.copy(upcoming = it)) }
        if (value.upcoming) {
            ui.label(card, activity.getString(R.string.text_global_notification_lead_times_do_not_chan_8818d), 14f, ui.muted)
            choice(card, activity.getString(R.string.text_remind_before_fbfb6), value.upcomingDays, ReminderPreferences.DAY_OPTIONS, activity.getString(R.string.text_days_5548a)) {
                save(value.copy(upcomingDays = it))
            }
            choice(card, activity.getString(R.string.text_remaining_distance_2de6d), value.upcomingKm, ReminderPreferences.KM_OPTIONS, "km") {
                save(value.copy(upcomingKm = it))
            }
        }
        toggle(card, activity.getString(R.string.text_due_maintenance_6699e), value.due) { save(value.copy(due = it)) }
        toggle(card, activity.getString(R.string.text_overdue_maintenance_6ba89), value.overdue) { save(value.copy(overdue = it)) }
        if (value.overdue) choice(card, activity.getString(R.string.text_repeat_overdue_reminder_33312), value.overdueRepeatDays,
            ReminderPreferences.REPEAT_OPTIONS, activity.getString(R.string.text_days_5548a)) { save(value.copy(overdueRepeatDays = it)) }
        ui.action(card, activity.getString(R.string.text_reminder_time_de308) + String.format(Locale.US, "%02d:%02d", value.hour, value.minute)) {
            TimePickerDialog(activity, { _, hour, minute -> save(value.copy(hour = hour, minute = minute)) },
                value.hour, value.minute, true).show()
        }
        toggle(card, activity.getString(R.string.text_odometer_update_reminder_aec67), value.odometer) { save(value.copy(odometer = it)) }
        if (value.odometer) choice(card, activity.getString(R.string.text_remind_after_no_update_0680b), value.odometerDays,
            ReminderPreferences.ODOMETER_OPTIONS, activity.getString(R.string.text_days_5548a)) { save(value.copy(odometerDays = it)) }
        ui.settingAction(card, activity.getString(R.string.ui_advanced_notifications)) {
            expanded = !expanded; refresh()
        }
        if (expanded) {
            if (maintenanceAllowed && odometerAllowed) ui.settingAction(card, activity.getString(R.string.text_android_notification_settings_b9e03)) { openSystemSettings() }
            ui.label(card, activity.getString(R.string.text_android_may_delay_background_notifications_4fb34), 14f, ui.muted)
            if (maintenanceAllowed) ui.settingAction(card, activity.getString(R.string.text_send_test_notification_258d3)) {
                val posted = notifications.sendTest()
                Toast.makeText(activity, if (posted) activity.getString(R.string.text_test_notification_sent_93829) else activity.getString(R.string.text_notifications_are_blocked_c04fa),
                    Toast.LENGTH_SHORT).show()
                if (!posted) refresh()
            }
        }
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
        fun display(value: Int) = if (unit == "km") activity.displayUnits.km(value.toLong()) else "$value $unit"
        ui.action(parent, "$label: ${display(value)}") {
            AlertDialog.Builder(activity).setTitle(label)
                .setSingleChoiceItems(options.map(::display).toTypedArray(), options.indexOf(value)) { dialog, index ->
                    dialog.dismiss()
                    change(options[index])
                }.setNegativeButton(activity.getString(R.string.text_cancel_77dfd), null).show()
        }
    }

    private fun openSystemSettings() {
        val intent = if (Build.VERSION.SDK_INT >= 26) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName)
        } else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + activity.packageName))
        try {
            activity.startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(activity, activity.getString(R.string.text_open_carbuddy_in_android_app_settings_3542d), Toast.LENGTH_LONG).show()
        }
    }

    companion object { const val PERMISSION_REQUEST = 101 }
}

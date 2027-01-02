package com.carousis.carbuddy.prototype

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

// Native notification channels and stable tags for automatic reminders.
internal class ReminderNotifications(private val context: Context) {
    private val strings get() = RegionalPreferences(context).localizedContext(context)
    private val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createChannels() {
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(MAINTENANCE_CHANNEL,
                strings.getString(R.string.text_maintenance_reminders_389f5), NotificationManager.IMPORTANCE_DEFAULT))
            manager.createNotificationChannel(NotificationChannel(ODOMETER_CHANNEL,
                strings.getString(R.string.text_odometer_reminders_20227), NotificationManager.IMPORTANCE_DEFAULT))
        }
    }

    fun hasPermission(): Boolean = Build.VERSION.SDK_INT < 33 ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun canPost(channel: String): Boolean {
        if (!hasPermission() || !manager.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= 26) {
            return manager.getNotificationChannel(channel)?.let { it.importance != NotificationManager.IMPORTANCE_NONE } == true
        }
        return true
    }

    @Suppress("DEPRECATION")
    fun sendTest(): Boolean {
        if (!ReminderPreferences(context).load().enabled) return false
        createChannels()
        if (!canPost(MAINTENANCE_CHANNEL)) return false
        val launch = PendingIntent.getActivity(context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, MAINTENANCE_CHANNEL)
            else Notification.Builder(context).setPriority(Notification.PRIORITY_DEFAULT)
        val notification = builder.setSmallIcon(R.drawable.ic_maintenance)
            .setContentTitle(strings.getString(R.string.text_carbuddy_test_notification_390b1))
            .setContentText(strings.getString(R.string.text_notifications_are_working_91c12))
            .setContentIntent(launch)
            .setAutoCancel(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .build()
        return try {
            if (!hasPermission()) return false
            manager.notify(TEST_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun builder(channel: String) = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, channel)
        else Notification.Builder(context).setPriority(Notification.PRIORITY_DEFAULT)

    private fun launch(route: ReminderRoute): PendingIntent = PendingIntent.getActivity(context, 0,
        route.intent(context), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun groupKey(vehicleId: String) = "reminders:$vehicleId"

    fun activeChildren(): Map<String, Notification> = manager.activeNotifications
        .filter { it.id == AUTOMATIC_ID && it.tag != null }.associate { it.tag!! to it.notification }

    @Suppress("DEPRECATION")
    private fun iconMatches(notification: Notification, iconRes: Int): Boolean =
        if (Build.VERSION.SDK_INT >= 28) notification.smallIcon?.resId == iconRes
        else notification.icon == iconRes

    // Rebind already-visible notifications silently; never revive a dismissed child.
    fun needsUpdate(candidate: ReminderCandidate, existing: Notification): Boolean =
        existing.group != groupKey(candidate.vehicleId) || !iconMatches(existing, candidate.iconRes) ||
            existing.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() != candidate.title ||
            existing.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() != candidate.message

    @Suppress("DEPRECATION")
    fun post(candidate: ReminderCandidate): Boolean {
        if (!canPost(candidate.channel)) return false
        val builder = builder(candidate.channel).setSmallIcon(candidate.iconRes)
            .setContentTitle(candidate.title).setContentText(candidate.message)
            .setStyle(Notification.BigTextStyle().bigText(candidate.message))
            .setContentIntent(launch(candidate.route())).setAutoCancel(true)
            .setGroup(groupKey(candidate.vehicleId))
            .setVisibility(Notification.VISIBILITY_PRIVATE)
        // Only the group summary can alert, once per vehicle per reconciliation.
        if (Build.VERSION.SDK_INT >= 26) builder.setGroupAlertBehavior(Notification.GROUP_ALERT_SUMMARY)
        else builder.setDefaults(0).setSound(null).setVibrate(null)
        return notify(candidate.tag, AUTOMATIC_ID, builder.build())
    }

    // The active children are supplied by reconciliation, not delivery history.
    // Dismissed children stay dismissed; removing a child updates/removes its summary.
    @Suppress("DEPRECATION")
    fun syncGroups(visible: List<ReminderCandidate>, newlyPosted: Set<String>) {
        val groups = visible.groupBy { groupKey(it.vehicleId) }
        val old = manager.activeNotifications.filter { it.id == SUMMARY_ID && it.tag != null }
            .associate { it.tag!! to it.notification }
        for (tag in old.keys - groups.keys) manager.cancel(tag, SUMMARY_ID)
        for ((tag, children) in groups) {
            val first = children.first()
            val fresh = children.firstOrNull { it.tag in newlyPosted }
            val existing = old[tag]
            val icon = if (children.size == 1) first.iconRes else R.drawable.ic_maintenance
            val channel = fresh?.channel ?: if (Build.VERSION.SDK_INT >= 26)
                existing?.channelId?.takeIf { id -> children.any { it.channel == id } } ?: first.channel
                else first.channel
            if (!canPost(channel)) {
                manager.cancel(tag, SUMMARY_ID)
                continue
            }
            val title = first.vehicleLabel
            val message = if (children.size == 1) strings.getString(R.string.text_1_reminder_38ce8) else strings.getString(R.string.text_arg_reminders_78579, children.size)
            val lines = children.sortedBy { it.tag }.map { "${it.title} · ${it.message}" }
            if (fresh == null && existing != null && iconMatches(existing, icon) &&
                existing.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() == title &&
                existing.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() == message &&
                existing.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.map { it.toString() } == lines &&
                (Build.VERSION.SDK_INT < 26 || existing.channelId == channel)) continue

            val route = if (children.size == 1) first.route() else ReminderRoute(first.vehicleId)
            val inbox = Notification.InboxStyle().setBigContentTitle(title)
            lines.forEach { inbox.addLine(it) }
            val builder = builder(channel).setSmallIcon(icon)
                .setContentTitle(title).setContentText(message).setStyle(inbox)
                .setContentIntent(launch(route)).setGroup(tag).setGroupSummary(true)
                .setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE)
                .setOnlyAlertOnce(fresh == null)
            if (Build.VERSION.SDK_INT >= 26) builder.setGroupAlertBehavior(
                if (fresh != null) Notification.GROUP_ALERT_SUMMARY else Notification.GROUP_ALERT_CHILDREN)
            else builder.setDefaults(if (fresh != null) Notification.DEFAULT_SOUND else 0)
            notify(tag, SUMMARY_ID, builder.build())
        }
    }

    private fun notify(tag: String, id: Int, notification: Notification): Boolean = try {
        if (!hasPermission()) false else { manager.notify(tag, id, notification); true }
    } catch (_: SecurityException) { false }

    fun cancel(tag: String) = manager.cancel(tag, AUTOMATIC_ID)

    fun cancelAutomatic() {
        manager.activeNotifications.filter { it.id == AUTOMATIC_ID || it.id == SUMMARY_ID }
            .forEach { manager.cancel(it.tag, it.id) }
    }

    fun cancelTest() = manager.cancel(TEST_ID)

    companion object {
        const val MAINTENANCE_CHANNEL = "maintenance_reminders"
        const val ODOMETER_CHANNEL = "odometer_reminders"
        const val TEST_ID = 100
        const val AUTOMATIC_ID = 101
        const val SUMMARY_ID = 102
    }
}

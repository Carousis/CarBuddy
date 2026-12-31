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
    private val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createChannels() {
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(MAINTENANCE_CHANNEL,
                "Maintenance reminders", NotificationManager.IMPORTANCE_DEFAULT))
            manager.createNotificationChannel(NotificationChannel(ODOMETER_CHANNEL,
                "Odometer reminders", NotificationManager.IMPORTANCE_DEFAULT))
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
            .setContentTitle("CarBuddy test notification")
            .setContentText("Notifications are working.")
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
    fun post(candidate: ReminderCandidate): Boolean {
        if (!canPost(candidate.channel)) return false
        val launch = PendingIntent.getActivity(context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, candidate.channel)
            else Notification.Builder(context).setPriority(Notification.PRIORITY_DEFAULT)
        val notification = builder.setSmallIcon(R.drawable.ic_maintenance)
            .setContentTitle(candidate.title).setContentText(candidate.message)
            .setStyle(Notification.BigTextStyle().bigText(candidate.message))
            .setContentIntent(launch).setAutoCancel(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE).build()
        return try {
            if (!hasPermission()) return false
            manager.notify(candidate.tag, AUTOMATIC_ID, notification)
            true
        } catch (_: SecurityException) { false }
    }

    fun automaticTags(): List<String> = manager.activeNotifications
        .filter { it.id == AUTOMATIC_ID }.mapNotNull { it.tag }

    fun cancel(tag: String) = manager.cancel(tag, AUTOMATIC_ID)

    fun cancelAutomatic() = automaticTags().forEach(::cancel)

    fun cancelTest() = manager.cancel(TEST_ID)

    companion object {
        const val MAINTENANCE_CHANNEL = "maintenance_reminders"
        const val ODOMETER_CHANNEL = "odometer_reminders"
        const val TEST_ID = 100
        const val AUTOMATIC_ID = 101
    }
}

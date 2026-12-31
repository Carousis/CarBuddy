package com.carousis.carbuddy.prototype

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import java.util.Calendar
import java.util.concurrent.Executors

// One inexact daily alarm; writes/resume request a short, serialized reconciliation.
internal object ReminderScheduler {
    private val worker by lazy { Executors.newSingleThreadExecutor() }

    fun request(context: Context, finished: () -> Unit = {}) {
        val app = context.applicationContext
        worker.execute {
            try {
                reconcile(app)
            } catch (e: Exception) {
                // Never roll back a committed vehicle/service write due to a notification failure.
                Log.w("CarBuddy", "Reminder reconciliation failed: " + e.javaClass.simpleName)
            } finally {
                finished()
            }
        }
    }

    internal fun reconcile(context: Context, now: Calendar = Calendar.getInstance()) {
        val settings = ReminderPreferences(context).load()
        val notifications = ReminderNotifications(context)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = PendingIntent.getBroadcast(context, 0, Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val delivery = context.getSharedPreferences("reminder_delivery", Context.MODE_PRIVATE)
        if (!settings.enabled) {
            alarm.cancel(intent)
            notifications.cancelAutomatic()
            delivery.edit().clear().apply()
            return
        }

        // Install the next check first, so a read/post failure is retried later.
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextReminderTime(now, settings), intent)
        notifications.createChannels()
        val timeReached = now.timeInMillis >= reminderTime(now, settings).timeInMillis
        val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
            timeZone = now.timeZone
        }.format(now.time)
        val candidates = Store(context).use { store ->
            store.reminderCandidates(date, settings, timeReached)
        }.filter { notifications.canPost(it.channel) }.associateBy { it.tag }

        // Keep deduplication state after the user dismisses a notification. Remove it
        // when a task becomes ineligible (completion, disable, archive, snooze, etc.).
        val old = delivery.all
        val edit = delivery.edit()
        for (tag in old.keys + notifications.automaticTags()) {
            if (tag !in candidates) {
                notifications.cancel(tag)
                edit.remove(tag)
            }
        }
        for ((tag, candidate) in candidates) {
            val previous = ReminderDelivery.decode(old[tag] as? String)
            if (previous != null && previous.identity != candidate.identity) {
                notifications.cancel(tag)
                edit.remove(tag)
            }
            val shouldPost = previous?.shouldPost(candidate, date) ?: candidate.ready
            if (shouldPost && notifications.post(candidate)) {
                edit.putString(tag, ReminderDelivery(candidate.identity, date).encode())
            }
        }
        edit.apply()
    }
}

// Only the explicit, immutable application alarm can invoke this receiver.
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        ReminderScheduler.request(context) { pending.finish() }
    }
}

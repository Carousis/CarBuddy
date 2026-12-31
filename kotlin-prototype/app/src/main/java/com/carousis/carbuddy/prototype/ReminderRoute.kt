package com.carousis.carbuddy.prototype

import android.content.Context
import android.content.Intent
import android.net.Uri

// Explicit Activity intents, with distinct data URIs so PendingIntents cannot overwrite each other.
internal data class ReminderRoute(val vehicleId: String, val scheduleId: String? = null, val odometer: Boolean = false) {
    fun intent(context: Context): Intent {
        val target = if (scheduleId != null) "schedule" else if (odometer) "odometer" else "maintenance"
        val uri = Uri.Builder().scheme(SCHEME).authority(target).appendPath(vehicleId)
        scheduleId?.let { uri.appendPath(it) }
        return Intent(context, MainActivity::class.java)
            .setAction(ACTION).setData(uri.build())
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }

    companion object {
        private const val SCHEME = "carbuddy-reminder"
        private const val ACTION = "com.carousis.carbuddy.prototype.OPEN_REMINDER"

        fun from(intent: Intent?): ReminderRoute? {
            if (intent?.action != ACTION) return null
            val uri = intent.data ?: return null
            if (uri.scheme != SCHEME) return null
            val parts = uri.pathSegments
            if (parts.any { it.isBlank() }) return null
            return when (uri.host) {
                "schedule" -> if (parts.size == 2) ReminderRoute(parts[0], parts[1]) else null
                "odometer" -> if (parts.size == 1) ReminderRoute(parts[0], odometer = true) else null
                "maintenance" -> if (parts.size == 1) ReminderRoute(parts[0]) else null
                else -> null
            }
        }
    }
}

internal fun ReminderCandidate.route() = ReminderRoute(vehicleId, scheduleId,
    odometer = channel == ReminderNotifications.ODOMETER_CHANNEL)

package com.carousis.carbuddy.prototype

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

internal data class Due(val date: String?, val km: Long?, val status: String)

internal fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    isLenient = false
    timeZone = TimeZone.getTimeZone("UTC")
}

internal fun validDate(value: String): Boolean = try {
    val format = dateFormat()
    format.format(format.parse(value)!!) == value
} catch (_: Exception) {
    false
}

internal fun calculateDue(
    date: String?, km: Long?, interval: Int?, unit: String?, distance: Long?,
    today: String, currentKm: Long?, warningDays: Int, warningKm: Long, enabled: Boolean
): Due {
    val dueDate = if (date != null && interval != null) {
        val field = when (unit) {
            "day" -> Calendar.DAY_OF_MONTH
            "month" -> Calendar.MONTH
            "year" -> Calendar.YEAR
            else -> error("Unknown interval")
        }
        val format = dateFormat()
        val calendar = Calendar.getInstance(format.timeZone).apply {
            time = format.parse(date)!!
            add(field, interval)
        }
        format.format(calendar.time)
    } else null
    val dueKm = if (km != null && distance != null) km + distance else null
    val daysLeft = dueDate?.let {
        (dateFormat().parse(it)!!.time - dateFormat().parse(today)!!.time) / 86400000
    }
    val kmLeft = if (dueKm != null && currentKm != null) dueKm - currentKm else null
    val status = when {
        !enabled -> "Disabled"
        (daysLeft != null && daysLeft < 0) || (kmLeft != null && kmLeft < 0) -> "Overdue"
        daysLeft == 0L || kmLeft == 0L -> "Due"
        daysLeft == null && kmLeft == null -> "Not scheduled"
        (daysLeft != null && daysLeft <= warningDays) ||
            (kmLeft != null && kmLeft <= warningKm) -> "Due soon"
        else -> "Up to date"
    }
    return Due(dueDate, dueKm, status)
}

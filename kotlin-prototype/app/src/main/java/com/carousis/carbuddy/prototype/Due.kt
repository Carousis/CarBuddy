package com.carousis.carbuddy.prototype

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

internal enum class MaintenanceStatus { NOT_SCHEDULED, UP_TO_DATE, DUE_SOON, DUE, OVERDUE }

internal data class MaintenancePlan(
    val name: String,
    val intervalKm: Long? = null,
    val intervalValue: Int? = null,
    val intervalUnit: String? = null,
    val initialDate: String? = null,
    val initialKm: Long? = null,
    val warningKm: Long = 0,
    val warningDays: Int = 0,
    val enabled: Boolean = true
) {
    fun validate(today: String) {
        require(name.isNotBlank()) { "Enter a task name." }
        require(intervalKm != null || intervalValue != null) { "Enter at least one interval." }
        require((intervalKm == null || intervalKm in 1..999999999) &&
            (intervalValue == null || intervalValue in 1..9999) &&
            ((intervalValue == null) == (intervalUnit == null)) &&
            (intervalUnit == null || intervalUnit in listOf("day", "month", "year"))) {
            "Enter a valid positive interval."
        }
        require(warningKm >= 0 && warningDays >= 0 &&
            (initialKm == null || initialKm in 0..999999999)) {
            "Mileage and warning thresholds must be nonnegative."
        }
        initialDate?.let { validateHistoryDate(it, today) }
    }

    fun cycleChanged(other: MaintenancePlan) = intervalKm != other.intervalKm ||
        intervalValue != other.intervalValue || intervalUnit != other.intervalUnit ||
        initialDate != other.initialDate || initialKm != other.initialKm || enabled != other.enabled
}

internal data class MaintenanceDue(
    val status: MaintenanceStatus,
    val originalDate: String?, val originalKm: Long?,
    val dueDate: String?, val dueKm: Long?,
    val missingDate: Boolean, val missingKm: Boolean
)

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

// UTC calendar arithmetic avoids DST and clamps month/year boundaries like Flutter.
internal fun addCalendarInterval(date: String, value: Int, unit: String): String {
    val field = when (unit) {
        "day" -> Calendar.DAY_OF_MONTH
        "month" -> Calendar.MONTH
        "year" -> Calendar.YEAR
        else -> error("Unknown interval")
    }
    val format = dateFormat()
    val calendar = Calendar.getInstance(format.timeZone).apply {
        time = format.parse(date)!!
        add(field, value)
    }
    return format.format(calendar.time)
}

internal fun calculateMaintenanceDue(
    plan: MaintenancePlan, today: String, currentKm: Long?,
    completedDate: String? = null, completedKm: Long? = null,
    adjustedDate: String? = null, adjustedKm: Long? = null
): MaintenanceDue {
    val baselineDate = completedDate ?: plan.initialDate
    // A known completion with unknown mileage must not reuse the initial mileage.
    val baselineKm = if (completedDate == null) plan.initialKm else completedKm
    val originalDate = if (baselineDate != null && plan.intervalValue != null)
        addCalendarInterval(baselineDate, plan.intervalValue, plan.intervalUnit!!) else null
    val originalKm = if (baselineKm != null && plan.intervalKm != null) baselineKm + plan.intervalKm else null
    val dueDate = originalDate?.let { adjustedDate ?: it }
    val dueKm = originalKm?.let { adjustedKm ?: it }
    val daysLeft = dueDate?.let {
        (dateFormat().parse(it)!!.time - dateFormat().parse(today)!!.time) / 86400000
    }
    val kmLeft = if (dueKm != null && currentKm != null) dueKm - currentKm else null
    fun statusFor(remaining: Long?, warning: Long) = when {
        remaining == null -> MaintenanceStatus.NOT_SCHEDULED
        remaining < 0 -> MaintenanceStatus.OVERDUE
        remaining == 0L -> MaintenanceStatus.DUE
        remaining <= warning -> MaintenanceStatus.DUE_SOON
        else -> MaintenanceStatus.UP_TO_DATE
    }
    val status = if (!plan.enabled) MaintenanceStatus.NOT_SCHEDULED
        else maxOf(statusFor(daysLeft, plan.warningDays.toLong()), statusFor(kmLeft, plan.warningKm))
    return MaintenanceDue(status, originalDate, originalKm, dueDate, dueKm,
        plan.intervalValue != null && dueDate == null,
        plan.intervalKm != null && (dueKm == null || currentKm == null))
}

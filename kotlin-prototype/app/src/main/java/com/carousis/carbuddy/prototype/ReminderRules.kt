package com.carousis.carbuddy.prototype

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal data class ReminderCandidate(
    val tag: String, val channel: String, val identity: String,
    val vehicleId: String, val vehicleLabel: String, val scheduleId: String?,
    val title: String, val message: String, val repeatDays: Int? = null,
    val ready: Boolean = true, val repeatReady: Boolean = ready,
    val iconRes: Int = R.drawable.ic_maintenance
)

internal fun reminderDaysBetween(from: String, to: String): Long =
    (dateFormat().parse(to)!!.time - dateFormat().parse(from)!!.time) / 86400000

internal fun reminderCycle(detail: ScheduleDetail): String = with(detail) {
    listOf(completionId, baselineDate, baselineKm, plan.intervalKm, plan.intervalValue, plan.intervalUnit,
        entry.due.dueDate, entry.due.dueKm).joinToString("|")
}

internal fun maintenanceReminder(car: Car, detail: ScheduleDetail, date: String,
                                 settings: ReminderSettings, timeReached: Boolean,
                                 format: DateDisplayFormat = DateDisplayFormat.DEFAULT, units: DisplayUnits = DisplayUnits(), strings: ResourceText = ResourceText()): ReminderCandidate? {
    if (!settings.enabled || car.archived || !detail.plan.enabled || detail.snoozedUntil != null) return null
    val due = detail.entry.due
    fun status(remaining: Long?, lead: Long) = when {
        remaining == null -> MaintenanceStatus.NOT_SCHEDULED
        remaining < 0 -> MaintenanceStatus.OVERDUE
        remaining == 0L -> MaintenanceStatus.DUE
        remaining <= lead -> MaintenanceStatus.DUE_SOON
        else -> MaintenanceStatus.UP_TO_DATE
    }
    val byDate = status(due.dueDate?.let { reminderDaysBetween(date, it) }, settings.upcomingDays.toLong())
    val byKm = status(due.dueKm?.let { target -> car.km?.let { target - it } }, settings.upcomingKm.toLong())
    val stage = maxOf(byDate, byKm)
    val label = when (stage) {
        MaintenanceStatus.DUE_SOON -> if (settings.upcoming) strings.text(R.string.text_upcoming_523ba, "Upcoming") else return null
        MaintenanceStatus.DUE -> if (settings.due) strings.text(R.string.text_due_145ca, "Due") else return null
        MaintenanceStatus.OVERDUE -> if (settings.overdue) strings.text(R.string.text_overdue_07217, "Overdue") else return null
        else -> return null
    }
    val target = listOfNotNull(due.dueDate?.let { format.format(it, units.locale) }, due.dueKm?.let { units.km(it) }).joinToString(" · ")
    return ReminderCandidate("maintenance:" + detail.entry.id, ReminderNotifications.MAINTENANCE_CHANNEL,
        reminderCycle(detail) + "|" + stage.name, car.id, car.details.label, detail.entry.id,
        car.details.label + " — " + label,
        strings.scheduleName(detail.entry.templateId, detail.entry.name) + " · " + target,
        if (stage == MaintenanceStatus.OVERDUE) settings.overdueRepeatDays else null,
        timeReached || byKm == stage, timeReached, maintenanceIcon(detail.entry.templateId))
}

internal fun odometerReminder(car: Car, latestDate: String?, date: String,
                              settings: ReminderSettings, timeReached: Boolean,
                                 format: DateDisplayFormat = DateDisplayFormat.DEFAULT, units: DisplayUnits = DisplayUnits(), strings: ResourceText = ResourceText()): ReminderCandidate? {
    if (!settings.enabled || !settings.odometer || car.archived || latestDate == null) return null
    val days = reminderDaysBetween(latestDate, date)
    if (days < settings.odometerDays) return null
    return ReminderCandidate("odometer:" + car.id, ReminderNotifications.ODOMETER_CHANNEL, latestDate, car.id, car.details.label, null,
        car.details.label + strings.text(R.string.text_update_odometer_35039, " — Update odometer"), strings.text(R.string.text_last_recorded_arg_arg_days_ago_ca722, "Last recorded: %1\$s (%2\$s days ago).", format.format(latestDate, units.locale), days),
        settings.odometerDays, timeReached, iconRes = R.drawable.ic_odometer)
}

internal data class ReminderDelivery(val identity: String, val date: String) {
    fun encode() = "$identity|$date"

    fun shouldPost(candidate: ReminderCandidate, today: String): Boolean {
        if (!candidate.ready) return false
        if (identity != candidate.identity) return true
        return candidate.repeatReady && (candidate.repeatDays?.let { reminderDaysBetween(date, today) >= it } ?: false)
    }

    companion object {
        fun decode(value: String?): ReminderDelivery? {
            if (value == null || '|' !in value) return null
            val date = value.substringAfterLast('|')
            if (!validDate(date)) return null
            return ReminderDelivery(value.substringBeforeLast('|'), date)
        }
    }
}

internal fun reminderTime(now: Calendar, settings: ReminderSettings): Calendar =
    (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, settings.hour)
        set(Calendar.MINUTE, settings.minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

internal fun nextReminderTime(now: Calendar, settings: ReminderSettings): Long {
    val next = reminderTime(now, settings)
    if (next.timeInMillis > now.timeInMillis) return next.timeInMillis
    val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
    return reminderTime(tomorrow, settings).timeInMillis
}

// Snooze selects a local calendar date at the configured reminder time, stored in UTC seconds.
internal fun snoozeTime(date: String, settings: ReminderSettings): Long {
    require(validDate(date)) { "Choose a valid date." }
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val day = Calendar.getInstance().apply { time = format.parse(date)!! }
    return reminderTime(day, settings).timeInMillis / 1000
}

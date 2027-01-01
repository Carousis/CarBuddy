package com.carousis.carbuddy.prototype

import java.util.Locale

internal enum class DashboardStatus(val label: String) {
    OVERDUE("Overdue"), DUE("Due"), DUE_SOON("Due soon"), UP_TO_DATE("Up to date"),
    NOT_SCHEDULED("Not scheduled"), DISABLED("Disabled");
    val needsAttention get() = ordinal <= DUE_SOON.ordinal
}

internal enum class DashboardFilter(val label: String) {
    ALL("All"), ATTENTION("Needs attention"), UP_TO_DATE("Up to date"),
    NOT_SCHEDULED("Not scheduled"), DISABLED("Disabled");
    fun matches(status: DashboardStatus) = when (this) {
        ALL -> true
        ATTENTION -> status.needsAttention
        UP_TO_DATE -> status == DashboardStatus.UP_TO_DATE
        NOT_SCHEDULED -> status == DashboardStatus.NOT_SCHEDULED
        DISABLED -> status == DashboardStatus.DISABLED
    }
}

internal data class ScheduleTemplate(val id: String, val plan: MaintenancePlan, val added: Boolean = false)
internal data class Schedule(val id: String, val templateId: String?, val plan: MaintenancePlan)

internal data class MaintenanceEntry(val id: String, val name: String, val enabled: Boolean, val due: MaintenanceDue,
                                     val snoozedUntil: Long? = null, val progress: Float? = null,
                                     val templateId: String? = null) {
    val status get() = if (!enabled) DashboardStatus.DISABLED else when (due.status) {
        MaintenanceStatus.OVERDUE -> DashboardStatus.OVERDUE
        MaintenanceStatus.DUE -> DashboardStatus.DUE
        MaintenanceStatus.DUE_SOON -> DashboardStatus.DUE_SOON
        MaintenanceStatus.UP_TO_DATE -> DashboardStatus.UP_TO_DATE
        MaintenanceStatus.NOT_SCHEDULED -> DashboardStatus.NOT_SCHEDULED
    }
}

internal data class MaintenanceDashboard(val currentKm: Long?, val entries: List<MaintenanceEntry>) {
    fun count(status: DashboardStatus) = entries.count { it.status == status }
    fun filtered(filter: DashboardFilter) = entries.filter { filter.matches(it.status) }
        .sortedWith(compareBy({ it.status.ordinal }, { it.name.lowercase(Locale.ROOT) }, { it.id }))
}

internal data class ScheduleDetail(
    val plan: MaintenancePlan, val entry: MaintenanceEntry, val currentKm: Long?,
    val archived: Boolean, val completedDate: String?, val completedKm: Long?,
    val completionId: String? = null
) {
    val snoozedUntil get() = entry.snoozedUntil
    val baselineDate get() = completedDate ?: plan.initialDate
    val baselineKm get() = if (completedDate == null) plan.initialKm else completedKm
}

// New schedules use the captured defaults. Editing preserves explicitly unknown old values.
internal fun MaintenancePlan.withTrackingBasis(
    editing: Boolean, automatic: Boolean, openedDate: String, currentKm: Long?,
    manualDate: String?, manualKm: Long?
): MaintenancePlan = copy(
    initialDate = if (automatic && !editing) openedDate else manualDate,
    initialKm = if (automatic && !editing) currentKm else manualKm ?: if (editing) null else currentKm
)

internal fun previewSchedule(
    plan: MaintenancePlan, date: String, currentKm: Long?, previous: ScheduleDetail?
): MaintenanceDue {
    val sameCycle = previous != null && !previous.plan.cycleChanged(plan)
    val oldDue = if (sameCycle) previous?.entry?.due else null
    return calculateMaintenanceDue(plan, date, currentKm, previous?.completedDate, previous?.completedKm,
        oldDue?.dueDate, oldDue?.dueKm)
}

internal fun maintenanceProgress(detail: ScheduleDetail, date: String): Float? {
    if (!detail.entry.enabled) return null
    val due = detail.entry.due
    fun fraction(start: Long?, end: Long?, now: Long?): Float? {
        if (start == null || end == null || now == null || end <= start) return null
        return ((now - start).toDouble() / (end - start)).coerceIn(0.0, 1.0).toFloat()
    }
    val km = fraction(detail.baselineKm, due.dueKm, detail.currentKm)
    val days = if (detail.baselineDate != null && due.dueDate != null)
        fraction(0, reminderDaysBetween(detail.baselineDate!!, due.dueDate),
            reminderDaysBetween(detail.baselineDate!!, date)) else null
    return listOfNotNull(km, days).maxOrNull()
}

package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test

class DueTest {
    private val plan = MaintenancePlan("Oil", 5000, 1, "month", "2024-01-31", 180000, 500, 3)

    @Test fun monthEndAndLeapYear() {
        assertEquals("2024-02-29", addCalendarInterval("2024-01-31", 1, "month"))
        assertEquals("2025-02-28", addCalendarInterval("2024-02-29", 1, "year"))
        assertEquals("2025-01-31", addCalendarInterval("2024-12-31", 1, "month"))
        assertEquals("2024-02-29", addCalendarInterval("2024-02-28", 1, "day"))
    }

    @Test fun mostUrgentKnownDimensionWins() {
        fun status(date: String, km: Long) = calculateMaintenanceDue(plan, date, km).status
        assertEquals(MaintenanceStatus.UP_TO_DATE, status("2024-02-20", 184000))
        assertEquals(MaintenanceStatus.DUE_SOON, status("2024-02-20", 184500))
        assertEquals(MaintenanceStatus.DUE, status("2024-02-20", 185000))
        assertEquals(MaintenanceStatus.OVERDUE, status("2024-02-20", 185001))
        assertEquals(MaintenanceStatus.DUE_SOON, status("2024-02-26", 181000))
        assertEquals(MaintenanceStatus.DUE, status("2024-02-29", 181000))
        assertEquals(MaintenanceStatus.OVERDUE, status("2024-03-01", 181000))
    }

    @Test fun missingCompletionMileageIsNotInvented() {
        val due = calculateMaintenanceDue(plan, "2024-02-20", 185000, completedDate = "2024-02-15")
        assertNull(due.originalKm)
        assertTrue(due.missingKm)
        assertEquals("2024-03-15", due.dueDate)
        assertEquals(MaintenanceStatus.UP_TO_DATE, due.status)
        val unknown = calculateMaintenanceDue(MaintenancePlan("Oil", intervalKm = 1000), "2024-02-20", 1000)
        assertEquals(MaintenanceStatus.NOT_SCHEDULED, unknown.status)
        assertTrue(unknown.missingKm)
        val noCurrentKm = calculateMaintenanceDue(plan, "2024-02-29", null)
        assertTrue(noCurrentKm.missingKm)
        assertEquals(MaintenanceStatus.DUE, noCurrentKm.status)
    }

    @Test fun overridesPreserveOriginalAndDisabledDisplay() {
        val due = calculateMaintenanceDue(plan, "2024-02-20", 185000, adjustedKm = 186000)
        assertEquals(185000L, due.originalKm!!)
        assertEquals(186000L, due.dueKm!!)
        assertEquals(MaintenanceStatus.UP_TO_DATE, due.status)
        val disabled = calculateMaintenanceDue(plan.copy(enabled = false), "2024-03-01", 185000)
        assertEquals(MaintenanceStatus.NOT_SCHEDULED, disabled.status)
        assertEquals(DashboardStatus.DISABLED, MaintenanceEntry("s", "Oil", false, disabled).status)
    }

    @Test fun validation() {
        assertTrue(validDate("2024-02-29"))
        assertFalse(validDate("2023-02-29"))
        assertFalse(validDate("2024-1-1"))
        val invalid = listOf(MaintenancePlan("Oil"), MaintenancePlan("Oil", -1),
            MaintenancePlan("Oil", intervalValue = 1), MaintenancePlan("Oil", intervalValue = 1, intervalUnit = "week"),
            plan.copy(initialDate = "2024-02-30"), plan.copy(warningKm = -1), plan.copy(intervalKm = 1000000000))
        for (input in invalid) assertThrows(IllegalArgumentException::class.java) { input.validate("2024-02-20") }
        plan.validate("2024-02-20")
        assertFalse(plan.cycleChanged(plan.copy(name = "Renamed", warningDays = 8)))
        assertTrue(plan.cycleChanged(plan.copy(intervalKm = 6000)))
        assertTrue(plan.cycleChanged(plan.copy(enabled = false)))
    }

    @Test fun filterSortAndCounts() {
        fun entry(id: String, name: String, status: MaintenanceStatus, enabled: Boolean = true) =
            MaintenanceEntry(id, name, enabled, MaintenanceDue(status, null, null, null, null, false, false))
        val dashboard = MaintenanceDashboard(1000, listOf(
            entry("6", "Disabled", MaintenanceStatus.OVERDUE, false), entry("5", "Unknown", MaintenanceStatus.NOT_SCHEDULED),
            entry("4", "Good", MaintenanceStatus.UP_TO_DATE), entry("3", "Soon", MaintenanceStatus.DUE_SOON),
            entry("2", "Due", MaintenanceStatus.DUE), entry("z", "oil", MaintenanceStatus.OVERDUE),
            entry("b", "Oil", MaintenanceStatus.OVERDUE), entry("a", "Brake", MaintenanceStatus.OVERDUE)))
        assertEquals(listOf("a", "b", "z", "2", "3", "4", "5", "6"), dashboard.filtered(DashboardFilter.ALL).map { it.id })
        assertEquals(listOf("a", "b", "z", "2", "3"), dashboard.filtered(DashboardFilter.ATTENTION).map { it.id })
        assertEquals(listOf("4"), dashboard.filtered(DashboardFilter.UP_TO_DATE).map { it.id })
        assertEquals(listOf("5"), dashboard.filtered(DashboardFilter.NOT_SCHEDULED).map { it.id })
        assertEquals(listOf("6"), dashboard.filtered(DashboardFilter.DISABLED).map { it.id })
        assertEquals(3, dashboard.count(DashboardStatus.OVERDUE))
        assertEquals(1, dashboard.count(DashboardStatus.DISABLED))
    }

    @Test fun trackingDefaultsAndUnknownLegacyBasis() {
        val draft = MaintenancePlan("Oil", intervalKm = 5000, intervalValue = 1, intervalUnit = "month")
        val automatic = draft.withTrackingBasis(false, true, "2024-02-20", 185000, "2024-01-01", 10)
        assertEquals("2024-02-20", automatic.initialDate)
        assertEquals(185000L, automatic.initialKm!!)
        val manual = draft.withTrackingBasis(false, false, "2024-02-20", 185000, "2024-01-31", null)
        assertEquals("2024-01-31", manual.initialDate)
        assertEquals(185000L, manual.initialKm!!)
        val unknown = draft.withTrackingBasis(true, false, "2024-02-20", 185000, null, null)
        assertNull(unknown.initialDate)
        assertNull(unknown.initialKm)
        assertNull(draft.withTrackingBasis(false, true, "2024-02-20", null, null, null).initialKm)
        val due = previewSchedule(manual, "2024-02-20", 185000, null)
        assertEquals("2024-02-29", due.dueDate)
        assertEquals(190000L, due.dueKm!!)
    }

    @Test fun reviewRespectsActualCompletionAndExistingAdjustment() {
        val due = calculateMaintenanceDue(plan, "2024-02-20", 185000, "2024-02-15", 182000, adjustedKm = 188000)
        val detail = ScheduleDetail(plan, MaintenanceEntry("s", "Oil", true, due), 185000, false, "2024-02-15", 182000)
        val rename = previewSchedule(plan.copy(name = "New name"), "2024-02-20", 185000, detail)
        assertEquals(due, rename)
        val changed = previewSchedule(plan.copy(intervalKm = 7000, initialKm = 100), "2024-02-20", 185000, detail)
        assertEquals(189000L, changed.originalKm!!)
        assertEquals(changed.originalKm, changed.dueKm)
        assertEquals("2024-03-15", changed.dueDate)
        val missing = detail.copy(completedKm = null, entry = detail.entry.copy(
            due = calculateMaintenanceDue(plan, "2024-02-20", 185000, "2024-02-15")))
        assertNull(previewSchedule(plan.copy(initialKm = 100), "2024-02-20", 185000, missing).dueKm)
    }

}

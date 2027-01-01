package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class DashboardVisualsTest {
    private fun expense(id: String, date: String, amount: Long, category: String = "Fuel",
                        source: ExpenseSource = ExpenseSource.FUEL, incomplete: Boolean = false) =
        ExpenseEntry(source, id, "car", date, category, id, BigInteger.valueOf(amount), incomplete)

    @Test fun slicesUseKnownCostsAndGroupWithoutLosingAmounts() {
        val entries = (1..8).map { expense("e$it", "2026-12-31", it.toLong(), "Category $it", ExpenseSource.MANUAL) } +
            expense("unknown", "2026-12-31", 0, "Service", ExpenseSource.SERVICE, true)
        val slices = expenseSlices(entries)
        assertEquals(6, slices.size)
        assertEquals("Other categories", slices.last().label)
        assertEquals(expenseSummary(entries).known, slices.fold(BigInteger.ZERO) { total, slice -> total + slice.amount })
        assertTrue(expenseSlices(listOf(expense("zero", "2026-12-31", 0))).isEmpty())
    }

    @Test fun monthlyBarsIncludeEmptyMonthsAndLimitToTwelve() {
        val entries = listOf(expense("a", "2026-11-01", 100), expense("b", "2027-01-01", 200))
        val result = expenseMonths(entries, "2026-11-01" to "2027-01-01")
        assertEquals(listOf("2026-11", "2026-12", "2027-01"), result.map { it.label })
        assertEquals(listOf("100", "0", "200"), result.map { it.amount.toString() })
        assertEquals(12, expenseMonths(entries, "1886-01-01" to "2027-01-01").size)
    }

    @Test fun fuelTrendUsesWeightedRollingWindowIncludingStationaryTopUps() {
        fun fuel(km: Long, ml: Long, full: Boolean = true) = FuelSample(km, ml, 10000, "2026-12-31", filledFull = full)
        val result = rollingFuelTrend(listOf(fuel(100, 10000), fuel(200, 10000),
            fuel(200, 5000, false), fuel(400, 20000)))
        assertEquals(listOf("10.00", "10.00", "8.57"), result.map { it.estimate?.toPlainString() })
        assertEquals(result.map { it.estimate }, result.map { it.recentEstimate })
        assertTrue(rollingFuelTrend(emptyList()).isEmpty())
    }

    @Test fun progressUsesMostAdvancedKnownIntervalAndDoesNotChangeDueStatus() {
        val plan = MaintenancePlan("Oil", 1000, 10, "day", "2026-12-01", 100)
        val due = calculateMaintenanceDue(plan, "2026-12-06", 850)
        val entry = MaintenanceEntry("oil", "Oil", true, due)
        val detail = ScheduleDetail(plan, entry, 850, false, null, null)
        assertEquals(.75f, maintenanceProgress(detail, "2026-12-06")!!, .0001f)
        assertEquals(1f, maintenanceProgress(detail.copy(currentKm = 1200), "2026-12-06")!!, .0001f)
        assertNull(maintenanceProgress(detail.copy(entry = entry.copy(enabled = false)), "2026-12-06"))
        assertEquals(due, detail.entry.due)
    }
}

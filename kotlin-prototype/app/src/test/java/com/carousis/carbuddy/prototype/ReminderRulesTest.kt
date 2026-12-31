package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderRulesTest {
    private val settings = ReminderSettings(enabled = true)
    private val car = Car("a", VehicleDetails("A", "One", 2004), 1000, false)

    private fun detail(plan: MaintenancePlan, date: String, km: Long?, snooze: Long? = null): ScheduleDetail {
        val due = calculateMaintenanceDue(plan, date, km)
        return ScheduleDetail(plan, MaintenanceEntry("s", plan.name, plan.enabled, due, snooze),
            km, false, null, null)
    }

    @Test fun dateLeadIsIndependentOfDashboardAndOnlyPostsAtReminderTime() {
        val plan = MaintenancePlan("Oil", intervalValue = 10, intervalUnit = "day", initialDate = "2024-12-01")
        val date = "2024-12-04"
        val d = detail(plan, date, car.km)
        assertEquals(DashboardStatus.UP_TO_DATE, d.entry.status)
        val early = maintenanceReminder(car, d, date, settings, false)!!
        assertFalse(early.ready)
        val candidate = maintenanceReminder(car, d, date, settings, true)!!
        assertTrue(candidate.ready)
        assertTrue(candidate.identity.endsWith("DUE_SOON"))
        assertNull(maintenanceReminder(car, d, date, settings.copy(upcoming = false), true))
    }

    @Test fun mileageImmediateCombinedPriorityAndUnknownBasis() {
        val plan = MaintenancePlan("Oil", intervalKm = 500, intervalValue = 10, intervalUnit = "day",
            initialDate = "2024-12-01", initialKm = 500)
        val date = "2024-12-03"
        val due = maintenanceReminder(car, detail(plan, date, car.km), date, settings, false)!!
        assertTrue(due.ready)
        assertTrue(due.identity.endsWith("|DUE"))
        val overdueCar = car.copy(km = 1100)
        val overdue = maintenanceReminder(overdueCar, detail(plan, date, overdueCar.km), date, settings, false)!!
        assertTrue(overdue.ready)
        assertTrue(overdue.identity.endsWith("|OVERDUE"))
        assertFalse(overdue.repeatReady)
        assertNull(maintenanceReminder(overdueCar, detail(plan, date, overdueCar.km), date, settings.copy(overdue = false), true))
        assertNull(maintenanceReminder(car, detail(plan.copy(initialKm = null, initialDate = null), date, car.km), date, settings, true))
        assertNull(maintenanceReminder(car.copy(archived = true), detail(plan, date, car.km), date, settings, true))
        assertNull(maintenanceReminder(car, detail(plan.copy(enabled = false), date, car.km), date, settings, true))
        assertNull(maintenanceReminder(car, detail(plan, date, car.km, 100L), date, settings, true))
    }

    @Test fun deliveryIsDeduplicatedAndOverdueRepeatsOnlyAfterInterval() {
        val plan = MaintenancePlan("Oil", intervalKm = 100, initialKm = 500)
        val date = "2024-12-03"
        val d = detail(plan, date, car.km)
        val next = maintenanceReminder(car, d, date, settings, true)!!
        val delivery = ReminderDelivery(next.identity, date)
        assertEquals(delivery, ReminderDelivery.decode(delivery.encode()))
        assertFalse(delivery.shouldPost(next, "2024-12-09"))
        assertTrue(delivery.shouldPost(next, "2024-12-10"))
        assertFalse(delivery.shouldPost(next.copy(repeatReady = false), "2024-12-10"))
        assertTrue(delivery.shouldPost(next.copy(identity = "new cycle"), date))
        assertFalse(delivery.shouldPost(next.copy(identity = "new cycle", ready = false), date))
        assertFalse(delivery.shouldPost(next.copy(repeatDays = null), "2025-01-01"))
    }

    @Test fun staleOdometerAndDailyAlarmUseLocalCalendar() {
        assertNull(odometerReminder(car, "2024-12-01", "2024-12-14", settings, true))
        val stale = odometerReminder(car, "2024-12-01", "2024-12-15", settings, true)!!
        assertEquals(14, stale.repeatDays!!)
        assertNull(odometerReminder(car, null, "2024-12-15", settings, true))
        assertNull(odometerReminder(car, "2024-12-01", "2024-12-15", settings.copy(odometer = false), true))
        val clock = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta")).apply {
            clear(); set(2024, Calendar.DECEMBER, 31, 7, 59)
        }
        val next = nextReminderTime(clock, settings)
        assertEquals(60000L, next - clock.timeInMillis)
        clock.add(Calendar.MINUTE, 1)
        val tomorrow = nextReminderTime(clock, settings)
        assertEquals(86400000L, tomorrow - clock.timeInMillis)
    }
}

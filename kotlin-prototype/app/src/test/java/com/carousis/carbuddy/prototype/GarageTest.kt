package com.carousis.carbuddy.prototype

import org.junit.Assert.assertThrows
import org.junit.Test

class GarageTest {
    private val today = "2026-12-30"
    private val first = Reading("a", "2026-12-01", 100000, 1)
    private val latest = Reading("b", "2026-12-20", 101000, 2)

    @Test fun backdatedReadingAndSameDaySequence() {
        validateChronology(listOf(first, latest), Reading("c", "2026-12-10", 100500, 3), today)
        validateChronology(listOf(first, latest), Reading("c", latest.date, 101100, 3), today)
    }

    @Test fun rejectDuplicateAndConflictingMileage() {
        assertThrows(IllegalArgumentException::class.java) {
            validateChronology(listOf(first, latest), latest.copy(id = "c", sequence = 3), today)
        }
        assertThrows(IllegalArgumentException::class.java) {
            validateChronology(listOf(first, latest), Reading("c", "2026-12-10", 101500, 3), today)
        }
        assertThrows(IllegalArgumentException::class.java) {
            validateChronology(listOf(first, latest), first.copy(km = 102000), today)
        }
    }

    @Test fun invalidDatesAndVehicleFields() {
        assertThrows(IllegalArgumentException::class.java) { validateHistoryDate("2027-01-01", today) }
        assertThrows(IllegalArgumentException::class.java) { VehicleDetails("", "Aerio", 2004).validate(today) }
        assertThrows(IllegalArgumentException::class.java) { VehicleDetails("Suzuki", "Aerio", 2100).validate(today) }
        VehicleDetails("Suzuki", "Aerio", 2004).validate(today)
    }
}

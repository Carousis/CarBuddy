package com.carousis.carbuddy.prototype

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DueTest {
    @Test fun monthEndAndDueByMileage() {
        val due = calculateDue("2024-01-31", 1000, 1, "month", 500,
            "2024-02-20", 1500, 3, 50, true)
        assertEquals("2024-02-29", due.date)
        assertEquals(1500L, due.km!!)
        assertEquals("Due", due.status)
    }

    @Test fun missingAndDisabled() {
        assertEquals("Not scheduled", calculateDue(null, null, 1, "year", 500,
            "2024-01-01", 1000, 0, 0, true).status)
        assertEquals("Disabled", calculateDue("2024-01-01", 1000, 1, "day", 500,
            "2024-01-03", 2000, 0, 0, false).status)
    }

    @Test fun dateValidation() {
        assertTrue(validDate("2024-02-29"))
        assertFalse(validDate("2023-02-29"))
        assertFalse(validDate("2024-1-1"))
    }
}

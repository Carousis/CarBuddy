package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class ServiceBookTest {
    @Test fun reportShowsUnknownCostsAndAvoidsCountingPriorPurchaseTwice() {
        val options = ServiceBookOptions("car-a", "2026-12-01" to "2026-12-31", photo = false)
        val paid = ServiceItem("Filter", ItemCategory.PART, 1000, 40000, "purchase")
        val unknown = ServiceItem("Labor", ItemCategory.LABOR, 1000, null)
        val service = ServiceRecord("s", "2026-12-12", 1000, "Workshop A", "Notes",
            "r", true, listOf(paid, unknown), setOf("m"))
        val snapshot = ServiceBookSnapshot(Car("car-a", VehicleDetails("Suzuki", "Aerio", 2004), 1000, false),
            options, "2027-01-01", listOf(Reading("r", "2026-12-12", 1000, 1)),
            listOf(service), mapOf("m" to "Oil service"),
            listOf(ExpenseEntry(ExpenseSource.MANUAL, "purchase", "car-a", "2026-12-05",
                "Parts", "Filter", BigInteger.valueOf(40000)),
                ExpenseEntry(ExpenseSource.SERVICE, "s", "car-a", "2026-12-12",
                    "Service", "Workshop A", BigInteger.ZERO, true)), emptyList())
        val text = serviceBookLines(snapshot).joinToString("\n") { it.text }
        assertTrue(text.contains("Known total: Rp40,000 (incomplete)"))
        assertTrue(text.contains("previously paid: Rp40,000"))
        assertTrue(text.contains("Known new payment: Rp0 (incomplete pricing)"))
        assertTrue(text.contains("Unit Unknown"))
        assertTrue(text.contains("Completed tasks: Oil service"))
        assertTrue(text.contains("01/12/2026 to 31/12/2026"))
        assertTrue(text.contains("Maintenance status as of 01/01/2027"))
    }

    @Test fun dateRangeIsInclusiveAndInvalidRangeRejected() {
        val options = ServiceBookOptions("car-a", "2026-12-01" to "2026-12-31")
        options.validate()
        assertTrue(options.includes("2026-12-01"))
        assertTrue(options.includes("2026-12-31"))
        assertFalse(options.includes("2027-01-01"))
        try {
            options.copy(range = "2026-12-31" to "2026-12-01").validate()
            fail("Expected invalid range")
        } catch (_: IllegalArgumentException) { }
        try {
            options.copy(range = "2026-02-30" to "2026-12-01").validate()
            fail("Expected invalid date")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun wrappingAlwaysAdvancesAndPrefersWords() {
        assertEquals(6, wrapCut("hello world", 8))
        assertEquals(3, wrapCut("abcdefgh", 3))
        assertEquals(1, wrapCut("abc", 0))
        assertEquals(0, wrapCut("", 0))
        assertEquals(2, wrapCut("😀abc", 1))
    }
}

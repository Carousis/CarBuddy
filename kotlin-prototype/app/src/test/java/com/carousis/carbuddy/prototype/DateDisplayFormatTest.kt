package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test

class DateDisplayFormatTest {
    @Test fun allFormatsRoundTripWithoutAmbiguity() {
        val iso = "2024-02-29"
        val displays = listOf("29/02/2024", "02/29/2024", "2024-02-29", "29 Feb 2024")
        DateDisplayFormat.entries.zip(displays).forEach { (format, display) ->
            assertEquals(display, format.format(iso))
            assertEquals(iso, format.parse(display))
            assertEquals(iso, format.parse(iso))
            assertNull(format.parse(" "))
        }
        assertEquals("2027-02-01", DateDisplayFormat.DMY.parse("01/02/2027"))
        assertEquals("2027-01-02", DateDisplayFormat.MDY.parse("01/02/2027"))
    }

    @Test fun invalidDatesRejected() {
        for (input in listOf("29/02/2023", "31/04/2024", "1/2/2024", "01/02/2024 extra")) {
            assertThrows(IllegalArgumentException::class.java) { DateDisplayFormat.DMY.parse(input) }
        }
        assertEquals(DateDisplayFormat.DEFAULT, DateDisplayFormat.fromPattern("unknown"))
    }
}

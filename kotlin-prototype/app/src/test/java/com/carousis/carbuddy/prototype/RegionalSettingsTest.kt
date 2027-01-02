package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal
import java.math.BigInteger
import java.util.Locale

class RegionalSettingsTest {
    @Test fun displayCurrencyChangesOnlyPresentation() {
        val amount = 10000L
        assertEquals("Rp10,000", CurrencyDisplay("IDR").format(amount))
        assertEquals("\$10,000.00", CurrencyDisplay("USD").format(amount))
        assertEquals("Rp10.000", CurrencyDisplay("IDR", Locale.forLanguageTag("id-ID")).format(amount))
        assertEquals("Rp10,000.25", CurrencyDisplay("IDR").format(BigDecimal("10000.25")))
        assertEquals("Rp9,223,372,036,854,775,808", CurrencyDisplay().format(BigInteger("9223372036854775808")))
        assertEquals(10000L, amount)
    }

    @Test fun milesAndGallonsRoundTripCanonicalIntegerValues() {
        for (km in listOf(0L, 1L, 2L, 100L, 125000L, 185123L, Long.MAX_VALUE)) {
            for (unit in DistanceUnit.entries) assertEquals(km, unit.toKm(unit.fromKm(km)))
        }
        for (ml in listOf(1L, 2L, 1000L, 20001L, 40000L, Long.MAX_VALUE)) {
            for (unit in VolumeUnit.entries) assertEquals(ml, unit.toMl(unit.fromMl(ml)))
        }
        assertEquals(161L, DistanceUnit.MI.toKm(BigDecimal("100")))
        assertEquals(3785L, VolumeUnit.US_GALLON.toMl(BigDecimal.ONE))
        assertEquals(4546L, VolumeUnit.UK_GALLON.toMl(BigDecimal.ONE))
    }

    @Test fun aggregateFuelVolumeStaysExactBeyondLongRange() {
        val ml = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE)
        val expected = mapOf(
            VolumeUnit.LITER to "9223372036854775.808 L",
            VolumeUnit.US_GALLON to "2436557120638681.8307 US gal",
            VolumeUnit.UK_GALLON to "2028858213729771.2557 UK gal"
        )
        for ((unit, label) in expected) {
            val units = DisplayUnits(volume = unit)
            assertEquals(label, units.fuel(ml))
            for (ordinaryMl in listOf(0L, 1L, 20001L, Long.MAX_VALUE)) {
                assertEquals(units.fuel(ordinaryMl), units.fuel(BigInteger.valueOf(ordinaryMl)))
            }
        }
        assertEquals("9223372036854775,808 L",
            DisplayUnits(locale = Locale.forLanguageTag("id-ID")).fuel(ml))
        assertEquals("20.001 L", DisplayUnits().fuel(20001L))
    }

    @Test fun efficiencyConversionIsPresentationOnly() {
        val value = BigDecimal("10")
        assertEquals(BigDecimal("10.00"), EfficiencyUnit.KM_PER_LITER.fromKmPerLiter(value))
        assertEquals(BigDecimal("10.00"), EfficiencyUnit.L_PER_100KM.fromKmPerLiter(value))
        assertEquals(BigDecimal("23.52"), EfficiencyUnit.US_MPG.fromKmPerLiter(value))
        assertEquals(BigDecimal("28.25"), EfficiencyUnit.UK_MPG.fromKmPerLiter(value))
        assertNull(EfficiencyUnit.L_PER_100KM.fromKmPerLiter(BigDecimal.ZERO))
    }
}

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

    @Test fun identicalInputsAndLabelsForAllUnits() {
        for (distance in DistanceUnit.entries) for (volume in VolumeUnit.entries) {
            val units = DisplayUnits(distance, volume)
            for (km in listOf(0L, 1L, 2L, 100L, 125000L, 185123L, Long.MAX_VALUE)) {
                assertEquals(km.toString(), units.distanceInput(km))
                assertEquals(km, units.readKm(units.distanceInput(km)!!))
            }
            for (ml in listOf(1L, 2L, 1000L, 20001L, 40000L, Long.MAX_VALUE)) {
                assertEquals(ml, units.readMl(units.volumeInput(ml)!!))
            }
            assertEquals("125,000 ${distance.symbol}", units.km(125000, grouped = true))
            assertEquals("20 ${volume.symbol}", units.fuel(20000))
            assertEquals("40", units.volumeInput(40000))
            assertEquals(100L, units.readKm("100"))
            assertEquals(1000L, units.readMl("1"))
            assertEquals(20000L, units.readMl("20"))
        }
    }

    @Test fun aggregateFuelVolumeStaysExactBeyondLongRange() {
        val ml = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE)
        for (unit in VolumeUnit.entries) {
            val units = DisplayUnits(volume = unit)
            assertEquals("9223372036854775.808 ${unit.symbol}", units.fuel(ml))
            for (ordinaryMl in listOf(0L, 1L, 20001L, Long.MAX_VALUE)) {
                assertEquals(units.fuel(ordinaryMl), units.fuel(BigInteger.valueOf(ordinaryMl)))
            }
            assertEquals("9223372036854775,808 ${unit.symbol}",
                DisplayUnits(volume = unit, locale = Locale.forLanguageTag("id-ID")).fuel(ml))
            assertEquals("20.001 ${unit.symbol}", units.fuel(20001L))
        }
    }

    @Test fun efficiencyLabelsDerivedFromDistanceAndVolumeWithoutConversion() {
        val expected = mapOf(
            (DistanceUnit.KM to VolumeUnit.LITER) to "km/L",
            (DistanceUnit.KM to VolumeUnit.US_GALLON) to "km/US gal",
            (DistanceUnit.KM to VolumeUnit.UK_GALLON) to "km/UK gal",
            (DistanceUnit.MI to VolumeUnit.LITER) to "mi/L",
            (DistanceUnit.MI to VolumeUnit.US_GALLON) to "US mpg",
            (DistanceUnit.MI to VolumeUnit.UK_GALLON) to "UK mpg"
        )
        for ((pair, label) in expected) {
            val units = DisplayUnits(pair.first, pair.second)
            assertEquals(label, units.efficiencySymbol)
            assertEquals(BigDecimal("12.00"), units.efficiencyValue(BigDecimal("12")))
            assertEquals("12.00 $label", units.economy(BigDecimal("12")))
            assertEquals("12.35 $label", units.economy(BigDecimal("12.345")))
            assertNull(units.economy(BigDecimal.ZERO))
            assertNull(units.economy(null))
        }
    }
}

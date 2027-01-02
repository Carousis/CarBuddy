package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale
import java.util.Random

class RegionalIntegrityTest {
    private val locales = listOf(Locale.US, Locale.forLanguageTag("id-ID"))

    @Test fun localizedEditableRoundTripsDoNotAccumulateRounding() {
        val random = Random(515)
        val kms = listOf(0L, 1L, 185123L, Long.MAX_VALUE) + List(1000) { random.nextLong().ushr(1) }
        val mls = listOf(1L, 2L, 20001L, Long.MAX_VALUE) + List(1000) { random.nextLong().ushr(1).coerceAtLeast(1) }
        for (locale in locales) {
            for (original in kms) {
                var canonical = original
                repeat(3) {
                    for (unit in DistanceUnit.entries) {
                        val display = DisplayUnits(distance = unit, locale = locale)
                        canonical = display.readKm(display.distanceInput(canonical)!!)
                    }
                }
                assertEquals(original, canonical)
            }
            for (original in mls) {
                var canonical = original
                repeat(3) {
                    for (unit in VolumeUnit.entries) {
                        val display = DisplayUnits(volume = unit, locale = locale)
                        canonical = display.readMl(display.volumeInput(canonical)!!)
                    }
                }
                assertEquals(original, canonical)
            }
        }
    }

    @Test fun decimalSeparatorsPrecisionAndOverflowAreValidated() {
        for (locale in locales) for (distance in DistanceUnit.entries) for (volume in VolumeUnit.entries) {
            val units = DisplayUnits(distance, volume, locale)
            assertEquals(100L, units.readKm("100"))
            assertEquals(1500L, units.readMl("1.5"))
            assertEquals(1500L, units.readMl("1,5"))
            assertEquals(1001L, units.readMl("1,001"))
            for (invalid in listOf("-1", "1,234.5", "1e3", "1.0001", "1 000", "", "0")) {
                assertThrows(IllegalArgumentException::class.java) { units.readMl(invalid) }
            }
            assertThrows(ArithmeticException::class.java) { units.readKm("999999999999999999999") }
            assertThrows(ArithmeticException::class.java) { units.readMl("999999999999999999999") }
            assertThrows(IllegalArgumentException::class.java) { units.readKm("2.5") }
            assertThrows(IllegalArgumentException::class.java) { units.readKm("2,5") }
        }
    }

    @Test fun metricAndImperialPricesUseIdenticalAmounts() {
        for (distance in DistanceUnit.entries) for (volume in VolumeUnit.entries) {
            val units = DisplayUnits(distance, volume)
            val ml = units.readMl("20")
            val price = fuelPricePerLiter(ml, 200000)
            assertEquals("Rp10,000/${volume.symbol}", CurrencyDisplay().format(price) + "/" + volume.symbol)
            val stats = FuelStatsAccumulator().apply {
                add(units.readKm("100"), ml, 200000, filledFull = true)
                add(units.readKm("300"), ml, 200000, filledFull = true)
            }.result()
            assertEquals(BigDecimal("10000"), stats.averagePrice)
            assertEquals(BigDecimal("1000"), stats.estimate.costPerKm)
        }
    }

    @Test fun validCanonicalFuelPriceRemainsDisplayableInAllLabels() {
        val amount = Long.MAX_VALUE / 2
        for (volume in VolumeUnit.entries) {
            val units = DisplayUnits(volume = volume)
            assertEquals(amount, fuelPricePerLiter(units.readMl("1"), amount))
            assertEquals("Rp4,611,686,018,427,387,903/${volume.symbol}",
                CurrencyDisplay().format(fuelPricePerLiter(units.readMl("1"), amount)) + "/" + volume.symbol)
        }
    }

    @Test fun datesRoundTripAcrossLanguagesAndDisplayPatterns() {
        val originals = listOf("2024-02-29", "2025-03-04", "2025-08-17", "2025-12-31")
        for (locale in locales) for (format in DateDisplayFormat.entries) {
            val dates = DisplayDates(format, locale)
            for (iso in originals) {
                assertEquals(iso, dates.parse(dates.format(iso)))
                assertEquals(iso, dates.parse(iso))
            }
            assertThrows(IllegalArgumentException::class.java) { dates.parse("2025-02-29") }
        }
        assertEquals("17 Agu 2025", DisplayDates(DateDisplayFormat.TEXT, locales[1]).format("2025-08-17"))
        assertEquals("17 Aug 2025", DisplayDates(DateDisplayFormat.TEXT, locales[0]).format("2025-08-17"))
    }
}

package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test

class FuelStatsTest {
    @Test fun totalsWeightedPriceAndIntervalEstimates() {
        val stats = FuelStatsAccumulator().apply {
            add(150000, 20000, 180000)
            add(150200, 20000, 200000)
            add(150450, 25000, 250000)
        }.result()
        assertEquals("65000", stats.volumeMl.toString())
        assertEquals("630000", stats.cost.toString())
        assertEquals("9692", stats.averagePrice.toString())
        assertEquals("10.0", stats.estimatedKmPerLiter.toString())
        assertEquals("1000", stats.estimatedCostPerKm.toString())
    }

    @Test fun insufficientDataAndChronology() {
        assertNull(FuelStatsAccumulator().result().averagePrice)
        val one = FuelStatsAccumulator().apply { add(100, 10000, 100000) }
        assertNull(one.result().estimatedKmPerLiter)
        one.add(100, 10000, 100000)
        assertNull(one.result().estimatedCostPerKm)
        one.add(99, 10000, 100000)
        assertNull(one.result().estimatedKmPerLiter)
        val invalid = FuelStatsAccumulator().apply { add(100, 10000, 100000); add(200, 0, 100000) }
        assertNull(invalid.result().estimatedKmPerLiter)
    }

    @Test fun periodBoundaries() {
        assertEquals("2024-02-01" to "2024-02-29", FuelPeriod.LAST_MONTH.range("2024-03-04"))
        assertEquals("2023-12-01" to "2023-12-31", FuelPeriod.LAST_MONTH.range("2024-01-01"))
        assertEquals("2024-01-01" to "2024-12-31", FuelPeriod.YEAR.range("2024-12-31"))
    }
}

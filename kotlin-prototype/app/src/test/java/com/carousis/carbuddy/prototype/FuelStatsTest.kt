package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test

class FuelStatsTest {
    @Test fun totalsWeightedPriceAndIntervalEstimates() {
        val stats = FuelStatsAccumulator().apply {
            add(150000, 20000, 180000, filledFull = true)
            add(150200, 20000, 200000)
            add(150450, 25000, 250000, filledFull = true)
        }.result()
        assertEquals("65000", stats.volumeMl.toString())
        assertEquals("630000", stats.cost.toString())
        assertEquals("9692", stats.averagePrice.toString())
        assertEquals("10.00", stats.estimatedKmPerLiter.toString())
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

    @Test fun mixedPartialAndFullRefillsUseFullToFull() {
        val rows = listOf(FuelSample(0, 30000, 300000, filledFull = true),
            FuelSample(235, 8000, 80000), FuelSample(470, 32000, 320000, filledFull = true))
        val estimate = rollingFuelEstimate(rows)
        assertEquals("11.75", estimate.kmPerLiter.toString())
        assertEquals(FuelMethod.FULL_TO_FULL, estimate.method)
        assertEquals(FuelConfidence.HIGH, estimate.confidence)
    }

    @Test fun gaugeAnchorsAllowPartialRefillsAndMissingLevels() {
        // 40 L tank; use exact 10 L consumption per 117.5 km pair.
        val rows = listOf(FuelSample(0, 20000, 200000, levelBefore = 25),
            FuelSample(235, 10000, 100000, levelBefore = 25),
            FuelSample(352, 10000, 100000),
            FuelSample(470, 20000, 200000, levelBefore = 25),
            FuelSample(588, 10000, 100000, levelBefore = 50),
            FuelSample(705, 10000, 100000, levelBefore = 50))
        val estimate = rollingFuelEstimate(rows, 40000)
        assertEquals(FuelMethod.FUEL_BALANCE, estimate.method)
        assertEquals(FuelConfidence.MEDIUM, estimate.confidence)
        assertTrue(kotlin.math.abs(estimate.kmPerLiter!!.toDouble() - 11.75) < 0.03)
    }

    @Test fun fallbackWaitsForEnoughDataAndRecoversAfterMissedFillLeavesWindow() {
        val acc = FuelStatsAccumulator()
        var km = 0L
        acc.add(km, 20000, 200000)
        repeat(4) { km += 235; acc.add(km, 20000, 200000) }
        assertNull(acc.result().estimatedKmPerLiter)
        km += 235; acc.add(km, 20000, 200000)
        assertEquals("11.75", acc.result().estimatedKmPerLiter.toString())
        assertEquals(FuelMethod.REGRESSION, acc.result().estimate.method)
        km += 470; acc.add(km, 20000, 200000)
        assertTrue(acc.result().estimatedKmPerLiter!!.toDouble() > 11.75)
        repeat(30) { km += 235; acc.add(km, 20000, 200000) }
        assertEquals("11.75", acc.result().estimatedKmPerLiter.toString())
        assertEquals(30, acc.result().estimate.intervals)
        assertEquals(12, acc.result().trend.size)
        assertEquals(acc.result().estimatedKmPerLiter, acc.result().trend.last().estimate)
    }

    @Test fun recalibrationRetainsSpendingAndSeparatesTrend() {
        val acc = FuelStatsAccumulator()
        acc.add(100, 10000, 100000, eligible = false, filledFull = true)
        acc.add(300, 20000, 200000, eligible = false, filledFull = true)
        acc.add(500, 10000, 100000, filledFull = true)
        assertNull(acc.result().estimatedKmPerLiter)
        acc.add(735, 20000, 200000, filledFull = true)
        assertEquals("11.75", acc.result().estimatedKmPerLiter.toString())
        assertEquals("60000", acc.result().volumeMl.toString())
        assertEquals("600000", acc.result().cost.toString())
        assertTrue(acc.result().trend.any { it.estimate == null })
    }

    @Test fun periodBoundaries() {
        assertEquals("2024-02-01" to "2024-02-29", FuelPeriod.LAST_MONTH.range("2024-03-04"))
        assertEquals("2023-12-01" to "2023-12-31", FuelPeriod.LAST_MONTH.range("2024-01-01"))
        assertEquals("2024-01-01" to "2024-12-31", FuelPeriod.YEAR.range("2024-12-31"))
    }
}

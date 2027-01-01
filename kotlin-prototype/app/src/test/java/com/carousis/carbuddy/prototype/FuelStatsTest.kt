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

    @Test fun weightedRollingWindowRecoversWhenMissingFillLeavesWindow() {
        val acc = FuelStatsAccumulator()
        var km = 0L
        acc.add(km, 20000, 200000)
        repeat(10) { km += 200; acc.add(km, 20000, 200000) }
        assertEquals("10.0", acc.result().estimatedKmPerLiter.toString())
        assertEquals(FuelConfidence.HIGH, acc.result().estimate.confidence)
        // One omitted purchase: 400 km but only 20 L recorded at the next entry.
        km += 400; acc.add(km, 20000, 200000)
        assertEquals("11.0", acc.result().estimatedKmPerLiter.toString())
        repeat(9) { km += 200; acc.add(km, 20000, 200000) }
        assertEquals("11.0", acc.result().estimatedKmPerLiter.toString())
        km += 200; acc.add(km, 20000, 200000)
        val result = acc.result()
        assertEquals("10.0", result.estimatedKmPerLiter.toString())
        assertEquals("1000", result.estimatedCostPerKm.toString())
        assertEquals(2000L, result.estimate.distanceKm)
        assertEquals("200000", result.estimate.volumeMl.toString())
        assertEquals(10, result.estimate.intervals)
        assertEquals(22, result.count)
        assertEquals("440000", result.volumeMl.toString())
        assertEquals(12, result.trend.size)
        assertEquals(result.estimatedKmPerLiter, result.trend.last().estimate)
    }

    @Test fun confidenceIsSampleSizeNotAveragedIndividualRatios() {
        val acc = FuelStatsAccumulator()
        acc.add(100, 10000, 100000)
        assertEquals(FuelConfidence.INSUFFICIENT, acc.result().estimate.confidence)
        acc.add(200, 10000, 100000)
        assertEquals(FuelConfidence.LOW, acc.result().estimate.confidence)
        acc.add(400, 30000, 300000)
        acc.add(600, 10000, 100000)
        assertEquals("10.0", acc.result().estimatedKmPerLiter.toString())
        assertEquals(FuelConfidence.MEDIUM, acc.result().estimate.confidence)
        repeat(3) { i -> acc.add(1000L + i * 400, 40000, 400000) }
        assertEquals(FuelConfidence.HIGH, acc.result().estimate.confidence)
        assertEquals("10.0", acc.result().estimatedKmPerLiter.toString())
    }

    @Test fun excludedRowsStillCountInSpendingAndNewBaselineIsRequired() {
        val acc = FuelStatsAccumulator()
        acc.add(100, 10000, 100000, eligible = false)
        acc.add(200, 20000, 200000, eligible = false)
        acc.add(500, 10000, 100000)
        assertNull(acc.result().estimatedKmPerLiter)
        acc.add(700, 20000, 200000)
        assertEquals("10.0", acc.result().estimatedKmPerLiter.toString())
        assertEquals("60000", acc.result().volumeMl.toString())
        assertEquals("600000", acc.result().cost.toString())
        assertEquals(1, acc.result().trend.size)
    }

    @Test fun periodBoundaries() {
        assertEquals("2024-02-01" to "2024-02-29", FuelPeriod.LAST_MONTH.range("2024-03-04"))
        assertEquals("2023-12-01" to "2023-12-31", FuelPeriod.LAST_MONTH.range("2024-01-01"))
        assertEquals("2024-01-01" to "2024-12-31", FuelPeriod.YEAR.range("2024-12-31"))
    }
}

package com.carousis.carbuddy.prototype

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random
import kotlin.math.roundToLong

class FuelQualityTest {
    private fun full(km: Long, ml: Long = 20000) = FuelSample(km, ml, ml * 10, filledFull = true)

    @Test fun bothWindowsReactAtDifferentRatesAndReportSeparateConfidence() {
        val rows = (0..20).map { full(it * 235L) }
        val stable = fuelEstimates(rows)
        assertEquals("11.75", stable.longTerm.kmPerLiter.toString())
        assertEquals("11.75", stable.recent.kmPerLiter.toString())
        assertEquals(FuelConfidence.HIGH, stable.longTerm.confidence)
        assertEquals(FuelConfidence.HIGH, stable.recent.confidence)
        val changed = rows + (1..8).map { full(4700L + it * 180L) }
        val split = fuelEstimates(changed)
        assertEquals("10.65", split.longTerm.kmPerLiter.toString())
        assertEquals("9.00", split.recent.kmPerLiter.toString())
        assertFalse(split.possibleAnomaly)
        assertNotEquals(FuelConfidence.HIGH, split.recent.confidence)
        assertEquals(FuelConfidence.LOW, fuelEstimates(rows.take(2)).longTerm.confidence)
    }

    @Test fun suspectMissingFillNeedsConfirmationAndResetClearsEvidence() {
        val rows = (0..15).map { full(it * 235L) }
        val omitted = rows + full(17 * 235L)
        assertFalse(fuelEstimates(omitted).possibleAnomaly)
        val confirmed = omitted + full(18 * 235L)
        val result = fuelEstimates(confirmed)
        assertTrue(result.possibleAnomaly)
        assertEquals(FuelConfidence.LOW, result.longTerm.confidence)
        assertEquals(FuelConfidence.LOW, result.recent.confidence)
        assertEquals(rollingFuelEstimate(confirmed).kmPerLiter, result.longTerm.kmPerLiter)
        val reset = FuelStatsAccumulator().apply {
            confirmed.forEach { add(it.km, it.volumeMl, it.cost, eligible = false, filledFull = true) }
            add(19 * 235L, 20000, 200000, filledFull = true)
        }
        assertNull(reset.result().estimates.longTerm.kmPerLiter)
        assertNull(reset.result().estimates.recent.kmPerLiter)
        assertFalse(reset.result().estimates.possibleAnomaly)
        reset.add(20 * 235L, 20000, 200000, filledFull = true)
        assertEquals("11.75", reset.result().estimates.recent.kmPerLiter.toString())
        assertEquals(confirmed.size + 2, reset.result().count)
        assertTrue(reset.result().trend.any { it.estimate == null && it.recentEstimate == null })
        val recovered = confirmed + (19..50).map { full(it * 235L) }
        assertFalse(fuelEstimates(recovered).possibleAnomaly)
        assertEquals("11.75", fuelEstimates(recovered).longTerm.kmPerLiter.toString())
    }

    @Test fun seededMixedRefillsConvergeWithPhysicalTankBalance() {
        val random = Random(20270101)
        repeat(200) {
            var km = 0.0
            var tank = 40.0
            val rows = mutableListOf(full(0, 40000))
            repeat(50) { i ->
                val used = random.nextDouble(3.0, minOf(22.0, tank - 1.0))
                tank -= used
                km += used * 11.75
                val filled = i % 4 == 3 || tank < 8
                val amount = if (filled) 40 - tank else random.nextDouble(1.0, 40 - tank)
                val gauge = ((tank / 10).roundToLong() * 25).toInt()
                tank += amount
                val ml = (amount * 1000).roundToLong()
                rows += FuelSample(km.roundToLong(), ml, ml * 10,
                    levelBefore = gauge, filledFull = filled)
            }
            val result = fuelEstimates(rows, 40000)
            assertEquals(11.75, result.longTerm.kmPerLiter!!.toDouble(), .15)
            assertEquals(11.75, result.recent.kmPerLiter!!.toDouble(), .15)
        }
    }
}

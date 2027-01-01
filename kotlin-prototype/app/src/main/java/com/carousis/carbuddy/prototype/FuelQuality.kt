package com.carousis.carbuddy.prototype

import kotlin.math.abs

internal data class FuelEstimates(
    val longTerm: FuelEstimate, val recent: FuelEstimate, val possibleAnomaly: Boolean
)

private fun median(values: List<Double>): Double {
    val sorted = values.sorted()
    return (sorted[(sorted.size - 1) / 2] + sorted[sorted.size / 2]) / 2
}

internal fun fuelEstimates(samples: List<FuelSample>, tankMl: Long? = null): FuelEstimates {
    val history = samples.takeLast(FUEL_ESTIMATION_HISTORY)
    val long = rollingFuelEstimate(history, tankMl)
    val recent = rollingFuelEstimate(history, tankMl, FuelWindow.RECENT)
    val warning = fuelRecordAnomaly(history, tankMl)
    fun qualified(raw: FuelEstimate, other: FuelEstimate, window: FuelWindow): FuelEstimate {
        val value = raw.kmPerLiter?.toDouble()?.takeIf { it > 0 } ?: return raw
        val agrees = other.kmPerLiter?.toDouble()?.let { it > 0 && abs(value / it - 1) <= .03 } == true
        val prior = rollingFuelEstimate(history.dropLast(2), tankMl, window).kmPerLiter?.toDouble()
        val stable = prior != null && prior > 0 && abs(value / prior - 1) <= .08
        val medium = raw.method != FuelMethod.REGRESSION && raw.distanceKm >= 400 && (agrees || stable)
        val anchors = history.takeLast(window.anchorIntervals + 1)
        val fullIndices = anchors.indices.filter { anchors[it].filledFull }
        val segments = fullIndices.zipWithNext().mapNotNull { (a, b) ->
            val distance = anchors[b].km - anchors[a].km
            val liters = anchors.subList(a + 1, b + 1).sumOf { it.volumeMl / 1000.0 }
            if (distance >= 100 && liters > 0) distance / liters else null
        }
        val high = raw.method == FuelMethod.FULL_TO_FULL && raw.distanceKm >= 600 &&
            fullIndices.size >= 5 && segments.size == fullIndices.size - 1 &&
            anchors.lastOrNull()?.filledFull == true && agrees && stable &&
            segments.let { rates -> val middle = median(rates); rates.all { abs(it / middle - 1) <= .08 } }
        return raw.copy(confidence = when {
            warning -> FuelConfidence.LOW
            high -> FuelConfidence.HIGH
            medium -> FuelConfidence.MEDIUM
            else -> FuelConfidence.LOW
        })
    }
    return FuelEstimates(qualified(long, recent, FuelWindow.LONG_TERM),
        qualified(recent, long, FuelWindow.RECENT), warning)
}

private data class Anchor(val index: Int, val km: Long, val correctedLiters: Double, val margin: Double)
private data class Residual(val index: Int, val error: Double)
private data class Candidate(val index: Int, val efficiency: Double)

// A read-only warning, not an automatic correction. Recompute from recent eligible records.
internal fun fuelRecordAnomaly(samples: List<FuelSample>, tankMl: Long?): Boolean {
    if (samples.any { it.km < 0 || it.volumeMl <= 0 } ||
        samples.zipWithNext().any { (a, b) -> b.km < a.km }) return false
    val capacity = tankMl?.takeIf { it in 1000..1000000 }?.div(1000.0)
    var purchased = 0.0
    var previous: Anchor? = null
    var candidate: Candidate? = null
    var confirmed = -FUEL_ESTIMATION_HISTORY
    val residuals = mutableListOf<Residual>()
    samples.forEachIndexed { i, row ->
        val liters = row.volumeMl / 1000.0
        purchased += liters
        val anchor = when {
            row.filledFull -> Anchor(i, row.km, purchased - (capacity ?: 0.0), 0.0)
            capacity != null && row.levelBefore in listOf(0, 25, 50, 75, 100) ->
                Anchor(i, row.km, purchased - liters - capacity * row.levelBefore!! / 100, capacity / 8)
            else -> null
        } ?: return@forEachIndexed
        val prev = previous
        previous = anchor
        if (prev == null || prev.index < 5 || anchor.km <= prev.km) return@forEachIndexed
        val old = rollingFuelEstimate(samples.subList(0, prev.index + 1), tankMl)
        val rate = old.kmPerLiter?.toDouble()?.takeIf { it > 0 && old.distanceKm >= 400 }
            ?: return@forEachIndexed
        val distance = anchor.km - prev.km
        val actual = anchor.correctedLiters - prev.correctedLiters
        val margin = anchor.margin + prev.margin
        val expected = distance / rate
        val error = expected - actual
        val pending = candidate
        candidate = null
        var confirmedNow = false
        if (pending != null && i - pending.index <= 5) {
            val normal = distance / pending.efficiency
            if (abs(normal - actual) <= maxOf(3 + margin, .20 * normal)) {
                confirmed = i
                confirmedNow = true
            }
        }
        residuals.removeAll { i - it.index > 12 }
        if (!confirmedNow && residuals.size >= 3 && error > maxOf(8 + margin, .4 * expected,
                3.5 * median(residuals.map { abs(it.error) }))) candidate = Candidate(i, rate)
        residuals.add(Residual(i, error))
    }
    return samples.lastIndex - confirmed < 20
}

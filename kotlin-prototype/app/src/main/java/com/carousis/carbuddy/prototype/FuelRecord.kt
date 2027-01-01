package com.carousis.carbuddy.prototype

import java.math.BigDecimal
import java.math.RoundingMode

internal data class FuelRecord(
    val id: String, val date: String, val km: Long, val readingId: String,
    val type: String, val volumeMl: Long, val totalPrice: Long, val notes: String?, val createdAt: Long,
    val levelBefore: Int? = null, val filledFull: Boolean = false
)

internal fun fuelPricePerLiter(volumeMl: Long, totalPrice: Long): Long {
    require(volumeMl > 0) { "Enter a positive fuel volume." }
    require(totalPrice >= 0) { "Total cost cannot be negative." }
    return try {
        BigDecimal.valueOf(totalPrice).movePointRight(3)
            .divide(BigDecimal.valueOf(volumeMl), 0, RoundingMode.HALF_UP).longValueExact()
    } catch (_: ArithmeticException) { error("Price per liter is too large.") }
}

internal fun litersLabel(volumeMl: Long): String =
    BigDecimal.valueOf(volumeMl, 3).stripTrailingZeros().toPlainString()

internal const val FUEL_ROLLING_INTERVALS = 30
internal const val FUEL_ESTIMATION_HISTORY = 80
internal enum class FuelWindow(val anchorIntervals: Int, val purchaseIntervals: Int) {
    LONG_TERM(20, 30), RECENT(8, 12)
}
internal const val FUEL_TREND_POINTS = 12

internal enum class FuelConfidence(val label: String) {
    INSUFFICIENT("Collecting data"), LOW("Low"), MEDIUM("Medium"), HIGH("High")
}

internal enum class FuelMethod(val label: String) {
    FULL_TO_FULL("Full-to-full"), FUEL_BALANCE("Fuel balance"), REGRESSION("Purchase trend")
}

internal data class FuelSample(val km: Long, val volumeMl: Long, val cost: Long, val date: String = "",
    val levelBefore: Int? = null, val filledFull: Boolean = false)
internal data class FuelEstimate(
    val kmPerLiter: BigDecimal? = null, val costPerKm: BigDecimal? = null,
    val distanceKm: Long = 0, val volumeMl: java.math.BigInteger = java.math.BigInteger.ZERO,
    val intervals: Int = 0, val confidence: FuelConfidence = FuelConfidence.INSUFFICIENT,
    val method: FuelMethod? = null
)
internal data class FuelPoint(val date: String, val estimate: BigDecimal?, val recentEstimate: BigDecimal? = null)

private fun slope(points: List<Pair<Double, Double>>): Double {
    val x = points.map { it.first }.average()
    val y = points.map { it.second }.average()
    val variance = points.sumOf { (it.first - x) * (it.first - x) }
    return if (variance > 0) points.sumOf { (it.first - x) * (it.second - y) } / variance else Double.NaN
}

private fun estimate(window: List<FuelSample>, rate: Double, method: FuelMethod,
                     confidence: FuelConfidence): FuelEstimate? {
    if (!rate.isFinite() || rate <= 0 || !(1.0 / rate).isFinite()) return null
    val distance = window.last().km - window.first().km
    if (distance <= 0) return null
    val purchases = window.drop(1)
    val volume = purchases.fold(java.math.BigInteger.ZERO) { total, row ->
        total + java.math.BigInteger.valueOf(row.volumeMl)
    }
    val cost = purchases.fold(java.math.BigInteger.ZERO) { total, row ->
        total + java.math.BigInteger.valueOf(row.cost)
    }
    return FuelEstimate(BigDecimal.valueOf(1.0 / rate).setScale(2, RoundingMode.HALF_UP),
        BigDecimal(cost).divide(BigDecimal.valueOf(distance), 0, RoundingMode.HALF_UP),
        distance, volume, purchases.size, confidence, method)
}

internal fun rollingFuelEstimate(samples: List<FuelSample>, tankMl: Long? = null,
                                 size: FuelWindow = FuelWindow.LONG_TERM): FuelEstimate {
    val window = samples.takeLast(size.purchaseIntervals + 1)
    if (window.size < 2 || window.any { it.km < 0 || it.volumeMl <= 0 || it.cost < 0 } ||
        window.zipWithNext().any { (a, b) -> b.km < a.km }) return FuelEstimate()
    val recent = window.takeLast(size.anchorIntervals + 1)
    val full = recent.indices.filter { recent[it].filledFull }
    if (full.size >= 2 && recent.lastIndex - full.last() <= 5) {
        val span = recent.subList(full.first(), full.last() + 1)
        val distance = span.last().km - span.first().km
        if (distance >= 50) {
            val liters = span.drop(1).sumOf { it.volumeMl.toDouble() / 1000 }
            estimate(span, liters / distance, FuelMethod.FULL_TO_FULL, FuelConfidence.HIGH)?.let { return it }
        }
    }
    if (tankMl != null && tankMl in 1000..1000000) {
        val capacity = tankMl / 1000.0
        var total = 0.0
        val anchors = mutableListOf<Pair<Int, Pair<Double, Double>>>()
        recent.forEachIndexed { index, row ->
            val liters = row.volumeMl / 1000.0
            total += liters
            val corrected = when {
                row.filledFull -> total - capacity
                row.levelBefore in listOf(0, 25, 50, 75, 100) ->
                    total - liters - capacity * row.levelBefore!! / 100.0
                else -> null
            }
            if (corrected != null) anchors.add(index to ((row.km - recent.first().km).toDouble() to corrected))
        }
        if (anchors.size >= 5 && anchors.last().second.first - anchors.first().second.first >= 400) {
            val span = recent.subList(anchors.first().first, anchors.last().first + 1)
            estimate(span, slope(anchors.map { it.second }), FuelMethod.FUEL_BALANCE,
                FuelConfidence.MEDIUM)?.let { return it }
        }
    }
    if (window.size >= 6 && window.last().km - window.first().km >= 500 &&
        window.drop(1).sumOf { it.volumeMl.toDouble() } >= 45000) {
        var total = 0.0
        val points = window.map { row ->
            total += row.volumeMl / 1000.0
            (row.km - window.first().km).toDouble() to total
        }
        estimate(window, slope(points), FuelMethod.REGRESSION, FuelConfidence.LOW)?.let { return it }
    }
    return FuelEstimate()
}

internal fun rollingFuelTrend(samples: List<FuelSample>, tankMl: Long? = null): List<FuelPoint> =
    (maxOf(1, samples.size - FUEL_TREND_POINTS) until samples.size).map { end ->
        val window = samples.subList(maxOf(0, end - FUEL_ROLLING_INTERVALS), end + 1)
        FuelPoint(samples[end].date, rollingFuelEstimate(window, tankMl).kmPerLiter,
            rollingFuelEstimate(window, tankMl, FuelWindow.RECENT).kmPerLiter)
    }

internal data class FuelStats(
    val count: Int, val volumeMl: java.math.BigInteger, val cost: java.math.BigInteger,
    val averagePrice: BigDecimal?, val estimates: FuelEstimates,
    val trend: List<FuelPoint>
) {
    val estimate get() = estimates.longTerm
    val estimatedKmPerLiter get() = estimate.kmPerLiter
    val estimatedCostPerKm get() = estimate.costPerKm
}

// All purchases contribute to period spending; only recent eligible rows contribute to estimates.
internal class FuelStatsAccumulator(private val tankMl: Long? = null) {
    private var count = 0
    private var volume = java.math.BigInteger.ZERO
    private var cost = java.math.BigInteger.ZERO
    private var valid = true
    private var lastKm = 0L
    private val recent = ArrayDeque<FuelSample>()
    private val previous = ArrayDeque<FuelSample>()

    fun add(km: Long, volumeMl: Long, totalPrice: Long, date: String = "", eligible: Boolean = true,
            levelBefore: Int? = null, filledFull: Boolean = false) {
        if ((count > 0 && km < lastKm) || km < 0 || volumeMl <= 0 || totalPrice < 0) valid = false
        lastKm = km
        volume += java.math.BigInteger.valueOf(volumeMl)
        cost += java.math.BigInteger.valueOf(totalPrice)
        count++
        val target = if (eligible) recent else previous
        target.addLast(FuelSample(km, volumeMl, totalPrice, date, levelBefore, filledFull))
        if (target.size > FUEL_ESTIMATION_HISTORY) target.removeFirst()
    }

    fun result(): FuelStats {
        val average = if (valid && volume.signum() > 0) BigDecimal(cost).movePointRight(3)
            .divide(BigDecimal(volume), 0, RoundingMode.HALF_UP) else null
        val samples = recent.toList()
        val older = rollingFuelTrend(previous.toList(), tankMl)
        val trend = if (previous.isEmpty()) rollingFuelTrend(samples, tankMl) else
            (older + listOf(FuelPoint(samples.firstOrNull()?.date ?: previous.last().date, null)) +
                rollingFuelTrend(samples, tankMl)).takeLast(FUEL_TREND_POINTS)
        return FuelStats(count, volume, cost, average, fuelEstimates(samples, tankMl), trend)
    }
}

internal enum class FuelPeriod(val label: String) {
    ALL("All time"), MONTH("This month"), LAST_MONTH("Last month"), YEAR("This year");

    fun range(date: String): Pair<String, String> {
        val month = date.substring(0, 7) + "-01"
        return when (this) {
            ALL -> "1886-01-01" to date
            MONTH -> month to date
            YEAR -> date.substring(0, 4) + "-01-01" to date
            LAST_MONTH -> {
                val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                val calendar = java.util.Calendar.getInstance().apply {
                    time = format.parse(month)!!
                    add(java.util.Calendar.DAY_OF_MONTH, -1)
                }
                val end = format.format(calendar.time)
                calendar.set(java.util.Calendar.DAY_OF_MONTH, 1)
                format.format(calendar.time) to end
            }
        }
    }
}

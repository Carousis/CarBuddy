package com.carousis.carbuddy.prototype

import java.math.BigDecimal
import java.math.RoundingMode

internal data class FuelRecord(
    val id: String, val date: String, val km: Long, val readingId: String,
    val type: String, val volumeMl: Long, val totalPrice: Long, val notes: String?, val createdAt: Long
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

internal const val FUEL_ROLLING_INTERVALS = 10
internal const val FUEL_TREND_POINTS = 12

internal enum class FuelConfidence(val label: String) {
    INSUFFICIENT("Insufficient data"), LOW("Low"), MEDIUM("Medium"), HIGH("High")
}

internal data class FuelSample(val km: Long, val volumeMl: Long, val cost: Long, val date: String = "")
internal data class FuelEstimate(
    val kmPerLiter: BigDecimal? = null, val costPerKm: BigDecimal? = null,
    val distanceKm: Long = 0, val volumeMl: java.math.BigInteger = java.math.BigInteger.ZERO,
    val intervals: Int = 0, val confidence: FuelConfidence = FuelConfidence.INSUFFICIENT
)
internal data class FuelPoint(val date: String, val estimate: BigDecimal?)

internal fun rollingFuelEstimate(samples: List<FuelSample>): FuelEstimate {
    val window = samples.takeLast(FUEL_ROLLING_INTERVALS + 1)
    if (window.size < 2 || window.any { it.km < 0 || it.volumeMl <= 0 || it.cost < 0 } ||
        window.zipWithNext().any { (a, b) -> b.km < a.km }) return FuelEstimate()
    val distance = window.last().km - window.first().km
    val purchases = window.drop(1)
    val volume = purchases.fold(java.math.BigInteger.ZERO) { total, row ->
        total + java.math.BigInteger.valueOf(row.volumeMl)
    }
    val cost = purchases.fold(java.math.BigInteger.ZERO) { total, row ->
        total + java.math.BigInteger.valueOf(row.cost)
    }
    if (distance <= 0 || volume.signum() <= 0) return FuelEstimate()
    // Heuristic sample quality only, NOT a measured accuracy or guarantee of complete records.
    val confidence = when {
        purchases.size >= 6 && volume >= java.math.BigInteger.valueOf(150000) -> FuelConfidence.HIGH
        purchases.size >= 3 && volume >= java.math.BigInteger.valueOf(50000) -> FuelConfidence.MEDIUM
        else -> FuelConfidence.LOW
    }
    return FuelEstimate(
        BigDecimal.valueOf(distance).movePointRight(3).divide(BigDecimal(volume), 1, RoundingMode.HALF_UP),
        BigDecimal(cost).divide(BigDecimal.valueOf(distance), 0, RoundingMode.HALF_UP),
        distance, volume, purchases.size, confidence
    )
}

internal fun rollingFuelTrend(samples: List<FuelSample>): List<FuelPoint> =
    (maxOf(1, samples.size - FUEL_TREND_POINTS) until samples.size).map { end ->
        val window = samples.subList(maxOf(0, end - FUEL_ROLLING_INTERVALS), end + 1)
        FuelPoint(samples[end].date, rollingFuelEstimate(window).kmPerLiter)
    }

internal data class FuelStats(
    val count: Int, val volumeMl: java.math.BigInteger, val cost: java.math.BigInteger,
    val averagePrice: BigDecimal?, val estimate: FuelEstimate,
    val trend: List<FuelPoint>
) {
    val estimatedKmPerLiter get() = estimate.kmPerLiter
    val estimatedCostPerKm get() = estimate.costPerKm
}

// All purchases contribute to period spending; only recent eligible rows contribute to estimates.
internal class FuelStatsAccumulator {
    private var count = 0
    private var volume = java.math.BigInteger.ZERO
    private var cost = java.math.BigInteger.ZERO
    private var valid = true
    private var lastKm = 0L
    private val recent = ArrayDeque<FuelSample>()

    fun add(km: Long, volumeMl: Long, totalPrice: Long, date: String = "", eligible: Boolean = true) {
        if ((count > 0 && km < lastKm) || km < 0 || volumeMl <= 0 || totalPrice < 0) valid = false
        lastKm = km
        volume += java.math.BigInteger.valueOf(volumeMl)
        cost += java.math.BigInteger.valueOf(totalPrice)
        count++
        if (eligible) {
            recent.addLast(FuelSample(km, volumeMl, totalPrice, date))
            if (recent.size > FUEL_ROLLING_INTERVALS + FUEL_TREND_POINTS) recent.removeFirst()
        }
    }

    fun result(): FuelStats {
        val average = if (valid && volume.signum() > 0) BigDecimal(cost).movePointRight(3)
            .divide(BigDecimal(volume), 0, RoundingMode.HALF_UP) else null
        val samples = recent.toList()
        return FuelStats(count, volume, cost, average, rollingFuelEstimate(samples), rollingFuelTrend(samples))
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

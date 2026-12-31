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

internal data class FuelStats(
    val count: Int, val volumeMl: java.math.BigInteger, val cost: java.math.BigInteger,
    val averagePrice: BigDecimal?, val estimatedKmPerLiter: BigDecimal?, val estimatedCostPerKm: BigDecimal?
)

// Rows must be chronological; first purchase counts in spending but not interval estimates.
internal class FuelStatsAccumulator {
    private var count = 0
    private var volume = java.math.BigInteger.ZERO
    private var cost = java.math.BigInteger.ZERO
    private var firstKm = 0L
    private var lastKm = 0L
    private var firstVolume = 0L
    private var firstCost = 0L
    private var valid = true

    fun add(km: Long, volumeMl: Long, totalPrice: Long) {
        if (count == 0) {
            firstKm = km; firstVolume = volumeMl; firstCost = totalPrice
        } else if (km < lastKm) valid = false
        if (km < 0 || volumeMl <= 0 || totalPrice < 0) valid = false
        lastKm = km
        volume += java.math.BigInteger.valueOf(volumeMl)
        cost += java.math.BigInteger.valueOf(totalPrice)
        count++
    }

    fun result(): FuelStats {
        val average = if (valid && volume.signum() > 0) BigDecimal(cost).movePointRight(3)
            .divide(BigDecimal(volume), 0, RoundingMode.HALF_UP) else null
        val distance = lastKm - firstKm
        val intervalVolume = volume - java.math.BigInteger.valueOf(firstVolume)
        val enough = valid && count >= 2 && distance > 0 && intervalVolume.signum() > 0
        val efficiency = if (enough) BigDecimal.valueOf(distance).movePointRight(3)
            .divide(BigDecimal(intervalVolume), 1, RoundingMode.HALF_UP) else null
        val costPerKm = if (enough) BigDecimal(cost - java.math.BigInteger.valueOf(firstCost))
            .divide(BigDecimal.valueOf(distance), 0, RoundingMode.HALF_UP) else null
        return FuelStats(count, volume, cost, average, efficiency, costPerKm)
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

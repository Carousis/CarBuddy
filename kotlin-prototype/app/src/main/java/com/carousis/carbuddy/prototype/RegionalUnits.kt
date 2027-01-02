package com.carousis.carbuddy.prototype

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

// Conversion boundary only. SQLite continues storing whole km and mL.
// Three decimal places in miles and four in gallons preserve canonical values
// on display -> input round trips (including existing, unedited form values).
internal enum class DistanceUnit(val symbol: String, internal val kmPerUnit: BigDecimal, private val scale: Int) {
    KM("km", BigDecimal.ONE, 0),
    MI("mi", BigDecimal("1.609344"), 3);

    fun fromKm(km: Long): BigDecimal = BigDecimal.valueOf(km)
        .divide(kmPerUnit, scale, RoundingMode.HALF_UP).stripTrailingZeros()

    fun toKm(value: BigDecimal): Long {
        require(value.signum() >= 0)
        return value.multiply(kmPerUnit).setScale(0, RoundingMode.HALF_UP).longValueExact()
    }
}

internal enum class VolumeUnit(val symbol: String, internal val litersPerUnit: BigDecimal, private val scale: Int) {
    LITER("L", BigDecimal.ONE, 3),
    US_GALLON("US gal", BigDecimal("3.785411784"), 4),
    UK_GALLON("UK gal", BigDecimal("4.54609"), 4);

    fun fromMl(ml: Long): BigDecimal = fromMl(BigInteger.valueOf(ml))

    // Aggregated fuel volumes may exceed Long.MAX_VALUE. Keep them exact.
    fun fromMl(ml: BigInteger): BigDecimal = BigDecimal(ml, 3)
        .divide(litersPerUnit, scale, RoundingMode.HALF_UP).stripTrailingZeros()

    fun toMl(value: BigDecimal): Long {
        require(value.signum() > 0)
        return value.multiply(litersPerUnit).movePointRight(3)
            .setScale(0, RoundingMode.HALF_UP).longValueExact().also { require(it > 0) }
    }
}

internal enum class EfficiencyUnit(val symbol: String) {
    KM_PER_LITER("km/L"), L_PER_100KM("L/100 km"), US_MPG("US mpg"), UK_MPG("UK mpg");

    fun fromKmPerLiter(value: BigDecimal): BigDecimal? {
        if (value.signum() <= 0) return null
        return when (this) {
            KM_PER_LITER -> value.setScale(2, RoundingMode.HALF_UP)
            L_PER_100KM -> BigDecimal("100").divide(value, 2, RoundingMode.HALF_UP)
            US_MPG -> value.multiply(VolumeUnit.US_GALLON.litersPerUnit)
                .divide(BigDecimal("1.609344"), 2, RoundingMode.HALF_UP)
            UK_MPG -> value.multiply(VolumeUnit.UK_GALLON.litersPerUnit)
                .divide(BigDecimal("1.609344"), 2, RoundingMode.HALF_UP)
        }
    }
}

// Editable quantities never contain grouping separators. Accept dot or comma as
// a decimal separator in this explicitly ungrouped input; validate precision.
internal fun ungroupedDecimal(value: String, places: Int): BigDecimal {
    val raw = value.trim()
    val pattern = if (places == 0) "[0-9]+" else "[0-9]+([.,][0-9]{1,$places})?"
    require(Regex(pattern).matches(raw)) { "Enter a valid number." }
    return BigDecimal(raw.replace(',', '.'))
}

internal class DisplayUnits(
    val distance: DistanceUnit = DistanceUnit.KM,
    val volume: VolumeUnit = VolumeUnit.LITER,
    val efficiency: EfficiencyUnit = EfficiencyUnit.KM_PER_LITER,
    val locale: java.util.Locale = java.util.Locale.US
) {
    private fun number(value: BigDecimal, grouping: Boolean = false, min: Int = 0): String =
        java.text.NumberFormat.getNumberInstance(locale).apply {
            isGroupingUsed = grouping
            minimumFractionDigits = min
            maximumFractionDigits = maxOf(min, value.scale().coerceAtLeast(0))
        }.format(value)

    fun quantity(value: BigDecimal) = number(value.stripTrailingZeros())
    fun distanceInput(km: Long?) = km?.let { number(distance.fromKm(it)) }
    fun volumeInput(ml: Long?) = ml?.let { number(volume.fromMl(it)) }
    fun km(value: Long, grouped: Boolean = false) = number(distance.fromKm(value), grouped) + " " + distance.symbol
    fun fuel(ml: Long) = fuel(BigInteger.valueOf(ml))
    fun fuel(ml: BigInteger) = number(volume.fromMl(ml)) + " " + volume.symbol
    fun readKm(text: String) = distance.toKm(ungroupedDecimal(text, if (distance == DistanceUnit.KM) 0 else 3))
    fun readMl(text: String) = volume.toMl(ungroupedDecimal(text, if (volume == VolumeUnit.LITER) 3 else 4))
    fun efficiencyValue(value: BigDecimal?) = value?.let(efficiency::fromKmPerLiter)
    fun economy(value: BigDecimal?) = efficiencyValue(value)?.let { number(it, min = 2) + " " + efficiency.symbol }
    fun pricePerVolume(pricePerLiter: BigDecimal) = pricePerLiter.multiply(volume.litersPerUnit).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
    fun pricePerDistance(pricePerKm: BigDecimal) = pricePerKm.multiply(distance.kmPerUnit).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
    fun unitPrice(ml: Long, total: Long): Long {
        require(ml > 0 && total >= 0) { "Enter valid fuel details." }
        return BigDecimal.valueOf(total).multiply(volume.litersPerUnit).movePointRight(3)
            .divide(BigDecimal.valueOf(ml), 0, RoundingMode.HALF_UP).longValueExact()
    }
}

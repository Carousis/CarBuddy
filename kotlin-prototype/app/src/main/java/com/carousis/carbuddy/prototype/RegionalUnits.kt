package com.carousis.carbuddy.prototype

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

// Regional preferences select labels only. Storage stays whole distance and
// fixed-point thousandths of the entered volume, regardless of label.
internal enum class DistanceUnit(val symbol: String) {
    KM("km"), MI("mi")
}

internal enum class VolumeUnit(val symbol: String) {
    LITER("L"), US_GALLON("US gal"), UK_GALLON("UK gal")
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
    val locale: java.util.Locale = java.util.Locale.US
) {
    private fun number(value: BigDecimal, grouping: Boolean = false, min: Int = 0): String =
        java.text.NumberFormat.getNumberInstance(locale).apply {
            isGroupingUsed = grouping
            minimumFractionDigits = min
            maximumFractionDigits = maxOf(min, value.scale().coerceAtLeast(0))
        }.format(value)

    val efficiencySymbol: String
        get() = when {
            distance == DistanceUnit.MI && volume == VolumeUnit.US_GALLON -> "US mpg"
            distance == DistanceUnit.MI && volume == VolumeUnit.UK_GALLON -> "UK mpg"
            else -> "${distance.symbol}/${volume.symbol}"
        }

    fun quantity(value: BigDecimal) = number(value.stripTrailingZeros())
    fun distanceInput(km: Long?) = km?.let { number(BigDecimal.valueOf(it)) }
    fun volumeInput(ml: Long?) = ml?.let { quantity(BigDecimal.valueOf(it, 3)) }
    fun km(value: Long, grouped: Boolean = false) = number(BigDecimal.valueOf(value), grouped) + " " + distance.symbol
    fun fuel(ml: Long) = fuel(BigInteger.valueOf(ml))
    // Aggregates may exceed Long.MAX_VALUE; keep the thousandths encoding exact.
    fun fuel(ml: BigInteger) = quantity(BigDecimal(ml, 3)) + " " + volume.symbol
    fun readKm(text: String) = ungroupedDecimal(text, 0).longValueExact()
    fun readMl(text: String) = ungroupedDecimal(text, 3).movePointRight(3)
        .longValueExact().also { require(it > 0) { "Enter a positive fuel volume." } }
    fun efficiencyValue(value: BigDecimal?) = value?.takeIf { it.signum() > 0 }?.setScale(2, RoundingMode.HALF_UP)
    fun economy(value: BigDecimal?) = efficiencyValue(value)?.let { number(it, min = 2) + " " + efficiencySymbol }
}

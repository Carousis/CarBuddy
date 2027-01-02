package com.carousis.carbuddy.prototype

import java.math.BigDecimal
import java.math.RoundingMode

// Conversion boundary only. SQLite continues storing whole km and mL.
// Three decimal places in miles and four in gallons preserve canonical values
// on display -> input round trips (including existing, unedited form values).
internal enum class DistanceUnit(val symbol: String, private val kmPerUnit: BigDecimal, private val scale: Int) {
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

    fun fromMl(ml: Long): BigDecimal = BigDecimal.valueOf(ml, 3)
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

package com.carousis.carbuddy.prototype

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Currency
import java.util.Locale

// Device-only settings: not part of a vehicle record or the exported SQLite archive.
internal class RegionalPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("regional", Context.MODE_PRIVATE)

    fun language(): String = preferences.getString("language", "system").orEmpty()
        .takeIf { it in listOf("system", "en", "id") } ?: "system"

    fun setLanguage(value: String) {
        require(value in listOf("system", "en", "id"))
        preferences.edit().putString("language", value).apply()
    }

    fun locale(): Locale {
        val system = Resources.getSystem().configuration.locales[0]
        return when (language()) {
            "id" -> Locale.forLanguageTag("id-ID")
            "en" -> Locale.US
            else -> when (system.language) {
                "id", "in" -> Locale.forLanguageTag("id-ID")
                "en" -> Locale.US
                else -> Locale.US
            }
        }
    }

    fun localizedContext(context: Context): Context {
        val selected = locale()
        // Keep the normal Activity resources when following a supported system language.
        if (language() == "system" &&
            context.resources.configuration.locales[0].toLanguageTag().substringBefore('-') ==
            selected.toLanguageTag().substringBefore('-')
        ) return context

        // Override only locale; copying the full configuration freezes screen qualifiers.
        return context.createConfigurationContext(Configuration().apply { setLocale(selected) })
    }

    fun currency(): CurrencyDisplay =
        runCatching { CurrencyDisplay(preferences.getString("currency", "IDR") ?: "IDR", locale()) }
            .getOrElse { CurrencyDisplay(locale = locale()) }

    fun units() = DisplayUnits(
        DistanceUnit.entries.firstOrNull { it.name == preferences.getString("distance", null) } ?: DistanceUnit.KM,
        VolumeUnit.entries.firstOrNull { it.name == preferences.getString("volume", null) } ?: VolumeUnit.LITER,
        EfficiencyUnit.entries.firstOrNull { it.name == preferences.getString("efficiency", null) } ?: EfficiencyUnit.KM_PER_LITER,
        locale()
    )

    fun setDistance(value: DistanceUnit) { preferences.edit().putString("distance", value.name).apply() }
    fun setVolume(value: VolumeUnit) { preferences.edit().putString("volume", value.name).apply() }
    fun setEfficiency(value: EfficiencyUnit) { preferences.edit().putString("efficiency", value.name).apply() }

    fun setCurrency(code: String) {
        Currency.getInstance(code)
        preferences.edit().putString("currency", code).apply()
    }
}

/** Display only: never change or convert persisted whole monetary amounts. */
internal class CurrencyDisplay(code: String = "IDR", private val locale: Locale = Locale.US) {
    private val currency = Currency.getInstance(code)
    val code: String get() = currency.currencyCode

    fun format(amount: Number): String {
        val digits = if (code == "IDR") 0 else currency.defaultFractionDigits.coerceAtLeast(0)
        val number = java.text.NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = digits
            maximumFractionDigits = maxOf(digits, if (amount is java.math.BigDecimal) amount.scale().coerceAtLeast(0) else 0)
        }
        val symbol = if (code == "IDR") "Rp" else currency.getSymbol(locale)
        return symbol + (if (symbol == code) " " else "") + number.format(amount)
    }
}

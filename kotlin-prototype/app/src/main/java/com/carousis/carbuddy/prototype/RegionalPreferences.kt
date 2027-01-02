package com.carousis.carbuddy.prototype

import android.content.Context
import java.util.Currency
import java.util.Locale

// Device-only settings: not part of a vehicle record or the exported SQLite archive.
internal class RegionalPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("regional", Context.MODE_PRIVATE)

    fun currency(): CurrencyDisplay =
        runCatching { CurrencyDisplay(preferences.getString("currency", "IDR") ?: "IDR") }
            .getOrElse { CurrencyDisplay() }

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

package com.carousis.carbuddy.prototype

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// Display preference only. Stored dates and all comparisons remain ISO yyyy-MM-dd.
internal enum class DateDisplayFormat(val pattern: String) {
    DMY("dd/MM/yyyy"), MDY("MM/dd/yyyy"), ISO("yyyy-MM-dd"), TEXT("dd MMM yyyy");

    private fun formatter(locale: Locale) = SimpleDateFormat(pattern, locale).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun format(iso: String): String = format(iso, Locale.US)

    fun format(iso: String, locale: Locale): String = if (validDate(iso)) formatter(locale).format(dateFormat().parse(iso)!!) else iso

    fun parse(value: String): String? = parse(value, Locale.US)

    fun parse(value: String, locale: Locale): String? {
        val raw = value.trim().ifEmpty { return null }
        // ISO input is unambiguous and remains accepted for pasted dates.
        if (validDate(raw)) return raw
        val parsed = runCatching { formatter(locale).parse(raw) }.getOrNull()
        require(parsed != null && formatter(locale).format(parsed) == raw) { "Enter a valid date ($pattern)." }
        return dateFormat().format(parsed)
    }

    fun timestamp(value: String): String = if (value.length >= 10 && validDate(value.take(10)))
        format(value.take(10)) + value.drop(10) else value

    companion object {
        val DEFAULT = DMY
        fun fromPattern(pattern: String?) = entries.firstOrNull { it.pattern == pattern } ?: DEFAULT
    }
}

internal class DisplayDates(val choice: DateDisplayFormat = DateDisplayFormat.DEFAULT, private val locale: Locale = Locale.US) {
    val pattern get() = choice.pattern
    val ordinal get() = choice.ordinal
    fun format(value: String) = choice.format(value, locale)
    fun parse(value: String) = choice.parse(value, locale)
    fun timestamp(value: String) = if (value.length >= 10 && validDate(value.take(10)))
        format(value.take(10)) + value.drop(10) else value
}

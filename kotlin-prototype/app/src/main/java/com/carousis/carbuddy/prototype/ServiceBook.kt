package com.carousis.carbuddy.prototype

import java.math.BigDecimal
import java.util.Locale

internal data class ServiceBookOptions(
    val carId: String,
    val range: Pair<String, String>? = null,
    val odometer: Boolean = true,
    val services: Boolean = true,
    val expenses: Boolean = true,
    val maintenance: Boolean = true,
    val photo: Boolean = false
) {
    fun validate() {
        require(carId.isNotBlank()) { "Select a vehicle." }
        range?.let {
            require(validDate(it.first) && validDate(it.second) && it.first <= it.second) { "Enter a valid date range." }
        }
    }

    fun includes(date: String) = range == null || date in range.first..range.second
}

internal data class ServiceBookSnapshot(
    val car: Car, val options: ServiceBookOptions, val generated: String,
    val readings: List<Reading>, val services: List<ServiceRecord>,
    val scheduleNames: Map<String, String>, val expenses: List<ExpenseEntry>,
    val maintenance: List<MaintenanceEntry>
)

internal data class BookLine(val text: String, val heading: Boolean = false, val bold: Boolean = false)

/** Text and totals are independent of Android PDF drawing and reused by tests. */
internal fun serviceBookLines(book: ServiceBookSnapshot, format: DateDisplayFormat = DateDisplayFormat.DEFAULT, currency: CurrencyDisplay = CurrencyDisplay()): List<BookLine> = buildList {
    fun section(value: String) { add(BookLine(value, heading = true)) }
    fun line(value: String, bold: Boolean = false) { add(BookLine(value, bold = bold)) }
    fun km(value: Long?) = value?.let { String.format(Locale.US, "%,d km", it) } ?: "Unknown"
    fun money(value: Long?) = value?.let { currency.format(it) } ?: "Unknown"
    val details = book.car.details
    section("Vehicle profile")
    line("${details.brand} ${details.model} · ${details.year}", true)
    details.nickname?.let { line("Nickname: $it") }
    details.plate?.let { line("Plate: $it") }
    details.transmission?.let { line("Transmission: $it") }
    details.engineCapacity?.let { line("Engine: $it cc") }
    details.fuelType?.let { line("Fuel: $it") }
    details.purchaseDate?.let { line("Purchase date: ${format.format(it)}") }
    details.purchasePrice?.let { line("Purchase price: ${money(it)} (not operating expense)") }
    line("Current recorded odometer: ${km(book.car.km)}")
    if (book.car.archived) line("Archived vehicle — historical record.")
    line("History: " + (book.options.range?.let { "${format.format(it.first)} to ${format.format(it.second)}" } ?: "Full history"))
    line("Current profile and upcoming maintenance are as of ${format.format(book.generated)}.")

    if (book.options.odometer) {
        section("Odometer history")
        if (book.readings.isEmpty()) line("No recorded readings in this period.")
        for (reading in book.readings) {
            line("${format.format(reading.date)}  |  ${km(reading.km)}  |  ${reading.source}", true)
            reading.notes?.let { line(it) }
        }
    }
    if (book.options.services) {
        section("Service history")
        if (book.services.isEmpty()) line("No service records in this period.")
        for (service in book.services) {
            line("${format.format(service.date)}  |  ${km(service.km)}", true)
            service.workshop?.let { line("Workshop: $it") }
            service.notes?.let { line("Notes: $it") }
            if (service.scheduleIds.isNotEmpty()) {
                val names = service.scheduleIds.map { book.scheduleNames[it] ?: "Unavailable schedule" }.sorted()
                line("Completed tasks: " + names.joinToString(", "))
            }
            for (item in service.items) {
                val quantity = BigDecimal.valueOf(item.quantityMilli, 3).stripTrailingZeros().toPlainString()
                line("${item.category.label}: ${item.name} | Qty $quantity | Unit ${money(item.unitPrice)} | Subtotal ${money(item.subtotal())}" +
                    if (item.priorExpenseId != null) " (previously paid)" else "")
            }
            val total = serviceTotal(service.items)
            if (service.items.isEmpty()) line("No priced items recorded.")
            else {
                line("Known item total: ${money(total.known)}; previously paid: ${money(total.alreadyPaid)}")
                line("Known new payment: ${money(total.payable)}" + if (total.incomplete) " (incomplete pricing)" else "")
            }
        }
    }
    if (book.options.expenses) {
        section("Operating expenses")
        val summary = expenseSummary(book.expenses)
        line("Known total: ${currency.format(summary.known)}" + if (summary.incomplete > 0) " (incomplete)" else "", true)
        if (summary.incomplete > 0) line("${summary.incomplete} record(s) have incomplete pricing.")
        line("Previously paid parts count once on the original expense date. Vehicle purchase price is excluded.")
        if (book.expenses.isEmpty()) line("No expenses in this period.")
        for (entry in book.expenses) {
            line("${format.format(entry.date)} | ${entry.source.label} · ${entry.category} | ${entry.description} | ${currency.format(entry.amount)}" +
                if (entry.incomplete) " (known subtotal only)" else "")
        }
    }
    if (book.options.maintenance) {
        section("Maintenance status as of ${format.format(book.generated)}")
        if (book.maintenance.isEmpty()) line("No schedules.")
        for (entry in book.maintenance) {
            line("${entry.name} | ${entry.status.label}", true)
            val due = entry.due
            line("Due date: ${due.dueDate?.let(format::format) ?: "Not available"} | Due odometer: ${km(due.dueKm)}")
            if (due.originalDate != due.dueDate || due.originalKm != due.dueKm)
                line("Original: ${due.originalDate?.let(format::format) ?: "Not available"} | ${km(due.originalKm)}")
            if (due.missingDate || due.missingKm) line("Some due information is unavailable.")
        }
    }
}

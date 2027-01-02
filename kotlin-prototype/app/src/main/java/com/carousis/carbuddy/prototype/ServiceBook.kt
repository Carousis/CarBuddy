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
internal fun serviceBookLines(book: ServiceBookSnapshot, format: DateDisplayFormat = DateDisplayFormat.DEFAULT, currency: CurrencyDisplay = CurrencyDisplay(), units: DisplayUnits = DisplayUnits(), strings: ResourceText = ResourceText()): List<BookLine> = buildList {
    fun section(value: String) { add(BookLine(value, heading = true)) }
    fun line(value: String, bold: Boolean = false) { add(BookLine(value, bold = bold)) }
    val dates = DisplayDates(format, units.locale)
    fun km(value: Long?) = value?.let { units.km(it, grouped = true) } ?: strings.text(R.string.text_unknown_bc781, "Unknown")
    fun money(value: Long?) = value?.let { currency.format(it) } ?: strings.text(R.string.text_unknown_bc781, "Unknown")
    val details = book.car.details
    section(strings.text(R.string.text_vehicle_profile_4f554, "Vehicle profile"))
    line("${details.brand} ${details.model} · ${details.year}", true)
    details.nickname?.let { line(strings.text(R.string.text_nickname_arg_0143d, "Nickname: %1\$s", it)) }
    details.plate?.let { line(strings.text(R.string.text_plate_arg_c72c7, "Plate: %1\$s", it)) }
    details.transmission?.let { line(strings.text(R.string.text_transmission_arg_58585, "Transmission: %1\$s", it)) }
    details.engineCapacity?.let { line(strings.text(R.string.text_engine_arg_cc_973fa, "Engine: %1\$s cc", it)) }
    details.fuelType?.let { line(strings.text(R.string.text_fuel_arg_25f54, "Fuel: %1\$s", it)) }
    details.purchaseDate?.let { line(strings.text(R.string.text_purchase_date_arg_eb219, "Purchase date: %1\$s", dates.format(it))) }
    details.purchasePrice?.let { line(strings.text(R.string.text_purchase_price_arg_not_operating_expense_7319c, "Purchase price: %1\$s (not operating expense)", money(it))) }
    line(strings.text(R.string.text_current_recorded_odometer_arg_3950f, "Current recorded odometer: %1\$s", km(book.car.km)))
    if (book.car.archived) line(strings.text(R.string.text_archived_vehicle_historical_record_3c460, "Archived vehicle — historical record."))
    line(strings.text(R.string.text_history_7e586, "History: ") + (book.options.range?.let { strings.text(R.string.text_arg_to_arg_e8d7f, "%1\$s to %2\$s", dates.format(it.first), dates.format(it.second)) } ?: strings.text(R.string.text_full_history_bde98, "Full history")))
    line(strings.text(R.string.text_current_profile_and_upcoming_maintenance_a_33234, "Current profile and upcoming maintenance are as of %1\$s.", dates.format(book.generated)))

    if (book.options.odometer) {
        section(strings.text(R.string.text_odometer_history_a6c29, "Odometer history"))
        if (book.readings.isEmpty()) line(strings.text(R.string.text_no_recorded_readings_in_this_period_8b222, "No recorded readings in this period."))
        for (reading in book.readings) {
            line("${dates.format(reading.date)}  |  ${km(reading.km)}  |  ${reading.source}", true)
            reading.notes?.let { line(it) }
        }
    }
    if (book.options.services) {
        section(strings.text(R.string.text_service_history_1eadd, "Service history"))
        if (book.services.isEmpty()) line(strings.text(R.string.text_no_service_records_in_this_period_a5f1a, "No service records in this period."))
        for (service in book.services) {
            line("${dates.format(service.date)}  |  ${km(service.km)}", true)
            service.workshop?.let { line(strings.text(R.string.text_workshop_arg_08f3c, "Workshop: %1\$s", it)) }
            service.notes?.let { line(strings.text(R.string.text_notes_arg_81f39, "Notes: %1\$s", it)) }
            if (service.scheduleIds.isNotEmpty()) {
                val names = service.scheduleIds.map { book.scheduleNames[it] ?: strings.text(R.string.text_unavailable_schedule_5bceb, "Unavailable schedule") }.sorted()
                line(strings.text(R.string.text_completed_tasks_ad4bf, "Completed tasks: ") + names.joinToString(", "))
            }
            for (item in service.items) {
                val quantity = units.quantity(BigDecimal.valueOf(item.quantityMilli, 3))
                line(strings.text(R.string.text_arg_arg_qty_arg_unit_arg_subtotal_arg_99946, "%1\$s: %2\$s | Qty %3\$s | Unit %4\$s | Subtotal %5\$s", strings.label(item.category), item.name, quantity, money(item.unitPrice), money(item.subtotal())) +
                    if (item.priorExpenseId != null) strings.text(R.string.text_previously_paid_f584e, " (previously paid)") else "")
            }
            val total = serviceTotal(service.items)
            if (service.items.isEmpty()) line(strings.text(R.string.text_no_priced_items_recorded_def3a, "No priced items recorded."))
            else {
                line(strings.text(R.string.text_known_item_total_arg_previously_paid_arg_e11eb, "Known item total: %1\$s; previously paid: %2\$s", money(total.known), money(total.alreadyPaid)))
                line(strings.text(R.string.text_known_new_payment_arg_a2447, "Known new payment: %1\$s", money(total.payable)) + if (total.incomplete) strings.text(R.string.text_incomplete_pricing_747cb, " (incomplete pricing)") else "")
            }
        }
    }
    if (book.options.expenses) {
        section(strings.text(R.string.text_operating_expenses_4c565, "Operating expenses"))
        val summary = expenseSummary(book.expenses)
        line(strings.text(R.string.text_known_total_arg_8d358, "Known total: %1\$s", currency.format(summary.known)) + if (summary.incomplete > 0) strings.text(R.string.text_incomplete_e711c, " (incomplete)") else "", true)
        if (summary.incomplete > 0) line(strings.text(R.string.text_arg_record_s_have_incomplete_pricing_072da, "%1\$s record(s) have incomplete pricing.", summary.incomplete))
        line(strings.text(R.string.text_previously_paid_parts_count_once_on_the_or_5656e, "Previously paid parts count once on the original expense date. Vehicle purchase price is excluded."))
        if (book.expenses.isEmpty()) line(strings.text(R.string.text_no_expenses_in_this_period_80072, "No expenses in this period."))
        for (entry in book.expenses) {
            line("${dates.format(entry.date)} | ${strings.label(entry.source)} · ${strings.expenseCategory(entry)} | ${strings.expenseDescription(entry)} | ${currency.format(entry.amount)}" +
                if (entry.incomplete) strings.text(R.string.text_known_subtotal_only_8e8a8, " (known subtotal only)") else "")
        }
    }
    if (book.options.maintenance) {
        section(strings.text(R.string.text_maintenance_status_as_of_arg_dfbd3, "Maintenance status as of %1\$s", dates.format(book.generated)))
        if (book.maintenance.isEmpty()) line(strings.text(R.string.text_no_schedules_8ded4, "No schedules."))
        for (entry in book.maintenance) {
            line("${strings.scheduleName(entry.templateId, entry.name)} | ${strings.label(entry.status)}", true)
            val due = entry.due
            line(strings.text(R.string.text_due_date_arg_due_odometer_arg_01269, "Due date: %1\$s | Due odometer: %2\$s", due.dueDate?.let(dates::format) ?: strings.text(R.string.text_not_available_d1a17, "Not available"), km(due.dueKm)))
            if (due.originalDate != due.dueDate || due.originalKm != due.dueKm)
                line(strings.text(R.string.text_original_arg_arg_079a2, "Original: %1\$s | %2\$s", due.originalDate?.let(dates::format) ?: strings.text(R.string.text_not_available_d1a17, "Not available"), km(due.originalKm)))
            if (due.missingDate || due.missingKm) line(strings.text(R.string.text_some_due_information_is_unavailable_ac142, "Some due information is unavailable."))
        }
    }
}

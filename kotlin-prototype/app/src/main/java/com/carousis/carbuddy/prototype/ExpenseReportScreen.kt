package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.os.Bundle
import android.widget.LinearLayout
import java.math.BigInteger

internal class ExpenseReportScreen(
    private val activity: MainActivity,
    private val refresh: () -> Unit,
    private val openSource: (ExpenseEntry) -> Unit
) {
    var isOpen = false
        private set
    private var carId: String? = null
    private var period = FuelPeriod.MONTH
    private var customRange: Pair<String, String>? = null
    private var source: ExpenseSource? = null
    private var manualCategory: String? = null
    private var statistics = false
    private var offset = 0

    fun show(car: String?, stats: Boolean = false) {
        carId = car
        period = FuelPeriod.MONTH
        customRange = null
        source = null
        manualCategory = null
        statistics = stats
        offset = 0
        isOpen = true
        refresh()
    }

    fun clear() { isOpen = false }

    fun saveState(state: Bundle) {
        state.putBoolean("reportOpen", isOpen)
        state.putString("reportCar", carId)
        state.putString("reportPeriod", period.name)
        state.putString("reportStart", customRange?.first)
        state.putString("reportEnd", customRange?.second)
        state.putString("reportSource", source?.name)
        state.putString("reportCategory", manualCategory)
        state.putBoolean("reportStats", statistics)
        state.putInt("reportOffset", offset)
    }

    fun restoreState(state: Bundle?) {
        isOpen = state?.getBoolean("reportOpen") == true
        carId = state?.getString("reportCar")
        period = FuelPeriod.entries.firstOrNull { it.name == state?.getString("reportPeriod") } ?: FuelPeriod.MONTH
        val start = state?.getString("reportStart")
        val end = state?.getString("reportEnd")
        customRange = if (start != null && end != null) start to end else null
        source = ExpenseSource.entries.firstOrNull { it.name == state?.getString("reportSource") }
        manualCategory = state?.getString("reportCategory")
        statistics = state?.getBoolean("reportStats") == true
        offset = state?.getInt("reportOffset", 0)?.coerceAtLeast(0) ?: 0
    }

    fun back(): Boolean {
        if (!isOpen) return false
        clear()
        return true
    }

    private fun changed() { offset = 0; refresh() }

    fun dashboard(parent: LinearLayout, store: Store, car: String, transactions: LinearLayout? = null) {
        carId = car
        render(parent, store, dashboard = true, transactions = transactions)
    }

    fun render(parent: LinearLayout, store: Store, dashboard: Boolean = false, transactions: LinearLayout? = null): Unit = with(activity) {
        if (!dashboard) {
            ui.pageHeader(parent, if (statistics) "Expense Statistics" else "All Expenses") { back(); refresh() }
        }
        val cars = store.cars()
        if (!MULTI_VEHICLE_ENABLED) {
            carId = store.activeId()
            if (carId == null) { ui.label(parent, "Create a car profile in Settings."); return@with }
        }
        val selected = cars.firstOrNull { it.id == carId }
        if (MULTI_VEHICLE_ENABLED) ui.action(parent, "Vehicle: ${if (carId == null) "All vehicles" else selected?.details?.label ?: "Unavailable"}") {
            AlertDialog.Builder(this).setTitle("Vehicle")
                .setItems((listOf("All vehicles") + cars.map { it.details.label + if (it.archived) " · Archived" else "" }).toTypedArray()) { _, choice ->
                    carId = cars.getOrNull(choice - 1)?.id
                    changed()
                }.show()
        }
        val range = customRange ?: period.range(today())
        val filters = ui.row(parent)
        ui.compactAction(filters, "Period: ${if (customRange == null) period.label else "Custom range"}") {
            val periods = FuelPeriod.entries
            AlertDialog.Builder(this).setTitle("Period")
                .setItems((periods.map { it.label } + "Custom range").toTypedArray()) { _, choice ->
                    if (choice < periods.size) {
                        period = periods[choice]; customRange = null; changed()
                    } else {
                        val form = column()
                        val from = dateField(form, "From", range.first)
                        val to = dateField(form, "To", range.second)
                        saveForm("Custom date range", form) {
                            val start = readIsoDate(from) ?: error("Enter the start date.")
                            val end = readIsoDate(to) ?: error("Enter the end date.")
                            validateHistoryDate(start, today())
                            validateHistoryDate(end, today())
                            require(start <= end) { "Start date must not be after end date." }
                            customRange = start to end
                            changed()
                        }
                    }
                }.show()
        }
        val categories = store.expenses.categories()
        val sources = listOf("All categories", "Fuel", "Service", "Manual expenses", "All", "Manual")
        fun categoryLabel(value: String) = if (sources.any { it.equals(value, true) }) "Manual · $value" else value
        val choices = sources.take(4) + categories.map(::categoryLabel)
        ui.compactAction(filters, "Category: ${manualCategory?.let(::categoryLabel) ?: source?.label ?: "All"}") {
            AlertDialog.Builder(this).setTitle("Category")
                .setItems(choices.toTypedArray()) { _, choice ->
                    source = when (choice) {
                        0 -> null
                        1 -> ExpenseSource.FUEL
                        2 -> ExpenseSource.SERVICE
                        else -> ExpenseSource.MANUAL
                    }
                    manualCategory = categories.getOrNull(choice - 4)
                    changed()
                }.show()
        }
        ui.label(parent, "${displayDates.format(range.first)} to ${displayDates.format(range.second)}", 12f, ui.muted)
        val entries = store.expenseReport.entries(ExpenseFilter(carId, range, source, manualCategory))
        val total = expenseSummary(entries)
        val card = ui.card(parent, compact = true)
        val summaryRow = ui.row(card)
        val summary = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        summaryRow.addView(summary, LinearLayout.LayoutParams(0, -2, 1f))
        ui.label(summary, if (total.incomplete > 0) "Known expenses" else "Total expenses", 13f, ui.muted)
        ui.label(summary, displayCurrency.format(total.known), 26f, medium = true)
        if (dashboard && transactions == null) ui.action(summaryRow, "All Expenses", icon = R.drawable.ic_expenses) {
            isOpen = true; statistics = false; offset = 0; refresh()
        }.apply {
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(ui.dp(132), ui.dp(48))
        }
        if (total.incomplete > 0) ui.label(card, "${total.incomplete} service record(s) have unknown costs. Total is incomplete.", 14f, ui.muted)
        if (entries.isEmpty()) ui.label(card, "No expenses for this selection.", 14f, ui.muted)
        if (!dashboard) ui.action(parent, if (statistics) "View transactions" else "View statistics") { statistics = !statistics; changed() }
        if (dashboard || statistics) {
            val wide = transactions == null && resources.configuration.run { screenWidthDp >= 720 && fontScale <= 1.2f }
            val visuals = LinearLayout(this).apply { orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL }
            parent.addView(visuals, LinearLayout.LayoutParams(-1, -2))
            fun panel() = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                visuals.addView(this, if (wide) LinearLayout.LayoutParams(0, -2, 1f) else LinearLayout.LayoutParams(-1, -2))
            }
            val categoriesCard = ui.card(panel(), compact = true)
            ui.label(categoriesCard, "Expense breakdown", 18f, medium = true)
            val slices = expenseSlices(entries)
            val colors = chartPalette(ui)
            if (slices.isEmpty()) ui.label(categoriesCard, "No positive expense amounts.", color = ui.muted)
            else {
                val sideLegend = (wide || transactions != null) && resources.configuration.screenWidthDp >= 900
                val chartRow = LinearLayout(this).apply {
                    orientation = if (sideLegend) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }
                categoriesCard.addView(chartRow, LinearLayout.LayoutParams(-1, -2))
                chartRow.addView(DashboardChart(this, ui, DashboardChart.Kind.DONUT,
                    slices.map { it.label }, slices.map { amountRatio(it.amount, total.known) }, colors).apply {
                    contentDescription = "Expense breakdown: " + slices.joinToString { "${it.label} ${displayCurrency.format(it.amount)}" }
                }, LinearLayout.LayoutParams(if (sideLegend) ui.dp(132) else -1, ui.dp(132)))
                val legend = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                chartRow.addView(legend, if (sideLegend) LinearLayout.LayoutParams(0, -2, 1f)
                    else LinearLayout.LayoutParams(-1, -2))
                slices.forEachIndexed { index, slice ->
                    ui.label(legend, "${slice.label} · ${displayCurrency.format(slice.amount)} · ${(amountRatio(slice.amount, total.known) * 100).toInt()}%", 13f, colors[index], true)
                }
            }
            val trends = ui.card(panel(), compact = true)
            ui.label(trends, "Monthly spending", 18f, medium = true)
            // Short selections still get a meaningful six-month context; the category filter is shared.
            val trendRange = if (range.first.take(7) == range.second.take(7)) {
                addCalendarInterval(range.second.take(7) + "-01", -5, "month") to range.second
            } else range
            val trendEntries = if (trendRange == range) entries else store.expenseReport.entries(
                ExpenseFilter(carId, trendRange, source, manualCategory))
            val monthly = expenseMonths(trendEntries, trendRange)
            val max = monthly.maxOfOrNull { it.amount } ?: BigInteger.ZERO
            ui.label(trends, if (trendRange != range) "Six months ending ${range.second.take(7)}" else "Selected period · latest 12 months", 12f, ui.muted)
            ui.label(trends, "Peak: ${displayCurrency.format(max)}", 12f, ui.muted)
            if (expenseSummary(trendEntries).incomplete > 0) ui.label(trends, "Known amounts only · incomplete", 12f, ui.muted)
            trends.addView(DashboardChart(this, ui, DashboardChart.Kind.BAR,
                monthly.map { it.label.takeLast(2) }, monthly.map { amountRatio(it.amount, max) }).apply {
                contentDescription = "Monthly spending: " + monthly.joinToString { "${it.label} ${displayCurrency.format(it.amount)}" }
            }, LinearLayout.LayoutParams(-1, ui.dp(if (wide || transactions != null) 124 else 156)))
            monthly.takeLast(3).forEach { ui.label(trends, "${it.label} · ${displayCurrency.format(it.amount)}", 13f) }
            if (transactions != null) {
                val heading = ui.card(transactions, compact = true)
                ui.label(heading, "Recent transactions", 18f, medium = true)
                ui.action(heading, "All Expenses", icon = R.drawable.ic_expenses) {
                    isOpen = true; statistics = false; offset = 0; refresh()
                }
                if (entries.isEmpty()) ui.label(transactions, "No expenses for this selection.", color = ui.muted)
                val labels = cars.associate { it.id to it.details.label }
                // Same filtered entries and ordering as the full report; no second query.
                for (entry in entries.take(5)) transactionCard(transactions, entry, labels, compact = true)
            }
        } else {
            if (offset >= entries.size) offset = 0
            val labels = cars.associate { it.id to it.details.label }
            for (entry in entries.drop(offset).take(PAGE_SIZE)) transactionCard(parent, entry, labels)
            if (offset > 0) ui.action(parent, "Newer records") { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
            if (offset + PAGE_SIZE < entries.size) ui.action(parent, "Older records") { offset += PAGE_SIZE; refresh() }
        }
    }

    private fun transactionCard(parent: LinearLayout, entry: ExpenseEntry,
                                labels: Map<String, String>, compact: Boolean = false) = with(activity) {
        val row = ui.card(parent, compact)
        ui.label(row, entry.description, 18f, medium = true)
        val vehicle = if (!MULTI_VEHICLE_ENABLED) "" else " · ${labels[entry.carId] ?: "Vehicle unavailable"}"
        ui.label(row, "${displayDates.format(entry.date)}$vehicle · ${entry.category}", 14f, ui.muted)
        ui.label(row, displayCurrency.format(entry.amount) + if (entry.incomplete) " · Known subtotal" else "", 20f, medium = true)
        ui.action(row, "Open record", icon = R.drawable.ic_forward) { openSource(entry) }
    }

    companion object { private const val PAGE_SIZE = 20 }
}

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

    fun dashboard(parent: LinearLayout, store: Store, car: String, transactions: LinearLayout? = null,
                  history: (LinearLayout) -> Unit) {
        carId = car
        render(parent, store, dashboard = true, transactions = transactions, history = history)
    }

    fun render(parent: LinearLayout, store: Store, dashboard: Boolean = false, transactions: LinearLayout? = null,
               history: ((LinearLayout) -> Unit)? = null): Unit = with(activity) {
        if (!dashboard) {
            ui.pageHeader(parent, if (statistics) activity.getString(R.string.text_expense_statistics_ce1a7) else activity.getString(R.string.text_all_expenses_bd8b6)) { back(); refresh() }
        }
        val cars = store.cars()
        if (!MULTI_VEHICLE_ENABLED) {
            carId = store.activeId()
            if (carId == null) { ui.label(parent, "Create a car profile in Settings."); return@with }
        }
        val selected = cars.firstOrNull { it.id == carId }
        if (MULTI_VEHICLE_ENABLED) ui.action(parent, activity.getString(R.string.text_vehicle_arg_b7854, if (carId == null) activity.getString(R.string.text_all_vehicles_f521f) else selected?.details?.label ?: activity.getString(R.string.text_unavailable_2c9c1))) {
            AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_vehicle_9bb28))
                .setItems((listOf(activity.getString(R.string.text_all_vehicles_f521f)) + cars.map { it.details.label + if (it.archived) activity.getString(R.string.text_archived_d6086) else "" }).toTypedArray()) { _, choice ->
                    carId = cars.getOrNull(choice - 1)?.id
                    changed()
                }.show()
        }
        val range = customRange ?: period.range(today())
        val entries = store.expenseReport.entries(ExpenseFilter(carId, range, source, manualCategory))
        val total = expenseSummary(entries)
        val dashboardCard = if (dashboard) ui.card(parent, compact = true) else null
        fun summary(card: LinearLayout) {
            ui.label(card, if (total.incomplete > 0) activity.getString(R.string.text_known_expenses_8e861) else activity.getString(R.string.text_total_expenses_67fe3), 13f, ui.muted)
            ui.label(card, displayCurrency.format(total.known), 26f, medium = true)
        }
        dashboardCard?.let(::summary)
        val filterParent = dashboardCard ?: parent
        val filters = ui.row(filterParent)
        fun filter(value: String, resource: Int, onClick: () -> Unit) {
            val label = activity.getString(resource, value)
            if (dashboard) ui.dropdown(filters, value, label, onClick)
            else ui.compactAction(filters, label, onClick = onClick)
        }
        filter(if (customRange == null) localText.label(period) else activity.getString(R.string.text_custom_range_f3656), R.string.text_period_arg_37efe) {
            val periods = FuelPeriod.entries
            AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_period_170a2))
                .setItems((periods.map { localText.label(it) } + activity.getString(R.string.text_custom_range_f3656)).toTypedArray()) { _, choice ->
                    if (choice < periods.size) {
                        period = periods[choice]; customRange = null; changed()
                    } else {
                        val form = column()
                        val from = dateField(form, activity.getString(R.string.text_from_3f660), range.first)
                        val to = dateField(form, activity.getString(R.string.text_to_ae79e), range.second)
                        saveForm(activity.getString(R.string.text_custom_date_range_3e73b), form) {
                            val start = readIsoDate(from) ?: error(activity.getString(R.string.text_enter_the_start_date_7462e))
                            val end = readIsoDate(to) ?: error(activity.getString(R.string.text_enter_the_end_date_b3734))
                            validateHistoryDate(start, today())
                            validateHistoryDate(end, today())
                            require(start <= end) { activity.getString(R.string.text_start_date_must_not_be_after_end_date_5bf2a) }
                            customRange = start to end
                            changed()
                        }
                    }
                }.show()
        }
        val categories = store.expenses.categories()
        val sources = listOf("All categories", "Fuel", "Service", "Manual expenses", "All", "Manual")
        fun categoryLabel(value: String) = if (sources.any { it.equals(value, true) }) activity.getString(R.string.text_manual_arg_5adad, localText.category(value)) else localText.category(value)
        val choices = listOf(activity.getString(R.string.period_all_categories), localText.label(ExpenseSource.FUEL), localText.label(ExpenseSource.SERVICE), activity.getString(R.string.period_manual_expenses)) + categories.map(::categoryLabel)
        filter(manualCategory?.let(::categoryLabel) ?: source?.let(localText::label)
            ?: activity.getString(if (dashboard) R.string.period_all_categories else R.string.text_all_6a720),
            R.string.text_category_arg_515e7) {
            AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_category_a3c68))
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
        ui.label(filterParent, activity.getString(R.string.text_arg_to_arg_e8d7f, displayDates.format(range.first), displayDates.format(range.second)), 12f, ui.muted)
        val card = dashboardCard ?: ui.card(parent, compact = true).also(::summary)
        if (dashboard) ui.navigationLink(card, activity.getString(R.string.text_all_expenses_bd8b6)) {
            isOpen = true; statistics = false; offset = 0; refresh()
        }
        if (total.incomplete > 0) ui.label(card, activity.getString(R.string.text_arg_service_record_s_have_unknown_costs_to_cab54, total.incomplete), 14f, ui.muted)
        if (entries.isEmpty()) ui.label(card, activity.getString(R.string.text_no_expenses_for_this_selection_a38e8), 14f, ui.muted)
        if (!dashboard) ui.action(parent, if (statistics) activity.getString(R.string.text_view_transactions_1e3b2) else activity.getString(R.string.text_view_statistics_adcc9)) { statistics = !statistics; changed() }
        if (dashboard || statistics) {
            val wide = transactions == null && resources.configuration.run { screenWidthDp >= 720 && fontScale <= 1.2f }
            val visuals = LinearLayout(this).apply { orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL }
            parent.addView(visuals, LinearLayout.LayoutParams(-1, -2))
            fun panel() = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                visuals.addView(this, if (wide) LinearLayout.LayoutParams(0, -2, 1f) else LinearLayout.LayoutParams(-1, -2))
            }
            val categoriesPanel = panel()
            val categoriesCard = ui.card(categoriesPanel, compact = true)
            ui.label(categoriesCard, activity.getString(R.string.text_expense_breakdown_615ea), 18f, medium = true)
            val slices = expenseSlices(entries).map { it.copy(label = localText.chartLabel(it.label)) }
            val colors = chartPalette(ui)
            if (slices.isEmpty()) ui.label(categoriesCard, activity.getString(R.string.text_no_positive_expense_amounts_6014c), color = ui.muted)
            else {
                val sideLegend = resources.configuration.run {
                    fontScale <= 1.2f && if (transactions != null || wide) screenWidthDp >= 900
                    else dashboard && screenWidthDp >= 340
                }
                val chartRow = LinearLayout(this).apply {
                    orientation = if (sideLegend) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }
                categoriesCard.addView(chartRow, LinearLayout.LayoutParams(-1, -2))
                chartRow.addView(DashboardChart(this, ui, DashboardChart.Kind.DONUT,
                    slices.map { it.label }, slices.map { amountRatio(it.amount, total.known) }, colors).apply {
                    contentDescription = activity.getString(R.string.text_expense_breakdown_62a6f) + slices.joinToString { "${it.label} ${displayCurrency.format(it.amount)}" }
                }, LinearLayout.LayoutParams(if (sideLegend) ui.dp(132) else -1, ui.dp(132)))
                val legend = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                chartRow.addView(legend, if (sideLegend) LinearLayout.LayoutParams(0, -2, 1f)
                    else LinearLayout.LayoutParams(-1, -2))
                slices.forEachIndexed { index, slice ->
                    ui.label(legend, "${slice.label} · ${displayCurrency.format(slice.amount)} · ${(amountRatio(slice.amount, total.known) * 100).toInt()}%", 13f, colors[index], true)
                }
            }
            if (dashboard) history?.invoke(transactions ?: categoriesPanel)
            val trends = ui.card(panel(), compact = true)
            ui.label(trends, activity.getString(R.string.text_monthly_spending_9925c), 18f, medium = true)
            // Short selections still get a meaningful six-month context; the category filter is shared.
            val trendRange = if (range.first.take(7) == range.second.take(7)) {
                addCalendarInterval(range.second.take(7) + "-01", -5, "month") to range.second
            } else range
            val trendEntries = if (trendRange == range) entries else store.expenseReport.entries(
                ExpenseFilter(carId, trendRange, source, manualCategory))
            val monthly = expenseMonths(trendEntries, trendRange)
            val max = monthly.maxOfOrNull { it.amount } ?: BigInteger.ZERO
            ui.label(trends, if (trendRange != range) activity.getString(R.string.text_six_months_ending_arg_593c9, range.second.take(7)) else activity.getString(R.string.text_selected_period_latest_12_months_33e01), 12f, ui.muted)
            ui.label(trends, activity.getString(R.string.text_peak_arg_93243, displayCurrency.format(max)), 12f, ui.muted)
            if (expenseSummary(trendEntries).incomplete > 0) ui.label(trends, activity.getString(R.string.text_known_amounts_only_incomplete_d7a06), 12f, ui.muted)
            trends.addView(DashboardChart(this, ui, DashboardChart.Kind.BAR,
                monthly.map { it.label.takeLast(2) }, monthly.map { amountRatio(it.amount, max) }).apply {
                contentDescription = activity.getString(R.string.text_monthly_spending_948a7) + monthly.joinToString { "${it.label} ${displayCurrency.format(it.amount)}" }
            }, LinearLayout.LayoutParams(-1, ui.dp(if (wide || transactions != null) 124 else 156)))
            monthly.takeLast(3).forEach { ui.label(trends, "${it.label} · ${displayCurrency.format(it.amount)}", 13f) }
            if (transactions != null) {
                val heading = ui.card(transactions, compact = true)
                ui.label(heading, activity.getString(R.string.text_recent_transactions_29da6), 18f, medium = true)
                if (entries.isEmpty()) ui.label(transactions, activity.getString(R.string.text_no_expenses_for_this_selection_a38e8), color = ui.muted)
                val labels = cars.associate { it.id to it.details.label }
                // Same filtered entries and ordering as the full report; no second query.
                for (entry in entries.take(5)) transactionCard(transactions, entry, labels, compact = true)
            }
        } else {
            if (offset >= entries.size) offset = 0
            val labels = cars.associate { it.id to it.details.label }
            for (entry in entries.drop(offset).take(PAGE_SIZE)) transactionCard(parent, entry, labels)
            if (offset > 0) ui.action(parent, activity.getString(R.string.text_newer_records_91f09)) { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
            if (offset + PAGE_SIZE < entries.size) ui.action(parent, activity.getString(R.string.text_older_records_72fb4)) { offset += PAGE_SIZE; refresh() }
        }
    }

    private fun transactionCard(parent: LinearLayout, entry: ExpenseEntry,
                                labels: Map<String, String>, compact: Boolean = false) = with(activity) {
        val row = ui.linkedCard(parent, activity.getString(R.string.text_open_record_114ef) + ": " + localText.expenseDescription(entry) + " · " + displayDates.format(entry.date) + " · " + displayCurrency.format(entry.amount), compact) { openSource(entry) }
        ui.label(row, localText.expenseDescription(entry), 18f, medium = true)
        val vehicle = if (!MULTI_VEHICLE_ENABLED) "" else " · ${labels[entry.carId] ?: "Vehicle unavailable"}"
        ui.label(row, "${displayDates.format(entry.date)}$vehicle · ${localText.expenseCategory(entry)}", 14f, ui.muted)
        ui.label(row, displayCurrency.format(entry.amount) + if (entry.incomplete) activity.getString(R.string.text_known_subtotal_6ae7c) else "", 20f, medium = true)
    }

    companion object { private const val PAGE_SIZE = 20 }
}

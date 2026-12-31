package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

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

    fun render(parent: LinearLayout, store: Store): Unit = with(activity) {
        ui.label(parent, if (statistics) "Expense Statistics" else "All Expenses", 26f, medium = true)
        ui.action(parent, "Back") { back(); refresh() }
        val cars = store.cars()
        val selected = cars.firstOrNull { it.id == carId }
        ui.action(parent, "Vehicle: ${if (carId == null) "All vehicles" else selected?.details?.label ?: "Unavailable"}") {
            AlertDialog.Builder(this).setTitle("Vehicle")
                .setItems((listOf("All vehicles") + cars.map { it.details.label + if (it.archived) " · Archived" else "" }).toTypedArray()) { _, choice ->
                    carId = cars.getOrNull(choice - 1)?.id
                    changed()
                }.show()
        }
        val range = customRange ?: period.range(today())
        ui.action(parent, "Period: ${if (customRange == null) period.label else "Custom range"}") {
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
                            val start = from.text.toString().trim()
                            val end = to.text.toString().trim()
                            validateHistoryDate(start, today())
                            validateHistoryDate(end, today())
                            require(start <= end) { "Start date must not be after end date." }
                            customRange = start to end
                            changed()
                        }
                    }
                }.show()
        }
        ui.label(parent, "${range.first} to ${range.second}", 14f, ui.muted)
        val categories = store.expenses.categories()
        val choices = listOf("All categories", "Fuel", "Service", "Manual expenses") + categories.map { "Manual · $it" }
        ui.action(parent, "Category: ${manualCategory?.let { "Manual · $it" } ?: source?.label ?: "All"}") {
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
        val entries = store.expenseReport.entries(ExpenseFilter(carId, range, source, manualCategory))
        val total = expenseSummary(entries)
        val card = ui.card(parent)
        ui.label(card, if (total.incomplete > 0) "Known expenses" else "Total expenses", 14f, ui.muted)
        ui.label(card, expenseMoney(total.known), 28f, medium = true)
        if (total.incomplete > 0) ui.label(card, "${total.incomplete} service record(s) have unknown costs. Total is incomplete.", 14f, ui.muted)
        if (entries.isEmpty()) ui.label(card, "No expenses for this selection.", 14f, ui.muted)
        ui.action(parent, if (statistics) "View transactions" else "View statistics") { statistics = !statistics; changed() }
        if (statistics) {
            val categoriesCard = ui.card(parent)
            ui.label(categoriesCard, "Expense breakdown", 20f, medium = true)
            val byCategory = entries.groupBy { if (it.source == ExpenseSource.MANUAL) "Manual · ${it.category}" else it.category }
                .mapValues { expenseSummary(it.value).known }.toList().sortedByDescending { it.second }
            bars(categoriesCard, byCategory)
            val trends = ui.card(parent)
            ui.label(trends, "Monthly expenses", 20f, medium = true)
            val monthly = entries.groupBy { it.date.substring(0, 7) }.mapValues { expenseSummary(it.value).known }.toList().sortedBy { it.first }
            ui.label(trends, if (monthly.size > 12) "Latest 12 months with recorded expenses" else "Months with recorded expenses", 14f, ui.muted)
            bars(trends, monthly.takeLast(12))
        } else {
            if (offset >= entries.size) offset = 0
            val labels = cars.associate { it.id to it.details.label }
            for (entry in entries.drop(offset).take(PAGE_SIZE)) {
                val row = ui.card(parent)
                ui.label(row, entry.description, 18f, medium = true)
                ui.label(row, "${entry.date} · ${labels[entry.carId] ?: "Vehicle unavailable"} · ${entry.category}", 14f, ui.muted)
                ui.label(row, expenseMoney(entry.amount) + if (entry.incomplete) " · Known subtotal" else "", 20f, medium = true)
                ui.action(row, "Open record") { openSource(entry) }
            }
            if (offset > 0) ui.action(parent, "Newer records") { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
            if (offset + PAGE_SIZE < entries.size) ui.action(parent, "Older records") { offset += PAGE_SIZE; refresh() }
        }
    }

    private fun bars(parent: LinearLayout, values: List<Pair<String, BigInteger>>): Unit = with(activity) {
        val max = values.maxOfOrNull { it.second } ?: BigInteger.ZERO
        if (values.isEmpty()) ui.label(parent, "No expenses recorded.", color = ui.muted)
        for ((name, amount) in values) {
            ui.label(parent, "$name · ${expenseMoney(amount)}", 15f)
            val ratio = if (max.signum() > 0) BigDecimal(amount).divide(BigDecimal(max), 4, RoundingMode.HALF_UP).toFloat() else 0f
            val bar = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(ui.background)
            }
            parent.addView(bar, LinearLayout.LayoutParams(-1, ui.dp(8)).apply { bottomMargin = ui.dp(12) })
            if (ratio > 0) bar.addView(View(this).apply { setBackgroundColor(ui.accent) }, LinearLayout.LayoutParams(0, -1, ratio))
            if (ratio < 1) bar.addView(View(this), LinearLayout.LayoutParams(0, -1, 1f - ratio))
        }
    }

    companion object { private const val PAGE_SIZE = 20 }
}

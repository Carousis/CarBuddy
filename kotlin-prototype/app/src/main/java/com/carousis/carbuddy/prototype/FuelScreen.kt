package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import java.util.Locale

internal class FuelScreen(private val activity: MainActivity, private val refresh: () -> Unit) {
    private data class Editor(val root: LinearLayout, val content: LinearLayout, val initial: List<Any>)
    private var editor: Editor? = null
    private var discardDialog: AlertDialog? = null
    val isEditing get() = editor != null
    private var historyCarId: String? = null
    private var focusedRecord: String? = null
    private var offset = 0
    private var period = FuelPeriod.ALL
    private var estimationDetails = false
    val isOpen get() = historyCarId != null

    fun saveState(state: Bundle) {
        state.putString("fuelCarId", historyCarId)
        state.putString("fuelFocusedRecord", focusedRecord)
        state.putInt("fuelOffset", offset)
        state.putString("fuelPeriod", period.name)
        state.putBoolean("estimationDetails", estimationDetails)
    }

    fun restoreState(state: Bundle?) {
        historyCarId = state?.getString("fuelCarId")
        focusedRecord = state?.getString("fuelFocusedRecord")
        offset = state?.getInt("fuelOffset", 0)?.coerceAtLeast(0) ?: 0
        estimationDetails = state?.getBoolean("estimationDetails") ?: false
        period = FuelPeriod.entries.firstOrNull { it.name == state?.getString("fuelPeriod") } ?: FuelPeriod.ALL
    }

    fun showHistory(car: Car) {
        historyCarId = car.id
        focusedRecord = null
        offset = 0
        period = FuelPeriod.ALL
        refresh()
    }

    fun showRecord(car: Car, id: String) {
        historyCarId = car.id
        focusedRecord = id
        offset = 0
        period = FuelPeriod.ALL
        refresh()
    }

    fun clear() {
        historyCarId = null
        focusedRecord = null
        offset = 0
        period = FuelPeriod.ALL
    }

    fun back(): Boolean {
        if (!isOpen) return false
        clear()
        return true
    }

    fun dismissEditor() {
        discardDialog?.dismiss()
        discardDialog = null
        editor = null
    }

    private fun closeEditor() {
        editor?.root?.windowToken?.let { token ->
            activity.getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(token, 0)
        }
        dismissEditor()
        refresh()
    }

    fun backEditor(): Boolean {
        val current = editor ?: return false
        if (formValues(current.content) == current.initial) closeEditor()
        else if (discardDialog?.isShowing != true) {
            discardDialog = AlertDialog.Builder(activity).setTitle("Discard changes?")
                .setMessage("Your unsaved changes will be lost.")
                .setNegativeButton("Keep editing", null)
                .setPositiveButton("Discard") { _, _ -> closeEditor() }.show()
        }
        return true
    }

    fun render(parent: LinearLayout, store: Store): Unit = with(activity) {
        val id = historyCarId ?: store.activeId()
        val car = store.cars().firstOrNull { it.id == id && (isOpen || !it.archived) }
        if (isOpen) ui.pageHeader(parent, "Fuel Log") { back(); refresh() }
        else ui.label(parent, "Fuel Log", 26f, medium = true)
        if (car == null) {
            ui.label(parent, "No car profile. Create one in Settings.", color = ui.muted)
            return@with
        }
        if (MULTI_VEHICLE_ENABLED || car.archived)
            ui.label(parent, car.details.label + if (car.archived) " · Archived" else "", 16f, ui.muted)
        val repo = store.fuel
        if (!car.archived && focusedRecord == null) ui.action(parent, "Record Fuel", primary = true, icon = R.drawable.ic_fuel) { attempt { form(repo, car, null) } }
        if (focusedRecord == null) {
            ui.action(parent, "Period: ${period.label}") {
                AlertDialog.Builder(this).setTitle("Fuel period")
                    .setItems(FuelPeriod.entries.map { it.label }.toTypedArray()) { _, choice ->
                        period = FuelPeriod.entries[choice]
                        offset = 0
                        refresh()
                    }.show()
            }
            val range = period.range(today())
            val stats = repo.statistics(car.id, range)
            val summary = ui.card(parent, compact = true)
            ui.label(summary, "Fuel statistics", 20f, medium = true)
            ui.label(summary, "Purchased: ${java.math.BigDecimal(stats.volumeMl, 3).stripTrailingZeros().toPlainString()} L")
            ui.label(summary, "Spending: ${String.format(Locale.US, "Rp%,d", stats.cost)}")
            ui.label(summary, "Average price: ${stats.averagePrice?.let { "Rp" + it.toPlainString() + "/L" } ?: "—"}")
            ui.label(summary, "Adaptive fuel estimates", 18f, medium = true)
            fun showEstimate(name: String, estimate: FuelEstimate, color: Int) {
                ui.label(summary, "$name: ${estimate.kmPerLiter?.let { it.toPlainString() + " km/L" } ?: "Collecting data"}",
                    20f, color, medium = true)
                ui.label(summary, "Confidence: ${estimate.confidence.label}", 14f, ui.muted)
                if (estimationDetails) ui.label(summary, "Method: ${estimate.method?.label ?: "Calibrating"}", 14f, ui.muted)
                if (estimationDetails && estimate.intervals > 0) {
                    val liters = java.math.BigDecimal(estimate.volumeMl, 3).stripTrailingZeros().toPlainString()
                    ui.label(summary, "Sample: ${estimate.distanceKm} km · $liters L · ${estimate.intervals} intervals", 14f, ui.muted)
                }
            }
            val colors = chartPalette(ui)
            if (stats.estimates.longTerm.kmPerLiter == null && stats.estimates.recent.kmPerLiter == null) {
                ui.label(summary, "Insufficient data", 18f, medium = true)
                ui.label(summary, "Confidence: ${stats.estimates.longTerm.confidence.label}", 14f, ui.muted)
                if (estimationDetails) {
                    showEstimate("Long-term", stats.estimates.longTerm, colors[0])
                    showEstimate("Recent", stats.estimates.recent, colors[1])
                }
            } else {
                showEstimate("Long-term", stats.estimates.longTerm, colors[0])
                showEstimate("Recent", stats.estimates.recent, colors[1])
            }
            stats.estimate.costPerKm?.let { ui.label(summary, "Purchase cost per km: Rp${it.toPlainString()}/km") }
            ui.action(summary, if (estimationDetails) "Hide estimation details" else "Estimation details") {
                estimationDetails = !estimationDetails; refresh()
            }
            if (estimationDetails) ui.label(summary, "Confidence reflects data quality, not measured accuracy.", 14f, ui.muted)
            if (stats.estimates.possibleAnomaly) ui.label(summary,
                "Fuel records may be incomplete or driving conditions changed. Check entries or reset estimation if needed.",
                14f, ui.overdue)
            if (estimationDetails && !car.archived) ui.action(summary, "Reset Fuel Estimation", icon = R.drawable.ic_restore) {
                confirm("Reset fuel estimation?", "Start both estimates again with the next fuel entries. All existing mileage, purchases and expenses stay unchanged. Estimation resumes when sufficient new data is available.") {
                    repo.resetEstimation(car.id)
                    refresh()
                }
            }
            val trend = stats.trend
            ui.label(summary, "Estimated km/L · adaptive trend", 18f, medium = true)
            if (trend.any { it.estimate != null || it.recentEstimate != null }) {
                summary.addView(DashboardChart(this, ui, DashboardChart.Kind.LINE,
                    trend.map { displayDates.format(it.date) }, trend.map { it.estimate?.toFloat() },
                    comparisonValues = trend.map { it.recentEstimate?.toFloat() }).apply {
                    contentDescription = "Estimated km/L: " + trend.joinToString { "${displayDates.format(it.date)}: Long-term ${it.estimate ?: "Unknown"}, Recent ${it.recentEstimate ?: "Unknown"}" }
                }, LinearLayout.LayoutParams(-1, ui.dp(140)))
            }
        }
        val range = period.range(today())
        var records = if (focusedRecord != null) listOfNotNull(repo.record(car.id, focusedRecord!!))
            else repo.history(car.id, offset, PAGE_SIZE + 1, range)
        if (offset > 0 && records.isEmpty()) {
            offset = 0
            records = repo.history(car.id, offset, PAGE_SIZE + 1, range)
        }
        if (records.isEmpty()) ui.label(parent, "No fuel records yet.", color = ui.muted)
        for (record in records.take(PAGE_SIZE)) {
            val card = ui.card(parent)
            val title = "${displayDates.format(record.date)} · ${record.km} km"
            val editRecord: () -> Unit = { attempt { form(repo, car, record) } }
            val deleteRecord: () -> Unit = {
                confirm("Delete fuel record?", "Remove this purchase? Unused fuel/service odometer readings are removed; manual and shared readings are kept.") {
                    repo.delete(car.id, record.id)
                    if (focusedRecord != null) clear()
                    refresh()
                }
            }
            if (!car.archived && focusedRecord == null)
                ui.recordHeader(card, title, "Edit Fuel" to editRecord, "Delete Fuel" to deleteRecord)
            else ui.recordHeader(card, title)
            ui.label(card, "${record.type} · ${litersLabel(record.volumeMl)} L", 16f)
            ui.label(card, money(record.totalPrice), 22f, medium = true)
            ui.label(card, "${money(fuelPricePerLiter(record.volumeMl, record.totalPrice))}/L", 14f, ui.muted)
            if (record.levelBefore != null || record.filledFull) ui.label(card, "Before: ${record.levelBefore?.let { "$it%" } ?: "Unknown"} · ${if (record.filledFull) "Filled full" else "Full not confirmed"}", 14f, ui.muted)
            record.notes?.let { ui.label(card, it) }
            if (!car.archived && focusedRecord != null) {
                ui.action(card, "Edit Fuel", icon = R.drawable.ic_edit, onClick = editRecord)
                ui.action(card, "Delete Fuel", icon = R.drawable.ic_delete, onClick = deleteRecord)
            }
        }
        if (offset > 0) ui.action(parent, "Newer records") { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
        if (records.size > PAGE_SIZE) ui.action(parent, "Older records") { offset += PAGE_SIZE; refresh() }
    }

    fun recordNew(repo: FuelRepository, car: Car) = activity.attempt { form(repo, car, null) }

    private fun form(repo: FuelRepository, car: Car, record: FuelRecord?): Unit = with(activity) {
        val content = column()
        ui.label(content, if (record == null) "Record Fuel" else "Edit Fuel", 26f, medium = true)
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 18f, medium = true)
        val date = dateField(content, "Fuel date", record?.date ?: today())
        val km = field(content, "Actual odometer (km) *", record?.km?.toString(), true)
        ui.label(content, "Last recorded: ${car.km?.let { "$it km" } ?: "Unavailable"}", 14f, ui.muted)
        val type = field(content, "Fuel type *", record?.type ?: repo.history(car.id, limit = 1).firstOrNull()?.type
            ?: car.details.fuelType)
        val volume = field(content, "Volume (L) *", record?.let { litersLabel(it.volumeMl) }, true).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val cost = field(content, "Total cost (IDR) *", record?.totalPrice?.toString(), true)
        val preview = ui.label(content, "", 18f, medium = true)
        fun price() = fuelPricePerLiter(parseQuantity(volume.raw()), cost.raw().toLongOrNull()
            ?: error("Enter the total cost in whole IDR."))
        fun updatePreview() {
            preview.text = runCatching { "Price per liter: ${money(price())}/L" }
                .getOrDefault("Price per liter: —")
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = updatePreview()
        }
        volume.addTextChangedListener(watcher)
        cost.addTextChangedListener(watcher)
        updatePreview()
        ui.label(content, "Fuel level before filling (optional)")
        val levels = listOf(null, 0, 25, 50, 75, 100)
        val level = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item,
                listOf("Unknown", "E", "¼", "½", "¾", "F"))
            setSelection(levels.indexOf(record?.levelBefore).coerceAtLeast(0))
        }
        content.addView(level)
        val full = android.widget.CheckBox(this).apply {
            text = "Filled to full tank"
            isChecked = record?.filledFull == true
        }
        content.addView(full)
        if (car.details.fuelTankCapacityMl == null) ui.label(content,
            "Set tank capacity in Settings → Car Profile to use gauge readings.", 14f, ui.muted)
        val notes = field(content, "Notes (optional)", record?.notes)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(ui.background)
            isFocusableInTouchMode = true
            addView(scroll(content).apply { isFillViewport = true }, LinearLayout.LayoutParams(-1, 0, 1f))
        }
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(ui.surface)
            val padding = ui.dimension(R.dimen.page_padding)
            setPadding(padding, ui.dp(4), padding, padding)
        }
        root.addView(actions, LinearLayout.LayoutParams(-1, -2))
        ui.action(actions, "Cancel") { backEditor() }.layoutParams =
            LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = ui.dp(8) }
        val save = ui.action(actions, "Save Fuel", primary = true, icon = R.drawable.ic_save) {
            if (!isEditing) return@action
            try {
                val actualKm = km.raw().toLongOrNull() ?: run {
                    km.error = "Enter the actual odometer reading."
                    km.requestFocus()
                    error("Enter the actual odometer reading.")
                }
                val savedDate = readIsoDate(date) ?: error("Enter the fuel date.")
                repo.save(car.id, savedDate, actualKm, type.raw(), parseQuantity(volume.raw()),
                    cost.raw().toLongOrNull() ?: error("Enter the total cost in whole IDR."),
                    notes.raw(), record?.id, levels[level.selectedItemPosition.coerceAtLeast(0)], full.isChecked)
                val selectedRange = period.range(today())
                if (record == null || savedDate < selectedRange.first || savedDate > selectedRange.second) {
                    offset = 0
                    period = FuelPeriod.ALL
                }
                closeEditor()
            } catch (e: Exception) {
                Toast.makeText(this, e.message ?: "Could not save fuel", Toast.LENGTH_LONG).show()
            }
        }
        save.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        editor = Editor(root, content, formValues(content))
        showServiceEditor(root, content)
        root.requestFocus()
    }

    companion object {
        private const val PAGE_SIZE = 20
        private fun EditText.raw() = text.toString().trim()
        private fun money(idr: Long) = String.format(Locale.US, "Rp%,d", idr)
    }
}

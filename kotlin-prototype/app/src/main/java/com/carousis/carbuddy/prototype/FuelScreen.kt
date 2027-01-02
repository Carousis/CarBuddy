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
            discardDialog = AlertDialog.Builder(activity).setTitle(activity.getString(R.string.text_discard_changes_d3f0b))
                .setMessage(activity.getString(R.string.text_your_unsaved_changes_will_be_lost_239d1))
                .setNegativeButton(activity.getString(R.string.text_keep_editing_d4d9e), null)
                .setPositiveButton(activity.getString(R.string.text_discard_36fff)) { _, _ -> closeEditor() }.show()
        }
        return true
    }

    fun render(parent: LinearLayout, store: Store): Unit = with(activity) {
        val id = historyCarId ?: store.activeId()
        val car = store.cars().firstOrNull { it.id == id && (isOpen || !it.archived) }
        if (isOpen) ui.pageHeader(parent, activity.getString(R.string.text_fuel_log_b42ab)) { back(); refresh() }
        else ui.label(parent, activity.getString(R.string.text_fuel_log_b42ab), 26f, medium = true)
        if (car == null) {
            ui.label(parent, activity.getString(R.string.text_no_car_profile_create_one_in_settings_349ae), color = ui.muted)
            return@with
        }
        if (MULTI_VEHICLE_ENABLED || car.archived)
            ui.label(parent, car.details.label + if (car.archived) activity.getString(R.string.text_archived_d6086) else "", 16f, ui.muted)
        val repo = store.fuel
        if (!car.archived && focusedRecord == null) ui.action(parent, activity.getString(R.string.text_record_fuel_5f1a8), primary = true, icon = R.drawable.ic_fuel) { attempt { form(repo, car, null) } }
        if (focusedRecord == null) {
            ui.action(parent, activity.getString(R.string.text_period_arg_37efe, localText.label(period))) {
                AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_fuel_period_26546))
                    .setItems(FuelPeriod.entries.map { localText.label(it) }.toTypedArray()) { _, choice ->
                        period = FuelPeriod.entries[choice]
                        offset = 0
                        refresh()
                    }.show()
            }
            val range = period.range(today())
            val stats = repo.statistics(car.id, range)
            val summary = ui.card(parent, compact = true)
            ui.label(summary, activity.getString(R.string.text_fuel_statistics_5d603), 20f, medium = true)
            ui.label(summary, activity.getString(R.string.text_purchased_arg_275fa, displayUnits.fuel(stats.volumeMl)))
            ui.label(summary, activity.getString(R.string.text_spending_arg_70ac0, displayCurrency.format(stats.cost)))
            ui.label(summary, activity.getString(R.string.text_average_price_arg_6cb74, stats.averagePrice?.let { displayCurrency.format(it) + "/" + displayUnits.volume.symbol } ?: "—"))
            ui.label(summary, activity.getString(R.string.text_adaptive_fuel_estimates_e7a0e), 18f, medium = true)
            fun showEstimate(name: String, estimate: FuelEstimate, color: Int) {
                ui.label(summary, "$name: ${displayUnits.economy(estimate.kmPerLiter) ?: activity.getString(R.string.text_collecting_data_e6976)}",
                    20f, color, medium = true)
                ui.label(summary, activity.getString(R.string.text_confidence_arg_400bf, localText.label(estimate.confidence)), 14f, ui.muted)
                if (estimationDetails) ui.label(summary, activity.getString(R.string.text_method_arg_34e6a, estimate.method?.let(localText::label) ?: activity.getString(R.string.text_calibrating_37c2c)), 14f, ui.muted)
                if (estimationDetails && estimate.intervals > 0) {
                    val liters = displayUnits.fuel(estimate.volumeMl)
                    ui.label(summary, activity.getString(R.string.text_sample_arg_arg_arg_intervals_16d17, displayUnits.km(estimate.distanceKm), liters, estimate.intervals), 14f, ui.muted)
                }
            }
            val colors = chartPalette(ui)
            if (stats.estimates.longTerm.kmPerLiter == null && stats.estimates.recent.kmPerLiter == null) {
                ui.label(summary, activity.getString(R.string.text_collecting_data_e6976), 18f, medium = true)
                ui.label(summary, activity.getString(R.string.text_insufficient_data_0da1c), 14f, ui.muted)
                if (estimationDetails) {
                    for ((name, estimate) in listOf(
                        getString(R.string.text_long_term_0684e) to stats.estimates.longTerm,
                        getString(R.string.text_recent_76eec) to stats.estimates.recent
                    )) {
                        if (estimate.intervals > 0) {
                            ui.label(summary, name, 14f, ui.muted, medium = true)
                            ui.label(summary, getString(R.string.text_sample_arg_arg_arg_intervals_16d17,
                                displayUnits.km(estimate.distanceKm), displayUnits.fuel(estimate.volumeMl), estimate.intervals), 14f, ui.muted)
                        }
                    }
                }
            } else {
                showEstimate(activity.getString(R.string.text_long_term_0684e), stats.estimates.longTerm, colors[0])
                showEstimate(activity.getString(R.string.text_recent_76eec), stats.estimates.recent, colors[1])
            }
            stats.estimate.costPerKm?.let { ui.label(summary, activity.getString(R.string.text_purchase_cost_per_arg_arg_arg_14252, displayUnits.distance.symbol, displayCurrency.format(it), displayUnits.distance.symbol)) }
            ui.action(summary, if (estimationDetails) activity.getString(R.string.text_hide_estimation_details_f3ae6) else activity.getString(R.string.text_estimation_details_9d15a)) {
                estimationDetails = !estimationDetails; refresh()
            }
            if (estimationDetails) ui.label(summary, activity.getString(R.string.text_confidence_reflects_data_quality_not_measu_e571f), 14f, ui.muted)
            if (stats.estimates.possibleAnomaly) ui.label(summary,
                activity.getString(R.string.text_fuel_records_may_be_incomplete_or_driving__df961),
                14f, ui.overdue)
            if (estimationDetails && !car.archived) ui.action(summary, activity.getString(R.string.text_reset_fuel_estimation_721e6), icon = R.drawable.ic_restore) {
                confirm(activity.getString(R.string.text_reset_fuel_estimation_d3512), activity.getString(R.string.text_start_both_estimates_again_with_the_next_f_12378)) {
                    repo.resetEstimation(car.id)
                    refresh()
                }
            }
            val trend = stats.trend
            if (trend.any { it.estimate != null || it.recentEstimate != null }) {
                ui.label(summary, activity.getString(R.string.text_estimated_arg_adaptive_trend_ed2ee, displayUnits.efficiencySymbol), 18f, medium = true)
                summary.addView(DashboardChart(this, ui, DashboardChart.Kind.LINE,
                    trend.map { displayDates.format(it.date) }, trend.map { displayUnits.efficiencyValue(it.estimate)?.toFloat() },
                    comparisonValues = trend.map { displayUnits.efficiencyValue(it.recentEstimate)?.toFloat() }).apply {
                    contentDescription = activity.getString(R.string.text_estimated_arg_d08ed, displayUnits.efficiencySymbol) + trend.joinToString { activity.getString(R.string.text_arg_long_term_arg_recent_arg_bd9ac, displayDates.format(it.date), displayUnits.economy(it.estimate) ?: activity.getString(R.string.text_unknown_bc781), displayUnits.economy(it.recentEstimate) ?: activity.getString(R.string.text_unknown_bc781)) }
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
        if (records.isEmpty()) ui.label(parent, activity.getString(R.string.text_no_fuel_records_yet_e10d7), color = ui.muted)
        for (record in records.take(PAGE_SIZE)) {
            val card = ui.card(parent)
            val title = "${displayDates.format(record.date)} · ${displayUnits.km(record.km)}"
            val editRecord: () -> Unit = { attempt { form(repo, car, record) } }
            val deleteRecord: () -> Unit = {
                confirm(activity.getString(R.string.text_delete_fuel_record_90cf2), activity.getString(R.string.text_remove_this_purchase_unused_fuel_service_o_c9323)) {
                    repo.delete(car.id, record.id)
                    if (focusedRecord != null) clear()
                    refresh()
                }
            }
            if (!car.archived && focusedRecord == null)
                ui.recordHeader(card, title, activity.getString(R.string.text_edit_fuel_dae5f) to editRecord, activity.getString(R.string.text_delete_fuel_3de87) to deleteRecord)
            else ui.recordHeader(card, title)
            ui.label(card, "${record.type} · ${displayUnits.fuel(record.volumeMl)}", 16f)
            ui.label(card, money(record.totalPrice), 22f, medium = true)
            ui.label(card, "${money(fuelPricePerLiter(record.volumeMl, record.totalPrice))}/${displayUnits.volume.symbol}", 14f, ui.muted)
            if (record.levelBefore != null || record.filledFull) ui.label(card, activity.getString(R.string.text_before_arg_arg_a90c2, record.levelBefore?.let { "$it%" } ?: activity.getString(R.string.text_unknown_bc781), activity.getString(if (record.filledFull) R.string.fuel_filled_full else R.string.fuel_not_full)), 14f, ui.muted)
            record.notes?.let { ui.label(card, it) }
            if (!car.archived && focusedRecord != null) {
                ui.action(card, activity.getString(R.string.text_edit_fuel_dae5f), icon = R.drawable.ic_edit, onClick = editRecord)
                ui.action(card, activity.getString(R.string.text_delete_fuel_3de87), icon = R.drawable.ic_delete, onClick = deleteRecord)
            }
        }
        if (offset > 0) ui.action(parent, activity.getString(R.string.text_newer_records_91f09)) { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
        if (records.size > PAGE_SIZE) ui.action(parent, activity.getString(R.string.text_older_records_72fb4)) { offset += PAGE_SIZE; refresh() }
    }

    fun recordNew(repo: FuelRepository, car: Car) = activity.attempt { form(repo, car, null) }

    private fun form(repo: FuelRepository, car: Car, record: FuelRecord?): Unit = with(activity) {
        val content = column()
        ui.label(content, if (record == null) activity.getString(R.string.text_record_fuel_5f1a8) else activity.getString(R.string.text_edit_fuel_dae5f), 26f, medium = true)
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 18f, medium = true)
        val date = dateField(content, activity.getString(R.string.text_fuel_date_11c54), record?.date ?: today())
        val km = distanceField(content, activity.getString(R.string.text_actual_odometer_arg_ff74a, displayUnits.distance.symbol), record?.km)
        ui.label(content, activity.getString(R.string.text_last_recorded_arg_8ffaa, car.km?.let { displayUnits.km(it) } ?: activity.getString(R.string.text_unavailable_2c9c1)), 14f, ui.muted)
        val type = field(content, activity.getString(R.string.text_fuel_type_4e089), record?.type ?: repo.history(car.id, limit = 1).firstOrNull()?.type
            ?: car.details.fuelType)
        val volume = field(content, activity.getString(R.string.text_volume_arg_995a0, displayUnits.volume.symbol), displayUnits.volumeInput(record?.volumeMl), true, decimal = true)
        val cost = field(content, activity.getString(R.string.text_total_cost_arg_0aa62, displayCurrency.code), record?.totalPrice?.toString(), true)
        val preview = ui.label(content, "", 18f, medium = true)
        fun price() = fuelPricePerLiter(displayUnits.readMl(volume.raw()), cost.raw().toLongOrNull()
            ?: error(activity.getString(R.string.text_enter_the_whole_total_cost_26596)))
        fun updatePreview() {
            preview.text = runCatching { activity.getString(R.string.text_price_per_arg_arg_arg_ac495, if (displayUnits.volume == VolumeUnit.LITER) activity.getString(R.string.price_unit_liter) else displayUnits.volume.symbol, money(price()), displayUnits.volume.symbol) }
                .getOrDefault(activity.getString(R.string.text_price_per_arg_d3f8b, if (displayUnits.volume == VolumeUnit.LITER) activity.getString(R.string.price_unit_liter) else displayUnits.volume.symbol))
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = updatePreview()
        }
        volume.addTextChangedListener(watcher)
        cost.addTextChangedListener(watcher)
        updatePreview()
        ui.label(content, activity.getString(R.string.text_fuel_level_before_filling_optional_542f7))
        val levels = listOf(null, 0, 25, 50, 75, 100)
        val level = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item,
                listOf(activity.getString(R.string.text_unknown_bc781), "E", "¼", "½", "¾", "F"))
            setSelection(levels.indexOf(record?.levelBefore).coerceAtLeast(0))
        }
        content.addView(level)
        val full = android.widget.CheckBox(this).apply {
            text = activity.getString(R.string.text_filled_to_full_tank_dd5ce)
            isChecked = record?.filledFull == true
        }
        content.addView(full)
        if (car.details.fuelTankCapacityMl == null) ui.label(content,
            activity.getString(R.string.text_set_tank_capacity_in_settings_car_profile__7574a), 14f, ui.muted)
        val notes = field(content, activity.getString(R.string.text_notes_optional_4d56c), record?.notes)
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
        ui.action(actions, activity.getString(R.string.text_cancel_77dfd)) { backEditor() }.layoutParams =
            LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = ui.dp(8) }
        val save = ui.action(actions, activity.getString(R.string.text_save_fuel_577d8), primary = true, icon = R.drawable.ic_save) {
            if (!isEditing) return@action
            try {
                val actualKm = readDistance(km) ?: run {
                    km.error = activity.getString(R.string.text_enter_the_actual_odometer_reading_cf43f)
                    km.requestFocus()
                    error(activity.getString(R.string.text_enter_the_actual_odometer_reading_cf43f))
                }
                val savedDate = readIsoDate(date) ?: error(activity.getString(R.string.text_enter_the_fuel_date_a4222))
                repo.save(car.id, savedDate, actualKm, type.raw(), displayUnits.readMl(volume.raw()),
                    cost.raw().toLongOrNull() ?: error(activity.getString(R.string.text_enter_the_whole_total_cost_26596)),
                    notes.raw(), record?.id, levels[level.selectedItemPosition.coerceAtLeast(0)], full.isChecked)
                val selectedRange = period.range(today())
                if (record == null || savedDate < selectedRange.first || savedDate > selectedRange.second) {
                    offset = 0
                    period = FuelPeriod.ALL
                }
                closeEditor()
            } catch (e: Exception) {
                Toast.makeText(this, activity.localizedError(e) ?: activity.getString(R.string.text_could_not_save_fuel_d542b), Toast.LENGTH_LONG).show()
            }
        }
        save.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        editor = Editor(root, content, formValues(content))
        showServiceEditor(root, content)
        root.requestFocus()
    }

    private fun money(amount: Long) = activity.displayCurrency.format(amount)

    companion object {
        private const val PAGE_SIZE = 20
        private fun EditText.raw() = text.toString().trim()
    }
}

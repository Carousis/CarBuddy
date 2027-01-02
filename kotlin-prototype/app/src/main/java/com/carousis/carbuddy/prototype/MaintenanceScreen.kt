package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.text.Editable
import android.text.TextWatcher
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Native screen only; all schedule writes and due rules stay in the repository and engine.
internal class MaintenanceScreen(
    private val activity: MainActivity,
    private val refresh: () -> Unit,
    private val openGarage: () -> Unit
) {
    private var filter = DashboardFilter.ALL
    private var carId: String? = null
    private var detailId: String? = null
    private var historyExpanded = false
    private var formDialog: AlertDialog? = null
    private var reviewDialog: AlertDialog? = null

    val isOverview get() = detailId == null

    val hasDialog: Boolean
        get() = formDialog?.isShowing == true || reviewDialog?.isShowing == true

    fun saveState(state: Bundle) {
        state.putString("maintenanceCarId", carId)
        state.putString("maintenanceDetailId", detailId)
        state.putString("maintenanceFilter", filter.name)
        state.putBoolean("maintenanceHistoryExpanded", historyExpanded)
    }

    fun restoreState(state: Bundle?) {
        historyExpanded = state?.getBoolean("maintenanceHistoryExpanded") ?: false
        carId = state?.getString("maintenanceCarId")
        detailId = state?.getString("maintenanceDetailId")
        filter = DashboardFilter.entries.firstOrNull { it.name == state?.getString("maintenanceFilter") }
            ?: DashboardFilter.ALL
    }

    fun openReminder(vehicleId: String, scheduleId: String?) {
        carId = vehicleId
        detailId = scheduleId
        historyExpanded = false
        filter = DashboardFilter.ALL
    }

    fun back(): Boolean {
        if (detailId == null) return false
        detailId = null
        historyExpanded = false
        return true
    }

    fun dismissDialogs() {
        reviewDialog?.dismiss()
        formDialog?.dismiss()
    }

    fun render(parent: LinearLayout, store: Store, wide: Boolean = false) = with(activity) {
        val activeId = store.activeId()
        val car = store.cars().firstOrNull { it.id == activeId && !it.archived }
        if (carId != car?.id) {
            carId = car?.id
            detailId = null
            historyExpanded = false
            filter = DashboardFilter.ALL
        }
        if (car == null) {
            text(parent, activity.getString(R.string.text_create_your_car_profile_in_settings_64c85))
            button(parent, if (MULTI_VEHICLE_ENABLED) activity.getString(R.string.text_open_garage_842c5) else activity.getString(R.string.text_car_profile_8c427), openGarage)
            return@with
        }
        val repo = store.maintenance
        val selected = detailId
        val (controlsParent, entriesParent) = if (wide && selected == null)
            dashboardPanes(parent, 0.45f) else parent to parent
        if (selected == null) {
            val vehicle = ui.card(controlsParent, compact = true)
            if (MULTI_VEHICLE_ENABLED) ui.label(vehicle, car.details.label, 22f, medium = true)
            ui.label(vehicle, activity.getString(R.string.text_current_odometer_arg_77789, mileage(car.km)), 16f, ui.muted)
            val actions = ui.row(vehicle)
            ui.compactAction(actions, activity.getString(R.string.text_record_service_3b3b7), true, icon = R.drawable.ic_maintenance) { serviceScreen.recordNew(store.services, car) }
            ui.compactAction(actions, activity.getString(R.string.text_service_history_c9b5e), icon = R.drawable.ic_history) { serviceScreen.showHistory(car) }
        }
        if (selected != null) {
            ui.pageHeader(parent, activity.getString(R.string.text_schedule_details_c17fe), activity.getString(R.string.text_back_to_schedules_62ec3)) { attempt { back(); refresh() } }
            showDetail(parent, repo, car, repo.scheduleDetail(car.id, selected))
        } else {
            val dashboard = repo.dashboard(car.id)
            val summary = ui.card(controlsParent, compact = true)
            ui.label(summary, activity.getString(R.string.text_maintenance_status_a4855), 18f, medium = true)
            val counts = ui.row(summary)
            fun count(label: String, count: Int, color: Int) {
                val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                counts.addView(column, LinearLayout.LayoutParams(0, -2, 1f))
                ui.label(column, count.toString(), 25f, color, true)
                ui.label(column, label, 12f, ui.muted)
            }
            count(activity.getString(R.string.text_overdue_07217), dashboard.count(DashboardStatus.OVERDUE), ui.overdue)
            count(activity.getString(R.string.text_due_soon_73e92), dashboard.count(DashboardStatus.DUE) + dashboard.count(DashboardStatus.DUE_SOON), ui.due)
            count(activity.getString(R.string.text_up_to_date_82fb1), dashboard.count(DashboardStatus.UP_TO_DATE), ui.accentText)
            val controls = ui.row(summary)
            ui.compactAction(controls, activity.getString(R.string.text_add_schedule_e9561), primary = true, icon = R.drawable.ic_add) { attempt { chooseTemplate(repo, car) } }
            ui.compactAction(controls, activity.getString(R.string.text_filter_arg_4a5de, localText.label(filter)), icon = R.drawable.ic_filter) {
                AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_filter_schedules_09700)).setSingleChoiceItems(
                    DashboardFilter.entries.map { localText.label(it) }.toTypedArray(), filter.ordinal
                ) { dialog, index ->
                    dialog.dismiss()
                    filter = DashboardFilter.entries[index]
                    refresh()
                }.setNegativeButton(activity.getString(R.string.text_cancel_77dfd), null).show()
            }
            val entries = dashboard.filtered(filter)
            if (dashboard.entries.isEmpty()) text(entriesParent, activity.getString(R.string.text_no_schedules_yet_add_one_to_start_tracking_70550))
            else if (entries.isEmpty()) text(entriesParent, activity.getString(R.string.text_no_schedules_match_this_filter_980b3))
            for (entry in entries) {
                val card = ui.card(entriesParent, compact = true)
                val statusColor = when (entry.status) {
                    DashboardStatus.OVERDUE -> ui.overdue
                    DashboardStatus.DUE, DashboardStatus.DUE_SOON -> ui.due
                    DashboardStatus.UP_TO_DATE -> ui.accentText
                    else -> ui.muted
                }
                ui.action(card, "${localText.scheduleName(entry.templateId, entry.name)} · ${localText.label(entry.status)}") {
                    detailId = entry.id
                    historyExpanded = false
                    refresh()
                }.apply {
                    setTextColor(statusColor)
                    ui.setActionIcon(this, maintenanceIcon(entry.templateId))
                    layoutParams = LinearLayout.LayoutParams(-1, -2)
                }
                ui.label(card, dueLabel(entry.due), 14f, ui.muted)
                entry.progress?.let { ui.addProgress(card, it, statusColor) }
                entry.snoozedUntil?.let { ui.label(card, activity.getString(R.string.text_reminders_snoozed_until_arg_edc5a, snoozeLabel(it)), 14f, ui.muted) }
            }
        }
    }

    private fun showDetail(parent: LinearLayout, repo: MaintenanceRepository, car: Car, detail: ScheduleDetail) = with(activity) {
        val plan = detail.plan
        val entry = detail.entry
        val card = ui.card(parent)
        val heading = ui.row(card).apply { gravity = android.view.Gravity.CENTER_VERTICAL }
        ui.label(heading, localText.scheduleName(entry.templateId, entry.name), 24f, medium = true)
            .layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        ui.iconAction(heading, getString(R.string.text_edit_schedule_9850b), R.drawable.ic_edit) {
            attempt { scheduleForm(repo, car, detail = detail) }
        }
        val action = getString(if (plan.enabled) R.string.ui_disable_schedule else R.string.ui_enable_schedule)
        ui.iconAction(heading, action, if (plan.enabled) R.drawable.ic_pause else R.drawable.ic_play) {
            confirm(action, getString(R.string.text_history_and_template_identity_will_be_kept_ef78b)) {
                repo.setScheduleEnabled(car.id, entry.id, !plan.enabled)
                refresh()
            }
        }
        ui.label(card, localText.label(entry.status), 18f, when (entry.status) {
            DashboardStatus.OVERDUE -> ui.overdue
            DashboardStatus.DUE, DashboardStatus.DUE_SOON -> ui.due
            DashboardStatus.UP_TO_DATE -> ui.accentText
            else -> ui.muted
        })
        ui.label(card, intervalLabel(plan))
        ui.label(card, dueLabel(entry.due))
        maintenanceProgress(detail, today())?.let { ui.addProgress(card, it, if (entry.status == DashboardStatus.OVERDUE) ui.overdue else if (entry.status.needsAttention) ui.due else ui.accentText) }
        if (entry.due.originalDate != entry.due.dueDate || entry.due.originalKm != entry.due.dueKm) {
            val original = listOfNotNull(entry.due.originalDate?.let(displayDates::format),
                entry.due.originalKm?.let(::mileage)).joinToString(" · ")
            text(parent, activity.getString(R.string.text_original_due_arg_dd64f, original))
        }
        ui.label(card, if (detail.completedDate == null) activity.getString(R.string.text_initial_basis_7ba4f) else activity.getString(R.string.text_latest_recorded_completion_475e9), 18f)
        val basis = listOfNotNull(
            if (plan.intervalValue != null || detail.completedDate != null) detail.baselineDate?.let(displayDates::format) ?: activity.getString(R.string.text_date_unknown_798f8) else null,
            if (plan.intervalKm != null || detail.completedDate != null) mileage(detail.baselineKm) else null)
        ui.label(card, basis.joinToString(" · "))
        if (plan.enabled) ui.action(parent, activity.getString(R.string.text_mark_as_completed_88451), primary = true, icon = R.drawable.ic_check) {
            attempt { completionForm(repo, car, detail) }
        }
        if (plan.enabled) {
            detail.snoozedUntil?.let { text(parent, activity.getString(R.string.text_reminders_snoozed_until_arg_edc5a, snoozeLabel(it))) }
            ui.action(parent, getString(R.string.ui_snooze_settings), icon = R.drawable.ic_bell) {
                snoozeDialog(repo, car, detail)
            }
        }
        ui.action(parent, getString(R.string.text_completion_history_c64ae),
            icon = if (historyExpanded) R.drawable.ic_history else R.drawable.ic_forward) {
            historyExpanded = !historyExpanded
            refresh()
        }
        if (!historyExpanded) return@with
        val history = repo.completionHistory(car.id, entry.id)
        if (history.isEmpty()) text(parent, activity.getString(R.string.text_no_completions_recorded_bf26d))
        history.forEachIndexed { index, completion ->
            val title = "${displayDates.format(completion.date)} · ${mileage(completion.km)}"
            val serviceId = completion.serviceId
            val historyCard = if (!completion.correctable && serviceId != null)
                ui.linkedCard(parent, getString(R.string.text_open_service_record_30a5e) + ": " + title) {
                    attempt { serviceScreen.open(car, serviceId) }
                } else ui.card(parent)
            if (completion.correctable) {
                ui.recordHeader(historyCard, title,
                    activity.getString(R.string.text_correct_completion_27dcb) to { attempt { completionForm(repo, car, detail, completion) } },
                    activity.getString(R.string.text_remove_completion_cffd7) to {
                        confirm(activity.getString(R.string.text_remove_completion_1e362), activity.getString(R.string.text_remove_this_simple_service_record_and_reca_13050)) {
                            repo.removeCompletion(car.id, entry.id, completion.id)
                            refresh()
                        }
                    })
            } else ui.recordHeader(historyCard, title)
            if (index == 0) ui.label(historyCard, activity.getString(R.string.text_latest_decd7), 14f, ui.accentText)
            completion.notes?.let { ui.label(historyCard, it, 15f) }

        }
    }

    private fun snoozeLabel(until: Long): String =
        SimpleDateFormat(activity.displayDates.pattern + " HH:mm", activity.regional.locale()).format(Date(until * 1000))

    private fun snoozeDialog(repo: MaintenanceRepository, car: Car, detail: ScheduleDetail) = with(activity) {
        val settings = ReminderPreferences(this).load()
        val cycle = reminderCycle(detail)
        fun save(date: String) {
            attempt {
                repo.snooze(car.id, detail.entry.id, cycle, snoozeTime(date, settings))
                refresh()
            }
        }
        val days = intArrayOf(1, 3, 7, 14, 30)
        val builder = AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_snooze_reminders_due_status_unchanged_59cc5))
            .setItems(arrayOf(activity.getString(R.string.text_tomorrow_1948b), activity.resources.getQuantityString(R.plurals.interval_day, 3, 3), activity.resources.getQuantityString(R.plurals.interval_day, 7, 7), activity.resources.getQuantityString(R.plurals.interval_day, 14, 14), activity.resources.getQuantityString(R.plurals.interval_day, 30, 30), activity.getString(R.string.text_custom_date_a39a9))) { _, index ->
                if (index < days.size) {
                    save(addCalendarInterval(today(), days[index], "day"))
                } else {
                    val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
                    val picker = DatePickerDialog(this, { _, year, month, day ->
                        save(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
                    }, tomorrow.get(Calendar.YEAR), tomorrow.get(Calendar.MONTH), tomorrow.get(Calendar.DAY_OF_MONTH))
                    picker.datePicker.minDate = tomorrow.timeInMillis
                    formDialog = picker
                    picker.setOnDismissListener { if (formDialog === picker) formDialog = null }
                    picker.show()
                }
            }.setNegativeButton(activity.getString(R.string.text_cancel_77dfd), null)
        if (detail.snoozedUntil != null) {
            builder.setNeutralButton(getString(R.string.text_cancel_snooze_23238)) { _, _ ->
                attempt { repo.cancelSnooze(car.id, detail.entry.id, cycle); refresh() }
            }
        }
        val dialog = builder.create()
        formDialog = dialog
        dialog.setOnDismissListener { if (formDialog === dialog) formDialog = null }
        dialog.show()
    }

    private fun completionForm(
        repo: MaintenanceRepository, car: Car, detail: ScheduleDetail, previous: Completion? = null
    ) = with(activity) {
        val content = column()
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 22f, medium = true)
        ui.label(content, localText.scheduleName(detail.entry.templateId, detail.entry.name), 18f, medium = true)
        val date = dateField(content, activity.getString(R.string.text_date_completed_3875d), previous?.date ?: today())
        val km = distanceField(content, activity.getString(R.string.text_actual_odometer_arg_required_168ce, displayUnits.distance.symbol), previous?.km)
        ui.label(content, activity.getString(R.string.text_last_recorded_arg_8ffaa, mileage(car.km)), 14f, ui.muted)
        val notes = field(content, activity.getString(R.string.text_notes_optional_4d56c), previous?.notes)
        val previewCard = ui.card(content)
        ui.label(previewCard, activity.getString(R.string.text_next_regular_interval_from_this_completion_294ce), 16f, medium = true)
        val preview = ui.label(previewCard, "", 16f)
        ui.label(content, activity.getString(R.string.text_older_completions_may_leave_the_current_sc_9864d), 14f, ui.muted)
        fun readDate() = (readIsoDate(date) ?: error(activity.getString(R.string.text_enter_the_completion_date_7a5e9))).also {
            validateHistoryDate(it, today())
        }
        fun readKm() = (readDistance(km) ?: error(activity.getString(R.string.text_enter_the_actual_odometer_reading_cf43f))).also {
            require(it in 0..999999999) { activity.getString(R.string.text_enter_a_valid_nonnegative_odometer_reading_65a30) }
        }
        fun updatePreview() {
            preview.text = try {
                val due = calculateMaintenanceDue(detail.plan, today(), car.km, readDate(), readKm())
                listOfNotNull(
                    if (detail.plan.intervalValue != null) due.originalDate?.let(displayDates::format) ?: activity.getString(R.string.text_date_unknown_798f8) else null,
                    if (detail.plan.intervalKm != null) mileage(due.originalKm) else null
                ).joinToString(" · ")
            } catch (e: Exception) {
                activity.localizedError(e) ?: activity.getString(R.string.text_enter_valid_completion_details_dfd95)
            }
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = updatePreview()
        }
        date.addTextChangedListener(watcher)
        km.addTextChangedListener(watcher)
        updatePreview()
        val initial = formValues(content)
        val dialog = FormDialog(this, if (previous == null) activity.getString(R.string.text_complete_maintenance_37b53) else activity.getString(R.string.text_correct_completion_27dcb),
            content, if (previous == null) activity.getString(R.string.text_complete_maintenance_37b53) else activity.getString(R.string.text_save_correction_c66c5)) {
            formValues(content) != initial
        }
        formDialog = dialog
        dialog.setOnDismissListener { if (formDialog === dialog) formDialog = null }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener { dialog.cancel() }
            val save = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            save.setOnClickListener {
                if (!dialog.isShowing || !save.isEnabled) return@setOnClickListener
                if (km.raw() == null) {
                    km.error = activity.getString(R.string.text_enter_the_actual_odometer_reading_cf43f)
                    km.requestFocus()
                    return@setOnClickListener
                }
                save.isEnabled = false
                try {
                    attempt {
                        repo.saveCompletion(car.id, detail.entry.id, readDate(), readKm(), notes.raw(), previous?.id)
                        historyExpanded = true
                        dialog.dismiss()
                        refresh()
                    }
                } finally {
                    if (dialog.isShowing) save.isEnabled = true
                }
            }
        }
        dialog.show()
    }

    private fun chooseTemplate(repo: MaintenanceRepository, car: Car) = with(activity) {
        val content = column()
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 22f, medium = true)
        text(content, activity.getString(R.string.text_starter_intervals_are_examples_adjust_them_9218d))
        val picker = AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_add_schedule_e9561))
            .setView(scroll(content)).setNegativeButton(activity.getString(R.string.text_cancel_77dfd), null).create()
        button(content, activity.getString(R.string.text_custom_schedule_acb83)) {
            picker.dismiss()
            scheduleForm(repo, car)
        }
        for (template in repo.scheduleTemplates(car.id)) {
            val suffix = if (template.added) activity.getString(R.string.text_already_added_d105c) else ""
            button(content, localText.scheduleName(template.id, template.plan.name) + suffix) {
                picker.dismiss()
                scheduleForm(repo, car, template)
            }.isEnabled = !template.added
            text(content, intervalLabel(template.plan), 14f)
        }
        formDialog = picker
        picker.setOnDismissListener { if (formDialog === picker) formDialog = null }
        picker.show()
    }

    private fun scheduleForm(
        repo: MaintenanceRepository, car: Car,
        template: ScheduleTemplate? = null, detail: ScheduleDetail? = null
    ) = with(activity) {
        val old = detail?.plan ?: template?.plan ?: MaintenancePlan("")
        val openedDate = today()
        val currentKm = car.km
        val editing = detail != null
        val content = column()
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 22f, medium = true)
        val initialName = localText.scheduleName(detail?.entry?.templateId ?: template?.id, old.name)
        val name = field(content, activity.getString(R.string.text_task_name_c78d2), initialName)
        text(content, activity.getString(R.string.text_interval_mode_34d88))
        val mode = Spinner(this).apply {
            adapter = ArrayAdapter(this@with, android.R.layout.simple_spinner_dropdown_item, listOf(activity.getString(R.string.text_mileage_f67a0), activity.getString(R.string.text_time_6c82e), activity.getString(R.string.text_both_1f469)))
            setSelection(when {
                old.intervalKm != null && old.intervalValue != null -> 2
                old.intervalValue != null -> 1
                else -> 0
            })
        }
        content.addView(mode, -1, -2)
        fun group() = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            content.addView(this)
        }
        val kmGroup = group()
        val intervalKm = distanceField(kmGroup, activity.getString(R.string.text_mileage_interval_arg_1450c, displayUnits.distance.symbol), old.intervalKm)
        val timeGroup = group()
        val intervalTime = field(timeGroup, activity.getString(R.string.text_time_interval_28e04), old.intervalValue?.toString(), true)
        val units = listOf("day", "month", "year")
        text(timeGroup, activity.getString(R.string.text_time_unit_a630c))
        val unit = Spinner(this).apply {
            adapter = ArrayAdapter(this@with, android.R.layout.simple_spinner_dropdown_item, units.map(localText::timeUnit))
            setSelection(units.indexOf(old.intervalUnit ?: "month").coerceAtLeast(0))
        }
        timeGroup.addView(unit, -1, -2)
        ui.label(content, activity.getString(R.string.text_initial_tracking_basis_20764), 20f, medium = true)
        val automatic = CheckBox(this).apply {
            text = activity.getString(R.string.text_use_current_date_mileage_88342)
            isChecked = !editing
            visibility = if (editing) View.GONE else View.VISIBLE
        }
        content.addView(automatic)
        if (!editing) text(content, "${displayDates.format(openedDate)} · ${mileage(currentKm)}", 14f)
        val manual = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(manual)
        val initialDate = dateField(manual, activity.getString(R.string.text_initial_date_54588), if (editing) old.initialDate else openedDate)
        val initialKm = distanceField(manual, activity.getString(R.string.text_initial_mileage_arg_dbd89, displayUnits.distance.symbol), if (editing) old.initialKm else currentKm)
        manual.visibility = if (editing) View.VISIBLE else View.GONE
        if (detail?.completedDate != null) text(content, activity.getString(R.string.text_recorded_completion_takes_priority_over_th_2026b), 14f)
        ui.label(content, activity.getString(R.string.text_warning_thresholds_8a4e6), 20f, medium = true)
        val kmWarningGroup = group()
        val warningKm = distanceField(kmWarningGroup, activity.getString(R.string.text_warn_before_arg_8b89c, displayUnits.distance.symbol), old.warningKm)
        val timeWarningGroup = group()
        val warningDays = field(timeWarningGroup, activity.getString(R.string.text_warn_before_days_96b9e), old.warningDays.toString(), true)
        val previewCard = ui.card(content)
        val preview = ui.label(previewCard, "", 16f)

        fun readPlan(): MaintenancePlan {
            val byKm = mode.selectedItemPosition != 1
            val byTime = mode.selectedItemPosition != 0
            val km = if (byKm) readDistance(intervalKm) ?: error(activity.getString(R.string.text_enter_a_mileage_interval_501eb)) else null
            val time = if (byTime) intervalTime.intNumber(activity.getString(R.string.text_time_interval_ac0eb)) ?: error(activity.getString(R.string.text_enter_a_time_interval_63010)) else null
            val plan = old.copy(
                name = name.text.toString().trim().let { if (it == initialName) old.name else it },
                intervalKm = km,
                intervalValue = time,
                intervalUnit = if (time == null) null else units[unit.selectedItemPosition],
                warningKm = if (km == null) 0 else readDistance(warningKm) ?: error(activity.getString(R.string.text_enter_a_mileage_warning_0_or_more_40bc7)),
                warningDays = if (time == null) 0 else warningDays.intNumber(activity.getString(R.string.text_time_warning_356a2)) ?: error(activity.getString(R.string.text_enter_a_time_warning_0_or_more_dbb65))
            ).withTrackingBasis(
                editing, automatic.isChecked, openedDate, currentKm,
                if (automatic.isChecked) null else readIsoDate(initialDate),
                if (automatic.isChecked) null else readDistance(initialKm)
            )
            plan.validate(today())
            return plan
        }

        fun updatePreview() {
            val byKm = mode.selectedItemPosition != 1
            val byTime = mode.selectedItemPosition != 0
            kmGroup.visibility = if (byKm) View.VISIBLE else View.GONE
            kmWarningGroup.visibility = kmGroup.visibility
            timeGroup.visibility = if (byTime) View.VISIBLE else View.GONE
            timeWarningGroup.visibility = timeGroup.visibility
            preview.text = try {
                val plan = readPlan()
                val projected = previewSchedule(plan, today(), currentKm, detail)
                activity.getString(R.string.text_preview_arg_narg_22643, localText.label(MaintenanceEntry("", plan.name, plan.enabled, projected).status), dueLabel(projected))
            } catch (e: Exception) {
                activity.localizedError(e) ?: activity.getString(R.string.text_enter_valid_schedule_details_cc926)
            }
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = updatePreview()
        }
        listOf(name, intervalKm, intervalTime, initialDate, initialKm, warningKm, warningDays)
            .forEach { it.addTextChangedListener(watcher) }
        val selectionListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = updatePreview()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        mode.onItemSelectedListener = selectionListener
        unit.onItemSelectedListener = selectionListener
        automatic.setOnCheckedChangeListener { _, checked ->
            manual.visibility = if (checked) View.GONE else View.VISIBLE
            updatePreview()
        }
        updatePreview()
        val initial = formValues(content)
        val dialog = FormDialog(this, if (editing) activity.getString(R.string.text_edit_schedule_9850b) else activity.getString(R.string.text_add_schedule_e9561), content, activity.getString(R.string.text_review_e29a7)) {
            formValues(content) != initial
        }
        formDialog = dialog
        dialog.setOnDismissListener { if (formDialog === dialog) formDialog = null }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener { dialog.cancel() }
            val review = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            review.setOnClickListener {
                attempt {
                    val plan = readPlan()
                    val projected = previewSchedule(plan, today(), currentKm, detail)
                    val status = localText.label(MaintenanceEntry("", plan.name, plan.enabled, projected).status)
                    val cycleWarning = if (detail != null && detail.plan.cycleChanged(plan))
                        activity.getString(R.string.text_n_nchanging_the_interval_or_initial_basis__647af) else ""
                    review.isEnabled = false
                    reviewDialog = AlertDialog.Builder(this)
                        .setTitle(activity.getString(R.string.text_save_arg_acff4, plan.name))
                        .setMessage((if (MULTI_VEHICLE_ENABLED) "${car.details.label}\n" else "") +
                            "${intervalLabel(plan)}\n$status\n${dueLabel(projected)}$cycleWarning")
                        .setNegativeButton(activity.getString(R.string.text_back_b52b3), null)
                        .setPositiveButton(activity.getString(R.string.text_save_efc00)) { _, _ ->
                            attempt {
                                repo.saveSchedule(car.id, plan, id = detail?.entry?.id, templateId = template?.id)
                                dialog.dismiss()
                                if (!editing) filter = DashboardFilter.ALL
                                refresh()
                            }
                        }.create().also {
                            it.setOnDismissListener {
                                review.isEnabled = true
                                if (reviewDialog === it) reviewDialog = null
                            }
                            it.show()
                            ui.setActionIcon(it.getButton(AlertDialog.BUTTON_NEGATIVE), R.drawable.ic_back)
                        }
                }
            }
        }
        dialog.show()
    }

    private fun EditText.raw() = text.toString().trim().ifEmpty { null }
    private fun EditText.number(label: String) = raw()?.let { it.toLongOrNull() ?: error(activity.getString(R.string.text_enter_a_valid_number_for_arg_77eab, label)) }
    private fun EditText.intNumber(label: String) = raw()?.let { it.toIntOrNull() ?: error(activity.getString(R.string.text_enter_a_valid_number_for_arg_77eab, label)) }

    private fun mileage(km: Long?) = km?.let { activity.displayUnits.km(it) } ?: activity.getString(R.string.text_mileage_unknown_ca81c)

    private fun intervalLabel(plan: MaintenancePlan) = listOfNotNull(
        plan.intervalKm?.let { activity.displayUnits.km(it) },
        plan.intervalValue?.let { activity.resources.getQuantityString(when (plan.intervalUnit) {
            "day" -> R.plurals.interval_day
            "year" -> R.plurals.interval_year
            else -> R.plurals.interval_month
        }, it, it) }
    ).joinToString(activity.getString(R.string.text_or_439ac)).let { activity.getString(R.string.text_every_arg_56e11, it) }

    private fun dueLabel(due: MaintenanceDue) = buildString {
        val targets = listOfNotNull(due.dueDate?.let(activity.displayDates::format), due.dueKm?.let { activity.displayUnits.km(it) })
        append(if (targets.isEmpty()) activity.getString(R.string.text_due_unknown_13655) else activity.getString(R.string.text_due_29f9b) + targets.joinToString(" · "))
        if (due.missingDate) append(activity.getString(R.string.text_ndate_basis_unknown_f23cf))
        if (due.missingKm) append(activity.getString(R.string.text_nmileage_basis_or_current_mileage_unknown_45893))
    }
}

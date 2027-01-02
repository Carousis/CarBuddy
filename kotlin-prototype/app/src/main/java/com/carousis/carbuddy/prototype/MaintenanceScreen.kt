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
    private var formDialog: AlertDialog? = null
    private var reviewDialog: AlertDialog? = null

    val isOverview get() = detailId == null

    val hasDialog: Boolean
        get() = formDialog?.isShowing == true || reviewDialog?.isShowing == true

    fun saveState(state: Bundle) {
        state.putString("maintenanceCarId", carId)
        state.putString("maintenanceDetailId", detailId)
        state.putString("maintenanceFilter", filter.name)
    }

    fun restoreState(state: Bundle?) {
        carId = state?.getString("maintenanceCarId")
        detailId = state?.getString("maintenanceDetailId")
        filter = DashboardFilter.entries.firstOrNull { it.name == state?.getString("maintenanceFilter") }
            ?: DashboardFilter.ALL
    }

    fun openReminder(vehicleId: String, scheduleId: String?) {
        carId = vehicleId
        detailId = scheduleId
        filter = DashboardFilter.ALL
    }

    fun back(): Boolean {
        if (detailId == null) return false
        detailId = null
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
            filter = DashboardFilter.ALL
        }
        if (car == null) {
            text(parent, "Create your car profile in Settings.")
            button(parent, if (MULTI_VEHICLE_ENABLED) "Open Garage" else "Car Profile", openGarage)
            return@with
        }
        val repo = store.maintenance
        val selected = detailId
        val (controlsParent, entriesParent) = if (wide && selected == null)
            dashboardPanes(parent, 0.45f) else parent to parent
        if (selected == null) {
            val vehicle = ui.card(controlsParent, compact = true)
            if (MULTI_VEHICLE_ENABLED) ui.label(vehicle, car.details.label, 22f, medium = true)
            ui.label(vehicle, "Current odometer: ${mileage(car.km)}", 16f, ui.muted)
            val actions = ui.row(vehicle)
            ui.compactAction(actions, "Record Service", true, icon = R.drawable.ic_maintenance) { serviceScreen.recordNew(store.services, car) }
            ui.compactAction(actions, "Service History", icon = R.drawable.ic_history) { serviceScreen.showHistory(car) }
        }
        if (selected != null) {
            ui.pageHeader(parent, "Schedule details", "Back to schedules") { attempt { back(); refresh() } }
            showDetail(parent, repo, car, repo.scheduleDetail(car.id, selected))
        } else {
            val dashboard = repo.dashboard(car.id)
            val summary = ui.card(controlsParent, compact = true)
            ui.label(summary, "Maintenance status", 18f, medium = true)
            val counts = ui.row(summary)
            fun count(label: String, count: Int, color: Int) {
                val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                counts.addView(column, LinearLayout.LayoutParams(0, -2, 1f))
                ui.label(column, count.toString(), 25f, color, true)
                ui.label(column, label, 12f, ui.muted)
            }
            count("Overdue", dashboard.count(DashboardStatus.OVERDUE), ui.overdue)
            count("Due / soon", dashboard.count(DashboardStatus.DUE) + dashboard.count(DashboardStatus.DUE_SOON), ui.due)
            count("Up to date", dashboard.count(DashboardStatus.UP_TO_DATE), ui.accentText)
            val controls = ui.row(summary)
            ui.compactAction(controls, "Add schedule", primary = true, icon = R.drawable.ic_add) { attempt { chooseTemplate(repo, car) } }
            ui.compactAction(controls, "Filter: ${filter.label}", icon = R.drawable.ic_filter) {
                AlertDialog.Builder(this).setTitle("Filter schedules").setSingleChoiceItems(
                    DashboardFilter.entries.map { it.label }.toTypedArray(), filter.ordinal
                ) { dialog, index ->
                    dialog.dismiss()
                    filter = DashboardFilter.entries[index]
                    refresh()
                }.setNegativeButton("Cancel", null).show()
            }
            val entries = dashboard.filtered(filter)
            if (dashboard.entries.isEmpty()) text(entriesParent, "No schedules yet. Add one to start tracking maintenance.")
            else if (entries.isEmpty()) text(entriesParent, "No schedules match this filter.")
            for (entry in entries) {
                val card = ui.card(entriesParent, compact = true)
                val statusColor = when (entry.status) {
                    DashboardStatus.OVERDUE -> ui.overdue
                    DashboardStatus.DUE, DashboardStatus.DUE_SOON -> ui.due
                    DashboardStatus.UP_TO_DATE -> ui.accentText
                    else -> ui.muted
                }
                ui.action(card, "${entry.name} · ${entry.status.label}") {
                    detailId = entry.id
                    refresh()
                }.apply {
                    setTextColor(statusColor)
                    ui.setActionIcon(this, maintenanceIcon(entry.templateId))
                    layoutParams = LinearLayout.LayoutParams(-1, -2)
                }
                ui.label(card, dueLabel(entry.due), 14f, ui.muted)
                entry.progress?.let { ui.addProgress(card, it, statusColor) }
                entry.snoozedUntil?.let { ui.label(card, "Reminders snoozed until ${snoozeLabel(it)}", 14f, ui.muted) }
            }
        }
    }

    private fun showDetail(parent: LinearLayout, repo: MaintenanceRepository, car: Car, detail: ScheduleDetail) = with(activity) {
        val plan = detail.plan
        val entry = detail.entry
        val card = ui.card(parent)
        ui.label(card, entry.name, 24f, medium = true)
        ui.label(card, entry.status.label, 18f, when (entry.status) {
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
            text(parent, "Original due: $original")
        }
        text(parent, if (detail.completedDate == null) "Initial basis" else "Latest recorded completion", 18f)
        val basis = listOfNotNull(
            if (plan.intervalValue != null || detail.completedDate != null) detail.baselineDate?.let(displayDates::format) ?: "Date unknown" else null,
            if (plan.intervalKm != null || detail.completedDate != null) mileage(detail.baselineKm) else null)
        text(parent, basis.joinToString(" · "))
        if (plan.enabled) ui.action(parent, "Mark as completed", primary = true, icon = R.drawable.ic_check) {
            attempt { completionForm(repo, car, detail) }
        }
        if (plan.enabled) {
            detail.snoozedUntil?.let { text(parent, "Reminders snoozed until ${snoozeLabel(it)}") }
            ui.action(parent, if (detail.snoozedUntil == null) "Snooze reminders" else "Change snooze", icon = R.drawable.ic_bell) {
                snoozeDialog(repo, car, detail)
            }
            if (detail.snoozedUntil != null) ui.action(parent, "Cancel snooze", icon = R.drawable.ic_restore) {
                attempt { repo.cancelSnooze(car.id, entry.id, reminderCycle(detail)); refresh() }
            }
        }
        ui.action(parent, "Edit schedule", icon = R.drawable.ic_edit) { attempt { scheduleForm(repo, car, detail = detail) } }
        val action = if (plan.enabled) "Disable" else "Enable"
        button(parent, "$action schedule") {
            confirm("$action schedule?", "History and template identity will be kept. Any current one-time adjustment or snooze will be cleared.") {
                repo.setScheduleEnabled(car.id, entry.id, !plan.enabled)
                refresh()
            }
        }
        ui.label(parent, "Completion history", 20f, medium = true)
        val history = repo.completionHistory(car.id, entry.id)
        if (history.isEmpty()) text(parent, "No completions recorded.")
        history.forEachIndexed { index, completion ->
            val historyCard = ui.card(parent)
            val title = "${displayDates.format(completion.date)} · ${mileage(completion.km)}"
            if (completion.correctable) {
                ui.recordHeader(historyCard, title,
                    "Correct completion" to { attempt { completionForm(repo, car, detail, completion) } },
                    "Remove completion" to {
                        confirm("Remove completion?", "Remove this simple service record and recalculate the maintenance schedule? Unrelated readings will be kept.") {
                            repo.removeCompletion(car.id, entry.id, completion.id)
                            refresh()
                        }
                    })
            } else ui.recordHeader(historyCard, title)
            if (index == 0) ui.label(historyCard, "Latest", 14f, ui.accentText)
            completion.notes?.let { ui.label(historyCard, it, 15f) }
            if (!completion.correctable && completion.serviceId != null) {
                ui.action(historyCard, "Open Service Record", icon = R.drawable.ic_forward) {
                    attempt { serviceScreen.open(car, completion.serviceId) }
                }
            }
        }
    }

    private fun snoozeLabel(until: Long): String =
        SimpleDateFormat(activity.displayDates.pattern + " HH:mm", Locale.US).format(Date(until * 1000))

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
        val dialog = AlertDialog.Builder(this).setTitle("Snooze reminders (due status unchanged)")
            .setItems(arrayOf("Tomorrow", "3 days", "7 days", "14 days", "30 days", "Custom date")) { _, index ->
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
            }.setNegativeButton("Cancel", null)
            .create()
        formDialog = dialog
        dialog.setOnDismissListener { if (formDialog === dialog) formDialog = null }
        dialog.show()
    }

    private fun completionForm(
        repo: MaintenanceRepository, car: Car, detail: ScheduleDetail, previous: Completion? = null
    ) = with(activity) {
        val content = column()
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 22f, medium = true)
        ui.label(content, detail.entry.name, 18f, medium = true)
        val date = dateField(content, "Date completed", previous?.date ?: today())
        val km = field(content, "Actual odometer (km, required)", previous?.km?.toString(), true)
        ui.label(content, "Last recorded: ${mileage(car.km)}", 14f, ui.muted)
        val notes = field(content, "Notes (optional)", previous?.notes)
        val previewCard = ui.card(content)
        ui.label(previewCard, "Next regular interval from this completion", 16f, medium = true)
        val preview = ui.label(previewCard, "", 16f)
        ui.label(content, "Older completions may leave the current schedule unchanged. No cost is recorded.", 14f, ui.muted)
        fun readDate() = (readIsoDate(date) ?: error("Enter the completion date.")).also {
            validateHistoryDate(it, today())
        }
        fun readKm() = (km.number("actual mileage") ?: error("Enter the actual odometer reading.")).also {
            require(it in 0..999999999) { "Enter a valid nonnegative odometer reading." }
        }
        fun updatePreview() {
            preview.text = try {
                val due = calculateMaintenanceDue(detail.plan, today(), car.km, readDate(), readKm())
                listOfNotNull(
                    if (detail.plan.intervalValue != null) due.originalDate?.let(displayDates::format) ?: "Date unknown" else null,
                    if (detail.plan.intervalKm != null) mileage(due.originalKm) else null
                ).joinToString(" · ")
            } catch (e: Exception) {
                e.message ?: "Enter valid completion details."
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
        val dialog = FormDialog(this, if (previous == null) "Complete maintenance" else "Correct completion",
            content, if (previous == null) "Complete maintenance" else "Save correction") {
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
                    km.error = "Enter the actual odometer reading."
                    km.requestFocus()
                    return@setOnClickListener
                }
                save.isEnabled = false
                try {
                    attempt {
                        repo.saveCompletion(car.id, detail.entry.id, readDate(), readKm(), notes.raw(), previous?.id)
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
        text(content, "Starter intervals are examples. Adjust them for your vehicle.")
        val picker = AlertDialog.Builder(this).setTitle("Add schedule")
            .setView(scroll(content)).setNegativeButton("Cancel", null).create()
        button(content, "Custom schedule") {
            picker.dismiss()
            scheduleForm(repo, car)
        }
        for (template in repo.scheduleTemplates(car.id)) {
            val suffix = if (template.added) " (already added)" else ""
            button(content, template.plan.name + suffix) {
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
        val name = field(content, "Task name", old.name)
        text(content, "Interval mode")
        val mode = Spinner(this).apply {
            adapter = ArrayAdapter(this@with, android.R.layout.simple_spinner_dropdown_item, listOf("Mileage", "Time", "Both"))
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
        val intervalKm = field(kmGroup, "Mileage interval (km)", old.intervalKm?.toString(), true)
        val timeGroup = group()
        val intervalTime = field(timeGroup, "Time interval", old.intervalValue?.toString(), true)
        val units = listOf("day", "month", "year")
        text(timeGroup, "Time unit")
        val unit = Spinner(this).apply {
            adapter = ArrayAdapter(this@with, android.R.layout.simple_spinner_dropdown_item, units)
            setSelection(units.indexOf(old.intervalUnit ?: "month").coerceAtLeast(0))
        }
        timeGroup.addView(unit, -1, -2)
        ui.label(content, "Initial tracking basis", 20f, medium = true)
        val automatic = CheckBox(this).apply {
            text = "Use current date & mileage"
            isChecked = !editing
            visibility = if (editing) View.GONE else View.VISIBLE
        }
        content.addView(automatic)
        if (!editing) text(content, "${displayDates.format(openedDate)} · ${mileage(currentKm)}", 14f)
        val manual = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(manual)
        val initialDate = dateField(manual, "Initial date", if (editing) old.initialDate else openedDate)
        val initialKm = field(manual, "Initial mileage (km)", (if (editing) old.initialKm else currentKm)?.toString(), true)
        manual.visibility = if (editing) View.VISIBLE else View.GONE
        if (detail?.completedDate != null) text(content, "Recorded completion takes priority over the initial basis.", 14f)
        ui.label(content, "Warning thresholds", 20f, medium = true)
        val kmWarningGroup = group()
        val warningKm = field(kmWarningGroup, "Warn before (km)", old.warningKm.toString(), true)
        val timeWarningGroup = group()
        val warningDays = field(timeWarningGroup, "Warn before (days)", old.warningDays.toString(), true)
        val previewCard = ui.card(content)
        val preview = ui.label(previewCard, "", 16f)

        fun readPlan(): MaintenancePlan {
            val byKm = mode.selectedItemPosition != 1
            val byTime = mode.selectedItemPosition != 0
            val km = if (byKm) intervalKm.number("mileage interval") ?: error("Enter a mileage interval.") else null
            val time = if (byTime) intervalTime.intNumber("time interval") ?: error("Enter a time interval.") else null
            val plan = old.copy(
                name = name.text.toString().trim(),
                intervalKm = km,
                intervalValue = time,
                intervalUnit = if (time == null) null else units[unit.selectedItemPosition],
                warningKm = if (km == null) 0 else warningKm.number("mileage warning") ?: error("Enter a mileage warning (0 or more)."),
                warningDays = if (time == null) 0 else warningDays.intNumber("time warning") ?: error("Enter a time warning (0 or more).")
            ).withTrackingBasis(
                editing, automatic.isChecked, openedDate, currentKm,
                if (automatic.isChecked) null else readIsoDate(initialDate),
                if (automatic.isChecked) null else initialKm.number("initial mileage")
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
                "Preview: ${MaintenanceEntry("", plan.name, plan.enabled, projected).status.label}\n${dueLabel(projected)}"
            } catch (e: Exception) {
                e.message ?: "Enter valid schedule details."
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
        val dialog = FormDialog(this, if (editing) "Edit schedule" else "Add schedule", content, "Review") {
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
                    val status = MaintenanceEntry("", plan.name, plan.enabled, projected).status.label
                    val cycleWarning = if (detail != null && detail.plan.cycleChanged(plan))
                        "\n\nChanging the interval or initial basis clears any current adjustment and snooze." else ""
                    review.isEnabled = false
                    reviewDialog = AlertDialog.Builder(this)
                        .setTitle("Save ${plan.name}?")
                        .setMessage((if (MULTI_VEHICLE_ENABLED) "${car.details.label}\n" else "") +
                            "${intervalLabel(plan)}\n$status\n${dueLabel(projected)}$cycleWarning")
                        .setNegativeButton("Back", null)
                        .setPositiveButton("Save") { _, _ ->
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
    private fun EditText.number(label: String) = raw()?.let { it.toLongOrNull() ?: error("Enter a valid number for $label.") }
    private fun EditText.intNumber(label: String) = raw()?.let { it.toIntOrNull() ?: error("Enter a valid number for $label.") }

    private fun mileage(km: Long?) = km?.let { "$it km" } ?: "Mileage unknown"

    private fun intervalLabel(plan: MaintenancePlan) = listOfNotNull(
        plan.intervalKm?.let { "$it km" },
        plan.intervalValue?.let { "$it ${plan.intervalUnit}${if (it == 1) "" else "s"}" }
    ).joinToString(" or ").let { "Every $it" }

    private fun dueLabel(due: MaintenanceDue) = buildString {
        val targets = listOfNotNull(due.dueDate?.let(activity.displayDates::format), due.dueKm?.let { "$it km" })
        append(if (targets.isEmpty()) "Due: Unknown" else "Due: " + targets.joinToString(" · "))
        if (due.missingDate) append("\nDate basis unknown")
        if (due.missingKm) append("\nMileage basis or current mileage unknown")
    }
}

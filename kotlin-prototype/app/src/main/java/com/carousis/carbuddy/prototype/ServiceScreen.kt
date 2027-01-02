package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.AdapterView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import java.math.BigDecimal
import java.util.Locale

internal class ServiceScreen(private val activity: MainActivity, private val refresh: () -> Unit) {
    private data class ItemFields(
        val name: EditText, val category: Spinner, val quantity: EditText, val price: EditText,
        val purchase: Spinner?, val purchases: List<PriorPurchase>
    ) {
        fun read() = ServiceItem(name.raw().orEmpty(), editableCategories[category.selectedItemPosition],
            parseQuantity(quantity.raw().orEmpty().replace(',', '.')), price.raw()?.let {
                it.toLongOrNull() ?: error("Enter a valid whole price.")
            }, purchase?.selectedItemPosition?.let { purchases.getOrNull(it - 1)?.id })
    }

    private data class Editor(val root: LinearLayout, val content: LinearLayout, val initial: List<Any>)
    private var editor: Editor? = null
    private var discardDialog: AlertDialog? = null
    val isEditing get() = editor != null

    private var historyCarId: String? = null
    private var detailId: String? = null
    private var fromHistory = true
    private var offset = 0
    val isOpen get() = historyCarId != null

    fun saveState(state: Bundle) {
        state.putString("serviceCarId", historyCarId)
        state.putString("serviceDetailId", detailId)
        state.putBoolean("serviceFromHistory", fromHistory)
        state.putInt("serviceOffset", offset)
    }

    fun restoreState(state: Bundle?) {
        historyCarId = state?.getString("serviceCarId")
        detailId = state?.getString("serviceDetailId")
        fromHistory = state?.getBoolean("serviceFromHistory", true) ?: true
        offset = state?.getInt("serviceOffset", 0)?.coerceAtLeast(0) ?: 0
    }

    fun clear() {
        historyCarId = null
        detailId = null
        offset = 0
        fromHistory = true
    }

    fun backEditor(): Boolean {
        val current = editor ?: return false
        if (formValues(current.content) == current.initial) closeEditor()
        else if (discardDialog?.isShowing != true) {
            discardDialog = AlertDialog.Builder(activity).setTitle(activity.getString(R.string.text_discard_changes_d3f0b))
                .setMessage(activity.getString(R.string.text_your_unsaved_changes_will_be_lost_239d1))
                .setNegativeButton(activity.getString(R.string.text_keep_editing_d4d9e), null)
                .setPositiveButton(activity.getString(R.string.text_discard_36fff)) { _, _ -> closeEditor() }
                .show()
        }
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

    fun back(): Boolean {
        if (!isOpen) return false
        if (detailId != null && fromHistory) detailId = null else clear()
        return true
    }

    fun showHistory(car: Car) {
        clear()
        historyCarId = car.id
        refresh()
    }

    // Maintenance completion history opens the same read-only detail first.
    fun open(car: Car, id: String) {
        clear()
        historyCarId = car.id
        detailId = id
        fromHistory = false
        refresh()
    }

    fun actions(parent: LinearLayout, repo: ServiceRepository, car: Car) = with(activity) {
        ui.action(parent, activity.getString(R.string.text_record_service_3b3b7), primary = true, icon = R.drawable.ic_maintenance) { attempt { form(repo, car, null) } }
        ui.action(parent, activity.getString(R.string.text_service_history_c9b5e), icon = R.drawable.ic_history) { showHistory(car) }
    }

    fun render(parent: LinearLayout, store: Store): Boolean = with(activity) {
        val id = historyCarId ?: return@with false
        val car = store.cars().singleOrNull { it.id == id }
        val selectedId = detailId
        ui.pageHeader(parent, if (selectedId == null) activity.getString(R.string.text_service_history_c9b5e) else activity.getString(R.string.text_service_record_92ba6)) { back(); refresh() }
        if (car == null) {
            ui.label(parent, activity.getString(R.string.text_vehicle_unavailable_3513d), color = ui.muted)
            return@with true
        }
        if (MULTI_VEHICLE_ENABLED || car.archived)
            ui.label(parent, car.details.label + if (car.archived) activity.getString(R.string.text_archived_d6086) else "", 16f, ui.muted)
        if (selectedId == null) history(parent, store.services, car)
        else detail(parent, store.services, car, selectedId)
        true
    }

    private fun history(parent: LinearLayout, repo: ServiceRepository, car: Car): Unit = with(activity) {
        if (!car.archived) ui.action(parent, activity.getString(R.string.text_record_service_3b3b7), primary = true, icon = R.drawable.ic_maintenance) { attempt { form(repo, car, null) } }
        // Fetch only one screenful (+1 to know whether older records exist).
        var records = repo.history(car.id, offset, PAGE_SIZE + 1)
        if (records.isEmpty() && offset > 0) {
            offset = 0
            records = repo.history(car.id, offset, PAGE_SIZE + 1)
        }
        if (records.isEmpty()) ui.label(parent, activity.getString(R.string.text_no_service_records_yet_4efac), color = ui.muted)
        for (record in records.take(PAGE_SIZE)) {
            val card = ui.linkedCard(parent, activity.getString(R.string.text_view_service_record_3eca1) + ": " + displayDates.format(record.date) + " · " + mileage(record.km) + " · " + safeTotal(record.items)) { detailId = record.id; fromHistory = true; refresh() }
            ui.label(card, "${displayDates.format(record.date)} · ${mileage(record.km)}", 18f, medium = true)
            record.workshop?.let { ui.label(card, it, 16f) }
            ui.label(card, safeTotal(record.items), 18f, medium = true)
            ui.label(card, "${resources.getQuantityString(R.plurals.service_items, record.items.size, record.items.size)} · ${resources.getQuantityString(R.plurals.maintenance_tasks, record.scheduleIds.size, record.scheduleIds.size)}", 14f, ui.muted)
            if (!record.editable) ui.label(card, activity.getString(R.string.text_protected_record_d12f9), 14f, ui.muted)
        }
        if (offset > 0) ui.action(parent, activity.getString(R.string.text_newer_records_91f09)) { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
        if (records.size > PAGE_SIZE) ui.action(parent, activity.getString(R.string.text_older_records_72fb4)) { offset += PAGE_SIZE; refresh() }
    }

    private fun detail(parent: LinearLayout, repo: ServiceRepository, car: Car, id: String): Unit = with(activity) {
        val record = repo.record(car.id, id)
        if (record == null) {
            ui.label(parent, activity.getString(R.string.text_service_record_unavailable_58b78), color = ui.muted)
            return@with
        }
        val header = ui.card(parent)
        val canEdit = record.editable && !car.archived
        val date = displayDates.format(record.date)
        if (canEdit) {
            ui.recordHeader(header, date,
                activity.getString(R.string.text_edit_service_4b4cc) to { attempt { form(repo, car, record) } },
                activity.getString(R.string.text_delete_service_686da) to {
                    confirm(activity.getString(R.string.text_delete_service_19ef8), activity.getString(R.string.text_remove_this_service_its_items_and_linked_c_452ec)) {
                        repo.delete(car.id, record.id)
                        back()
                        refresh()
                    }
                }, titleSize = 22f)
        } else ui.recordHeader(header, date, titleSize = 22f)
        ui.label(header, mileage(record.km), 18f)
        record.workshop?.let { ui.label(header, activity.getString(R.string.text_workshop_arg_08f3c, it)) }
        record.notes?.let { ui.label(header, it) }
        ui.label(header, safeTotal(record.items), 22f, medium = true)

        ui.label(parent, activity.getString(R.string.text_service_items_1afb9), 20f, medium = true)
        if (record.items.isEmpty()) ui.label(parent, activity.getString(R.string.text_no_items_recorded_d72a6), color = ui.muted)
        val purchases = if (record.items.any { it.priorExpenseId != null }) repo.priorPurchases(car.id).associateBy { it.id } else emptyMap()
        for (item in record.items) {
            val card = ui.card(parent)
            ui.label(card, item.name, 18f, medium = true)
            ui.label(card, localText.label(item.category), 14f, ui.muted)
            val quantity = displayUnits.quantity(BigDecimal.valueOf(item.quantityMilli, 3))
            if (item.quantityMilli != 1000L) ui.label(card, activity.getString(R.string.text_quantity_arg_unit_price_arg_5149f, quantity, item.unitPrice?.let { money(it) } ?: activity.getString(R.string.text_unknown_bc781)), 15f)
            val subtotal = runCatching { item.subtotal()?.let { money(it) } ?: activity.getString(R.string.text_unknown_bc781) }.getOrDefault(activity.getString(R.string.text_unavailable_2c9c1))
            ui.label(card, activity.getString(R.string.text_subtotal_arg_4b241, subtotal), 16f, medium = true)
            item.priorExpenseId?.let { id ->
                val purchase = purchases[id]
                ui.label(card, activity.getString(R.string.text_previously_paid_arg_bc6c5, purchase?.let { "${displayDates.format(it.date)} · ${it.description}" } ?: activity.getString(R.string.text_linked_expense_f4f4c)), 14f, ui.muted)
            }
        }
        val tasks = ui.card(parent)
        ui.label(tasks, activity.getString(R.string.text_completed_maintenance_61e36), 20f, medium = true)
        val names = repo.scheduleNames(car.id, localText)
        val completed = record.scheduleIds.map { names[it] ?: activity.getString(R.string.text_unavailable_maintenance_link_7323f) }.sorted()
        if (completed.isEmpty()) ui.label(tasks, activity.getString(R.string.text_no_maintenance_linked_bb2cf), color = ui.muted)
        else completed.forEach { ui.label(tasks, it) }

        if (!canEdit) ui.label(parent, if (car.archived) activity.getString(R.string.text_archived_vehicle_read_only_0597e) else
            activity.getString(R.string.text_protected_record_additional_or_inconsisten_b0837), 14f, ui.muted)
    }

    fun recordNew(repo: ServiceRepository, car: Car) = activity.attempt { form(repo, car, null) }

    private fun form(repo: ServiceRepository, car: Car, record: ServiceRecord?) = with(activity) {
        val content = column()
        ui.label(content, if (record == null) activity.getString(R.string.text_record_service_3b3b7) else activity.getString(R.string.text_edit_service_4b4cc), 26f, medium = true)
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 18f, medium = true)
        val date = dateField(content, activity.getString(R.string.text_service_date_8a47a), record?.date ?: today())
        val km = distanceField(content, activity.getString(R.string.text_actual_odometer_arg_ff74a, displayUnits.distance.symbol), record?.km)
        ui.label(content, activity.getString(R.string.text_last_recorded_arg_8ffaa, mileage(car.km)), 14f, ui.muted)
        val workshop = field(content, activity.getString(R.string.text_workshop_optional_0cded), record?.workshop)
        val notes = field(content, activity.getString(R.string.text_notes_optional_4d56c), record?.notes)
        ui.label(content, activity.getString(R.string.text_service_items_1afb9), 20f, medium = true)
        ui.label(content, activity.getString(R.string.text_add_parts_labor_or_combined_packages_leave_48df7), 14f, ui.muted)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(rows)
        val fields = mutableListOf<ItemFields>()
        val purchases = repo.priorPurchases(car.id)
        val total = ui.label(content, "", 18f, medium = true)

        fun showTotal() {
            total.text = try { totalLabel(fields.map { it.read() }) }
            catch (_: Exception) { activity.getString(R.string.text_complete_valid_item_details_to_calculate_t_eefb2) }
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = showTotal()
        }
        fun addItem(item: ServiceItem?) {
            val card = ui.card(rows)
            val itemHeader = ui.row(card).apply { gravity = android.view.Gravity.CENTER_VERTICAL }
            ui.label(itemHeader, activity.getString(R.string.ui_service_item), 18f, medium = true).layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            val name = field(card, activity.getString(R.string.text_description_b5bba), item?.name)
            ui.label(card, activity.getString(R.string.text_category_a3c68), 14f, medium = true)
            val category = Spinner(this).apply {
                adapter = ArrayAdapter(this@ServiceScreen.activity, android.R.layout.simple_spinner_item,
                    editableCategories.map { localText.label(it) }).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                setSelection(item?.let { editableCategories.indexOf(it.category) } ?: 0)
                minimumHeight = ui.dp(48)
            }
            card.addView(category)
            val quantity = field(card, activity.getString(R.string.text_quantity_fc572), item?.let {
                displayUnits.quantity(BigDecimal.valueOf(it.quantityMilli, 3))
            } ?: "1", true, decimal = true)
            val price = field(card, activity.getString(R.string.text_unit_price_arg_optional_ef500, displayCurrency.code), item?.unitPrice?.toString(), true)
            val purchase = if (purchases.isEmpty()) null else Spinner(this).apply {
                ui.label(card, activity.getString(R.string.text_previously_paid_part_optional_5a436), 14f, medium = true)
                adapter = ArrayAdapter(this@ServiceScreen.activity, android.R.layout.simple_spinner_item,
                    listOf(activity.getString(R.string.text_not_linked_0196f)) + purchases.map { "${displayDates.format(it.date)} · ${it.description} · ${money(it.amount)}" }).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                setSelection(purchases.indexOfFirst { it.id == item?.priorExpenseId } + 1)
                minimumHeight = ui.dp(48)
                card.addView(this)
            }
            val row = ItemFields(name, category, quantity, price, purchase, purchases)
            fields.add(row)
            purchase?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) = showTotal()
                override fun onNothingSelected(parent: AdapterView<*>?) = showTotal()
            }
            category.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) = showTotal()
                override fun onNothingSelected(parent: AdapterView<*>?) = showTotal()
            }
            listOf(name, quantity, price).forEach { it.addTextChangedListener(watcher) }
            ui.iconAction(itemHeader, activity.getString(R.string.text_remove_item_76ecb), R.drawable.ic_delete) { fields.remove(row); rows.removeView(card); showTotal() }
            showTotal()
        }
        ui.action(content, activity.getString(R.string.text_add_item_5bcf4), icon = R.drawable.ic_add) { addItem(null) }
        record?.items?.forEach { addItem(it) }
        showTotal()

        ui.label(content, activity.getString(R.string.text_completed_maintenance_optional_d5b2a), 20f, medium = true)
        ui.label(content, activity.getString(R.string.text_recommendations_use_current_schedule_statu_47bc7), 14f, ui.muted)
        if (record?.scheduleIds.orEmpty().isNotEmpty()) {
            ui.label(content, activity.getString(R.string.text_unchecking_a_linked_task_removes_that_comp_6b0b8), 14f, ui.muted)
        }
        val options = repo.maintenanceOptions(car.id).filter {
            it.schedule.plan.enabled || it.schedule.id in record?.scheduleIds.orEmpty()
        }
        if (options.isEmpty()) ui.label(content, activity.getString(R.string.text_no_available_schedules_you_can_still_save__97deb), 14f, ui.muted)
        val checks = options.associateWith { option ->
            CheckBox(this).apply {
                val recommendation = if (option.status.needsAttention) activity.getString(R.string.text_recommended_0ce43) else ""
                text = "${localText.scheduleName(option.schedule.templateId, option.schedule.plan.name)} · ${localText.label(option.status)}$recommendation"
                setTextColor(ui.primaryText)
                minimumHeight = ui.dp(48)
                isChecked = option.schedule.id in record?.scheduleIds.orEmpty()
                content.addView(this)
            }
        }
        val preview = ui.label(content, "", 14f, ui.muted)
        fun updatePreview() {
            val selected = checks.filterValues { it.isChecked }.keys
            preview.text = if (selected.isEmpty()) activity.getString(R.string.text_no_maintenance_will_be_completed_2c45d) else try {
                val serviceDate = readIsoDate(date) ?: error(activity.getString(R.string.text_enter_the_service_date_b7968))
                validateHistoryDate(serviceDate, today())
                val actualKm = readDistance(km) ?: error(activity.getString(R.string.text_enter_the_actual_odometer_reading_cf43f))
                require(actualKm in 0..999999999) { activity.getString(R.string.text_enter_a_valid_odometer_reading_4b314) }
                val intervals = selected.joinToString("\n") {
                    val plan = it.schedule.plan
                    val due = calculateMaintenanceDue(plan, today(), car.km, serviceDate, actualKm)
                    val next = listOfNotNull(due.originalDate?.let(displayDates::format), due.originalKm?.let { value -> displayUnits.km(value) })
                        .joinToString(" · ")
                    "${localText.scheduleName(it.schedule.templateId, plan.name)}: $next" + if (!plan.enabled) activity.getString(R.string.text_disabled_3e83d) else ""
                }
                activity.getString(R.string.text_next_regular_intervals_from_this_service_n_c630d, intervals)
            } catch (e: Exception) { activity.localizedError(e) ?: activity.getString(R.string.text_enter_valid_service_details_a27e4) }
        }
        checks.values.forEach { it.setOnCheckedChangeListener { _, _ -> updatePreview() } }
        val previewWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = updatePreview()
        }
        date.addTextChangedListener(previewWatcher)
        km.addTextChangedListener(previewWatcher)
        updatePreview()
        // One full Activity page, no underlying navigation or modal form.
        // Keep the same Views during layout-only configuration changes.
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
        val save = ui.action(actions, activity.getString(R.string.text_save_service_12528), primary = true, icon = R.drawable.ic_save) {
            try {
                val rawKm = km.raw() ?: run {
                    km.error = activity.getString(R.string.text_enter_the_actual_odometer_reading_cf43f)
                    km.requestFocus()
                    error(activity.getString(R.string.text_enter_the_actual_odometer_reading_cf43f))
                }
                repo.save(car.id, readIsoDate(date) ?: error(activity.getString(R.string.text_enter_the_service_date_b7968)),
                    displayUnits.readKm(rawKm),
                    workshop.raw(), notes.raw(), fields.map { it.read() }, record?.id,
                    checks.filterValues { it.isChecked }.keys.map { it.schedule.id }.toSet())
                if (record == null && isOpen) offset = 0
                closeEditor()
            } catch (e: Exception) {
                Toast.makeText(this, activity.localizedError(e) ?: activity.getString(R.string.text_could_not_save_87513), Toast.LENGTH_LONG).show()
            }
        }
        save.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        editor = Editor(root, content, formValues(content))
        showServiceEditor(root, content)
        root.requestFocus()
        Unit
    }

    companion object {
        private fun EditText.raw() = text.toString().trim().ifEmpty { null }
        private const val PAGE_SIZE = 20
        private val editableCategories = ItemCategory.entries.filter { it != ItemCategory.OTHER }
    }

    private fun mileage(km: Long?) = km?.let { activity.displayUnits.km(it, grouped = true) } ?: activity.getString(R.string.text_mileage_unknown_ca81c)

    private fun money(amount: Long) = activity.displayCurrency.format(amount)

    private fun totalLabel(items: List<ServiceItem>): String {
        val total = serviceTotal(items)
        if (items.any { it.priorExpenseId != null }) {
            val unknown = if (total.incomplete) activity.getString(R.string.text_total_unknown_fd8be) else ""
            return activity.getString(R.string.text_service_value_argarg_npreviously_paid_arg__94416, money(total.known), unknown, money(total.alreadyPaid), money(total.payable)) +
                if (total.incomplete) activity.getString(R.string.text_known_subtotal_fc2ce) else ""
        }
        return when {
            items.none { it.unitPrice != null } -> activity.getString(R.string.text_total_unknown_no_priced_items_9c9c5)
            total.incomplete -> activity.getString(R.string.text_known_subtotal_arg_total_unknown_9f0f3, money(total.known))
            else -> activity.getString(R.string.text_total_arg_60b9c, money(total.known))
        }
    }
    private fun safeTotal(items: List<ServiceItem>) =
        runCatching { totalLabel(items) }.getOrDefault(activity.getString(R.string.text_total_unavailable_ed282))
}

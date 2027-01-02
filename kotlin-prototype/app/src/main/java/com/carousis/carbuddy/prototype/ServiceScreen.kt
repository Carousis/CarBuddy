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
            parseQuantity(quantity.raw().orEmpty()), price.raw()?.let {
                it.toLongOrNull() ?: error("Enter a valid whole IDR price.")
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
            discardDialog = AlertDialog.Builder(activity).setTitle("Discard changes?")
                .setMessage("Your unsaved changes will be lost.")
                .setNegativeButton("Keep editing", null)
                .setPositiveButton("Discard") { _, _ -> closeEditor() }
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
        ui.action(parent, "Record Service", primary = true, icon = R.drawable.ic_maintenance) { attempt { form(repo, car, null) } }
        ui.action(parent, "Service History", icon = R.drawable.ic_history) { showHistory(car) }
    }

    fun render(parent: LinearLayout, store: Store): Boolean = with(activity) {
        val id = historyCarId ?: return@with false
        val car = store.cars().singleOrNull { it.id == id }
        val selectedId = detailId
        ui.pageHeader(parent, if (selectedId == null) "Service History" else "Service Record") { back(); refresh() }
        if (car == null) {
            ui.label(parent, "Vehicle unavailable.", color = ui.muted)
            return@with true
        }
        if (MULTI_VEHICLE_ENABLED || car.archived)
            ui.label(parent, car.details.label + if (car.archived) " · Archived" else "", 16f, ui.muted)
        if (selectedId == null) history(parent, store.services, car)
        else detail(parent, store.services, car, selectedId)
        true
    }

    private fun history(parent: LinearLayout, repo: ServiceRepository, car: Car): Unit = with(activity) {
        if (!car.archived) ui.action(parent, "Record Service", primary = true, icon = R.drawable.ic_maintenance) { attempt { form(repo, car, null) } }
        // Fetch only one screenful (+1 to know whether older records exist).
        var records = repo.history(car.id, offset, PAGE_SIZE + 1)
        if (records.isEmpty() && offset > 0) {
            offset = 0
            records = repo.history(car.id, offset, PAGE_SIZE + 1)
        }
        if (records.isEmpty()) ui.label(parent, "No service records yet.", color = ui.muted)
        for (record in records.take(PAGE_SIZE)) {
            val card = ui.card(parent)
            ui.label(card, "${displayDates.format(record.date)} · ${mileage(record.km)}", 18f, medium = true)
            record.workshop?.let { ui.label(card, it, 16f) }
            ui.label(card, safeTotal(record.items), 18f, medium = true)
            ui.label(card, "${countLabel(record.items.size, "item")} · ${countLabel(record.scheduleIds.size, "maintenance task")}", 14f, ui.muted)
            if (!record.editable) ui.label(card, "Protected record", 14f, ui.muted)
            ui.action(card, "View Service Record", icon = R.drawable.ic_forward) { detailId = record.id; fromHistory = true; refresh() }
        }
        if (offset > 0) ui.action(parent, "Newer records") { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
        if (records.size > PAGE_SIZE) ui.action(parent, "Older records") { offset += PAGE_SIZE; refresh() }
    }

    private fun detail(parent: LinearLayout, repo: ServiceRepository, car: Car, id: String): Unit = with(activity) {
        val record = repo.record(car.id, id)
        if (record == null) {
            ui.label(parent, "Service record unavailable.", color = ui.muted)
            return@with
        }
        val header = ui.card(parent)
        ui.label(header, displayDates.format(record.date), 22f, medium = true)
        ui.label(header, mileage(record.km), 18f)
        record.workshop?.let { ui.label(header, "Workshop: $it") }
        record.notes?.let { ui.label(header, it) }
        ui.label(header, safeTotal(record.items), 22f, medium = true)

        ui.label(parent, "Service Items", 20f, medium = true)
        if (record.items.isEmpty()) ui.label(parent, "No items recorded.", color = ui.muted)
        val purchases = if (record.items.any { it.priorExpenseId != null }) repo.priorPurchases(car.id).associateBy { it.id } else emptyMap()
        for (item in record.items) {
            val card = ui.card(parent)
            ui.label(card, item.name, 18f, medium = true)
            ui.label(card, item.category.label, 14f, ui.muted)
            val quantity = BigDecimal.valueOf(item.quantityMilli, 3).stripTrailingZeros().toPlainString()
            if (item.quantityMilli != 1000L) ui.label(card, "Quantity: $quantity · Unit price: ${item.unitPrice?.let { money(it) } ?: "Unknown"}", 15f)
            val subtotal = runCatching { item.subtotal()?.let { money(it) } ?: "Unknown" }.getOrDefault("Unavailable")
            ui.label(card, "Subtotal: $subtotal", 16f, medium = true)
            item.priorExpenseId?.let { id ->
                val purchase = purchases[id]
                ui.label(card, "Previously paid: ${purchase?.let { "${displayDates.format(it.date)} · ${it.description}" } ?: "Linked expense"}", 14f, ui.muted)
            }
        }
        val tasks = ui.card(parent)
        ui.label(tasks, "Completed maintenance", 20f, medium = true)
        val names = repo.scheduleNames(car.id)
        val completed = record.scheduleIds.map { names[it] ?: "Unavailable maintenance link" }.sorted()
        if (completed.isEmpty()) ui.label(tasks, "No maintenance linked.", color = ui.muted)
        else completed.forEach { ui.label(tasks, it) }

        if (record.editable && !car.archived) {
            ui.action(parent, "Edit Service", primary = true, icon = R.drawable.ic_edit) { attempt { form(repo, car, record) } }
            ui.action(parent, "Delete Service", icon = R.drawable.ic_delete) {
                confirm("Delete service?", "Remove this service, its items and linked completions? Maintenance schedules will be recalculated. Manual and shared odometer readings are kept.") {
                    repo.delete(car.id, record.id)
                    back()
                    refresh()
                }
            }
        } else ui.label(parent, if (car.archived) "Archived vehicle · Read only" else
            "Protected record · Additional or inconsistent historical data cannot be changed safely.", 14f, ui.muted)
    }

    fun recordNew(repo: ServiceRepository, car: Car) = activity.attempt { form(repo, car, null) }

    private fun form(repo: ServiceRepository, car: Car, record: ServiceRecord?) = with(activity) {
        val content = column()
        ui.label(content, if (record == null) "Record Service" else "Edit Service", 26f, medium = true)
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 18f, medium = true)
        val date = dateField(content, "Service date", record?.date ?: today())
        val km = field(content, "Actual odometer (km) *", record?.km?.toString(), true)
        ui.label(content, "Last recorded: ${mileage(car.km)}", 14f, ui.muted)
        val workshop = field(content, "Workshop (optional)", record?.workshop)
        val notes = field(content, "Notes (optional)", record?.notes)
        ui.label(content, "Service Items", 20f, medium = true)
        ui.label(content, "Add parts, labor or combined packages. Leave unknown prices blank.", 14f, ui.muted)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(rows)
        val fields = mutableListOf<ItemFields>()
        val purchases = repo.priorPurchases(car.id)
        val total = ui.label(content, "", 18f, medium = true)

        fun showTotal() {
            total.text = try { totalLabel(fields.map { it.read() }) }
            catch (_: Exception) { "Complete valid item details to calculate total." }
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = showTotal()
        }
        fun addItem(item: ServiceItem?) {
            val card = ui.card(rows)
            val name = field(card, "Description *", item?.name)
            ui.label(card, "Category", 14f, medium = true)
            val category = Spinner(this).apply {
                adapter = ArrayAdapter(this@ServiceScreen.activity, android.R.layout.simple_spinner_item,
                    editableCategories.map { it.label }).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                setSelection(item?.let { editableCategories.indexOf(it.category) } ?: 0)
                minimumHeight = ui.dp(48)
            }
            card.addView(category)
            val quantity = field(card, "Quantity *", item?.let {
                BigDecimal.valueOf(it.quantityMilli, 3).stripTrailingZeros().toPlainString()
            } ?: "1", true).apply {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            }
            val price = field(card, "Unit price (IDR, optional)", item?.unitPrice?.toString(), true)
            val purchase = if (purchases.isEmpty()) null else Spinner(this).apply {
                ui.label(card, "Previously paid part (optional)", 14f, medium = true)
                adapter = ArrayAdapter(this@ServiceScreen.activity, android.R.layout.simple_spinner_item,
                    listOf("Not linked") + purchases.map { "${displayDates.format(it.date)} · ${it.description} · ${money(it.amount)}" }).apply {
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
            ui.action(card, "Remove item", icon = R.drawable.ic_delete) { fields.remove(row); rows.removeView(card); showTotal() }
            showTotal()
        }
        ui.action(content, "Add item", icon = R.drawable.ic_add) { addItem(null) }
        record?.items?.forEach { addItem(it) }
        showTotal()

        ui.label(content, "Completed maintenance (optional)", 20f, medium = true)
        ui.label(content, "Recommendations use current schedule status. Select only work actually completed; none are selected automatically.", 14f, ui.muted)
        if (record?.scheduleIds.orEmpty().isNotEmpty()) {
            ui.label(content, "Unchecking a linked task removes that completion when saved.", 14f, ui.muted)
        }
        val options = repo.maintenanceOptions(car.id).filter {
            it.schedule.plan.enabled || it.schedule.id in record?.scheduleIds.orEmpty()
        }
        if (options.isEmpty()) ui.label(content, "No available schedules. You can still save the service.", 14f, ui.muted)
        val checks = options.associateWith { option ->
            CheckBox(this).apply {
                val recommendation = if (option.status.needsAttention) " · Recommended" else ""
                text = "${option.schedule.plan.name} · ${option.status.label}$recommendation"
                setTextColor(ui.primaryText)
                minimumHeight = ui.dp(48)
                isChecked = option.schedule.id in record?.scheduleIds.orEmpty()
                content.addView(this)
            }
        }
        val preview = ui.label(content, "", 14f, ui.muted)
        fun updatePreview() {
            val selected = checks.filterValues { it.isChecked }.keys
            preview.text = if (selected.isEmpty()) "No maintenance will be completed." else try {
                val serviceDate = readIsoDate(date) ?: error("Enter the service date.")
                validateHistoryDate(serviceDate, today())
                val actualKm = km.raw()?.toLongOrNull() ?: error("Enter the actual odometer reading.")
                require(actualKm in 0..999999999) { "Enter a valid odometer reading." }
                val intervals = selected.joinToString("\n") {
                    val plan = it.schedule.plan
                    val due = calculateMaintenanceDue(plan, today(), car.km, serviceDate, actualKm)
                    val next = listOfNotNull(due.originalDate?.let(displayDates::format), due.originalKm?.let { value -> "$value km" })
                        .joinToString(" · ")
                    "${plan.name}: $next" + if (!plan.enabled) " (disabled)" else ""
                }
                "Next regular intervals from this service:\n$intervals\nOlder completions may leave the current schedule unchanged."
            } catch (e: Exception) { e.message ?: "Enter valid service details." }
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
        ui.action(actions, "Cancel") { backEditor() }.layoutParams =
            LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = ui.dp(8) }
        val save = ui.action(actions, "Save Service", primary = true, icon = R.drawable.ic_save) {
            try {
                val rawKm = km.raw() ?: run {
                    km.error = "Enter the actual odometer reading."
                    km.requestFocus()
                    error("Enter the actual odometer reading.")
                }
                repo.save(car.id, readIsoDate(date) ?: error("Enter the service date."),
                    rawKm.toLongOrNull() ?: error("Enter a valid odometer reading."),
                    workshop.raw(), notes.raw(), fields.map { it.read() }, record?.id,
                    checks.filterValues { it.isChecked }.keys.map { it.schedule.id }.toSet())
                if (record == null && isOpen) offset = 0
                closeEditor()
            } catch (e: Exception) {
                Toast.makeText(this, e.message ?: "Could not save", Toast.LENGTH_LONG).show()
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
        private fun countLabel(count: Int, label: String) = "$count $label" + if (count == 1) "" else "s"
        private fun mileage(km: Long?) = km?.let { String.format(Locale.US, "%,d km", it) } ?: "Mileage unknown"
        private fun money(idr: Long) = String.format(Locale.US, "Rp%,d", idr)
        private fun totalLabel(items: List<ServiceItem>): String {
            val total = serviceTotal(items)
            if (items.any { it.priorExpenseId != null }) {
                val unknown = if (total.incomplete) " · Total unknown" else ""
                return "Service value: ${money(total.known)}$unknown\nPreviously paid: ${money(total.alreadyPaid)}\nNew expense: ${money(total.payable)}" +
                    if (total.incomplete) " (known subtotal)" else ""
            }
            return when {
                items.none { it.unitPrice != null } -> "Total unknown · No priced items"
                total.incomplete -> "Known subtotal: ${money(total.known)} · Total unknown"
                else -> "Total: ${money(total.known)}"
            }
        }
        private fun safeTotal(items: List<ServiceItem>) =
            runCatching { totalLabel(items) }.getOrDefault("Total unavailable")
    }
}

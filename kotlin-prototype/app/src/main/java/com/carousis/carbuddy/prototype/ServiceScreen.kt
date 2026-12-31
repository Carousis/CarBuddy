package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import java.math.BigDecimal
import java.util.Locale

internal class ServiceScreen(private val activity: MainActivity, private val refresh: () -> Unit) {
    private data class ItemFields(
        val name: EditText, val category: Spinner, val quantity: EditText, val price: EditText
    ) {
        fun read() = ServiceItem(name.raw().orEmpty(), ItemCategory.entries[category.selectedItemPosition],
            parseQuantity(quantity.raw().orEmpty()), price.raw()?.let {
                it.toLongOrNull() ?: error("Enter a valid whole IDR price.")
            })
    }

    fun actions(parent: LinearLayout, repo: ServiceRepository, car: Car) = with(activity) {
        ui.action(parent, "Record Service", primary = true) { attempt { form(repo, car, null) } }
        ui.action(parent, "Service records") { attempt { picker(repo, car) } }
    }

    private fun picker(repo: ServiceRepository, car: Car) = with(activity) {
        val records = repo.records(car.id)
        if (records.isEmpty()) {
            AlertDialog.Builder(this).setTitle("Service records").setMessage("No service records yet.")
                .setPositiveButton("OK", null).show()
            return@with
        }
        val labels = records.map {
            val summary = if (it.editable) totalLabel(serviceTotal(it.items)) else "Protected record"
            listOfNotNull(it.date, it.km?.let { km -> "$km km" } ?: "Mileage unknown", it.workshop,
                summary, if (it.scheduleIds.isNotEmpty()) "${it.scheduleIds.size} maintenance" else null)
                .joinToString(" · ")
        }
        AlertDialog.Builder(this).setTitle("Service records").setItems(labels.toTypedArray()) { _, index ->
            val record = records[index]
            attempt {
                if (record.editable) form(repo, car, record)
                else AlertDialog.Builder(this).setMessage("This record has additional or inconsistent links and cannot be changed safely.")
                    .setPositiveButton("OK", null).show()
            }
        }.setNegativeButton("Close", null).show()
    }

    fun open(repo: ServiceRepository, car: Car, id: String) = with(activity) {
        val record = repo.records(car.id).singleOrNull { it.id == id && it.editable }
            ?: error("This service record cannot be changed safely.")
        form(repo, car, record)
    }

    private fun form(repo: ServiceRepository, car: Car, record: ServiceRecord?) = with(activity) {
        val content = column()
        ui.label(content, car.details.label, 18f, medium = true)
        val date = dateField(content, "Service date", record?.date ?: today())
        val km = field(content, "Actual odometer (km) *", record?.km?.toString(), true)
        val workshop = field(content, "Workshop (optional)", record?.workshop)
        val notes = field(content, "Notes (optional)", record?.notes)
        ui.label(content, "Service Items", 20f, medium = true)
        ui.label(content, "Add parts, labor or combined packages. Leave unknown prices blank.", 14f, ui.muted)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(rows)
        val fields = mutableListOf<ItemFields>()
        val total = ui.label(content, "", 18f, medium = true)

        fun showTotal() {
            total.text = try { totalLabel(serviceTotal(fields.map { it.read() })) }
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
                    ItemCategory.entries.map { it.label }).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                setSelection(item?.category?.ordinal ?: 0)
                minimumHeight = ui.dp(48)
            }
            card.addView(category)
            val quantity = field(card, "Quantity *", item?.let {
                BigDecimal.valueOf(it.quantityMilli, 3).stripTrailingZeros().toPlainString()
            } ?: "1", true).apply {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            }
            val price = field(card, "Unit price (IDR, optional)", item?.unitPrice?.toString(), true)
            val row = ItemFields(name, category, quantity, price)
            fields.add(row)
            listOf(name, quantity, price).forEach { it.addTextChangedListener(watcher) }
            ui.action(card, "Remove item") { fields.remove(row); rows.removeView(card); showTotal() }
            showTotal()
        }
        button(content, "Add item") { addItem(null) }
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
                val serviceDate = date.raw() ?: error("Enter the service date.")
                validateHistoryDate(serviceDate, today())
                val actualKm = km.raw()?.toLongOrNull() ?: error("Enter the actual odometer reading.")
                require(actualKm in 0..999999999) { "Enter a valid odometer reading." }
                val intervals = selected.joinToString("\n") {
                    val plan = it.schedule.plan
                    val due = calculateMaintenanceDue(plan, today(), car.km, serviceDate, actualKm)
                    val next = listOfNotNull(due.originalDate, due.originalKm?.let { value -> "$value km" })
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
        saveForm(if (record == null) "Record Service" else "Edit Service", content, positive = "Save Service") {
            val rawKm = km.raw() ?: run {
                km.error = "Enter the actual odometer reading."
                error("Enter the actual odometer reading.")
            }
            repo.save(car.id, date.raw() ?: error("Enter the service date."),
                rawKm.toLongOrNull() ?: error("Enter a valid odometer reading."),
                workshop.raw(), notes.raw(), fields.map { it.read() }, record?.id,
                checks.filterValues { it.isChecked }.keys.map { it.schedule.id }.toSet())
            refresh()
        }
        Unit
    }

    companion object {
        private fun EditText.raw() = text.toString().trim().ifEmpty { null }
        private fun totalLabel(total: ServiceTotal): String {
            val amount = String.format(Locale.US, "Rp%,d", total.known)
            return if (total.incomplete) "Known subtotal: $amount · Total unknown" else "Total: $amount"
        }
    }
}

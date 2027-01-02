package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.Toast
import java.util.Locale

internal class ExpenseScreen(private val activity: MainActivity, private val refresh: () -> Unit) {
    private data class Editor(val root: LinearLayout, val content: LinearLayout, val initial: List<Any>)
    private var editor: Editor? = null
    private var discardDialog: AlertDialog? = null
    private var carId: String? = null
    private var focusedRecord: String? = null
    private var offset = 0
    val isOpen get() = carId != null
    val isEditing get() = editor != null

    fun showHistory(car: Car) {
        carId = car.id
        focusedRecord = null
        offset = 0
        refresh()
    }

    fun saveState(state: Bundle) {
        state.putString("expenseCarId", carId)
        state.putString("expenseFocusedRecord", focusedRecord)
        state.putInt("expenseOffset", offset)
    }

    fun restoreState(state: Bundle?) {
        carId = state?.getString("expenseCarId")
        focusedRecord = state?.getString("expenseFocusedRecord")
        offset = state?.getInt("expenseOffset", 0)?.coerceAtLeast(0) ?: 0
    }

    fun showRecord(car: Car, id: String) {
        carId = car.id
        focusedRecord = id
        offset = 0
        refresh()
    }

    fun clear() {
        carId = null
        focusedRecord = null
        offset = 0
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
        ui.pageHeader(parent, "Manual Expenses") { back(); refresh() }
        val car = store.cars().firstOrNull { it.id == carId }
        if (car == null) {
            ui.label(parent, "Vehicle unavailable.", color = ui.muted)
            return@with
        }
        val repo = store.expenses
        if (MULTI_VEHICLE_ENABLED || car.archived)
            ui.label(parent, car.details.label + if (car.archived) " · Archived" else "", 16f, ui.muted)
        if (!car.archived && focusedRecord == null) ui.action(parent, "Add Expense", primary = true, icon = R.drawable.ic_add) { attempt { form(repo, car, null) } }
        var records = if (focusedRecord != null) listOfNotNull(repo.record(car.id, focusedRecord!!))
            else repo.history(car.id, offset, PAGE_SIZE + 1)
        if (offset > 0 && records.isEmpty()) {
            offset = 0
            records = repo.history(car.id, offset, PAGE_SIZE + 1)
        }
        if (records.isEmpty()) ui.label(parent, "No manual expenses yet.", color = ui.muted)
        for (record in records.take(PAGE_SIZE)) {
            val card = ui.card(parent)
            val title = record.description
            val editRecord: () -> Unit = { attempt { form(repo, car, record) } }
            val deleteRecord: () -> Unit = {
                confirm("Delete expense?", "Remove this manual expense?") {
                    repo.delete(car.id, record.id)
                    if (focusedRecord != null) clear()
                    refresh()
                }
            }
            if (!car.archived && focusedRecord == null)
                ui.recordHeader(card, title, "Edit Expense" to editRecord, "Delete Expense" to deleteRecord)
            else ui.recordHeader(card, title)
            ui.label(card, "${displayDates.format(record.date)} · ${record.category}", 14f, ui.muted)
            ui.label(card, String.format(Locale.US, "Rp%,d", record.amount), 22f, medium = true)
            record.notes?.let { ui.label(card, it) }
            if (!car.archived && focusedRecord != null) {
                ui.action(card, "Edit Expense", icon = R.drawable.ic_edit, onClick = editRecord)
                ui.action(card, "Delete Expense", icon = R.drawable.ic_delete, onClick = deleteRecord)
            }
        }
        if (offset > 0) ui.action(parent, "Newer records") { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
        if (records.size > PAGE_SIZE) ui.action(parent, "Older records") { offset += PAGE_SIZE; refresh() }
    }

    fun recordNew(repo: ExpenseRepository, car: Car) = activity.attempt { form(repo, car, null) }

    private fun form(repo: ExpenseRepository, car: Car, record: ManualExpense?): Unit = with(activity) {
        val content = column()
        ui.label(content, if (record == null) "Add Expense" else "Edit Expense", 26f, medium = true)
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 18f, medium = true)
        val date = dateField(content, "Expense date", record?.date ?: today())
        val category = field(content, "Category *", record?.category)
        ui.action(content, "Choose category", icon = R.drawable.ic_filter) {
            val names = repo.categories()
            AlertDialog.Builder(this).setTitle("Choose category").setItems(names.toTypedArray()) { _, index ->
                category.setText(names[index])
            }.show()
        }
        ui.label(content, "Type a new category to save it for later use.", 14f, ui.muted)
        val description = field(content, "Description *", record?.description)
        val amount = field(content, "Amount (IDR) *", record?.amount?.toString(), true)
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
        val save = ui.action(actions, "Save Expense", primary = true, icon = R.drawable.ic_save) {
            if (!isEditing) return@action
            try {
                repo.save(car.id, readIsoDate(date) ?: error("Enter the expense date."), category.text.toString(),
                    description.text.toString(), amount.text.toString().trim().toLongOrNull()
                        ?: error("Enter a valid amount in whole IDR."), notes.text.toString(), record?.id)
                if (record == null) offset = 0
                closeEditor()
            } catch (e: Exception) {
                Toast.makeText(this, e.message ?: "Could not save expense", Toast.LENGTH_LONG).show()
            }
        }
        save.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        editor = Editor(root, content, formValues(content))
        showServiceEditor(root, content)
        root.requestFocus()
    }

    companion object { private const val PAGE_SIZE = 20 }
}

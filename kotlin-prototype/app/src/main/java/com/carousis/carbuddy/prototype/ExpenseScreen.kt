package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.Toast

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
            discardDialog = AlertDialog.Builder(activity).setTitle(activity.getString(R.string.text_discard_changes_d3f0b))
                .setMessage(activity.getString(R.string.text_your_unsaved_changes_will_be_lost_239d1))
                .setNegativeButton(activity.getString(R.string.text_keep_editing_d4d9e), null)
                .setPositiveButton(activity.getString(R.string.text_discard_36fff)) { _, _ -> closeEditor() }.show()
        }
        return true
    }

    fun render(parent: LinearLayout, store: Store): Unit = with(activity) {
        ui.pageHeader(parent, activity.getString(R.string.text_manual_expenses_beb82)) { back(); refresh() }
        val car = store.cars().firstOrNull { it.id == carId }
        if (car == null) {
            ui.label(parent, activity.getString(R.string.text_vehicle_unavailable_3513d), color = ui.muted)
            return@with
        }
        val repo = store.expenses
        if (MULTI_VEHICLE_ENABLED || car.archived)
            ui.label(parent, car.details.label + if (car.archived) activity.getString(R.string.text_archived_d6086) else "", 16f, ui.muted)
        if (!car.archived && focusedRecord == null) ui.action(parent, activity.getString(R.string.text_add_expense_f53d1), primary = true, icon = R.drawable.ic_add) { attempt { form(repo, car, null) } }
        var records = if (focusedRecord != null) listOfNotNull(repo.record(car.id, focusedRecord!!))
            else repo.history(car.id, offset, PAGE_SIZE + 1)
        if (offset > 0 && records.isEmpty()) {
            offset = 0
            records = repo.history(car.id, offset, PAGE_SIZE + 1)
        }
        if (records.isEmpty()) ui.label(parent, activity.getString(R.string.text_no_manual_expenses_yet_2a4f3), color = ui.muted)
        for (record in records.take(PAGE_SIZE)) {
            val card = ui.card(parent)
            val title = record.description
            val editRecord: () -> Unit = { attempt { form(repo, car, record) } }
            val deleteRecord: () -> Unit = {
                confirm(activity.getString(R.string.text_delete_expense_6c0a3), activity.getString(R.string.text_remove_this_manual_expense_edcbd)) {
                    repo.delete(car.id, record.id)
                    if (focusedRecord != null) clear()
                    refresh()
                }
            }
            if (!car.archived && focusedRecord == null)
                ui.recordHeader(card, title, activity.getString(R.string.text_edit_expense_2e469) to editRecord, activity.getString(R.string.text_delete_expense_18164) to deleteRecord)
            else ui.recordHeader(card, title)
            ui.label(card, "${displayDates.format(record.date)} · ${localText.category(record.category)}", 14f, ui.muted)
            ui.label(card, displayCurrency.format(record.amount), 22f, medium = true)
            record.notes?.let { ui.label(card, it) }
            if (!car.archived && focusedRecord != null) {
                ui.action(card, activity.getString(R.string.text_edit_expense_2e469), icon = R.drawable.ic_edit, onClick = editRecord)
                ui.action(card, activity.getString(R.string.text_delete_expense_18164), icon = R.drawable.ic_delete, onClick = deleteRecord)
            }
        }
        if (offset > 0) ui.action(parent, activity.getString(R.string.text_newer_records_91f09)) { offset = (offset - PAGE_SIZE).coerceAtLeast(0); refresh() }
        if (records.size > PAGE_SIZE) ui.action(parent, activity.getString(R.string.text_older_records_72fb4)) { offset += PAGE_SIZE; refresh() }
    }

    fun recordNew(repo: ExpenseRepository, car: Car) = activity.attempt { form(repo, car, null) }

    private fun form(repo: ExpenseRepository, car: Car, record: ManualExpense?): Unit = with(activity) {
        val content = column()
        ui.label(content, if (record == null) activity.getString(R.string.text_add_expense_f53d1) else activity.getString(R.string.text_edit_expense_2e469), 26f, medium = true)
        if (MULTI_VEHICLE_ENABLED) ui.label(content, car.details.label, 18f, medium = true)
        val date = dateField(content, activity.getString(R.string.text_expense_date_cb2b1), record?.date ?: today())
        var chosenCanonical = record?.category
        var chosenDisplay = chosenCanonical?.let(localText::category)
        ui.label(content, activity.getString(R.string.text_category_b1e97), 14f, medium = true)
        val categoryRow = ui.row(content).apply { gravity = android.view.Gravity.CENTER_VERTICAL }
        val names = repo.categories()
        val category = android.widget.EditText(this).apply {
            minimumHeight = ui.dp(48)
            setTextColor(ui.primaryText)
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            setText(chosenDisplay.orEmpty())
        }
        categoryRow.addView(category, LinearLayout.LayoutParams(0, -2, 1f))
        ui.iconAction(categoryRow, activity.getString(R.string.text_choose_category_a23ef), R.drawable.ic_expand) {
            // Full list, even when the editable field already contains a category.
            AlertDialog.Builder(this).setTitle(activity.getString(R.string.text_choose_category_a23ef))
                .setItems(names.map(localText::category).toTypedArray()) { _, index ->
                    chosenCanonical = names[index]
                    chosenDisplay = localText.category(names[index])
                    category.setText(chosenDisplay)
                }.show()
        }
        ui.label(content, activity.getString(R.string.text_type_a_new_category_to_save_it_for_later_u_8f677), 14f, ui.muted)
        val description = field(content, activity.getString(R.string.text_description_b5bba), record?.description)
        val amount = field(content, activity.getString(R.string.text_amount_arg_388ac, displayCurrency.code), record?.amount?.toString(), true)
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
        val save = ui.action(actions, activity.getString(R.string.text_save_expense_b89a5), primary = true, icon = R.drawable.ic_save) {
            if (!isEditing) return@action
            try {
                repo.save(car.id, readIsoDate(date) ?: error(activity.getString(R.string.text_enter_the_expense_date_72393)), category.text.toString().let { if (it == chosenDisplay) chosenCanonical ?: it else it },
                    description.text.toString(), amount.text.toString().trim().toLongOrNull()
                        ?: error(activity.getString(R.string.text_enter_a_valid_whole_amount_17ec1)), notes.text.toString(), record?.id)
                if (record == null) offset = 0
                closeEditor()
            } catch (e: Exception) {
                Toast.makeText(this, activity.localizedError(e) ?: activity.getString(R.string.text_could_not_save_expense_46b09), Toast.LENGTH_LONG).show()
            }
        }
        save.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        editor = Editor(root, content, formValues(content))
        showServiceEditor(root, content)
        root.requestFocus()
    }

    companion object { private const val PAGE_SIZE = 20 }
}

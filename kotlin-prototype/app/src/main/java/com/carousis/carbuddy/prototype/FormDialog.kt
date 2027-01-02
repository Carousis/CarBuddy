package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.content.DialogInterface
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner

// Compare the actual editable values, not focus events or initialization callbacks.
internal fun formValues(view: View): List<Any> = when (view) {
    is EditText -> listOf(view.text.toString())
    is CheckBox -> listOf(view.isChecked)
    is Spinner -> listOf(view.selectedItemPosition)
    is ViewGroup -> (0 until view.childCount).flatMap { formValues(view.getChildAt(it)) }
    else -> emptyList()
}

// Back and Cancel share one guard. Programmatic dismissal after save or Activity
// destruction deliberately bypasses it; this is not process-death draft storage.
internal class FormDialog(
    private val activity: MainActivity,
    title: String,
    form: View,
    positive: String,
    private val dirty: () -> Boolean
) : AlertDialog(activity) {
    private var discardDialog: AlertDialog? = null

    init {
        setTitle(title)
        setView(activity.scroll(form))
        setButton(BUTTON_NEGATIVE, activity.getString(R.string.text_cancel_77dfd), null as DialogInterface.OnClickListener?)
        setButton(BUTTON_POSITIVE, positive, null as DialogInterface.OnClickListener?)
        setCanceledOnTouchOutside(false)
    }

    override fun cancel() {
        if (!dirty()) {
            super.cancel()
            return
        }
        if (discardDialog?.isShowing == true) return
        discardDialog = AlertDialog.Builder(activity).setTitle(activity.getString(R.string.text_discard_changes_d3f0b))
            .setMessage(activity.getString(R.string.text_your_unsaved_changes_will_be_lost_239d1))
            .setNegativeButton(activity.getString(R.string.text_keep_editing_d4d9e), null)
            .setPositiveButton(activity.getString(R.string.text_discard_36fff)) { _, _ -> dismiss() }
            .show()
    }

    override fun dismiss() {
        discardDialog?.dismiss()
        discardDialog = null
        super.dismiss()
    }
}

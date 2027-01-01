package com.carousis.carbuddy.prototype

import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ExpenseReportScreenTest {
    @Test fun manualFormAndReportDrillDownReflectEditedSource() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use {
                it.addCar(VehicleDetails("A", "One", 2004), 100, today())
                it.activeId()!!
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun viewsNow() = views(activity.window.decorView)
                fun click(text: String) {
                    viewsNow().filterIsInstance<Button>().first { it.text.toString() == text && it.isEnabled }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                fun hasText(text: String) = viewsNow().filterIsInstance<TextView>().any { it.text.toString() == text }
                click("Expenses")
                click("Manual Expenses")
                assertFalse(hasText("A One"))
                click("Add Expense")
                assertFalse(hasText("A One"))
                val fields = viewsNow().filterIsInstance<EditText>().toList()
                assertEquals(today(), fields[0].text.toString())
                fields[1].setText("Parking")
                fields[2].setText("Mall parking")
                fields[3].setText("5000")
                click("Save Expense")
                assertTrue(hasText("Mall parking"))
                Store(context).use {
                    assertEquals(5000L, it.expenses.history(id).single().amount)
                    assertEquals(100L, it.cars().single().km!!)
                }
                click("Back")
                click("All Expenses")
                assertFalse(viewsNow().filterIsInstance<TextView>().any { it.text.toString().contains("A One") })
                assertTrue(hasText("Rp5,000"))
                click("Open record")
                assertFalse(hasText("A One"))
                click("Edit Expense")
                assertFalse(hasText("A One"))
                viewsNow().filterIsInstance<EditText>().toList()[3].setText("6000")
                click("Save Expense")
                click("Back")
                assertTrue(hasText("Rp6,000"))
                click("View statistics")
                assertTrue(hasText("Expense breakdown"))
                click("Back")
                click("Home")
                assertTrue(hasText("Rp6,000"))
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }
}

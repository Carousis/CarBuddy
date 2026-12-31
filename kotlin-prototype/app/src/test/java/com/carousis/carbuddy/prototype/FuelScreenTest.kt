package com.carousis.carbuddy.prototype

import android.app.AlertDialog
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
import org.robolectric.shadows.ShadowAlertDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class FuelScreenTest {
    @Test fun fullPageFormActualMileagePriceAndDirtyDiscard() {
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
                fun root() = activity.window.decorView
                fun click(text: String) {
                    views(root()).filterIsInstance<Button>().first { it.text.toString() == text }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                click("Expenses")
                click("Fuel Log")
                click("Record Fuel")
                assertFalse(views(root()).filterIsInstance<Button>().any { it.text.toString() == "Expenses" })
                val fields = views(root()).filterIsInstance<EditText>().toList()
                assertEquals(today(), fields[0].text.toString())
                assertEquals("", fields[1].text.toString())
                fields[2].setText("Pertalite")
                fields[3].setText("20")
                fields[4].setText("200000")
                assertTrue(views(root()).filterIsInstance<TextView>().any { it.text.toString() == "Price per liter: Rp10,000/L" })
                click("Save Fuel")
                Store(context).use { assertTrue(it.fuel.history(id).isEmpty()) }
                fields[1].setText("120")
                click("Cancel")
                ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                assertEquals("120", fields[1].text.toString())
                click("Save Fuel")
                Store(context).use {
                    assertEquals(120L, it.fuel.history(id).single().km)
                    assertEquals(120L, it.cars().single().km!!)
                }
                assertTrue(views(root()).filterIsInstance<Button>().any { it.text.toString() == "Edit Fuel" })
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }
}

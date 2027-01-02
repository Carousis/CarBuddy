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
                    views(root()).first { (it is Button && it.text.toString() == text) || (it.isClickable && (it.contentDescription == text || it.contentDescription?.toString()?.startsWith(text + ": ") == true)) }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                click("Expenses")
                click("Fuel Log")
                assertFalse(views(root()).filterIsInstance<TextView>().any { it.text.toString() == "A One" })
                click("Record Fuel")
                assertFalse(views(root()).filterIsInstance<TextView>().any { it.text.toString() == "A One" })
                assertFalse(views(root()).filterIsInstance<Button>().any { it.text.toString() == "Expenses" })
                val fields = views(root()).filterIsInstance<EditText>().toList()
                assertEquals(DateDisplayFormat.DEFAULT.format(today()), fields[0].text.toString())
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
                fun assertRecordIcons() {
                    val icons = views(root()).filterIsInstance<android.widget.ImageButton>().toList()
                    val edit = icons.single { it.contentDescription == "Edit Fuel" }
                    val delete = icons.single { it.contentDescription == "Delete Fuel" }
                    assertSame(edit.parent, delete.parent)
                    assertFalse(icons.any { it.contentDescription == "Record options" })
                    assertFalse(views(root()).filterIsInstance<Button>().any { it.text in listOf("Edit Fuel", "Delete Fuel") })
                }
                assertRecordIcons()
                click("Back")
                click("All Expenses")
                click("Open record")
                assertFalse(views(root()).filterIsInstance<TextView>().any { it.text.toString() == "A One" })
                assertRecordIcons()
                click("Delete Fuel")
                ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                shadowOf(Looper.getMainLooper()).idle()
                Store(context).use { assertEquals(1, it.fuel.history(id).size) }
                click("Edit Fuel")
                assertFalse(views(root()).filterIsInstance<TextView>().any { it.text.toString() == "A One" })
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    @Test fun resetConfirmationPreservesPurchasesAndShowsInsufficientData() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        val prefs = context.getSharedPreferences("fuel_estimation", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        try {
            val car = Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 100, today())
                val id = store.activeId()!!
                store.fuel.save(id, today(), 100, "Gas", 10000, 100000, null, filledFull = true)
                store.fuel.save(id, today(), 200, "Gas", 10000, 100000, null, filledFull = true)
                id
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val root = controller.get().window.decorView
                fun click(label: String) {
                    views(root).filterIsInstance<Button>().first { it.text.toString() == label }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                fun has(label: String) = views(root).filterIsInstance<TextView>().any { it.text.toString() == label }
                click("Expenses")
                click("Fuel Log")
                assertTrue(has("Long-term: 10.00 km/L"))
                assertTrue(has("Confidence: Low"))
                assertFalse(has("Method: Full-to-full"))
                click("Estimation details")
                assertTrue(has("Method: Full-to-full"))
                click("Reset Fuel Estimation")
                ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                assertTrue(has("Long-term: 10.00 km/L"))
                click("Reset Fuel Estimation")
                ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                shadowOf(Looper.getMainLooper()).idle()
                assertTrue(has("Collecting data"))
                assertEquals(1, views(root).filterIsInstance<TextView>().count { it.text.toString() == "Collecting data" })
                assertFalse(has("Confidence: Collecting data"))
                assertTrue(has("Spending: Rp200,000"))
                Store(context).use { store ->
                    assertEquals(2, store.fuel.history(car).size)
                    assertNull(store.fuel.currentEstimate(car).kmPerLiter)
                    assertEquals(200L, store.cars().single().km!!)
                }
            } finally { controller.pause().stop().destroy() }
        } finally {
            prefs.edit().clear().commit()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun indonesianImperialFuelFormSavesEnteredValues() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        val regional = RegionalPreferences(context)
        regional.setLanguage("id")
        regional.setDistance(DistanceUnit.MI)
        regional.setVolume(VolumeUnit.UK_GALLON)
        try {
            val car = Store(context).use {
                it.addCar(VehicleDetails("A", "One", 2004), 100, today())
                it.activeId()!!
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun click(label: Int) {
                    val text = activity.getString(label)
                    views(activity.window.decorView).first {
                        (it is Button && it.text.toString() == text) ||
                            (it.isClickable && (it.contentDescription == text || it.contentDescription?.toString()?.startsWith(text + ": ") == true))
                    }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                click(R.string.text_settings_c7f73)
                val settingsLabels = views(activity.window.decorView).filterIsInstance<TextView>().map { it.text.toString() }.toList()
                assertTrue(settingsLabels.contains(activity.getString(R.string.unit_distance) + ": mi"))
                assertTrue(settingsLabels.contains(activity.getString(R.string.unit_volume) + ": UK gal"))
                assertFalse(settingsLabels.any { it.startsWith("Efisiensi BBM:") || it.startsWith("Fuel efficiency:") })
                click(R.string.text_expenses_8d437)
                click(R.string.text_fuel_log_b42ab)
                click(R.string.text_record_fuel_5f1a8)
                val fields = views(activity.window.decorView).filterIsInstance<EditText>().toList()
                fields[1].setText("125")
                fields[2].setText("Pertalite")
                fields[3].setText("20,001")
                fields[4].setText("200000")
                assertTrue(views(activity.window.decorView).filterIsInstance<TextView>().any {
                    it.text.toString() == activity.getString(R.string.text_price_per_arg_arg_arg_ac495, "UK gal", "Rp10.000", "UK gal")
                })
                click(R.string.text_save_fuel_577d8)
                Store(context).use {
                    val fuel = it.fuel.history(car).single()
                    assertEquals(125L, fuel.km)
                    assertEquals(20001L, fuel.volumeMl)
                    assertEquals(200000L, fuel.totalPrice)
                    assertEquals("Pertalite", fuel.type)
                }
            } finally { controller.pause().stop().destroy() }
        } finally {
            context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }
}

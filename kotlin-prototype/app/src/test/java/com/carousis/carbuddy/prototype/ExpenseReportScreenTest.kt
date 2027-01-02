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
                    viewsNow().first { it.isEnabled && ((it is Button && it.text.toString() == text) || (it.isClickable && (it.contentDescription == text || it.contentDescription?.toString()?.startsWith(text + ": ") == true))) }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                fun hasText(text: String) = viewsNow().filterIsInstance<TextView>().any { it.text.toString() == text }
                click("Expenses")
                click("Manual Expenses")
                assertFalse(hasText("A One"))
                click("Add Expense")
                assertFalse(hasText("A One"))
                val fields = viewsNow().filterIsInstance<EditText>().toList()
                assertEquals(DateDisplayFormat.DEFAULT.format(today()), fields[0].text.toString())
                val parkingIndex = Store(context).use { it.expenses.categories().indexOf("Parking") }
                assertTrue(parkingIndex >= 0)
                click("Choose category")
                val list = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().listView
                assertTrue(list.performItemClick(null, parkingIndex, list.adapter.getItemId(parkingIndex)))
                shadowOf(Looper.getMainLooper()).idle()
                assertEquals("Parking", fields[1].text.toString())
                fields[2].setText("Mall parking")
                fields[3].setText("5000")
                click("Save Expense")
                assertTrue(hasText("Mall parking"))
                fun assertRecordIcons() {
                    val icons = viewsNow().filterIsInstance<android.widget.ImageButton>().toList()
                    assertSame(icons.single { it.contentDescription == "Edit Expense" }.parent,
                        icons.single { it.contentDescription == "Delete Expense" }.parent)
                    assertFalse(icons.any { it.contentDescription == "Record options" })
                    assertFalse(viewsNow().filterIsInstance<Button>().any { it.text in listOf("Edit Expense", "Delete Expense") })
                }
                assertRecordIcons()
                Store(context).use {
                    assertEquals("Parking", it.expenses.history(id).single().category)
                    assertEquals(5000L, it.expenses.history(id).single().amount)
                    assertEquals(100L, it.cars().single().km!!)
                }
                click("Back")
                click("All Expenses")
                assertFalse(viewsNow().filterIsInstance<TextView>().any { it.text.toString().contains("A One") })
                assertTrue(hasText("Rp5,000"))
                click("Open record")
                assertFalse(hasText("A One"))
                assertRecordIcons()
                click("Delete Expense")
                org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().getButton(android.app.AlertDialog.BUTTON_NEGATIVE).performClick()
                shadowOf(Looper.getMainLooper()).idle()
                Store(context).use { assertEquals(1, it.expenses.history(id).size) }
                click("Edit Expense")
                assertFalse(hasText("A One"))
                val editFields = viewsNow().filterIsInstance<EditText>().toList()
                editFields[1].setText("Custom parking")
                editFields[3].setText("6000")
                click("Save Expense")
                Store(context).use { assertEquals("Custom parking", it.expenses.history(id).single().category) }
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

    @Test fun displayCurrencySelectionPreservesAmountsAndPersists() {
        val context: Context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("regional", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use {
                it.addCar(VehicleDetails("A", "One", 2004), 100, today())
                it.activeId()!!.also { car -> it.expenses.save(car, today(), "Parking", "Test", 10000, null) }
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun click(text: String) {
                    views(activity.window.decorView).first { it.isEnabled &&
                        ((it is Button && it.text.toString() == text) ||
                            (it.isClickable && (it.contentDescription == text || it.contentDescription?.toString()?.startsWith(text + ": ") == true))) }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                click("Settings")
                click("Currency: IDR")
                val list = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().listView
                val usd = (0 until list.adapter.count).first { list.adapter.getItem(it).toString() == "USD" }
                assertTrue(list.performItemClick(null, usd, list.adapter.getItemId(usd)))
                shadowOf(Looper.getMainLooper()).idle()
                click("Home")
                assertTrue(views(activity.window.decorView).filterIsInstance<TextView>()
                    .any { it.text.toString() == "\$10,000.00" })
                Store(context).use { assertEquals(10000L, it.expenses.history(id).single().amount) }
                assertEquals("USD", RegionalPreferences(context).currency().code)
            } finally { controller.pause().stop().destroy() }
        } finally {
            prefs.edit().clear().commit()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun datePreferenceChangesInputAndPreservesIsoHistory() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use {
                it.addCar(VehicleDetails("A", "One", 2004), 100, "2024-01-01")
                it.activeId()!!
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun click(label: String) {
                    views(activity.window.decorView).first { it.isEnabled &&
                        ((it is Button && it.text.toString() == label) ||
                            (it.isClickable && (it.contentDescription == label || it.contentDescription?.toString()?.startsWith(label + ": ") == true))) }.performClick()
                    shadowOf(Looper.getMainLooper()).idle()
                }
                click("Settings")
                click("Date format: dd/MM/yyyy")
                val dialog = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()
                val list = dialog.listView
                assertTrue(list.performItemClick(null, 1, list.adapter.getItemId(1)))
                shadowOf(Looper.getMainLooper()).idle()
                click("Expenses")
                click("Manual Expenses")
                click("Add Expense")
                val fields = views(activity.window.decorView).filterIsInstance<EditText>().toList()
                assertEquals(DateDisplayFormat.MDY.format(today()), fields[0].text.toString())
                fields[0].setText("02/01/2024")
                fields[1].setText("Parking")
                fields[2].setText("Date test")
                fields[3].setText("5000")
                click("Save Expense")
                Store(context).use {
                    assertEquals(DateDisplayFormat.MDY, it.dateDisplayFormat())
                    assertEquals("2024-02-01", it.expenses.history(id).single().date)
                }
                assertTrue(views(activity.window.decorView).filterIsInstance<TextView>()
                    .any { it.text.toString() == "02/01/2024 · Parking" })
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    @Test
    @Config(qualifiers = "w1024dp-h600dp-land")
    fun serviceFallbackLocalizesWithoutTranslatingWorkshopNames() {
        val context: Context = RuntimeEnvironment.getApplication()
        val prefs = RegionalPreferences(context)
        context.deleteDatabase("carbuddy.sqlite")
        try {
            Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 100, today())
                val car = store.activeId()!!
                val items = listOf(ServiceItem("Oil", ItemCategory.PART, 1000, 50000))
                store.services.save(car, today(), 100, null, null, items)
                store.services.save(car, today(), 100, "Service record", null, items)
                store.services.save(car, today(), 100, "Custom Workshop", null, items)
            }
            for (language in listOf("id", "en")) {
                prefs.setLanguage(language)
                val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
                try {
                    val activity = controller.get()
                    fun click(resource: Int) {
                        val label = activity.getString(resource)
                        views(activity.window.decorView).first {
                            it.isEnabled && ((it is Button && it.text.toString() == label) ||
                                (it.isClickable && (it.contentDescription == label || it.contentDescription?.toString()?.startsWith(label + ": ") == true)))
                        }.performClick()
                        shadowOf(Looper.getMainLooper()).idle()
                    }
                    fun assertLabels() {
                        val labels = views(activity.window.decorView).filterIsInstance<TextView>().map { it.text.toString() }.toList()
                        assertEquals(if (language == "id") 1 else 2, labels.count { it == "Service record" })
                        assertEquals(if (language == "id") 1 else 0, labels.count { it == "Catatan Servis" })
                        assertTrue(labels.contains("Custom Workshop"))
                    }
                    click(R.string.text_expenses_8d437)
                    assertLabels()
                    click(R.string.text_all_expenses_bd8b6)
                    assertLabels()
                } finally { controller.pause().stop().destroy() }
            }
            Store(context).use { store ->
                val records = store.services.records(store.activeId()!!)
                assertEquals(setOf(null, "Service record", "Custom Workshop"), records.map { it.workshop }.toSet())
            }
        } finally {
            context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun dashboardShortcutsAndPeriodFiltersKeepTheirOriginalTargets() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 100, "2020-01-01")
                store.activeId()!!.also { car ->
                    store.expenses.save(car, today(), "Parking", "Current parking", 5000, null)
                    store.expenses.save(car, "2020-01-01", "Parking", "Old parking", 3000, null)
                }
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun current() = views(activity.window.decorView)
                fun click(text: String) {
                    assertTrue(current().first { it.isEnabled && ((it is Button && it.text.toString() == text) ||
                        (it.isClickable && it.contentDescription == text)) }.performClick())
                    shadowOf(Looper.getMainLooper()).idle()
                }
                fun has(text: String) = current().filterIsInstance<TextView>().any { it.text.toString() == text }
                click("Expenses")
                assertTrue(has("Rp5,000"))
                click("Period: This month")
                val list = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().listView
                val all = FuelPeriod.entries.indexOf(FuelPeriod.ALL)
                assertTrue(list.performItemClick(null, all, list.adapter.getItemId(all)))
                shadowOf(Looper.getMainLooper()).idle()
                assertTrue(has("Rp8,000"))
                click("All Expenses")
                assertTrue(has("Current parking"))
                assertTrue(has("Old parking"))
                click("Back")
                click("Fuel Log")
                assertTrue(has("Fuel Log"))
                click("Back")
                click("Manual Expenses")
                assertTrue(has("Current parking"))
                click("Back")
                click("Add Expense")
                assertTrue(has("Add Expense"))
                click("Cancel")
                Store(context).use { assertEquals(2, it.expenses.history(id).size) }
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }
}

package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.LinearLayout
import android.widget.ImageView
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
@Config(sdk = [28], qualifiers = "w1024dp-h600dp-land")
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class PersonalDashboardTest {
    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }

    @Test fun createProfileThenUseNonScrollingHomeAndExpenseCharts() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            val activity = controller.get()
            fun content() = activity.findViewById<View>(android.R.id.content)
            fun click(label: String) {
                views(content()).filterIsInstance<Button>().first { it.text.toString() == label && it.isEnabled }.performClick()
                shadowOf(Looper.getMainLooper()).idle()
            }
            assertFalse(MULTI_VEHICLE_ENABLED)
            click("Create Car Profile")
            val dialog = ShadowAlertDialog.getLatestAlertDialog() as AlertDialog
            val fields = views(dialog.window!!.decorView).filterIsInstance<EditText>().toList()
            fields[0].setText("Suzuki")
            fields[1].setText("Aerio")
            fields[2].setText("2004")
            fields[3].setText("185000")
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
            shadowOf(Looper.getMainLooper()).idle()
            assertFalse(views(content()).any { it is ScrollView })
            assertTrue(views(content()).filterIsInstance<TextView>().any { it.text.toString() == "Suzuki Aerio" })
            assertTrue(views(content()).filterIsInstance<Button>().none { it.text.toString() == "Garage" })
            val brandIcon = views(content()).filterIsInstance<ImageView>()
                .single { it.contentDescription == "CarBuddy" }
            assertNotNull(brandIcon.drawable)
            val wordmark = (brandIcon.parent as LinearLayout).getChildAt(1) as ImageView
            assertNotNull(wordmark.drawable)
            assertNull(wordmark.colorFilter)
            assertNull(wordmark.imageTintList)
            assertEquals(ImageView.ScaleType.FIT_START, wordmark.scaleType)
            assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, wordmark.importantForAccessibility)
            assertEquals(brandIcon.layoutParams.height, wordmark.layoutParams.height)
            Store(context).use { store ->
                val id = store.activeId()!!
                store.expenses.save(id, today(), "Parking", "Test parking", 5000, null)
            }
            click("Expenses")
            assertEquals(2, views(content()).filterIsInstance<DashboardChart>().count())
            val settings = views(content()).filterIsInstance<android.widget.ImageButton>()
                .single { it.contentDescription == "Settings" }
            org.junit.Assert.assertNotNull(settings.drawable)
            assertEquals((48 * activity.resources.displayMetrics.density + 0.5f).toInt(), settings.layoutParams.width)
            assertTrue(settings.performClick())
            assertTrue(views(content()).any { it is android.widget.ImageButton && it.contentDescription == "Edit Car Profile" })
            assertTrue(views(content()).filterIsInstance<TextView>().any { it.text.toString() == "Suzuki Aerio" })
        } finally {
            controller.pause().stop().destroy()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun adaptiveDashboardsKeepFiltersAndRecordAccessAcrossRotation() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use { store ->
                store.addCar(VehicleDetails("Suzuki", "Aerio", 2004), 1000, today())
                val id = store.activeId()!!
                store.maintenance.saveSchedule(id, MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
                store.maintenance.saveSchedule(id, MaintenancePlan("Filter", intervalKm = 100000L, initialKm = 1000L))
                repeat(6) { store.expenses.save(id, today(), "Parking", "Parking $it", 5000, null) }
                id
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun content() = activity.findViewById<View>(android.R.id.content)
                fun named(label: String) = views(content()).filterIsInstance<TextView>()
                    .first { it.text.toString() == label }
                fun click(label: String) {
                    assertTrue(views(content()).first { it.isEnabled && ((it is Button && it.text.toString() == label) || (it.isClickable && (it.contentDescription == label || it.contentDescription?.toString()?.startsWith(label + ": ") == true))) }.performClick())
                    shadowOf(Looper.getMainLooper()).idle()
                }
                fun choose(index: Int) {
                    val dialog = ShadowAlertDialog.getLatestAlertDialog() as AlertDialog
                    val list = dialog.listView
                    assertTrue(list.performItemClick(null, index, list.adapter.getItemId(index)))
                    shadowOf(Looper.getMainLooper()).idle()
                }
                fun pane(view: View): ScrollView {
                    var ancestor = view.parent
                    while (ancestor is View) {
                        if (ancestor is ScrollView) return ancestor
                        ancestor = ancestor.parent
                    }
                    error("Missing scroll container")
                }
                fun separate(left: View, right: View) {
                    val leftPane = pane(left)
                    val rightPane = pane(right)
                    assertNotSame(leftPane, rightPane)
                    assertSame(leftPane.parent, rightPane.parent)
                    assertEquals(LinearLayout.HORIZONTAL, (leftPane.parent as LinearLayout).orientation)
                }
                fun rotate(qualifiers: String) {
                    RuntimeEnvironment.setQualifiers(qualifiers)
                    activity.onConfigurationChanged(activity.resources.configuration)
                    shadowOf(Looper.getMainLooper()).idle()
                }
                for (label in listOf("Update odometer", "Odometer history", "Record Fuel", "Record Service",
                    "Add Expense", "Service History")) assertNotNull(named(label).compoundDrawablesRelative[0])
                click("Maintenance")
                for (label in listOf("Record Service", "Service History", "Add schedule", "Filter: All", "Oil · Due"))
                    assertNotNull(named(label).compoundDrawablesRelative[0])
                separate(named("Add schedule"), named("Oil · Due"))
                // Short landscape with and without a navigation rail must match Home.
                rotate("w780dp-h360dp-land")
                separate(named("Add schedule"), named("Oil · Due"))
                rotate("w640dp-h360dp-land")
                separate(named("Add schedule"), named("Oil · Due"))
                click("Filter: All")
                choose(1)
                assertFalse(views(content()).filterIsInstance<TextView>().any { it.text.toString() == "Filter · Up to date" })
                rotate("w400dp-h800dp-port")
                assertSame(pane(named("Filter: Needs attention")), pane(named("Oil · Due")))
                click("Oil · Due")
                named("Mark as completed")
                rotate("w1024dp-h600dp-land")
                named("Mark as completed")
                assertNotNull(views(content()).filterIsInstance<android.widget.ImageButton>().first { it.contentDescription == "Back to schedules" }.drawable)
                click("Back to schedules")
                separate(named("Filter: Needs attention"), named("Oil · Due"))

                click("Expenses")
                assertNull(named("Fuel Log").compoundDrawablesRelative[0])
                separate(named("Total expenses"), named("Recent transactions"))
                rotate("w780dp-h360dp-land")
                separate(named("Total expenses"), named("Recent transactions"))
                rotate("w640dp-h360dp-land")
                separate(named("Total expenses"), named("Recent transactions"))
                rotate("w640dp-h240dp-land")
                assertSame(pane(named("Total expenses")), pane(named("Recent transactions")))
                rotate("w640dp-h360dp-land")
                separate(named("Total expenses"), named("Recent transactions"))
                assertEquals(2, views(content()).filterIsInstance<DashboardChart>().count())
                assertEquals(5, views(content()).count { it.isClickable && it.contentDescription?.toString()?.startsWith("Open record: ") == true })
                named("Rp30,000")
                click("Category: All")
                choose(3)
                rotate("w400dp-h800dp-port")
                assertSame(pane(named("Category: Manual")), pane(named("Total expenses")))
                named("Rp30,000")
                assertFalse(views(content()).filterIsInstance<TextView>().any { it.text.toString() == "Recent transactions" })
                rotate("w1024dp-h600dp-land")
                separate(named("Total expenses"), named("Recent transactions"))
                click("Open record")
                named("Edit Expense")
                click("Back")
                click("All Expenses")
                assertEquals(6, views(content()).count { it.isClickable && it.contentDescription?.toString()?.startsWith("Open record: ") == true })
                Store(context).use { store ->
                    assertEquals(6, store.expenses.history(id).size)
                    assertEquals(2, store.maintenance.schedules(id).size)
                }
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

}

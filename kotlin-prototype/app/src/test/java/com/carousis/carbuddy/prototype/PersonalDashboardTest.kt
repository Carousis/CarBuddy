package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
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
            assertTrue(views(content()).filterIsInstance<Button>().none { it.text.toString() == "Garage" })
            assertTrue(views(content()).any { it.contentDescription == "CarBuddy" })
            Store(context).use { store ->
                val id = store.activeId()!!
                store.expenses.save(id, today(), "Parking", "Test parking", 5000, null)
            }
            click("Expenses")
            assertEquals(2, views(content()).filterIsInstance<DashboardChart>().count())
            click("Settings")
            assertTrue(views(content()).filterIsInstance<Button>().any { it.text.toString() == "Edit Car Profile" })
        } finally {
            controller.pause().stop().destroy()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }
}

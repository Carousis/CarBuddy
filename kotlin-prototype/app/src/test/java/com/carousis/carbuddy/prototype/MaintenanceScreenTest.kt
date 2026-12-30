package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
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
class MaintenanceScreenTest {
    @Test fun templateReviewCancelSaveAndSwitchCar() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val (carId, template) = Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 185000, today())
                val id = store.activeId()!!
                store.addCar(VehicleDetails("B", "Two", 2010), 1000, today())
                store.selectCar(id)
                id to store.maintenance.templates().first()
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun root() = activity.window.decorView
                click(root(), "Maintenance")
                assertTrue(hasText(root(), "No schedules yet. Add one to start tracking maintenance."))
                click(root(), "Add schedule")
                click(latestDialog().window!!.decorView, template.plan.name)
                val form = latestDialog()
                click(form.window!!.decorView, "Review")
                val review = latestDialog()
                assertTrue(hasText(review.window!!.decorView, "Save ${template.plan.name}?"))
                review.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                form.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                Store(context).use { assertTrue(it.maintenance.schedules(carId).isEmpty()) }

                click(root(), "Add schedule")
                click(latestDialog().window!!.decorView, template.plan.name)
                click(latestDialog().window!!.decorView, "Review")
                latestDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                Store(context).use { store ->
                    val schedule = store.maintenance.schedules(carId).single()
                    assertEquals(template.id, schedule.templateId)
                    assertEquals(today(), schedule.plan.initialDate)
                    assertEquals(185000L, schedule.plan.initialKm!!)
                    assertEquals(1, store.readings(carId).size)
                    assertTrue(store.maintenance.scheduleTemplates(carId).first { it.id == template.id }.added)
                }
                click(root(), "Garage")
                click(root(), "Select")
                click(root(), "Maintenance")
                assertTrue(hasText(root(), "No schedules yet. Add one to start tracking maintenance."))
                assertTrue(hasText(root(), "B Two"))
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    private fun latestDialog(): AlertDialog = ShadowAlertDialog.getLatestAlertDialog()
    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }

    private fun hasText(root: View, label: String) =
        views(root).filterIsInstance<TextView>().any { it.text.toString() == label }

    private fun click(root: View, label: String) {
        val button = views(root).filterIsInstance<Button>().first { it.text.toString() == label && it.isEnabled }
        assertTrue(button.performClick())
        idle()
    }
}

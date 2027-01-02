package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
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
    @Test fun templateReviewCancelSaveAndProfileNavigation() {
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
                assertFalse(hasText(root(), "A One"))
                assertTrue(hasText(root(), "No schedules yet. Add one to start tracking maintenance."))
                click(root(), "Add schedule")
                assertFalse(hasText(latestDialog().window!!.decorView, "A One"))
                click(latestDialog().window!!.decorView, template.plan.name)
                val form = latestDialog()
                assertFalse(hasText(form.window!!.decorView, "A One"))
                click(form.window!!.decorView, "Review")
                assertFalse(views(latestDialog().window!!.decorView).filterIsInstance<TextView>()
                    .any { it.text.toString().contains("A One") })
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
                assertFalse(hasText(root(), "Garage"))
                click(root(), "Settings")
                assertTrue(hasText(root(), "Car Profile"))
                assertTrue(hasText(root(), "Regional settings"))
                assertFalse(views(root()).any { it is android.widget.ImageButton && it.contentDescription == "Settings" })
                assertTrue(views(root()).any { it is android.widget.ImageButton && it.contentDescription == "Edit Car Profile" })
                assertFalse(hasText(root(), "B Two"))
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun cleanupScheduleActionsStayOnCardAndSnoozeHasOneEntry() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val (carId, scheduleId) = Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 185000, today())
                val id = store.activeId()!!
                id to store.maintenance.saveSchedule(id, MaintenancePlan("Oil", intervalKm = 5000, initialKm = 180000))
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                fun root() = controller.get().window.decorView
                click(root(), "Maintenance")
                click(root(), "Oil · Due")
                val edit = views(root()).filterIsInstance<android.widget.ImageButton>()
                    .single { it.contentDescription == "Edit schedule" }
                val pause = views(root()).filterIsInstance<android.widget.ImageButton>()
                    .single { it.contentDescription == "Disable schedule" }
                assertSame(edit.parent, pause.parent)
                assertTrue(views(edit.parent as View).filterIsInstance<TextView>().any { it.text == "Oil" })
                assertFalse(views(root()).any { it.contentDescription == "Settings" })
                click(root(), "Edit schedule")
                latestDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                click(root(), "Snooze settings")
                latestDialog().listView.performItemClick(latestDialog().listView.getChildAt(0), 0, 0)
                idle()
                assertTrue(Store(context).use { it.maintenance.scheduleDetail(carId, scheduleId).snoozedUntil != null })
                click(root(), "Snooze settings")
                latestDialog().getButton(AlertDialog.BUTTON_NEUTRAL).performClick()
                idle()
                assertNull(Store(context).use { it.maintenance.scheduleDetail(carId, scheduleId).snoozedUntil })
                click(root(), "Disable schedule")
                latestDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                assertTrue(Store(context).use { it.maintenance.scheduleDetail(carId, scheduleId).plan.enabled })
                click(root(), "Disable schedule")
                latestDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                assertFalse(Store(context).use { it.maintenance.scheduleDetail(carId, scheduleId).plan.enabled })
                click(root(), "Enable schedule")
                latestDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                assertTrue(Store(context).use { it.maintenance.scheduleDetail(carId, scheduleId).plan.enabled })
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    @Test fun actualMileageIsBlankAndDirtyCancelKeepsData() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val carId = Store(context).use {
                it.addCar(VehicleDetails("A", "One", 2004), 185000, today())
                it.activeId()!!
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                click(activity.window.decorView, "Update odometer")
                val form = latestDialog()
                val root = form.window!!.decorView
                val mileage = views(root).filterIsInstance<EditText>().first()
                assertFalse(hasText(root, "A One"))
                assertEquals("", mileage.text.toString())
                assertTrue(hasText(root, "Last recorded: 185000 km"))
                click(root, "Save")
                assertTrue(form.isShowing)
                Store(context).use { assertEquals(1, it.readings(carId).size) }

                mileage.setText("185100")
                click(root, "Cancel")
                val confirmation = latestDialog()
                assertTrue(hasText(confirmation.window!!.decorView, "Discard changes?"))
                confirmation.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                assertTrue(form.isShowing)
                assertEquals("185100", mileage.text.toString())
                // Simulate the cancel path used by Back.
                form.cancel()
                idle()
                latestDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                assertFalse(form.isShowing)
                Store(context).use { assertEquals(1, it.readings(carId).size) }

                click(activity.window.decorView, "Update odometer")
                val next = latestDialog().window!!.decorView
                views(next).filterIsInstance<EditText>().first().setText("185100")
                click(next, "Save")
                assertTrue(hasText(activity.window.decorView, "manual · Latest reading"))
                Store(context).use { assertEquals(185100L, it.readings(carId).first().km) }
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun scheduleRequiresActiveWarningAndPreviewsBeforeReview() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val carId = Store(context).use {
                it.addCar(VehicleDetails("A", "One", 2004), 185000, today())
                it.activeId()!!
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                click(activity.window.decorView, "Maintenance")
                click(activity.window.decorView, "Add schedule")
                click(latestDialog().window!!.decorView, "Custom schedule")
                val form = latestDialog()
                val root = form.window!!.decorView
                val fields = views(root).filterIsInstance<EditText>().toList()
                fields[0].setText("Test task")
                fields[1].setText("5000")
                val warningKm = fields[5]
                warningKm.setText("")
                assertTrue(hasText(root, "Enter a mileage warning (0 or more)."))
                warningKm.setText("0")
                assertTrue(views(root).filterIsInstance<TextView>().any {
                    it.text.toString().startsWith("Preview:") && it.text.toString().contains("190000 km")
                })
                // Select combined mode: both intervals must be supplied.
                views(root).filterIsInstance<Spinner>().first().setSelection(2)
                fields[2].setText("6")
                idle()
                click(root, "Review")
                val review = latestDialog()
                assertTrue(hasText(review.window!!.decorView, "Save Test task?"))
                review.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                Store(context).use {
                    val plan = it.maintenance.schedules(carId).single().plan
                    assertEquals(5000L, plan.intervalKm!!)
                    assertEquals(6, plan.intervalValue!!)
                    assertEquals(0L, plan.warningKm)
                    assertEquals(1, it.readings(carId).size)
                }
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun modernHomeShowsOnlyActiveVehicleAndItsRealMaintenanceCounts() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val firstId = Store(context).use { store ->
                store.setTheme("dark")
                store.addCar(VehicleDetails("Suzuki", "Aerio", 2004), 185000, today())
                val id = store.activeId()!!
                store.maintenance.saveSchedule(id,
                    MaintenancePlan("Oil", intervalKm = 1000, initialKm = 180000))
                store.maintenance.saveSchedule(id,
                    MaintenancePlan("Filter", intervalKm = 1000, initialKm = 185000))
                store.addCar(VehicleDetails("Toyota", "Avanza", 2015), 92000, today())
                store.selectCar(id)
                id
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun root() = activity.window.decorView
                fun nav(label: String) = views(root()).filterIsInstance<Button>().single {
                    it.text.toString() == label && it.compoundDrawables[1] != null
                }
                assertTrue(nav("Home").isSelected)
                assertEquals(activity.getColor(R.color.dark_accent), nav("Home").currentTextColor)
                assertTrue(hasText(root(), "Suzuki Aerio"))
                assertTrue(hasText(root(), "185,000 km"))
                assertTrue(views(root()).any { it.contentDescription == "Overdue: 1" })
                assertTrue(views(root()).any { it.contentDescription == "Up to date: 1" })
                assertFalse(hasText(root(), "Toyota Avanza"))
                assertFalse(hasText(root(), "Switch car"))
                assertFalse(hasText(root(), "Garage"))
                click(root(), "Settings")
                assertTrue(views(root()).any { it is android.widget.ImageButton && it.contentDescription == "Edit Car Profile" })
                assertFalse(hasText(root(), "Toyota Avanza"))
                click(root(), "Home")
                assertTrue(hasText(root(), "185,000 km"))
                Store(context).use { store ->
                    assertEquals(2, store.maintenance.schedules(firstId).size)
                    assertEquals(1, store.readings(firstId).size)
                    assertEquals("dark", store.theme())
                }
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun emptyHomeRetainsAddCarAndLightNavigation() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            Store(context).use { it.setTheme("light") }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                val root = activity.window.decorView
                assertTrue(hasText(root, "No active car"))
                val home = views(root).filterIsInstance<Button>().single { it.text.toString() == "Home" }
                assertTrue(home.isSelected)
                assertNotNull(home.compoundDrawables[1])
                assertEquals(activity.getColor(R.color.light_accent_text), home.currentTextColor)
                click(root, "Create Car Profile")
                assertTrue(hasText(latestDialog().window!!.decorView, "Brand"))
                latestDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                Store(context).use { assertTrue(it.cars().isEmpty()) }
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test
    @Config(qualifiers = "w1024dp-h600dp-land")
    fun wideNavigationAndRotationKeepReadingDraftAndHistory() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use {
                it.addCar(VehicleDetails("A", "One", 2004), 1000, "2020-01-01")
                val id = it.activeId()!!
                it.addReading(id, 2000, "2021-01-01", null)
                it.addReading(id, 1500, "2020-06-01", null)
                assertEquals("2021-01-01", it.latestReadingDate(id))
                id
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun root() = activity.window.decorView
                fun navOrientation(): Int {
                    val home = views(root()).filterIsInstance<Button>().single { it.text.toString() == "Home" }
                    return (home.parent as LinearLayout).orientation
                }
                assertEquals(LinearLayout.VERTICAL, navOrientation())
                assertTrue(hasText(root(), "Recorded 01/01/2021"))
                click(root(), "Update odometer")
                val form = latestDialog()
                val mileage = views(form.window!!.decorView).filterIsInstance<EditText>().first()
                mileage.setText("2100")
                RuntimeEnvironment.setQualifiers("w400dp-h800dp-port")
                activity.onConfigurationChanged(activity.resources.configuration)
                idle()
                assertEquals(LinearLayout.HORIZONTAL, navOrientation())
                assertTrue(form.isShowing)
                assertEquals("2100", mileage.text.toString())
                Store(context).use { assertEquals(3, it.readings(id).size) }
                click(form.window!!.decorView, "Save")
                assertTrue(hasText(root(), "Odometer history"))
                assertTrue(hasText(root(), "Update odometer"))
                assertTrue(views(root()).filterIsInstance<android.widget.ImageButton>().any { it.contentDescription == "Edit" })
                assertTrue(views(root()).filterIsInstance<android.widget.ImageButton>().any { it.contentDescription == "Delete" })
                assertFalse(views(root()).any { it.contentDescription == "Record options" })
                assertFalse(hasText(root(), "A One"))
                RuntimeEnvironment.setQualifiers("w1024dp-h600dp-land")
                activity.onConfigurationChanged(activity.resources.configuration)
                idle()
                assertTrue(hasText(root(), "Odometer history"))
                assertFalse(hasText(root(), "A One"))
                click(root(), "Back")
                assertEquals(LinearLayout.VERTICAL, navOrientation())
                Store(context).use { assertEquals(2100L, it.readings(id).first().km) }
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun quickCompleteCancelSaveCorrectAndRemove() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val (carId, scheduleId) = Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 185000, today())
                val id = store.activeId()!!
                id to store.maintenance.saveSchedule(id, MaintenancePlan("Oil", intervalKm = 5000, initialKm = 180000))
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun root() = activity.window.decorView
                click(root(), "Maintenance")
                click(root(), "Oil · Due")
                click(root(), "Mark as completed")
                val first = latestDialog()
                assertEquals("", views(first.window!!.decorView).filterIsInstance<EditText>().toList()[1].text.toString())
                assertFalse(hasText(first.window!!.decorView, "A One"))
                click(first.window!!.decorView, "Cancel")
                Store(context).use { assertTrue(it.maintenance.completionHistory(carId, scheduleId).isEmpty()) }
                click(root(), "Mark as completed")
                val form = latestDialog()
                val fields = views(form.window!!.decorView).filterIsInstance<EditText>().toList()
                click(form.window!!.decorView, "Complete maintenance")
                assertTrue(form.isShowing)
                assertEquals("Enter the actual odometer reading.", fields[1].error.toString())
                Store(context).use {
                    assertTrue(it.maintenance.completionHistory(carId, scheduleId).isEmpty())
                    assertEquals(1, it.readings(carId).size)
                }
                fields[1].setText("185100")
                fields[2].setText("Oil replaced")
                click(form.window!!.decorView, "Complete maintenance")
                assertTrue(hasText(root(), "Completion history"))
                assertTrue(hasText(root(), "Oil replaced"))
                Store(context).use {
                    assertEquals(190100L, it.maintenance.due(carId, scheduleId).dueKm!!)
                    assertEquals(2, it.readings(carId).size)
                }
                val correct = views(root()).filterIsInstance<android.widget.ImageButton>().single { it.contentDescription == "Correct completion" }
                val remove = views(root()).filterIsInstance<android.widget.ImageButton>().single { it.contentDescription == "Remove completion" }
                assertSame(correct.parent, remove.parent)
                assertFalse(views(root()).any { it.contentDescription == "Record options" })
                click(root(), "Correct completion")
                val correction = latestDialog()
                assertFalse(hasText(correction.window!!.decorView, "A One"))
                val correctionKm = views(correction.window!!.decorView).filterIsInstance<EditText>().toList()[1]
                correctionKm.setText("")
                click(correction.window!!.decorView, "Save correction")
                assertTrue(correction.isShowing)
                assertEquals("Enter the actual odometer reading.", correctionKm.error.toString())
                Store(context).use { assertEquals(190100L, it.maintenance.due(carId, scheduleId).dueKm!!) }
                correctionKm.setText("185200")
                click(correction.window!!.decorView, "Save correction")
                Store(context).use { assertEquals(190200L, it.maintenance.due(carId, scheduleId).dueKm!!) }
                click(root(), "Remove completion")
                latestDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                Store(context).use {
                    assertTrue(it.maintenance.completionHistory(carId, scheduleId).isEmpty())
                    assertEquals(185000L, it.maintenance.due(carId, scheduleId).dueKm!!)
                    assertEquals(1, it.readings(carId).size)
                }
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun recordServiceFromHomeRequiresMileageAndKeepsUnknownCost() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val carId = Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 185000, today())
                store.activeId()!!.also { id ->
                    store.maintenance.saveSchedule(id, MaintenancePlan("Oil", intervalKm = 5000, initialKm = 180000))
                    store.maintenance.saveSchedule(id, MaintenancePlan("Filter", intervalKm = 2000, initialKm = 184000, warningKm = 1000))
                    store.maintenance.saveSchedule(id, MaintenancePlan("Other", intervalKm = 5000, initialKm = 185000))
                }
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                val root = activity.window.decorView
                click(root, "Record Service")
                assertTrue(activity.serviceScreen.isEditing)
                assertFalse(hasText(root, "Home"))
                assertFalse(ShadowAlertDialog.getLatestAlertDialog()?.isShowing == true)
                val formRoot = root
                assertFalse(hasText(formRoot, "A One"))
                val header = views(formRoot).filterIsInstance<EditText>().toList()
                assertEquals("", header[1].text.toString())
                click(formRoot, "Save Service")
                assertTrue(activity.serviceScreen.isEditing)
                assertEquals("Enter the actual odometer reading.", header[1].error.toString())
                val options = views(formRoot).filterIsInstance<CheckBox>().toList()
                assertEquals(3, options.size)
                assertTrue(options.none { it.isChecked })
                assertEquals(2, options.count { it.text.toString().contains("Recommended") })
                options.first { it.text.toString().startsWith("Oil") }.isChecked = true
                options.first { it.text.toString().startsWith("Filter") }.isChecked = true
                header[1].setText("185100")
                assertTrue(views(formRoot).filterIsInstance<TextView>().any {
                    it.text.toString().contains("Oil: 190100 km")
                })
                click(formRoot, "Add item")
                val fields = views(formRoot).filterIsInstance<EditText>().toList()
                fields[4].setText("Combined service")
                assertEquals("1", fields[5].text.toString())
                assertEquals("", fields[6].text.toString())
                click(formRoot, "Add item")
                val deleteIcons = views(formRoot).filterIsInstance<android.widget.ImageButton>()
                    .filter { it.contentDescription == "Remove item" }.toList()
                assertEquals(2, deleteIcons.size)
                deleteIcons.last().performClick()
                idle()
                assertEquals(1, views(formRoot).filterIsInstance<android.widget.ImageButton>()
                    .count { it.contentDescription == "Remove item" })
                assertEquals("Combined service", fields[4].text.toString())
                // Layout-only reconfiguration retains the same in-memory editor.
                activity.onConfigurationChanged(activity.resources.configuration)
                idle()
                assertEquals("185100", header[1].text.toString())
                assertEquals("Combined service", fields[4].text.toString())
                assertEquals(2, options.count { it.isChecked })
                click(formRoot, "Cancel")
                val discard = latestDialog()
                assertTrue(hasText(discard.window!!.decorView, "Discard changes?"))
                discard.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                assertTrue(activity.serviceScreen.isEditing)
                assertEquals("Combined service", fields[4].text.toString())
                click(formRoot, "Save Service")
                assertFalse(activity.serviceScreen.isEditing)
                assertTrue(hasText(root, "Home"))
                Store(context).use {
                    val record = it.services.records(carId).single()
                    assertEquals(185100L, record.km!!)
                    assertNull(record.items.single().unitPrice)
                    assertEquals(2, record.scheduleIds.size)
                    val schedules = it.maintenance.schedules(carId)
                    val other = schedules.single { schedule -> schedule.plan.name == "Other" }
                    assertTrue(it.maintenance.completionHistory(carId, other.id).isEmpty())
                }
                click(root, "Maintenance")
                assertTrue(hasText(root, "Record Service"))
                click(root, "Oil · Up to date")
                assertFalse(views(root).any { it.isClickable && it.contentDescription?.toString()?.startsWith("Open Service Record: ") == true })
                click(root, "Completion history")
                click(root, "Open Service Record")
                assertFalse(hasText(root, "A One"))
                assertTrue(hasText(root, "Combined service"))
                assertTrue(hasText(root, "Total unknown · No priced items"))
                assertTrue(hasText(root, "Oil"))
                assertTrue(hasText(root, "Filter"))
                assertTrue(views(root).none { it is EditText })
                val editIcon = views(root).filterIsInstance<android.widget.ImageButton>().single { it.contentDescription == "Edit Service" }
                val deleteIcon = views(root).filterIsInstance<android.widget.ImageButton>().single { it.contentDescription == "Delete Service" }
                assertSame(editIcon.parent, deleteIcon.parent)
                assertFalse(views(root).filterIsInstance<Button>().any { it.text in listOf("Edit Service", "Delete Service") })
                click(root, "Edit Service")
                assertFalse(hasText(root, "A One"))
                assertTrue(activity.serviceScreen.isEditing)
                val editOptions = views(root).filterIsInstance<CheckBox>().toList()
                assertEquals(2, editOptions.count { it.isChecked })
                editOptions.first { it.text.toString().startsWith("Filter") }.isChecked = false
                // Android Back uses the same dirty guard as Cancel.
                activity.onBackPressed()
                idle()
                val confirmDiscard = latestDialog()
                assertTrue(hasText(confirmDiscard.window!!.decorView, "Discard changes?"))
                confirmDiscard.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                assertFalse(activity.serviceScreen.isEditing)
                assertTrue(hasText(root, "Filter"))
                click(root, "Edit Service")
                views(root).filterIsInstance<CheckBox>().first { it.text.toString().startsWith("Filter") }.isChecked = false
                click(root, "Save Service")
                assertFalse(activity.serviceScreen.isEditing)
                assertTrue(hasText(root, "Service Record"))
                Store(context).use {
                    val record = it.services.records(carId).single()
                    val oil = it.maintenance.schedules(carId).single { schedule -> schedule.plan.name == "Oil" }
                    assertEquals(setOf(oil.id), record.scheduleIds)
                    assertNull(record.items.single().unitPrice)
                }
                click(root, "Back")
                click(root, "Back to schedules")
                click(root, "Service History")
                assertFalse(hasText(root, "A One"))
                assertTrue(hasText(root, "1 item · 1 maintenance task"))
                click(root, "Record Service")
                assertTrue(activity.serviceScreen.isEditing)
                click(root, "Cancel")
                assertFalse(activity.serviceScreen.isEditing)
                assertTrue(hasText(root, "1 item · 1 maintenance task"))
                click(root, "View Service Record")
                assertTrue(hasText(root, "Subtotal: Unknown"))
                click(root, "Delete Service")
                latestDialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
                idle()
                Store(context).use { assertEquals(1, it.services.records(carId).size) }
                click(root, "Delete Service")
                latestDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                idle()
                assertTrue(hasText(root, "No service records yet."))
                Store(context).use {
                    assertTrue(it.services.records(carId).isEmpty())
                    assertEquals(185000L, it.cars().single().km!!)
                }
            } finally {
                controller.pause().stop().destroy()
            }
        } finally {
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun personalReminderRoutesKeepActiveVehicleAndRejectForeignSchedule() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val (a, b, oil) = Store(context).use { store ->
                store.addCar(VehicleDetails("A", "One", 2004), 1000L, today())
                val a = store.activeId()!!
                val oil = store.maintenance.saveSchedule(a, MaintenancePlan("Oil", intervalKm = 1000L, initialKm = 0L))
                store.addCar(VehicleDetails("B", "Two", 2010), 1000L, today())
                val b = store.activeId()!!
                store.selectCar(a)
                Triple(a, b, oil)
            }
            val otherSchedule = Store(context).use {
                it.maintenance.saveSchedule(b, MaintenancePlan("Other task", intervalKm = 1000L, initialKm = 0L))
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java, ReminderRoute(a, oil).intent(context)).setup()
            try {
                val root = controller.get().window.decorView
                assertTrue(hasText(root, "Mark as completed"))
                Store(context).use { assertEquals(a, it.activeId()) }

                // Personal mode must not change vehicle or navigate to a hidden car.
                controller.newIntent(ReminderRoute(b, otherSchedule).intent(context))
                idle()
                assertTrue(hasText(root, "Mark as completed"))
                assertFalse(hasText(root, "B Two"))
                Store(context).use { assertEquals(a, it.activeId()) }

                // A foreign task ID for the active car falls back to its own schedule list.
                controller.newIntent(ReminderRoute(a, otherSchedule).intent(context))
                idle()
                assertTrue(hasText(root, "Oil · Due"))
                assertFalse(hasText(root, "Other task · Due"))
                assertFalse(hasText(root, "Mark as completed"))
                Store(context).use { assertEquals(a, it.activeId()) }

                controller.newIntent(ReminderRoute(a, odometer = true).intent(context))
                idle()
                assertTrue(latestDialog().isShowing)
                assertTrue(hasText(latestDialog().window!!.decorView, "Last recorded: 1000 km"))
                Store(context).use { assertEquals(a, it.activeId()) }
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
        val button = views(root).first { it.isEnabled &&
            ((it is Button && it.text.toString() == label) || (it.isClickable && (it.contentDescription == label || it.contentDescription?.toString()?.startsWith(label + ": ") == true))) }
        assertTrue(button.performClick())
        idle()
    }
}

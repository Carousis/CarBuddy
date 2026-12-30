package com.carousis.carbuddy.prototype

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import android.window.OnBackInvokedDispatcher
import android.text.InputType
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.carousis.carbuddy.diagnostics.DeviceDiagnostics

class MainActivity : Activity() {
    private var store: Store? = null
    private lateinit var body: LinearLayout
    private var showingHistory = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) {
                if (showingHistory) render() else finish()
            }
        }
        val root = body
        val observer = root.viewTreeObserver
        observer.addOnDrawListener(object : ViewTreeObserver.OnDrawListener {
            override fun onDraw() {
                DeviceDiagnostics.recordFirstFrame()
                root.post {
                    if (observer.isAlive) observer.removeOnDrawListener(this)
                    else root.viewTreeObserver.removeOnDrawListener(this)
                }
            }
        })
    }

    private fun column() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val padding = (16 * resources.displayMetrics.density).toInt()
        setPadding(padding, padding, padding, padding)
    }

    private fun render() {
        showingHistory = false
        body = column()
        setContentView(ScrollView(this).apply { fitsSystemWindows = true; addView(body) })
        text(body, "CarBuddy Kotlin", 26f)
        text(body, "Migration test · Garage & odometer", 14f)
        button(body, "Device diagnostics") {
            DeviceDiagnostics.show(this, "Android first draw callback")
        }
        try {
            val db = store ?: Store(this).also { store = it }
            val cars = db.cars()
            val active = cars.firstOrNull { it.id == db.activeId() && !it.archived }
            text(body, "Home", 22f)
            if (active == null) text(body, "No active car. Add a car to get started.")
            else {
                text(body, active.details.label, 20f)
                text(body, "Odometer: ${active.km?.let { "$it km" } ?: "Unknown"}", 18f)
                button(body, "Add odometer reading") { readingForm(db, active, null) }
                button(body, "Odometer history") { history(db, active) }
            }
            text(body, "Garage", 22f)
            button(body, "Add car") { vehicleForm(db, null) }
            for (car in cars) {
                text(body, "${car.details.label} · ${car.details.year}" +
                    if (car.archived) " · Archived" else if (car.id == active?.id) " · Active" else "", 18f)
                text(body, "${car.details.brand} ${car.details.model} · ${car.km?.let { "$it km" } ?: "Unknown"}")
                if (!car.archived) {
                    if (car.id != active?.id) button(body, "Select ${car.details.label}") {
                        attempt { db.selectCar(car.id); render() }
                    }
                    button(body, "Edit ${car.details.label}") { vehicleForm(db, car) }
                    button(body, "Archive ${car.details.label}") {
                        confirm("Archive car?", "${car.details.label} and its history will be kept.") {
                            db.archiveCar(car.id); render()
                        }
                    }
                }
                button(body, "View ${car.details.label} history") { history(db, car) }
            }
        } catch (e: Exception) {
            text(body, "Database error: ${e.message ?: "Could not open database"}")
            button(body, "Retry") { render() }
        }
    }

    private fun history(db: Store, previous: Car) {
        val car = db.cars().single { it.id == previous.id }
        showingHistory = true
        val root = column()
        text(root, "${car.details.label} · Odometer history", 22f)
        if (!car.archived) button(root, "Add reading") { readingForm(db, car, null) }
        for (reading in db.readings(car.id)) {
            text(root, "${reading.date} · ${reading.km} km", 18f)
            reading.notes?.let { text(root, it) }
            if (!car.archived && reading.source == "manual") {
                button(root, "Edit reading") { readingForm(db, car, reading) }
                button(root, "Delete reading") {
                    confirm("Delete reading?", "${reading.date} · ${reading.km} km") {
                        db.deleteReading(car.id, reading.id); history(db, car)
                    }
                }
            }
        }
        button(root, "Back to garage") { render() }
        setContentView(ScrollView(this).apply { fitsSystemWindows = true; addView(root) })
    }

    private fun vehicleForm(db: Store, car: Car?) {
        val old = car?.details
        val form = column()
        val brand = field(form, "Brand", old?.brand)
        val model = field(form, "Model", old?.model)
        val year = field(form, "Model year", old?.year?.toString(), true)
        val nickname = field(form, "Nickname (optional)", old?.nickname)
        val plate = field(form, "Plate (optional)", old?.plate)
        val transmission = field(form, "Transmission (optional)", old?.transmission)
        val capacity = field(form, "Engine capacity cc (optional)", old?.engineCapacity?.toString(), true)
        val fuel = field(form, "Fuel type (optional)", old?.fuelType)
        val purchaseDate = field(form, "Purchase date YYYY-MM-DD (optional)", old?.purchaseDate)
        val purchasePrice = field(form, "Purchase price IDR (optional)", old?.purchasePrice?.toString(), true)
        val km = if (car == null) field(form, "Initial odometer km", null, true) else null
        val date = if (car == null) field(form, "Reading date YYYY-MM-DD", today()) else null
        saveForm(if (car == null) "Add car" else "Edit car", form) {
            val details = VehicleDetails(brand.value().orEmpty(), model.value().orEmpty(),
                year.value()?.toIntOrNull() ?: error("Enter a valid model year."), nickname.value(),
                plate.value(), transmission.value(), capacity.optionalNumber(), fuel.value(),
                purchaseDate.value(), purchasePrice.optionalNumber())
            if (car == null) db.addCar(details, km!!.requiredNumber(), date!!.value().orEmpty())
            else db.editCar(car.id, details)
            render()
        }
    }

    private fun readingForm(db: Store, car: Car, reading: Reading?) {
        val form = column()
        text(form, car.details.label, 18f)
        val km = field(form, "Odometer km", (reading?.km ?: car.km)?.toString(), true)
        val date = field(form, "Date YYYY-MM-DD", reading?.date ?: today())
        val notes = field(form, "Notes (optional)", reading?.notes)
        saveForm(if (reading == null) "Add reading" else "Edit reading", form) {
            if (reading == null) db.addReading(car.id, km.requiredNumber(), date.value().orEmpty(), notes.value())
            else db.editReading(car.id, reading.id, km.requiredNumber(), date.value().orEmpty(), notes.value())
            history(db, car)
        }
    }

    private fun field(parent: LinearLayout, label: String, value: String?, number: Boolean = false): EditText {
        text(parent, label)
        return EditText(this).apply {
            setSingleLine(true)
            inputType = if (number) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT
            setText(value.orEmpty())
            parent.addView(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun EditText.value() = text.toString().trim().ifEmpty { null }
    private fun EditText.requiredNumber() = value()?.toLongOrNull() ?: error("Enter a valid number.")
    private fun EditText.optionalNumber() = value()?.let { it.toLongOrNull() ?: error("Enter a valid number.") }

    private fun saveForm(title: String, form: LinearLayout, action: () -> Unit) {
        val error = TextView(this)
        form.addView(error)
        val dialog = AlertDialog.Builder(this).setTitle(title)
            .setView(ScrollView(this).apply { addView(form) })
            .setNegativeButton("Cancel", null).setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                try { action(); dialog.dismiss() }
                catch (e: Exception) { error.text = e.message ?: "Could not save" }
            }
        }
        dialog.show()
    }

    private fun confirm(title: String, message: String, action: () -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message).setNegativeButton("Cancel", null)
            .setPositiveButton("Confirm") { _, _ -> attempt(action) }.show()
    }

    private fun attempt(action: () -> Unit) {
        try { action() }
        catch (e: Exception) { AlertDialog.Builder(this).setMessage(e.message ?: "Operation failed")
            .setPositiveButton("OK", null).show() }
    }

    private fun text(parent: LinearLayout, value: String, size: Float = 16f) {
        parent.addView(TextView(this).apply { text = value; textSize = size })
    }

    private fun button(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply { text = label; isAllCaps = false; setOnClickListener { attempt(action) } })
    }

    // API 33+ uses OnBackInvokedDispatcher above; keep the legacy path for API 24–32.
    @SuppressLint("GestureBackNavigation")
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        if (Build.VERSION.SDK_INT < 33 && showingHistory) render() else super.onBackPressed()
    }

    override fun onDestroy() { store?.close(); super.onDestroy() }
}

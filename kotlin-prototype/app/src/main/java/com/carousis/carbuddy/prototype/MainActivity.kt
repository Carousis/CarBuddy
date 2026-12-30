package com.carousis.carbuddy.prototype

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewTreeObserver
import com.carousis.carbuddy.diagnostics.DeviceDiagnostics
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.AdapterView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private var store: Store? = null
    private lateinit var body: LinearLayout
    private var selected = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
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

    private fun render() {
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }
        val scroll = ScrollView(this).apply {
            addView(body)
            fitsSystemWindows = true
        }
        setContentView(scroll)
        text("CarBuddy Kotlin Lab", 24f)
        text("Synthetic data only • SQLite v4", 14f)
        body.addView(Button(this).apply {
            text = "Device diagnostics"
            isAllCaps = false
            setOnClickListener {
                DeviceDiagnostics.show(this@MainActivity, "Android first draw callback")
            }
        })
        try {
            val database = store ?: Store(this).also { store = it }
            val cars = database.cars()
            if (cars.isEmpty()) {
                text("No vehicles")
                return
            }
            val spinner = Spinner(this)
            spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
                cars.map { it.name })
            body.addView(spinner)
            selected = selected.coerceIn(cars.indices)
            spinner.setSelection(selected)
            val dashboard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            body.addView(dashboard)
            fun showCar(index: Int) {
                selected = index
                dashboard.removeAllViews()
                val car = cars[index]
                dashboard.addView(TextView(this).apply {
                    text = "Odometer: ${car.km?.let { "$it km" } ?: "Unknown"}"
                    textSize = 18f
                })
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val schedules = database.schedules(car.id)
                if (schedules.isEmpty()) dashboard.addView(TextView(this).apply { text = "No schedules" })
                for (schedule in schedules) {
                    val due = calculateDue(
                        schedule.basisDate, schedule.basisKm, schedule.interval, schedule.unit,
                        schedule.distance, today, car.km, schedule.warningDays, schedule.warningKm,
                        schedule.enabled
                    )
                    dashboard.addView(Button(this).apply {
                        isAllCaps = false
                        text = "${schedule.name} · ${due.status}\nDate: ${due.date ?: "—"} / km: ${due.km ?: "—"}"
                        setOnClickListener { edit(database, car, schedule) }
                    })
                }
            }
            showCar(selected)
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    showCar(position)
                }
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        } catch (e: Exception) {
            text("Database check failed: ${e.message}")
        }
    }

    private fun edit(database: Store, car: Car, schedule: Schedule) {
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val date = EditText(this).apply {
            hint = "Initial date (YYYY-MM-DD)"
            setText(schedule.initialDate.orEmpty())
            inputType = InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE
        }
        val km = EditText(this).apply {
            hint = "Initial mileage"
            setText(schedule.initialKm?.toString().orEmpty())
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val enabled = CheckBox(this).apply { text = "Enabled"; isChecked = schedule.enabled }
        form.addView(date)
        form.addView(km)
        form.addView(enabled)
        val dialog = AlertDialog.Builder(this).setTitle(schedule.name).setView(form)
            .setNegativeButton("Cancel", null).setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newDate = date.text.toString().trim().ifEmpty { null }
                val rawKm = km.text.toString().trim()
                val newKm = rawKm.toLongOrNull()
                if (newDate != null && !validDate(newDate)) {
                    date.error = "Invalid date"
                } else if (rawKm.isNotEmpty() && (newKm == null || newKm < 0)) {
                    km.error = "Invalid mileage"
                } else {
                    try {
                        database.saveBaseline(car.id, schedule.id, newDate, newKm, enabled.isChecked)
                        dialog.dismiss()
                        render()
                    } catch (e: Exception) {
                        km.error = e.message ?: "Save failed"
                    }
                }
            }
        }
        dialog.show()
    }

    private fun text(value: String, size: Float = 16f) {
        body.addView(TextView(this).apply { text = value; textSize = size })
    }

    override fun onDestroy() {
        store?.close()
        super.onDestroy()
    }
}

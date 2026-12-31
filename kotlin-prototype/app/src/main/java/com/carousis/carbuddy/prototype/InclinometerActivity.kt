package com.carousis.carbuddy.prototype

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

internal fun inclinometerSensor(manager: SensorManager?): Sensor? = try {
    manager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        ?: manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
} catch (_: RuntimeException) { null }

internal fun sensorManager(context: Context) = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

internal const val SENSOR_UNAVAILABLE = "Required sensor not available on this device."

class InclinometerActivity : Activity(), SensorEventListener {
    private var manager: SensorManager? = null
    private var sensor: Sensor? = null
    private var listening = false
    private var rotation = 0
    private var reference = TiltReference.horizontal()
    private var calibrated = false
    private var filtered: GravityVector? = null
    private var latest: GravityVector? = null
    private lateinit var horizon: HorizonView
    private lateinit var pitch: TextView
    private lateinit var roll: TextView
    private lateinit var status: TextView
    private lateinit var calibration: Button
    private lateinit var reset: Button
    private val handler = Handler(Looper.getMainLooper())
    private val stale = Runnable { clearReading("Waiting for sensor data…") }

    override fun onCreate(savedInstanceState: Bundle?) {
        val dark = intent.getBooleanExtra("dark", false)
        setTheme(if (dark) R.style.CarBuddyDark else R.style.CarBuddyLight)
        super.onCreate(savedInstanceState)
        manager = sensorManager(this)
        sensor = inclinometerSensor(manager)
        rotation = screenRotation()
        val ui = UiStyle(this, dark)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = ui.dimension(R.dimen.page_padding)
            setPadding(padding, padding, padding, padding)
        }
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            isFillViewport = true
            setBackgroundColor(ui.background)
            addView(body)
        })
        ui.label(body, "Inclinometer", 28f, medium = true)
        val card = ui.card(body)
        horizon = HorizonView(this)
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        card.addView(horizon, LinearLayout.LayoutParams(-1, ui.dp(if (landscape) 220 else 300)))
        val compact = resources.configuration.screenWidthDp < 320 || resources.configuration.fontScale > 1.3f
        val readings = LinearLayout(this).apply {
            orientation = if (compact) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        }
        card.addView(readings, LinearLayout.LayoutParams(-1, -2))
        fun reading(label: String): TextView {
            val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            readings.addView(group, if (compact) LinearLayout.LayoutParams(-1, -2)
                else LinearLayout.LayoutParams(0, -2, 1f))
            ui.label(group, label, 16f, ui.muted).gravity = Gravity.CENTER
            return ui.label(group, "—", 30f, medium = true).apply { gravity = Gravity.CENTER }
        }
        pitch = reading("Pitch")
        roll = reading("Roll")
        status = ui.label(body, "Waiting for sensor data…", 15f, ui.muted)
        calibration = ui.action(body, "Zero calibration", primary = true) {
            val value = latest ?: return@action
            val zero = TiltReference.from(value)
            if (zero == null) {
                Toast.makeText(this, "Cannot calibrate at this orientation. Reposition the device.", Toast.LENGTH_LONG).show()
            } else {
                reference = zero
                calibrated = true
                showReading(value, snap = true)
            }
        }.apply { isEnabled = false }
        reset = ui.action(body, "Reset calibration") {
            reference = TiltReference.horizontal()
            calibrated = false
            latest?.let { showReading(it, snap = true) }
        }.apply { isEnabled = false }
        ui.label(body, "Calibrate while stationary with the device securely mounted. Angles are device estimates, not vehicle safety limits. Motion can affect readings. Recalibrate after rotation or reopening.", 14f, ui.muted)
        ui.action(body, "Back") { finish() }
    }

    @Suppress("DEPRECATION")
    private fun screenRotation() = windowManager.defaultDisplay.rotation

    override fun onResume() {
        super.onResume()
        clearReading("Waiting for sensor data…")
        val selected = sensor
        if (selected == null) {
            clearReading(SENSOR_UNAVAILABLE)
            return
        }
        listening = try {
            manager?.registerListener(this, selected, SensorManager.SENSOR_DELAY_UI) == true
        } catch (_: RuntimeException) { false }
        if (!listening) clearReading("Sensor could not be accessed. Close and reopen the tool to retry.")
    }

    override fun onPause() {
        listening = false
        manager?.unregisterListener(this)
        handler.removeCallbacks(stale)
        clearReading("Waiting for sensor data…")
        super.onPause()
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!listening || event.sensor.type != sensor?.type || event.values.size < 3) return
        val currentRotation = screenRotation()
        if (rotation != currentRotation) {
            rotation = currentRotation
            reference = TiltReference.horizontal()
            calibrated = false
            filtered = null
            horizon.clear()
        }
        val sample = GravityVector(event.values[0].toDouble(), event.values[1].toDouble(), event.values[2].toDouble())
            .inScreen(rotation)
        if (sample.normalized() == null) {
            handler.removeCallbacks(stale)
            clearReading("Sensor data unavailable.")
            return
        }
        val value = if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) filtered?.smooth(sample) ?: sample else sample
        filtered = value
        showReading(value)
        handler.removeCallbacks(stale)
        handler.postDelayed(stale, 2000L)
    }

    private fun showReading(value: GravityVector, snap: Boolean = false) {
        val angles = reference.angles(value)
        if (angles == null) {
            clearReading("Sensor data unavailable.")
            return
        }
        latest = value
        horizon.show(angles, snap)
        pitch.text = format(angles.pitch)
        roll.text = format(angles.roll)
        status.text = if (calibrated) "Calibrated • device-relative" else "Uncalibrated • device-relative"
        calibration.isEnabled = true
        reset.isEnabled = calibrated
    }

    private fun clearReading(message: String) {
        horizon.clear()
        latest = null
        filtered = null
        pitch.text = "—"
        roll.text = "—"
        status.text = message
        calibration.isEnabled = false
        reset.isEnabled = false
    }

    private fun format(angle: Double) = String.format(Locale.US, "%+.1f°", if (kotlin.math.abs(angle) < 0.05) 0.0 else angle)

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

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
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(RegionalPreferences(newBase).localizedContext(newBase))
    }


    private var manager: SensorManager? = null
    private var sensor: Sensor? = null
    private var listening = false
    private var rotation = 0
    private var reference = TiltReference.horizontal()
    private var calibrated = false
    private var filtered: GravityVector? = null
    private var latest: GravityVector? = null
    private lateinit var rollGauge: VehicleGaugeView
    private lateinit var pitchGauge: VehicleGaugeView
    private lateinit var pitch: TextView
    private lateinit var roll: TextView
    private lateinit var status: TextView
    private lateinit var calibration: Button
    private lateinit var reset: Button
    private val handler = Handler(Looper.getMainLooper())
    private val stale = Runnable { clearReading(this@InclinometerActivity.getString(R.string.text_waiting_for_sensor_data_9f7a0)) }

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
        ui.label(body, this@InclinometerActivity.getString(R.string.text_inclinometer_58947), 28f, medium = true)
        val card = ui.card(body)
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val sideBySide = landscape && resources.configuration.screenWidthDp >= 480 &&
            resources.configuration.fontScale <= 1.3f
        val gauges = LinearLayout(this).apply {
            orientation = if (sideBySide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        }
        card.addView(gauges, LinearLayout.LayoutParams(-1, -2))
        fun reading(label: String, gauge: VehicleGaugeView): TextView {
            val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            gauges.addView(group, if (sideBySide) LinearLayout.LayoutParams(0, -2, 1f).apply {
                if (gauge.axis == GaugeAxis.PITCH) marginStart = ui.dp(8)
            } else LinearLayout.LayoutParams(-1, -2).apply {
                if (gauge.axis == GaugeAxis.PITCH) topMargin = ui.dp(12)
            })
            ui.label(group, label, 16f, ui.muted).gravity = Gravity.CENTER
            group.addView(gauge, LinearLayout.LayoutParams(-1, ui.dp(if (sideBySide) 180 else 200)))
            return ui.label(group, "—", 30f, medium = true).apply { gravity = Gravity.CENTER }
        }
        rollGauge = VehicleGaugeView(this, GaugeAxis.ROLL)
        pitchGauge = VehicleGaugeView(this, GaugeAxis.PITCH)
        roll = reading(this@InclinometerActivity.getString(R.string.text_roll_03d4b), rollGauge)
        pitch = reading(this@InclinometerActivity.getString(R.string.text_pitch_a6c2d), pitchGauge)
        status = ui.label(body, this@InclinometerActivity.getString(R.string.text_waiting_for_sensor_data_9f7a0), 15f, ui.muted)
        calibration = ui.action(body, this@InclinometerActivity.getString(R.string.text_zero_calibration_b1b30), primary = true, icon = R.drawable.ic_check) {
            val value = latest ?: return@action
            val zero = TiltReference.from(value)
            if (zero == null) {
                Toast.makeText(this, this@InclinometerActivity.getString(R.string.text_cannot_calibrate_at_this_orientation_repos_98e8c), Toast.LENGTH_LONG).show()
            } else {
                reference = zero
                calibrated = true
                showReading(value, snap = true)
            }
        }.apply { isEnabled = false }
        reset = ui.action(body, this@InclinometerActivity.getString(R.string.text_reset_calibration_308ef), icon = R.drawable.ic_restore) {
            reference = TiltReference.horizontal()
            calibrated = false
            latest?.let { showReading(it, snap = true) }
        }.apply { isEnabled = false }
        ui.label(body, this@InclinometerActivity.getString(R.string.text_calibrate_while_stationary_with_the_device_9818e), 14f, ui.muted)
        ui.action(body, this@InclinometerActivity.getString(R.string.text_back_b52b3), icon = R.drawable.ic_back) { finish() }
    }

    @Suppress("DEPRECATION")
    private fun screenRotation() = windowManager.defaultDisplay.rotation

    override fun onResume() {
        super.onResume()
        clearReading(this@InclinometerActivity.getString(R.string.text_waiting_for_sensor_data_9f7a0))
        val selected = sensor
        if (selected == null) {
            clearReading(getString(R.string.sensor_unavailable))
            return
        }
        listening = try {
            manager?.registerListener(this, selected, SensorManager.SENSOR_DELAY_UI) == true
        } catch (_: RuntimeException) { false }
        if (!listening) clearReading(this@InclinometerActivity.getString(R.string.text_sensor_could_not_be_accessed_close_and_reo_14e97))
    }

    override fun onPause() {
        listening = false
        manager?.unregisterListener(this)
        handler.removeCallbacks(stale)
        clearReading(this@InclinometerActivity.getString(R.string.text_waiting_for_sensor_data_9f7a0))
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
            rollGauge.clear()
            pitchGauge.clear()
        }
        val sample = GravityVector(event.values[0].toDouble(), event.values[1].toDouble(), event.values[2].toDouble())
            .inScreen(rotation)
        if (sample.normalized() == null) {
            handler.removeCallbacks(stale)
            clearReading(this@InclinometerActivity.getString(R.string.text_sensor_data_unavailable_72187))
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
            clearReading(this@InclinometerActivity.getString(R.string.text_sensor_data_unavailable_72187))
            return
        }
        latest = value
        rollGauge.show(angles.roll, snap)
        pitchGauge.show(angles.pitch, snap)
        pitch.text = format(angles.pitch)
        roll.text = format(angles.roll)
        status.text = if (calibrated) this@InclinometerActivity.getString(R.string.text_calibrated_device_relative_02d67) else this@InclinometerActivity.getString(R.string.text_uncalibrated_device_relative_94ec0)
        calibration.isEnabled = true
        reset.isEnabled = calibrated
    }

    private fun clearReading(message: String) {
        rollGauge.clear()
        pitchGauge.clear()
        latest = null
        filtered = null
        pitch.text = "—"
        roll.text = "—"
        status.text = message
        calibration.isEnabled = false
        reset.isEnabled = false
    }

    private fun format(angle: Double) = String.format(RegionalPreferences(this).locale(), "%+.1f°", if (kotlin.math.abs(angle) < 0.05) 0.0 else angle)

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

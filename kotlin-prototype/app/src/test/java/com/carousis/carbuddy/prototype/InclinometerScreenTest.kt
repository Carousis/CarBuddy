package com.carousis.carbuddy.prototype

import android.content.Context
import android.hardware.Sensor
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
import org.robolectric.shadows.SensorEventBuilder
import org.robolectric.shadows.ShadowSensor
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class InclinometerScreenTest {
    @Test fun noSensorDisablesQuickToolEvenWithoutVehicle() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            val activity = controller.get()
            button(activity.window.decorView, "Tools").performClick()
            val views = views(activity.window.decorView).toList()
            assertNull(inclinometerSensor(sensorManager(activity)))
            assertFalse(views.filterIsInstance<Button>().first { it.text == "Inclinometer" }.isEnabled)
            assertTrue(views.filterIsInstance<TextView>().any { it.text == SENSOR_UNAVAILABLE })
            assertTrue(shadowOf(sensorManager(activity)!!).listeners.isEmpty())
        } finally {
            controller.pause().stop().destroy()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun supportedToolOpensDedicatedScreenWithoutListeningOnHome() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            val activity = controller.get()
            val shadow = shadowOf(sensorManager(activity)!!)
            shadow.addSensor(ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER))
            controller.pause().resume()
            button(activity.window.decorView, "Tools").performClick()
            val tool = button(activity.window.decorView, "Inclinometer")
            assertTrue(tool.isEnabled)
            assertTrue(shadow.listeners.isEmpty())
            tool.performClick()
            assertEquals(InclinometerActivity::class.java.name,
                shadowOf(activity).nextStartedActivity.component!!.className)
        } finally {
            controller.pause().stop().destroy()
            context.deleteDatabase("carbuddy.sqlite")
        }
    }

    @Test fun gravityIsPreferredAndListenerOnlyRunsWhileResumed() {
        val controller = Robolectric.buildActivity(InclinometerActivity::class.java)
        val activity = controller.get()
        val manager = sensorManager(activity)!!
        val shadow = shadowOf(manager)
        val accelerometer = ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        shadow.addSensor(accelerometer)
        assertEquals(accelerometer, inclinometerSensor(manager))
        val gravity = ShadowSensor.newInstance(Sensor.TYPE_GRAVITY)
        shadow.addSensor(gravity)
        assertEquals(gravity, inclinometerSensor(manager))
        controller.setup()
        try {
            assertTrue(shadow.hasListener(activity, gravity))
            assertFalse(shadow.hasListener(activity, accelerometer))
            val gauges = views(activity.window.decorView).filterIsInstance<VehicleGaugeView>().toList()
            assertEquals(listOf(GaugeAxis.ROLL, GaugeAxis.PITCH), gauges.map { it.axis })
            assertTrue(gauges.all { it.displayed == null })
            assertTrue(gauges.none { it.framePending })
            assertFalse(button(activity.window.decorView, "Zero calibration").isEnabled)
            val event = SensorEventBuilder.newBuilder().setSensor(gravity)
                .setValues(floatArrayOf(0f, 0f, 9.81f)).build()
            activity.onSensorChanged(event)
            assertTrue(gauges.all { it.displayed == 0.0 })
            val tilted = SensorEventBuilder.newBuilder().setSensor(gravity)
                .setValues(floatArrayOf(2f, 3f, 9f)).build()
            activity.onSensorChanged(tilted)
            assertTrue(gauges.all { it.framePending })
            shadowOf(Looper.getMainLooper()).idleFor(34, TimeUnit.MILLISECONDS)
            assertTrue(gauges.all { it.displayed!! > 0.0 })
            assertTrue(button(activity.window.decorView, "Zero calibration").isEnabled)
            button(activity.window.decorView, "Zero calibration").performClick()
            assertTrue(button(activity.window.decorView, "Reset calibration").isEnabled)
            assertTrue(gauges.none { it.framePending })
            gauges.forEach { assertEquals(0.0, it.displayed!!, 0.001) }
            assertEquals(2, views(activity.window.decorView).filterIsInstance<TextView>().count { it.text == "+0.0°" })
            shadowOf(Looper.getMainLooper()).idleFor(3, TimeUnit.SECONDS)
            assertFalse(button(activity.window.decorView, "Zero calibration").isEnabled)
            assertEquals(2, views(activity.window.decorView).filterIsInstance<TextView>().count { it.text == "—" })
            assertTrue(gauges.all { it.displayed == null })
            assertTrue(gauges.none { it.framePending })
            activity.onSensorChanged(event)
            activity.onSensorChanged(tilted)
            assertTrue(gauges.all { it.framePending })
            controller.pause()
            assertTrue(gauges.all { it.displayed == null })
            assertTrue(gauges.none { it.framePending })
            assertFalse(shadow.hasListener(activity))
            controller.resume()
            assertTrue(shadow.hasListener(activity, gravity))
        } finally { controller.pause().stop().destroy() }
        assertFalse(shadow.hasListener(activity))
    }

    @Test fun registrationFailureShowsMessageAndNoFakeReading() {
        val controller = Robolectric.buildActivity(InclinometerActivity::class.java)
        val activity = controller.get()
        val shadow = shadowOf(sensorManager(activity)!!)
        shadow.addSensor(ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER))
        shadow.setForceListenersToFail(true)
        controller.setup()
        try {
            assertFalse(shadow.hasListener(activity))
            assertFalse(button(activity.window.decorView, "Zero calibration").isEnabled)
            assertTrue(views(activity.window.decorView).filterIsInstance<TextView>()
                .any { it.text.toString().startsWith("Sensor could not be accessed") })
        } finally { controller.pause().stop().destroy() }
    }

    @Test
    @Config(qualifiers = "w800dp-h480dp-land")
    fun landscapeGaugesAreSideBySide() {
        checkLayout(android.widget.LinearLayout.HORIZONTAL)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port")
    fun portraitGaugesAreStacked() {
        checkLayout(android.widget.LinearLayout.VERTICAL)
    }

    private fun checkLayout(expected: Int) {
        val controller = Robolectric.buildActivity(InclinometerActivity::class.java).setup()
        try {
            val gauges = views(controller.get().window.decorView).filterIsInstance<VehicleGaugeView>().toList()
            assertEquals(2, gauges.size)
            val group = gauges.first().parent.parent as android.widget.LinearLayout
            assertEquals(expected, group.orientation)
            assertSame(group, gauges.last().parent.parent)
        } finally { controller.pause().stop().destroy() }
    }

    private fun button(view: View, text: String) = views(view).filterIsInstance<Button>().first { it.text == text }

    private fun views(view: View): Sequence<View> = sequence {
        yield(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(views(view.getChildAt(i)))
    }
}

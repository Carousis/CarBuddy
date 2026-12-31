package com.carousis.carbuddy.prototype

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import kotlin.math.abs
import kotlin.math.min

internal enum class GaugeAxis { ROLL, PITCH }

/** Stationary gauge with an original car illustration; no assets or continuous animation. */
internal class VehicleGaugeView(context: Context, internal val axis: GaugeAxis) : View(context) {
    internal var displayed: Double? = null
        private set
    private var target: Double? = null
    internal var framePending = false
        private set

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arc = RectF(-69f, -69f, 69f, 69f)
    private val outline = Path().apply {
        if (axis == GaugeAxis.ROLL) {
            moveTo(-43f, 4f); lineTo(-43f, -12f); lineTo(-34f, -34f)
            quadTo(-32f, -39f, -25f, -39f); lineTo(25f, -39f)
            quadTo(32f, -39f, 34f, -34f); lineTo(43f, -12f)
            lineTo(43f, 4f); quadTo(43f, 9f, 37f, 9f)
            lineTo(-37f, 9f); quadTo(-43f, 9f, -43f, 4f)
        } else {
            moveTo(-58f, 8f); lineTo(-58f, -11f); lineTo(-45f, -16f)
            lineTo(-32f, -34f); lineTo(16f, -34f); lineTo(35f, -17f)
            lineTo(52f, -13f); quadTo(58f, -11f, 58f, -4f)
            lineTo(58f, 8f)
        }
        close()
    }
    private val windows = Path().apply {
        if (axis == GaugeAxis.ROLL) {
            moveTo(-28f, -32f); lineTo(28f, -32f)
            lineTo(35f, -16f); lineTo(-35f, -16f); close()
        } else {
            moveTo(-29f, -29f); lineTo(-8f, -29f)
            lineTo(-8f, -16f); lineTo(-39f, -16f); close()
            moveTo(-3f, -29f); lineTo(14f, -29f)
            lineTo(29f, -16f); lineTo(-3f, -16f); close()
        }
    }

    private val frame = object : Runnable {
        override fun run() {
            framePending = false
            val current = displayed ?: return
            val desired = target ?: return
            displayed = easeAngle(current, desired)
            invalidate()
            if (displayed != target) scheduleFrame()
        }
    }

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO // Adjacent native text supplies readings.
    }

    fun show(angle: Double, snap: Boolean = false) {
        if (!angle.isFinite()) { clear(); return }
        val previous = displayed
        target = angle
        // Do not animate through a false zero when crossing the pitch wrap.
        if (snap || previous == null || abs(previous - angle) > 180.0) {
            cancelFrame()
            displayed = angle
            invalidate()
        } else if (previous != angle) {
            scheduleFrame()
        } else {
            cancelFrame()
        }
    }

    private fun scheduleFrame() {
        if (framePending) return
        framePending = true
        postDelayed(frame, 34L)
    }

    private fun cancelFrame() {
        removeCallbacks(frame)
        framePending = false
    }

    fun clear() {
        cancelFrame()
        displayed = null
        target = null
        invalidate()
    }

    override fun onDetachedFromWindow() {
        clear()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val scale = min(width / 180f, height / 160f)
        if (scale <= 0f) return
        val saved = canvas.save()
        canvas.translate(width / 2f, height / 2f)
        canvas.scale(scale, scale)
        fill(0xff18212b.toInt())
        canvas.drawRoundRect(-89f, -79f, 89f, 79f, 12f, 12f, paint)

        stroke(0xff647580.toInt(), 1.5f)
        canvas.drawArc(arc, 180f, 180f, false, paint)
        for (angle in -90..90 step 15) {
            val tick = canvas.save()
            canvas.rotate(angle.toFloat())
            stroke(if (angle == 0) 0xff6cd9a7.toInt() else 0xff8295a5.toInt(), 2f)
            canvas.drawLine(0f, -69f, 0f, if (angle % 30 == 0) -60f else -64f, paint)
            canvas.restoreToCount(tick)
        }
        stroke(0xff77828e.toInt(), 1.5f)
        for (x in -66..60 step 9) canvas.drawLine(x.toFloat(), 0f, x + 4f, 0f, paint)

        val angle = displayed
        if (angle == null) {
            fill(0xffb7c4cf.toInt())
            paint.textSize = 12f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("No reading", 0f, 27f, paint)
        } else {
            val car = canvas.save()
            // Positive angles mean the right edge / nose (both shown on the right) rises.
            canvas.rotate(vehicleRotation(angle))
            drawCar(canvas)
            canvas.restoreToCount(car)
        }
        canvas.restoreToCount(saved)
    }

    private fun drawCar(canvas: Canvas) {
        if (axis == GaugeAxis.ROLL) {
            fill(0xff53616e.toInt())
            canvas.drawRoundRect(-41f, -2f, -26f, 19f, 4f, 4f, paint)
            canvas.drawRoundRect(26f, -2f, 41f, 19f, 4f, 4f, paint)
        }
        fill(0xffbfccd5.toInt())
        canvas.drawPath(outline, paint)
        stroke(0xffe2e8ed.toInt(), 1f)
        canvas.drawPath(outline, paint)
        fill(0xff354c60.toInt())
        canvas.drawPath(windows, paint)

        if (axis == GaugeAxis.ROLL) {
            fill(0xfffff4c7.toInt())
            canvas.drawRoundRect(-38f, -10f, -21f, -3f, 2f, 2f, paint)
            canvas.drawRoundRect(21f, -10f, 38f, -3f, 2f, 2f, paint)
            fill(0xff41505c.toInt())
            canvas.drawRoundRect(-15f, -10f, 15f, 2f, 2f, 2f, paint)
        } else {
            for (x in -34..34 step 68) {
                val center = x.toFloat()
                fill(0xff3b4855.toInt())
                canvas.drawCircle(center, 8f, 12f, paint)
                stroke(0xff9daab5.toInt(), 1.5f)
                canvas.drawCircle(center, 8f, 12f, paint)
                fill(0xffaab7c1.toInt())
                canvas.drawCircle(center, 8f, 4.5f, paint)
            }
            fill(0xfffff4c7.toInt())
            canvas.drawRoundRect(48f, -10f, 56f, -5f, 1f, 1f, paint)
        }
    }

    private fun fill(color: Int) {
        paint.style = Paint.Style.FILL
        paint.color = color
    }

    private fun stroke(color: Int, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.color = color
        paint.strokeWidth = width
        paint.strokeJoin = Paint.Join.ROUND
    }
}

package com.carousis.carbuddy.prototype

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.view.View
import kotlin.math.abs
import kotlin.math.min

/** Small, event-driven artificial horizon. No bitmaps, animator loop or sensor ownership. */
internal class HorizonView(context: Context) : View(context) {
    internal var displayed: Tilt? = null
        private set
    private var target: Tilt? = null
    internal var framePending = false
        private set

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clip = Path().apply { addCircle(0f, 0f, 112f, Path.Direction.CW) }
    private val marker = Path().apply {
        moveTo(-75f, 0f); lineTo(-30f, 0f); lineTo(-17f, 13f); lineTo(-9f, 13f)
        moveTo(9f, 13f); lineTo(17f, 13f); lineTo(30f, 0f); lineTo(75f, 0f)
    }
    private val pointer = Path().apply {
        moveTo(-7f, -110f); lineTo(7f, -110f); lineTo(0f, -99f); close()
    }
    private val sky = LinearGradient(0f, -180f, 0f, 0f,
        0xff174c83.toInt(), 0xff78b7e8.toInt(), Shader.TileMode.CLAMP)

    private val frame = object : Runnable {
        override fun run() {
            framePending = false
            val current = displayed ?: return
            val desired = target ?: return
            displayed = easeHorizon(current, desired)
            invalidate()
            if (displayed != target) scheduleFrame()
        }
    }

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO // Numeric readings are accessible separately.
    }

    fun show(tilt: Tilt, snap: Boolean = false) {
        if (!tilt.pitch.isFinite() || !tilt.roll.isFinite()) { clear(); return }
        val previous = displayed
        target = tilt
        // A reference change or angular wrap must not animate through a fictitious zero.
        if (snap || previous == null || abs(previous.pitch - tilt.pitch) > 180.0) {
            cancelFrame()
            displayed = tilt
            invalidate()
        } else if (previous != tilt) scheduleFrame()
    }

    private fun scheduleFrame() {
        if (framePending) return
        framePending = true
        // 34 ms minimum between motion steps (~29 FPS), only while moving.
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
        val size = min(width, height).toFloat()
        if (size <= 0f) return
        val save = canvas.save()
        canvas.translate(width / 2f, height / 2f)
        canvas.scale(size / 270f, size / 270f)

        fill(0xff20262c.toInt())
        canvas.drawCircle(0f, 0f, 126f, paint)
        stroke(0xff626b75.toInt(), 2f)
        canvas.drawCircle(0f, 0f, 126f, paint)
        val tilt = displayed
        if (tilt == null) {
            fill(0xff383f47.toInt())
            canvas.drawCircle(0f, 0f, 112f, paint)
            text(canvas, "No reading", 0f, 5f, 15f)
        } else {
            drawHorizon(canvas, tilt)
            for (angle in 0 until 360 step 10) {
                val tick = canvas.save()
                canvas.rotate(angle.toFloat())
                stroke(0xffd4d9df.toInt(), if (angle % 30 == 0) 2f else 1f)
                canvas.drawLine(0f, -122f, 0f, if (angle % 30 == 0) -113f else -117f, paint)
                canvas.restoreToCount(tick)
            }
            stroke(0xff111820.toInt(), 3f)
            canvas.drawCircle(0f, 0f, 112f, paint)
            // Fixed reference against the moving horizon.
            stroke(0xff20262c.toInt(), 7f)
            canvas.drawPath(marker, paint)
            stroke(0xffffda55.toInt(), 3.5f)
            canvas.drawPath(marker, paint)
            fill(0xffffda55.toInt())
            canvas.drawCircle(0f, 0f, 4f, paint)
            canvas.drawPath(pointer, paint)
        }
        canvas.restoreToCount(save)
    }

    private fun drawHorizon(canvas: Canvas, tilt: Tilt) {
        val save = canvas.save()
        canvas.clipPath(clip)
        // Positive pitch = screen top raised; horizon moves down.
        // Positive roll = screen right raised; horizon slopes down to the right.
        canvas.rotate(tilt.roll.toFloat())
        canvas.translate(0f, tilt.pitch.coerceIn(-90.0, 90.0).toFloat() * 2.5f)
        fill(Color.WHITE)
        paint.shader = sky
        canvas.drawRect(-440f, -440f, 440f, 0f, paint)
        paint.shader = null
        fill(0xff805a36.toInt())
        canvas.drawRect(-440f, 0f, 440f, 440f, paint)
        stroke(Color.WHITE, 3f)
        canvas.drawLine(-440f, 0f, 440f, 0f, paint)
        for (angle in -40..40 step 10) {
            if (angle == 0) continue
            val y = -angle * 2.5f
            val half = if (angle % 20 == 0) 35f else 22f
            stroke(Color.WHITE, 1.5f)
            canvas.drawLine(-half, y, half, y, paint)
            text(canvas, abs(angle).toString(), -half - 12f, y + 4f, 10f)
            text(canvas, abs(angle).toString(), half + 12f, y + 4f, 10f)
        }
        canvas.restoreToCount(save)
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

    private fun text(canvas: Canvas, value: String, x: Float, y: Float, size: Float) {
        fill(Color.WHITE)
        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(value, x, y, paint)
    }
}

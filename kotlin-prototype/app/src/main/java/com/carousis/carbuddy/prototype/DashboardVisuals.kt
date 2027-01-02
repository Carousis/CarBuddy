package com.carousis.carbuddy.prototype

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.widget.LinearLayout
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

internal data class ChartAmount(val label: String, val amount: BigInteger)

// Only display existing report amounts; never copy or recompute service payments.
internal fun expenseSlices(entries: List<ExpenseEntry>): List<ChartAmount> {
    val values = entries.groupBy { if (it.source == ExpenseSource.MANUAL) "Manual · ${it.category}" else it.category }
        .map { (name, rows) -> ChartAmount(name, expenseSummary(rows).known) }
        .filter { it.amount.signum() > 0 }
        .sortedWith(compareByDescending<ChartAmount> { it.amount }.thenBy { it.label })
    return if (values.size <= 6) values else values.take(5) +
        ChartAmount("Other categories", values.drop(5).fold(BigInteger.ZERO) { sum, item -> sum + item.amount })
}

internal fun expenseMonths(entries: List<ExpenseEntry>, range: Pair<String, String>): List<ChartAmount> {
    val amounts = entries.groupBy { it.date.take(7) }.mapValues { expenseSummary(it.value).known }
    val end = range.second.take(7) + "-01"
    val start = maxOf(range.first.take(7) + "-01", addCalendarInterval(end, -11, "month"))
    val result = mutableListOf<ChartAmount>()
    var date = start
    while (date <= end) {
        val month = date.take(7)
        result.add(ChartAmount(month, amounts[month] ?: BigInteger.ZERO))
        if (date == end) break
        date = addCalendarInterval(date, 1, "month")
    }
    return result
}

internal fun chartPalette(ui: UiStyle): IntArray = intArrayOf(
    ui.accentText, if (ui.dark) 0xff65c7a5.toInt() else 0xff208469.toInt(), ui.due,
    if (ui.dark) 0xffbca4f5.toInt() else 0xff7857bd.toInt(), ui.overdue, ui.muted
)

/** Static view: immutable precomputed chart values, no queries, timers or animation in onDraw. */
internal class DashboardChart(
    context: Context, private val ui: UiStyle, private val kind: Kind,
    private val labels: List<String>, private val values: List<Float?>,
    private val colors: IntArray = chartPalette(ui),
    private val comparisonValues: List<Float?> = emptyList()
) : View(context) {
    enum class Kind { DONUT, BAR, LINE, PROGRESS }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = RectF()
    private val max = (values + comparisonValues).filterNotNull().maxOrNull()?.coerceAtLeast(0f) ?: 0f
    private val sum = values.filterNotNull().sum()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return
        paint.style = Paint.Style.FILL
        paint.strokeWidth = ui.dp(2).toFloat()
        when (kind) {
            Kind.DONUT -> {
                val size = minOf(width, height).toFloat()
                val stroke = size * .19f
                bounds.set((width - size + stroke) / 2, (height - size + stroke) / 2,
                    (width + size - stroke) / 2, (height + size - stroke) / 2)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = stroke
                paint.color = ui.background
                canvas.drawOval(bounds, paint)
                if (sum > 0) {
                    var start = -90f
                    values.forEachIndexed { i, value ->
                        val sweep = (value ?: 0f) / sum * 360f
                        paint.color = colors[i % colors.size]
                        if (sweep > 0) canvas.drawArc(bounds, start, sweep, false, paint)
                        start += sweep
                    }
                }
                paint.style = Paint.Style.FILL
            }
            Kind.PROGRESS -> {
                paint.color = ui.background
                canvas.drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), height / 2f, height / 2f, paint)
                paint.color = colors[0]
                val end = width * (values.firstOrNull() ?: 0f).coerceIn(0f, 1f)
                if (end > 0) canvas.drawRoundRect(0f, 0f, end, height.toFloat(), height / 2f, height / 2f, paint)
            }
            Kind.BAR, Kind.LINE -> {
                val left = ui.dp(8).toFloat()
                val right = width - left
                val top = ui.dp(8).toFloat()
                val bottom = height - ui.dp(27).toFloat()
                if (right <= left || bottom <= top || values.isEmpty()) return
                val step = (right - left) / values.size
                paint.color = ui.muted
                paint.alpha = 65
                for (i in 0..3) {
                    val y = top + (bottom - top) * i / 3f
                    canvas.drawLine(left, y, right, y, paint)
                }
                paint.alpha = 255
                val scale = if (max > 0) max else 1f
                fun drawSeries(series: List<Float?>, color: Int, radius: Float) {
                    var lastX = 0f
                    var lastY: Float? = null
                    paint.color = color
                    series.forEachIndexed { i, value ->
                        val x = left + step * (i + .5f)
                        if (value != null) {
                            val y = bottom - (bottom - top) * value / scale
                            if (kind == Kind.BAR) canvas.drawRoundRect(x - step * .32f, y, x + step * .32f,
                                bottom, ui.dp(3).toFloat(), ui.dp(3).toFloat(), paint)
                            else {
                                lastY?.let { canvas.drawLine(lastX, it, x, y, paint) }
                                canvas.drawCircle(x, y, radius, paint)
                            }
                            lastY = y
                        } else lastY = null
                        lastX = x
                    }
                }
                drawSeries(values, colors[0], ui.dp(3).toFloat())
                if (kind == Kind.LINE && comparisonValues.isNotEmpty())
                    drawSeries(comparisonValues, colors[1], ui.dp(2).toFloat())
                paint.color = ui.muted
                paint.textSize = ui.dp(11).toFloat()
                paint.textAlign = Paint.Align.CENTER
                val candidates = if (values.size <= 5) values.indices.toList() else listOf(0, values.lastIndex)
                var previousRight = -1f
                candidates.distinct().forEach { i ->
                    val label = labels.getOrElse(i) { "" }
                    val half = paint.measureText(label) / 2
                    val x = (left + step * (i + .5f)).coerceIn(half, maxOf(half, width - half))
                    if (x - half > previousRight) {
                        canvas.drawText(label, x, height - ui.dp(6).toFloat(), paint)
                        previousRight = x + half + ui.dp(4)
                    }
                }
            }
        }
    }
}

internal fun UiStyle.addProgress(parent: LinearLayout, progress: Float, color: Int) {
    parent.addView(DashboardChart(parent.context, this, DashboardChart.Kind.PROGRESS,
        emptyList(), listOf(progress), intArrayOf(color)).apply {
        contentDescription = "Interval used: ${(progress * 100).toInt()}%"
    }, LinearLayout.LayoutParams(-1, dp(7)).apply { topMargin = dp(5) })
}

internal fun amountRatio(amount: BigInteger, total: BigInteger): Float =
    if (total.signum() == 0) 0f else BigDecimal(amount).divide(BigDecimal(total), 8, RoundingMode.HALF_UP).toFloat()

package com.carousis.carbuddy.prototype

import android.app.ActivityManager
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import android.view.FrameMetrics
import android.view.View
import android.view.ViewTreeObserver
import android.view.Window
import android.widget.Toast
import java.util.Locale

// Activity-owned, on demand only. No periodic sampling outside a benchmark.
internal class PerformanceDiagnostics(
    private val activity: MainActivity,
    private val navigate: (String) -> Boolean,
    private val restore: () -> Unit,
    private val workload: () -> String
) {
    private val handler = Handler(Looper.getMainLooper())
    private val samples = linkedMapOf<String, MutableList<Long>>()
    private var report: String? = null
    private var exportReport: String? = null
    private var worker: Thread? = null
    private var observer: ViewTreeObserver? = null
    private var drawListener: ViewTreeObserver.OnDrawListener? = null
    private var frameListener: Window.OnFrameMetricsAvailableListener? = null
    private var generation = 0
    private var frames = 0
    private var slowFrames = 0
    private var dropped = 0
    private var peakFrameNs = 0L
    private var peakPss = 0
    var running = false
        private set

    private fun pss(): Int = runCatching {
        Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }.totalPss
    }.getOrDefault(-1).takeIf { it > 0 } ?: -1

    private fun pssLabel(value: Int) = if (value > 0) "$value" else "Unavailable"

    @Suppress("DEPRECATION")
    private fun snapshot(): String {
        val memory = ActivityManager.MemoryInfo()
        requireNotNull(activity.getSystemService(ActivityManager::class.java)).getMemoryInfo(memory)
        val runtime = Runtime.getRuntime()
        val config = activity.resources.configuration
        val metrics = activity.resources.displayMetrics
        return buildString {
            appendLine("CarBuddy Performance Diagnostics")
            appendLine("Version: " + activity.packageManager.getPackageInfo(activity.packageName, 0).versionName)
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}; Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("App display: ${metrics.widthPixels} x ${metrics.heightPixels} px; ${config.screenWidthDp} x ${config.screenHeightDp} dp; font scale ${config.fontScale}")
            appendLine("Device RAM total: ${memory.totalMem / 1048576} MiB; available: ${memory.availMem / 1048576} MiB")
            appendLine("Process PSS: ${pssLabel(pss())} KiB; Java heap used: ${(runtime.totalMemory() - runtime.freeMemory()) / 1024} KiB; native allocated: ${runCatching { (Debug.getNativeHeapAllocatedSize() / 1024).toString() }.getOrDefault("Unavailable")} KiB")
            appendLine("Process startup to first draw: ${startupMs?.let { "$it ms" } ?: "Not recorded"}")
            appendLine(runCatching { workload() }.getOrDefault("Current profile counts unavailable"))
            appendLine("Process age: ${(SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()) / 1000}s")
            appendLine("First draw is not external tap-to-display or data-ready time. Warm launch is not measured.")
        }
    }

    fun saveState(state: Bundle) {
        state.putString("diagnosticReport", report)
        state.putString("diagnosticExport", exportReport)
    }

    fun restoreState(state: Bundle?) {
        report = state?.getString("diagnosticReport")
        exportReport = state?.getString("diagnosticExport")
    }

    fun show(pages: List<String>) {
        if (running) return
        val current = snapshot()
        val displayed = report?.let { "$current\nLast benchmark (previous run):\n$it" } ?: current
        AlertDialog.Builder(activity).setTitle("Performance diagnostics")
            .setMessage(displayed + "\nRun only while parked. Back cancels. Real pages are read-only; SQL uses a disposable synthetic database.")
            .setPositiveButton("Run benchmark") { _, _ -> start(pages, current) }
            .setNeutralButton("Export report") { _, _ -> export(displayed) }
            .setNegativeButton("Close", null).show()
    }

    @Suppress("DEPRECATION")
    private fun start(pages: List<String>, baseline: String) {
        if (running || worker?.isAlive == true) {
            Toast.makeText(activity, "Previous benchmark is still stopping.", Toast.LENGTH_SHORT).show()
            return
        }
        running = true
        val run = ++generation
        samples.clear()
        frames = 0; slowFrames = 0; dropped = 0; peakFrameNs = 0
        val initialPss = pss()
        peakPss = initialPss
        val refreshRate = activity.windowManager.defaultDisplay.refreshRate.takeIf { it > 0f } ?: 60f
        val budgetNs = (1_000_000_000.0 / refreshRate).toLong()
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, missed ->
            if (running && generation == run) {
                val duration = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
                dropped += missed
                if (duration >= 0L) {
                    frames++
                    if (duration > budgetNs) slowFrames++
                    peakFrameNs = maxOf(peakFrameNs, duration)
                }
            }
        }
        frameListener = if (runCatching { activity.window.addOnFrameMetricsAvailableListener(listener, handler) }.isSuccess) listener else null
        activity.findViewById<View>(android.R.id.content)?.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        Toast.makeText(activity, "Benchmark running. Press Back to stop.", Toast.LENGTH_LONG).show()
        val sequence = List(3) { pages }.flatten()
        var step = 0
        fun next() {
            if (!running || generation != run) return
            if (step == sequence.size) {
                stopObservation()
                val finalPss = pss()
                val uiResult = buildString {
                    appendLine(baseline)
                    appendLine("\nPage navigation to first draw (ms; 3 rounds, current data):")
                    samples.forEach { (page, values) ->
                        appendLine("$page: ${values.sorted()[values.size / 2]} median, samples ${values.joinToString()}")
                    }
                    appendLine("PSS before/after/peak sampled (KiB): ${pssLabel(initialPss)} / ${pssLabel(finalPss)} / ${pssLabel(maxOf(peakPss, finalPss))}")
                    appendLine("Frames: $frames observed, $slowFrames over refresh budget (${String.format(Locale.US, "%.1f", refreshRate)} Hz), $dropped dropped metric reports")
                    appendLine("Longest observed frame: ${if (frames > 0) "${peakFrameNs / 1_000_000.0} ms" else "Not available"}")
                    appendLine("Frame metrics cover sampled page transitions, not continuous scrolling or proof of a memory leak.")
                }
                // Show Settings while the isolated disk benchmark runs off the UI thread.
                restore()
                val context = activity.applicationContext
                worker = Thread {
                    val result = runCatching { benchmarkSql(context) }
                    handler.post {
                        if (!running || generation != run) return@post
                        report = uiResult + "\nSynthetic manual expense database (ms; incremental inserts, median of 3 reads):\n" +
                            result.fold({ rows -> rows.joinToString("\n") { "${it.records} records: insert ${it.insertMs}, full expense report ${it.reportMs}, first 20 history ${it.historyMs}" } },
                                { "SQL benchmark failed: ${it.javaClass.simpleName}" })
                        finishRun()
                        show(pages)
                    }
                }.also { it.start() }
                return
            }
            val page = sequence[step++]
            val started = SystemClock.elapsedRealtime()
            val root = activity.window.decorView
            val tree = root.viewTreeObserver
            val draw = object : ViewTreeObserver.OnDrawListener {
                private var seen = false
                override fun onDraw() {
                    if (seen || !running || generation != run) return
                    seen = true
                    val duration = SystemClock.elapsedRealtime() - started
                    handler.post {
                        if (!running || generation != run) return@post
                        removeDrawListener()
                        samples.getOrPut(page) { mutableListOf() }.add(duration)
                        peakPss = maxOf(peakPss, pss())
                        // Allow frame metric callbacks to reach the main thread before the next page.
                        handler.postDelayed({ next() }, 250)
                    }
                }
            }
            observer = tree
            drawListener = draw
            tree.addOnDrawListener(draw)
            if (!runCatching { navigate(page) }.getOrDefault(false)) {
                fail("Page could not be rendered: $page", pages)
                return
            }
            val expectedStep = step
            handler.postDelayed({
                if (running && generation == run && step == expectedStep && drawListener != null)
                    fail("No draw callback for $page", pages)
            }, 5000)
        }
        handler.post { next() }
    }

    private fun fail(message: String, pages: List<String>) {
        report = "Benchmark stopped: $message"
        finishRun()
        show(pages)
    }

    private fun removeDrawListener() {
        drawListener?.let { listener ->
            val tree = observer?.takeIf { it.isAlive } ?: activity.window.decorView.viewTreeObserver
            if (tree.isAlive) tree.removeOnDrawListener(listener)
        }
        observer = null
        drawListener = null
    }

    private fun stopObservation() {
        removeDrawListener()
        frameListener?.let { runCatching { activity.window.removeOnFrameMetricsAvailableListener(it) } }
        frameListener = null
    }

    private fun finishRun() {
        stop(restorePage = true)
    }

    fun cancel(restorePage: Boolean = true) {
        if (running) report = "Benchmark cancelled. No complete run recorded."
        stop(restorePage)
    }

    private fun stop(restorePage: Boolean) {
        if (!running) return
        running = false
        generation++
        handler.removeCallbacksAndMessages(null)
        stopObservation()
        worker?.interrupt()
        activity.findViewById<View>(android.R.id.content)?.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
        if (restorePage) restore()
    }

    private fun export(text: String) {
        exportReport = text
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            type = "text/plain"
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_TITLE, "CarBuddy-diagnostics-${today()}.txt")
        }
        try {
            activity.startActivityForResult(intent, EXPORT_REQUEST)
        } catch (_: Exception) {
            exportReport = null
            AlertDialog.Builder(activity).setTitle("File picker unavailable")
                .setMessage("Copy the report to the clipboard instead?")
                .setPositiveButton("Copy") { _, _ ->
                    activity.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("CarBuddy diagnostics", text))
                }.setNegativeButton("Cancel", null).show()
        }
    }

    fun onExportResult(result: Int, data: Intent?) {
        val text = exportReport ?: return
        exportReport = null
        if (result != android.app.Activity.RESULT_OK) return
        val uri = data?.data ?: return
        val saved = runCatching {
            val stream = activity.contentResolver.openOutputStream(uri, "wt") ?: error("Cannot open file")
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
        }.isSuccess
        Toast.makeText(activity, if (saved) "Diagnostics saved." else "Could not save diagnostics.", Toast.LENGTH_LONG).show()
    }

    companion object {
        const val EXPORT_REQUEST = 104
        private var startupMs: Long? = null
        fun recordFirstDraw() {
            if (startupMs == null) startupMs = SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()
        }
    }
}

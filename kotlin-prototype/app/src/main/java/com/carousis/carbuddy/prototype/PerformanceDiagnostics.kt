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

    private fun pssLabel(value: Int) = if (value > 0) "$value" else activity.getString(R.string.text_unavailable_2c9c1)

    @Suppress("DEPRECATION")
    private fun snapshot(): String {
        val memory = ActivityManager.MemoryInfo()
        requireNotNull(activity.getSystemService(ActivityManager::class.java)).getMemoryInfo(memory)
        val runtime = Runtime.getRuntime()
        val config = activity.resources.configuration
        val metrics = activity.resources.displayMetrics
        return buildString {
            appendLine(activity.getString(R.string.text_carbuddy_performance_diagnostics_6238a))
            appendLine(activity.getString(R.string.text_version_cecdc) + activity.packageManager.getPackageInfo(activity.packageName, 0).versionName)
            appendLine(activity.getString(R.string.text_device_arg_arg_android_arg_api_arg_9cedf, Build.MANUFACTURER, Build.MODEL, Build.VERSION.RELEASE, Build.VERSION.SDK_INT))
            appendLine(activity.getString(R.string.text_app_display_arg_x_arg_px_arg_x_arg_dp_font_95f25, metrics.widthPixels, metrics.heightPixels, config.screenWidthDp, config.screenHeightDp, config.fontScale.toString()))
            appendLine(activity.getString(R.string.text_device_ram_total_arg_mib_available_arg_mib_5ed61, memory.totalMem / 1048576, memory.availMem / 1048576))
            appendLine(activity.getString(R.string.text_process_pss_arg_kib_java_heap_used_arg_kib_925e9, pssLabel(pss()), (runtime.totalMemory() - runtime.freeMemory()) / 1024, runCatching { (Debug.getNativeHeapAllocatedSize() / 1024).toString() }.getOrDefault(activity.getString(R.string.text_unavailable_2c9c1))))
            appendLine(activity.getString(R.string.text_process_startup_to_first_draw_arg_a2700, startupMs?.let { "$it ms" } ?: "Not recorded"))
            appendLine(runCatching { workload() }.getOrDefault(activity.getString(R.string.text_current_profile_counts_unavailable_2500f)))
            appendLine(activity.getString(R.string.text_process_age_args_cab35, (SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()) / 1000))
            appendLine(activity.getString(R.string.text_first_draw_is_not_external_tap_to_display__249c2))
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
        val displayed = report?.let { activity.getString(R.string.text_arg_nlast_benchmark_previous_run_narg_8103c, current, it) } ?: current
        AlertDialog.Builder(activity).setTitle(activity.getString(R.string.text_performance_diagnostics_0aecd))
            .setMessage(displayed + activity.getString(R.string.text_nrun_only_while_parked_back_cancels_real_p_c0579))
            .setPositiveButton(activity.getString(R.string.text_run_benchmark_35b26)) { _, _ -> start(pages, current) }
            .setNeutralButton(activity.getString(R.string.text_export_report_0ddb7)) { _, _ -> export(displayed) }
            .setNegativeButton(activity.getString(R.string.text_close_bbfa7), null).show()
    }

    @Suppress("DEPRECATION")
    private fun start(pages: List<String>, baseline: String) {
        if (running || worker?.isAlive == true) {
            Toast.makeText(activity, activity.getString(R.string.text_previous_benchmark_is_still_stopping_78d32), Toast.LENGTH_SHORT).show()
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
        Toast.makeText(activity, activity.getString(R.string.text_benchmark_running_press_back_to_stop_ac952), Toast.LENGTH_LONG).show()
        val sequence = List(3) { pages }.flatten()
        var step = 0
        fun next() {
            if (!running || generation != run) return
            if (step == sequence.size) {
                stopObservation()
                val finalPss = pss()
                val uiResult = buildString {
                    appendLine(baseline)
                    appendLine(activity.getString(R.string.text_npage_navigation_to_first_draw_ms_3_rounds_9e6b3))
                    samples.forEach { (page, values) ->
                        appendLine(activity.getString(R.string.text_arg_arg_median_samples_arg_fcdf6, page, values.sorted()[values.size / 2], values.joinToString()))
                    }
                    appendLine(activity.getString(R.string.text_pss_before_after_peak_sampled_kib_arg_arg__ac4aa, pssLabel(initialPss), pssLabel(finalPss), pssLabel(maxOf(peakPss, finalPss))))
                    appendLine(activity.getString(R.string.text_frames_arg_observed_arg_over_refresh_budge_e9174, frames, slowFrames, String.format(Locale.US, "%.1f", refreshRate), dropped))
                    appendLine(activity.getString(R.string.text_longest_observed_frame_arg_2aae9, if (frames > 0) "${peakFrameNs / 1_000_000.0} ms" else activity.getString(R.string.text_not_available_d1a17)))
                    appendLine(activity.getString(R.string.text_frame_metrics_cover_sampled_page_transitio_f047a))
                }
                // Show Settings while the isolated disk benchmark runs off the UI thread.
                restore()
                val context = activity.applicationContext
                worker = Thread {
                    val result = runCatching { benchmarkSql(context) }
                    handler.post {
                        if (!running || generation != run) return@post
                        report = uiResult + activity.getString(R.string.text_nsynthetic_manual_expense_database_ms_incr_f641d) +
                            result.fold({ rows -> rows.joinToString("\n") { activity.getString(R.string.text_arg_records_insert_arg_full_expense_report_0410d, it.records, it.insertMs, it.reportMs, it.historyMs) } },
                                { activity.getString(R.string.text_sql_benchmark_failed_arg_93490, it.javaClass.simpleName) })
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
                fail(activity.getString(R.string.text_page_could_not_be_rendered_arg_39b8d, page), pages)
                return
            }
            val expectedStep = step
            handler.postDelayed({
                if (running && generation == run && step == expectedStep && drawListener != null)
                    fail(activity.getString(R.string.text_no_draw_callback_for_arg_9e53a, page), pages)
            }, 5000)
        }
        handler.post { next() }
    }

    private fun fail(message: String, pages: List<String>) {
        report = activity.getString(R.string.text_benchmark_stopped_arg_63f0a, message)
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
        if (running) report = activity.getString(R.string.text_benchmark_cancelled_no_complete_run_record_a95ae)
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
            AlertDialog.Builder(activity).setTitle(activity.getString(R.string.text_file_picker_unavailable_b6194))
                .setMessage(activity.getString(R.string.text_copy_the_report_to_the_clipboard_instead_7b245))
                .setPositiveButton(activity.getString(R.string.text_copy_af74f)) { _, _ ->
                    activity.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(activity.getString(R.string.text_carbuddy_diagnostics_5788c), text))
                }.setNegativeButton(activity.getString(R.string.text_cancel_77dfd), null).show()
        }
    }

    fun onExportResult(result: Int, data: Intent?) {
        val text = exportReport ?: return
        exportReport = null
        if (result != android.app.Activity.RESULT_OK) return
        val uri = data?.data ?: return
        val saved = runCatching {
            val stream = activity.contentResolver.openOutputStream(uri, "wt") ?: error(activity.getString(R.string.text_cannot_open_file_1c356))
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
        }.isSuccess
        Toast.makeText(activity, if (saved) activity.getString(R.string.text_diagnostics_saved_a8fd0) else activity.getString(R.string.text_could_not_save_diagnostics_37dad), Toast.LENGTH_LONG).show()
    }

    companion object {
        const val EXPORT_REQUEST = 104
        private var startupMs: Long? = null
        fun recordFirstDraw() {
            if (startupMs == null) startupMs = SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()
        }
    }
}

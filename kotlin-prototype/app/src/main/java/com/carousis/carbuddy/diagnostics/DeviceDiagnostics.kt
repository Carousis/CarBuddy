package com.carousis.carbuddy.diagnostics

import android.app.Activity
import android.app.AlertDialog
import android.os.Debug
import android.os.Process
import android.os.SystemClock
import java.util.Locale

// Same implementation in both labs; CI checks the files are identical.
object DeviceDiagnostics {
    private var startupMs: Long? = null

    fun recordFirstFrame() {
        if (startupMs == null) {
            startupMs = SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()
        }
    }

    fun show(activity: Activity, frameSignal: String) {
        // Sample before creating the dialog, so its UI is not part of this measurement.
        val memory = Debug.MemoryInfo()
        Debug.getMemoryInfo(memory)
        val pss = memory.totalPss
        val age = SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()
        val report = buildString {
            appendLine("Process RAM (PSS): ${String.format(Locale.US, "%.2f", pss / 1024.0)} MiB ($pss KiB)")
            appendLine("Startup estimate: ${startupMs?.let { "$it ms" } ?: "Not recorded"}")
            appendLine("First UI signal: $frameSignal")
            appendLine("Process ID: ${Process.myPid()} · Age: ${age / 1000}s")
            appendLine()
            appendLine("${activity.packageName}")
            appendLine()
            appendLine("PSS is a snapshot of this process, including its share of shared RAM.")
            appendLine("Startup measures process start to first UI signal, not all data ready.")
            append("Close and reopen diagnostics to sample RAM again. Force stop via Android App info or restart the head unit for a new startup sample.")
        }
        AlertDialog.Builder(activity)
            .setTitle("Device diagnostics")
            .setMessage(report)
            .setPositiveButton("Close", null)
            .show()
    }
}

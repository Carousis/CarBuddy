package com.carousis.carbuddy.prototype

import android.app.AlertDialog
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode
import org.robolectric.shadows.ShadowAlertDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class PerformanceDiagnosticsTest {
    @Test fun syntheticSqlUsesRealSchemaAndLeavesExistingDataUnchanged() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use { store ->
                store.addCar(VehicleDetails("Test", "Car", 2004), 1000, today())
                val id = store.activeId()!!
                store.expenses.save(id, today(), "Parking", "Existing expense", 12345, null)
                id
            }
            val before = context.cacheDir.listFiles()?.map { it.name }?.filter { it.startsWith("carbuddy-benchmark-") }?.toSet()
            val samples = benchmarkSql(context)
            assertEquals(listOf(100, 1000, 10000), samples.map { it.records })
            assertTrue(samples.all { it.insertMs >= 0 && it.reportMs >= 0 && it.historyMs >= 0 })
            val after = context.cacheDir.listFiles()?.map { it.name }?.filter { it.startsWith("carbuddy-benchmark-") }?.toSet()
            assertEquals(before, after)
            Store(context).use { store ->
                assertEquals(id, store.activeId())
                assertEquals(12345L, store.expenses.history(id).single().amount)
                assertEquals(1, store.readings(id).size)
                assertTrue(store.diagnosticCounts().contains("manual_expenses=1"))
                assertFalse(store.diagnosticCounts().contains(id))
            }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    @Test fun diagnosticsCanStartAndCancelWithoutWritingToProfile() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        try {
            val id = Store(context).use {
                it.addCar(VehicleDetails("Test", "Car", 2004), 1000, today())
                it.activeId()!!
            }
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            try {
                val activity = controller.get()
                fun buttons() = views(activity.window.decorView).filterIsInstance<Button>()
                fun click(label: String) {
                    assertTrue(buttons().first { it.text.toString() == label && it.isEnabled }.performClick())
                    shadowOf(Looper.getMainLooper()).idle()
                }
                assertTrue(views(activity.window.decorView).filterIsInstance<android.widget.ImageButton>()
                    .single { it.contentDescription == "Settings" }.performClick())
                click("Device diagnostics")
                val dialog = ShadowAlertDialog.getLatestAlertDialog() as AlertDialog
                assertEquals("Run benchmark", dialog.getButton(AlertDialog.BUTTON_POSITIVE).text.toString())
                assertEquals("Export report", dialog.getButton(AlertDialog.BUTTON_NEUTRAL).text.toString())
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
                shadowOf(Looper.getMainLooper()).idle()
                activity.onBackPressed()
                shadowOf(Looper.getMainLooper()).idle()
                assertTrue(buttons().any { it.text.toString() == "Device diagnostics" })
                click("Device diagnostics")
                assertTrue((ShadowAlertDialog.getLatestAlertDialog() as AlertDialog).isShowing)
                Store(context).use {
                    assertEquals(id, it.activeId())
                    assertEquals(1, it.readings(id).size)
                    assertTrue(it.expenses.history(id).isEmpty())
                }
            } finally { controller.pause().stop().destroy() }
        } finally { context.deleteDatabase("carbuddy.sqlite") }
    }

    private fun views(root: View): Sequence<View> = sequence {
        yield(root)
        if (root is ViewGroup) for (i in 0 until root.childCount) yieldAll(views(root.getChildAt(i)))
    }
}

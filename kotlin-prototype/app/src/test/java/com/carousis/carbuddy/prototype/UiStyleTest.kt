package com.carousis.carbuddy.prototype

import android.widget.LinearLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class UiStyleTest {
    @Test fun actionsKeepLabelsIconsAndDisabledStateInBothThemes() {
        val context = RuntimeEnvironment.getApplication()
        for (dark in listOf(false, true)) {
            val ui = UiStyle(context, dark)
            val parent = LinearLayout(context)
            var clicks = 0
            val edit = ui.action(parent, "Edit", icon = R.drawable.ic_edit) { clicks++ }
            assertEquals("Edit", edit.text.toString())
            assertNotNull(edit.compoundDrawablesRelative[0])
            assertNotNull(edit.background)
            assertTrue(edit.minimumHeight >= ui.dp(48))
            assertEquals(ui.accentText, edit.currentTextColor)
            assertTrue(edit.performClick())
            edit.isEnabled = false
            assertEquals(ui.muted, edit.currentTextColor)
            val save = ui.action(parent, "Save", primary = true, icon = R.drawable.ic_save) { clicks++ }
            save.isEnabled = false
            assertEquals(ui.muted, save.currentTextColor)
            val compact = ui.compactAction(parent, "Add Expense") { clicks++ }
            assertEquals("Add Expense", compact.text.toString())
            assertNull(compact.compoundDrawablesRelative[0])
            assertEquals(ui.dp(48), compact.layoutParams.height)
            val update = ui.compactAction(parent, "Update odometer", primary = true,
                icon = R.drawable.ic_odometer) { clicks++ }
            assertEquals("Update odometer", update.text.toString())
            assertNotNull(update.compoundDrawablesRelative[0])
            assertEquals(ui.dp(16), update.compoundDrawablesRelative[0].bounds.width())
            assertEquals(-2, update.layoutParams.height)
            assertTrue(update.minimumHeight >= ui.dp(48))
            val settings = ui.iconAction(parent, "Settings", R.drawable.ic_settings) { clicks++ }
            assertEquals("Settings", settings.contentDescription.toString())
            assertNotNull(settings.drawable)
            assertEquals(ui.dp(48), settings.layoutParams.width)
            assertEquals(ui.dp(48), settings.layoutParams.height)
            assertTrue(settings.performClick())
            assertEquals(2, clicks)
        }
    }
    @Test fun linkedCardHasOneAccessibleAction() {
        val context = RuntimeEnvironment.getApplication()
        for (dark in listOf(false, true)) {
            val ui = UiStyle(context, dark)
            val parent = LinearLayout(context)
            var clicks = 0
            val content = ui.linkedCard(parent, "Open record: Fuel") { clicks++ }
            ui.label(content, "Fuel")
            val card = parent.getChildAt(0)
            assertEquals("Open record: Fuel", card.contentDescription)
            assertTrue(card.isClickable)
            assertTrue(card.isFocusable)
            assertTrue(card.performClick())
            assertEquals(1, clicks)
            assertEquals(1, parent.childCount)
            assertTrue(content.getChildAt(0) !is android.widget.Button)
        }
    }

}

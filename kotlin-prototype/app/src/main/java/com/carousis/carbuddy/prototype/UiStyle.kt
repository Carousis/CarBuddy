package com.carousis.carbuddy.prototype

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

// Small shared native style helpers. No business state or extra UI framework.
internal class UiStyle(private val context: Context, val dark: Boolean) {
    private fun color(dark: Boolean, darkId: Int, lightId: Int) =
        context.getColor(if (dark) darkId else lightId)

    val background = color(dark, R.color.dark_background, R.color.light_background)
    val surface = color(dark, R.color.dark_surface, R.color.light_surface)
    val accent = color(dark, R.color.dark_accent, R.color.light_accent)
    val accentText = color(dark, R.color.dark_accent, R.color.light_accent_text)
    val primaryText = color(dark, R.color.dark_text, R.color.light_text)
    val muted = color(dark, R.color.dark_muted, R.color.light_muted)
    val overdue = color(dark, R.color.dark_overdue, R.color.light_overdue)
    val due = color(dark, R.color.dark_due, R.color.light_due)
    private val onAccent = if (dark) context.getColor(R.color.on_accent) else context.getColor(R.color.light_surface)

    fun dimension(id: Int) = context.resources.getDimensionPixelSize(id)
    fun dp(value: Int) = (value * context.resources.displayMetrics.density + 0.5f).toInt()

    private fun shape(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun ripple(fill: Int, radius: Int, foreground: Int) =
        RippleDrawable(ColorStateList.valueOf((foreground and 0x00FFFFFF) or 0x24000000),
            shape(fill, radius), null)

    fun card(parent: LinearLayout, compact: Boolean = false) = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = shape(surface, dimension(R.dimen.card_radius))
        val padding = if (compact) dp(10) else dimension(R.dimen.page_padding)
        setPadding(padding, padding, padding, padding)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = if (compact) dp(6) else dimension(R.dimen.card_gap)
        })
    }

    fun label(parent: LinearLayout, value: String, size: Float = 16f,
              color: Int = primaryText, medium: Boolean = false) = TextView(context).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (medium) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
    }

    fun action(parent: LinearLayout, title: String, primary: Boolean = false,
               onClick: () -> Unit) = Button(context).apply {
        text = title
        isAllCaps = false
        textSize = 16f
        letterSpacing = 0f
        setTextColor(if (primary) onAccent else accentText)
        backgroundTintList = null
        background = ripple(if (primary) accentText else this@UiStyle.background,
            dimension(R.dimen.action_radius), if (primary) onAccent else accentText)
        stateListAnimator = null
        minHeight = dimension(R.dimen.action_height)
        minimumHeight = minHeight
        setPadding(dp(12), dp(10), dp(12), dp(10))
        setOnClickListener { onClick() }
        parent.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }

    fun row(parent: LinearLayout) = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
    }

    fun compactAction(parent: LinearLayout, title: String, primary: Boolean = false, onClick: () -> Unit) =
        action(parent, title, primary, onClick).apply {
            textSize = 13f
            setPadding(dp(4), dp(4), dp(4), dp(4))
            maxLines = 2
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                marginEnd = dp(3)
                topMargin = dp(3)
            }
        }

    fun navigation(title: String, icon: Int, selected: Boolean, onClick: () -> Unit) = Button(context).apply {
        text = title
        isAllCaps = false
        textSize = 12f
        letterSpacing = 0f
        gravity = Gravity.CENTER
        val tint = if (selected) accentText else muted
        setTextColor(tint)
        backgroundTintList = null
        background = ripple(if (selected) this@UiStyle.background else surface, dp(12), tint)
        stateListAnimator = null
        val drawable = context.getDrawable(icon)?.mutate()
        val size = dimension(R.dimen.navigation_icon)
        drawable?.setBounds(0, 0, size, size)
        drawable?.setTint(tint)
        setCompoundDrawables(null, drawable, null, null)
        compoundDrawablePadding = dp(4)
        minWidth = 0
        minimumWidth = 0
        minHeight = dp(60)
        minimumHeight = minHeight
        setPadding(dp(2), dp(6), dp(2), dp(6))
        isSelected = selected
        isEnabled = !selected
        setOnClickListener { onClick() }
    }
}

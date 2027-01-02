package com.carousis.carbuddy.prototype

import android.app.DatePickerDialog
import android.content.Context
import android.text.InputType
import android.widget.EditText
import java.util.Calendar
import java.util.Locale
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.ImageButton
import android.os.Build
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

    private fun shape(color: Int, radius: Int, outline: Int? = null) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
        if (outline != null) setStroke(dp(1), outline)
    }

    private fun ripple(fill: Int, radius: Int, foreground: Int, outline: Int? = null) =
        RippleDrawable(ColorStateList.valueOf((foreground and 0x00FFFFFF) or 0x24000000),
            shape(fill, radius, outline), null)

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

    private fun actionColors(primary: Boolean) = ColorStateList(
        arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
        intArrayOf(muted, if (primary) onAccent else accentText)
    )

    private fun actionBackground(primary: Boolean) = StateListDrawable().apply {
        val radius = dimension(R.dimen.action_radius)
        addState(intArrayOf(-android.R.attr.state_enabled), shape(background, radius, muted))
        addState(intArrayOf(), ripple(if (primary) accentText else background, radius,
            if (primary) onAccent else accentText, if (primary) null else muted))
    }

    private fun actionIcon(icon: Int, size: Int, colors: ColorStateList) =
        context.getDrawable(icon)?.mutate()?.apply {
            setBounds(0, 0, dp(size), dp(size))
            setTintList(colors)
        }

    fun setActionIcon(button: Button, icon: Int, size: Int = 20, gap: Int = 8) {
        button.setCompoundDrawablesRelative(actionIcon(icon, size, button.textColors), null, null, null)
        button.compoundDrawablePadding = dp(gap)
    }

    fun iconAction(parent: LinearLayout, title: String, icon: Int, selected: Boolean = false,
                   onClick: () -> Unit) = ImageButton(context).apply {
        contentDescription = title
        if (Build.VERSION.SDK_INT >= 26) tooltipText = title
        setImageResource(icon)
        imageTintList = ColorStateList.valueOf(if (selected) onAccent else accentText)
        scaleType = android.widget.ImageView.ScaleType.CENTER
        backgroundTintList = null
        background = actionBackground(selected)
        stateListAnimator = null
        isSelected = selected
        minimumWidth = dp(48)
        minimumHeight = dp(48)
        setPadding(dp(12), dp(12), dp(12), dp(12))
        setOnClickListener { onClick() }
        parent.addView(this, LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginStart = dp(8) })
    }

    fun action(parent: LinearLayout, title: String, primary: Boolean = false, icon: Int? = null,
               onClick: () -> Unit) = Button(context).apply {
        text = title
        isAllCaps = false
        textSize = 16f
        letterSpacing = 0f
        val colors = actionColors(primary)
        setTextColor(colors)
        backgroundTintList = null
        background = actionBackground(primary)
        if (icon != null) setActionIcon(this, icon)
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

    fun compactAction(parent: LinearLayout, title: String, primary: Boolean = false, icon: Int? = null,
                      onClick: () -> Unit) =
        action(parent, title, primary, onClick = onClick).apply {
            textSize = 13f
            setPadding(dp(4), dp(4), dp(4), dp(4))
            if (icon != null) {
                setActionIcon(this, icon, size = 16, gap = 4)
                minWidth = 0
                minimumWidth = 0
            } else maxLines = 2
            // Icon rows can grow for wrapped text or larger accessibility fonts.
            layoutParams = LinearLayout.LayoutParams(0, if (icon != null) -2 else dp(48), 1f).apply {
                marginEnd = dp(3)
                topMargin = dp(3)
            }
        }

    // A single selectable card, including its visible chevron, replaces a second navigation button.
    fun linkedCard(parent: LinearLayout, title: String, compact: Boolean = false,
                   onClick: () -> Unit): LinearLayout {
        val card = card(parent, compact)
        card.foreground = RippleDrawable(ColorStateList.valueOf((accentText and 0x00FFFFFF) or 0x24000000),
            null, shape(android.graphics.Color.WHITE, dimension(R.dimen.card_radius)))
        card.contentDescription = title
        card.isFocusable = true
        card.setOnClickListener { onClick() }
        val row = row(card).apply { gravity = Gravity.CENTER_VERTICAL }
        val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        row.addView(content, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(android.widget.ImageView(context).apply {
            setImageResource(R.drawable.ic_forward)
            imageTintList = ColorStateList.valueOf(muted)
            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(24), dp(24)))
        return content
    }

    fun settingAction(parent: LinearLayout, title: String, onClick: () -> Unit) =
        action(parent, title, onClick = onClick).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            setCompoundDrawablesRelative(null, null, actionIcon(R.drawable.ic_forward, 20, textColors), null)
        }

    fun navigationLink(parent: LinearLayout, title: String, icon: Int? = null,
                       onClick: () -> Unit) = action(parent, title, icon = icon, onClick = onClick).apply {
        background = ripple(surface, dp(8), accentText)
        gravity = Gravity.CENTER_VERTICAL or Gravity.START
        setCompoundDrawablesRelative(icon?.let { actionIcon(it, 20, textColors) }, null,
            actionIcon(R.drawable.ic_forward, 20, textColors), null)
        compoundDrawablePadding = dp(8)
        setPadding(dp(4), dp(8), dp(4), dp(8))
        layoutParams = LinearLayout.LayoutParams(-1, -2)
    }

    fun dropdown(parent: LinearLayout, value: String, description: String, onClick: () -> Unit) =
        compactAction(parent, value, onClick = onClick).apply {
            contentDescription = description
            maxLines = Int.MAX_VALUE
            setCompoundDrawablesRelative(null, null, actionIcon(R.drawable.ic_expand, 16, textColors), null)
            layoutParams.height = -2
        }

    fun overviewHeading(parent: LinearLayout, title: String, icon: Int): LinearLayout {
        val heading = row(parent).apply { gravity = Gravity.CENTER_VERTICAL }
        heading.addView(android.widget.ImageView(context).apply {
            setImageResource(icon)
            imageTintList = ColorStateList.valueOf(accentText)
            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LinearLayout.LayoutParams(dp(24), dp(24)).apply { marginEnd = dp(8) })
        label(heading, title, 24f).apply {
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        return heading
    }

    fun pageHeader(parent: LinearLayout, title: String, backLabel: String = context.getString(R.string.text_back_b52b3), back: () -> Unit) {
        val row = row(parent).apply { gravity = Gravity.CENTER_VERTICAL }
        iconAction(row, backLabel, R.drawable.ic_back, onClick = back).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginEnd = dp(10) }
        }
        label(row, title, 26f, medium = true).layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
    }

    fun recordHeader(parent: LinearLayout, title: String,
                     edit: Pair<String, () -> Unit>? = null, delete: Pair<String, () -> Unit>? = null,
                     titleSize: Float = 18f) {
        val row = row(parent).apply { gravity = Gravity.CENTER_VERTICAL }
        label(row, title, titleSize, medium = true).layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        edit?.let { iconAction(row, it.first, R.drawable.ic_edit, onClick = it.second) }
        delete?.let { iconAction(row, it.first, R.drawable.ic_delete, onClick = it.second) }
    }

    fun dateInput(parent: LinearLayout, title: String, value: String?, format: DisplayDates,
                  raw: Boolean = false): EditText {
        label(parent, "$title (${format.pattern})", 14f, medium = true).apply { setPadding(0, dp(8), 0, 0) }
        val row = row(parent).apply { gravity = Gravity.CENTER_VERTICAL }
        val edit = EditText(context).apply {
            minimumHeight = dp(48)
            setTextColor(primaryText)
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
            setText(if (raw) value.orEmpty() else value?.let(format::format).orEmpty())
            row.addView(this, LinearLayout.LayoutParams(0, -2, 1f))
        }
        iconAction(row, context.getString(R.string.text_pick_arg_956ae, title), R.drawable.ic_calendar) {
            val calendar = Calendar.getInstance()
            val iso = runCatching { format.parse(edit.text.toString()) }.getOrNull()
            if (iso != null && iso in "1886-01-01"..today())
                calendar.set(iso.take(4).toInt(), iso.substring(5, 7).toInt() - 1, iso.takeLast(2).toInt())
            DatePickerDialog(context, { _, y, m, d ->
                edit.setText(format.format(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).apply {
                datePicker.minDate = Calendar.getInstance().apply { clear(); set(1886, 0, 1) }.timeInMillis
                datePicker.maxDate = System.currentTimeMillis()
                show()
            }
        }
        return edit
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

package com.carousis.carbuddy.prototype

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(RegionalPreferences(newBase).localizedContext(newBase))
    }


    private enum class Page(val label: String, val icon: Int) {
        HOME("Home", R.drawable.ic_home), GARAGE("Garage", R.drawable.ic_garage),
        MAINTENANCE("Maintenance", R.drawable.ic_maintenance), EXPENSES("Expenses", R.drawable.ic_expenses), TOOLS("Tools", R.drawable.ic_tools), SETTINGS("Settings", R.drawable.ic_settings)
    }
    private fun pageLabel(page: Page): String = getString(when (page) {
        Page.HOME -> R.string.text_home_70f8b
        Page.GARAGE -> R.string.text_garage_f614a
        Page.MAINTENANCE -> R.string.text_maintenance_94de3
        Page.EXPENSES -> R.string.text_expenses_8d437
        Page.TOOLS -> R.string.text_tools_4fa8c
        Page.SETTINGS -> R.string.text_settings_c7f73
    })
    private var page = Page.HOME
    private var store: Store? = null
    private lateinit var body: LinearLayout
    internal lateinit var ui: UiStyle
        private set
    private var historyCarId: String? = null
    private val railWidth = 120
    private val wideNavigation: Boolean
        get() = resources.configuration.run {
            orientation == Configuration.ORIENTATION_LANDSCAPE && screenWidthDp >= 720 && fontScale <= 1.3f
        }
    private val wideOverview: Boolean
        get() = resources.configuration.run {
            orientation == Configuration.ORIENTATION_LANDSCAPE &&
                screenWidthDp - (if (wideNavigation) railWidth else 0) >= 500 && fontScale <= 1.3f
        }
    private var resumedOnce = false
    private val reportScreen by lazy { ExpenseReportScreen(this, ::render, ::openExpenseSource) }
    private val expenseScreen by lazy { ExpenseScreen(this, ::render) }
    private val fuelScreen by lazy { FuelScreen(this, ::render) }
    internal val serviceScreen by lazy { ServiceScreen(this, ::render) }
    private val maintenanceScreen: MaintenanceScreen by lazy { MaintenanceScreen(this, ::render) { page = if (MULTI_VEHICLE_ENABLED) Page.GARAGE else Page.SETTINGS; render() } }
    private val reminderSettings by lazy { ReminderSettingsScreen(this, ::refreshReminderSettings) }
    private val photos by lazy { PhotoStore(applicationContext) }
    private var photoResult: ((Uri) -> Unit)? = null
    private var activeForm: AlertDialog? = null
    private var backupBusy = false
    private var backupDialog: AlertDialog? = null
    private var pendingRestore: BackupPreview? = null
    private var diagnosticState: Bundle? = null
    private var renderFailed = false
    private val diagnostics by lazy {
        PerformanceDiagnostics(this, ::benchmarkPage, ::restoreDiagnosticPage) {
            store?.diagnosticCounts() ?: this@MainActivity.getString(R.string.text_current_profile_unavailable_37590)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Use the persisted preference before inflating views. A failed DB open still gets a retry screen.
        val preference = try { Store(this) { ReminderScheduler.request(applicationContext) }.also { store = it }.theme() } catch (_: Exception) { "system" }
        val dark = preference == "dark" || (preference == "system" &&
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        setTheme(if (dark) R.style.CarBuddyDark else R.style.CarBuddyLight)
        super.onCreate(savedInstanceState)
        ui = UiStyle(this, dark)
        page = Page.entries.firstOrNull { it.name == savedInstanceState?.getString("page") } ?: Page.HOME
        if (!MULTI_VEHICLE_ENABLED && page == Page.GARAGE) page = Page.SETTINGS
        maintenanceScreen.restoreState(savedInstanceState)
        serviceScreen.restoreState(savedInstanceState)
        fuelScreen.restoreState(savedInstanceState)
        expenseScreen.restoreState(savedInstanceState)
        reportScreen.restoreState(savedInstanceState)
        diagnostics.restoreState(savedInstanceState)
        render()
        restoreHistory(savedInstanceState?.getString("historyCarId"))
        if (savedInstanceState == null) ReminderRoute.from(intent)?.let(::openReminder)
        if (savedInstanceState?.getBoolean("formOpen") == true) {
            Toast.makeText(this, this@MainActivity.getString(R.string.text_an_unsaved_form_was_closed_saved_records_a_41858), Toast.LENGTH_LONG).show()
        }
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) {
                if (!goBack()) finish()
            }
        }
        val root = window.decorView
        val observer = root.viewTreeObserver
        observer.addOnDrawListener(object : ViewTreeObserver.OnDrawListener {
            override fun onDraw() {
                PerformanceDiagnostics.recordFirstDraw()
                root.post {
                    if (observer.isAlive) observer.removeOnDrawListener(this)
                    else root.viewTreeObserver.removeOnDrawListener(this)
                }
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        diagnostics.cancel()
        if (backupBusy) return
        val route = ReminderRoute.from(intent) ?: return
        openReminder(route)
    }

    private fun openReminder(route: ReminderRoute) {
        // Never replay a consumed notification link after a configuration recreation.
        setIntent(Intent(this, MainActivity::class.java))
        if (activeForm != null || serviceScreen.isEditing || fuelScreen.isEditing || expenseScreen.isEditing || maintenanceScreen.hasDialog) {
            AlertDialog.Builder(this).setTitle(this@MainActivity.getString(R.string.text_open_reminder_9eff9))
                .setMessage(this@MainActivity.getString(R.string.text_your_current_form_and_any_unsaved_changes__511f0))
                .setNegativeButton(this@MainActivity.getString(R.string.text_keep_editing_d4d9e), null)
                .setPositiveButton(this@MainActivity.getString(R.string.text_open_reminder_f45a9)) { _, _ -> navigateReminder(route) }.show()
        } else navigateReminder(route)
    }

    private fun navigateReminder(route: ReminderRoute) = attempt {
        val db = store ?: Store(this) { ReminderScheduler.request(applicationContext) }.also { store = it }
        val car = db.cars().firstOrNull { it.id == route.vehicleId && !it.archived && (MULTI_VEHICLE_ENABLED || it.id == db.activeId()) }
        if (car == null) {
            Toast.makeText(this, this@MainActivity.getString(R.string.text_vehicle_unavailable_or_archived_28739), Toast.LENGTH_LONG).show()
            return@attempt
        }
        val schedule = route.scheduleId?.takeIf { id -> db.maintenance.schedules(car.id).any { it.id == id } }
        if (route.scheduleId != null && schedule == null) {
            Toast.makeText(this, this@MainActivity.getString(R.string.text_schedule_unavailable_showing_maintenance_f_76cf1), Toast.LENGTH_LONG).show()
        }
        activeForm?.dismiss()
        maintenanceScreen.dismissDialogs()
        serviceScreen.dismissEditor()
        serviceScreen.clear()
        fuelScreen.dismissEditor()
        fuelScreen.clear()
        expenseScreen.dismissEditor()
        expenseScreen.clear()
        reportScreen.clear()
        if (MULTI_VEHICLE_ENABLED && db.activeId() != car.id) db.selectCar(car.id)
        if (route.odometer) {
            page = Page.HOME
            render()
            readingForm(db, car, null)
        } else {
            page = Page.MAINTENANCE
            maintenanceScreen.openReminder(car.id, schedule)
            render()
        }
    }

    override fun onResume() {
        super.onResume()
        ReminderScheduler.request(this)
        if (backupBusy) return
        if (resumedOnce && activeForm == null && !serviceScreen.isEditing && !fuelScreen.isEditing && !expenseScreen.isEditing && historyCarId == null) {
            if (page == Page.SETTINGS && !serviceScreen.isOpen) refreshReminderSettings()
            else if (serviceScreen.isOpen || fuelScreen.isOpen || expenseScreen.isOpen || reportScreen.isOpen || page == Page.EXPENSES || page == Page.HOME || page == Page.TOOLS ||
                (page == Page.MAINTENANCE && !maintenanceScreen.hasDialog)) render()
        }
        resumedOnce = true
    }

    override fun onPause() {
        diagnostics.cancel()
        super.onPause()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean =
        if (diagnostics.running) true else super.dispatchTouchEvent(event)

    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        if (diagnostics.running && event.keyCode != KeyEvent.KEYCODE_BACK) true else super.dispatchKeyEvent(event)

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == ReminderSettingsScreen.PERMISSION_REQUEST) ReminderScheduler.request(this)
        if (requestCode == ReminderSettingsScreen.PERMISSION_REQUEST && page == Page.SETTINGS && !serviceScreen.isEditing) refreshReminderSettings()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        diagnostics.cancel()
        diagnostics.saveState(outState)
        outState.putString("page", page.name)
        outState.putString("historyCarId", historyCarId)
        outState.putBoolean("formOpen", activeForm?.isShowing == true || maintenanceScreen.hasDialog || serviceScreen.isEditing || fuelScreen.isEditing || expenseScreen.isEditing)
        maintenanceScreen.saveState(outState)
        serviceScreen.saveState(outState)
        fuelScreen.saveState(outState)
        expenseScreen.saveState(outState)
        reportScreen.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    // Layout-only configuration changes keep the Activity, dialog inputs and
    // pending document-picker callback alive. Other changes retain normal recreation.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        diagnostics.cancel()
        if (backupBusy) return
        val previousHistory = historyCarId
        render()
        restoreHistory(previousHistory)
    }

    private fun restoreHistory(id: String?) {
        if (id == null) return
        attempt {
            val db = store ?: return@attempt
            db.cars().firstOrNull { it.id == id }?.let { history(db, it) }
        }
    }

    private fun dp(value: Int) = ui.dp(value)

    internal fun column() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val padding = ui.dimension(R.dimen.page_padding)
        setPadding(padding, padding, padding, padding)
    }

    internal fun scroll(content: View) = ScrollView(this).apply { addView(content) }

    internal fun showServiceEditor(root: View, content: LinearLayout) {
        body = content
        setContentView(root)
    }

    internal var displayDates = DisplayDates()
    internal val localText get() = ResourceText(this)
    internal val regional by lazy { RegionalPreferences(this) }
    internal val displayCurrency get() = regional.currency()
    internal val displayUnits get() = regional.units()

    private fun render() {
        if (backupBusy) return
        if (serviceScreen.isEditing || fuelScreen.isEditing || expenseScreen.isEditing) return
        renderFailed = false
        historyCarId = null
        body = column()
        val rail = wideNavigation
        val plainHome = page == Page.HOME && !serviceScreen.isOpen && !fuelScreen.isOpen &&
            !expenseScreen.isOpen && !reportScreen.isOpen
        val compactHome = plainHome && resources.configuration.run {
            fontScale <= 1.15f && if (orientation == Configuration.ORIENTATION_LANDSCAPE)
                screenWidthDp >= 720 && screenHeightDp >= 400 else screenHeightDp >= 700 && screenWidthDp >= 340
        }
        val wideDashboard = wideOverview && !serviceScreen.isOpen && !fuelScreen.isOpen && !expenseScreen.isOpen &&
            !reportScreen.isOpen && (page == Page.EXPENSES ||
            (page == Page.MAINTENANCE && maintenanceScreen.isOverview))
        // Only very short windows need one outer scroll instead of bounded panes.
        val directBody = compactHome || (wideDashboard && resources.configuration.screenHeightDp >= 280)
        if (plainHome || wideDashboard) body.setPadding(dp(8), dp(6), dp(8), dp(6))
        val root = LinearLayout(this).apply {
            orientation = if (rail) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(ui.background)
            val nav = LinearLayout(this@MainActivity).apply {
                orientation = if (rail) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
                setBackgroundColor(ui.surface)
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }
            val destinations = if (MULTI_VEHICLE_ENABLED) Page.entries.filter { it != Page.SETTINGS }
                else listOf(Page.HOME, Page.MAINTENANCE, Page.EXPENSES, Page.TOOLS)
            for (destination in destinations) {
                nav.addView(ui.navigation(pageLabel(destination), destination.icon, page == destination) {
                    serviceScreen.clear()
                    fuelScreen.clear()
                    expenseScreen.clear()
                    reportScreen.clear()
                    if (page == Page.MAINTENANCE) maintenanceScreen.back()
                    page = destination
                    render()
                }, if (rail) LinearLayout.LayoutParams(-1, -2) else LinearLayout.LayoutParams(0, -2, 1f))
            }
            val content: View = if (directBody) body else scroll(body).apply { isFillViewport = true }
            if (rail) {
                addView(if (directBody) nav else scroll(nav).apply { setBackgroundColor(ui.surface) }, LinearLayout.LayoutParams(dp(railWidth), -1))
                addView(content, LinearLayout.LayoutParams(0, -1, 1f))
            } else {
                addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
                addView(nav, LinearLayout.LayoutParams(-1, -2))
            }
        }
        setContentView(root)
        val overview = (page != Page.MAINTENANCE || maintenanceScreen.isOverview) &&
            !serviceScreen.isOpen && !fuelScreen.isOpen && !expenseScreen.isOpen && !reportScreen.isOpen
        if (overview && page != Page.SETTINGS) {
            val header = ui.row(body).apply { gravity = Gravity.CENTER_VERTICAL }
            header.addView(ImageView(this).apply {
                setImageResource(R.drawable.ic_carbuddy)
                contentDescription = "CarBuddy"
            }, LinearLayout.LayoutParams(dp(32), dp(32)))
            header.addView(ImageView(this).apply {
                setImageResource(R.drawable.carbuddy_wordmark)
                scaleType = ImageView.ScaleType.FIT_START
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(0, dp(32), 1f).apply { marginStart = dp(8) })
            ui.iconAction(header, this@MainActivity.getString(R.string.text_settings_c7f73), R.drawable.ic_settings) {
                serviceScreen.clear(); fuelScreen.clear(); expenseScreen.clear(); reportScreen.clear()
                if (page == Page.MAINTENANCE) maintenanceScreen.back()
                page = Page.SETTINGS; render()
            }
            when (page) {
                Page.MAINTENANCE, Page.TOOLS -> ui.overviewHeading(body, pageLabel(page), page.icon)
                Page.HOME, Page.EXPENSES -> Unit
                else -> text(body, pageLabel(page), 20f)
            }
        } else if (overview) {
            ui.pageHeader(body, pageLabel(page)) { goBack() }
        }
        try {
            val db = store ?: Store(this) { ReminderScheduler.request(applicationContext) }.also { store = it }
            displayDates = DisplayDates(db.dateDisplayFormat(), RegionalPreferences(this).locale())
            if (serviceScreen.render(body, db)) return
            if (fuelScreen.isOpen) { fuelScreen.render(body, db); return }
            if (expenseScreen.isOpen) { expenseScreen.render(body, db); return }
            if (reportScreen.isOpen) { reportScreen.render(body, db); return }
            when (page) {
                Page.HOME -> {
                    home(db)
                    if (compactHome) allowHomeOverflow(body, root)
                }
                Page.GARAGE -> if (MULTI_VEHICLE_ENABLED) garage(db) else settings(db)
                Page.MAINTENANCE -> maintenanceScreen.render(body, db, wideDashboard)
                Page.EXPENSES -> expenseHome(db, wideDashboard)
                Page.TOOLS -> quickTools(body)
                Page.SETTINGS -> settings(db)
            }
        } catch (e: Exception) {
            renderFailed = true
            text(body, this@MainActivity.getString(R.string.text_database_error_arg_66a8b, this@MainActivity.localizedError(e) ?: "Could not open database"))
            button(body, this@MainActivity.getString(R.string.text_retry_9f5cd)) { render() }
        }
    }

    // A compact Home has no ScrollView. If actual insets/available space are
    // smaller than the configuration suggested, keep all controls reachable.
    private fun allowHomeOverflow(content: LinearLayout, root: LinearLayout) {
        content.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            if (content.height <= 0 || content.parent !== root) return@addOnLayoutChangeListener
            val last = content.getChildAt(content.childCount - 1) ?: return@addOnLayoutChangeListener
            if (last.bottom + content.paddingBottom <= content.height) return@addOnLayoutChangeListener
            content.post {
                if (body !== content || content.parent !== root) return@post
                val index = root.indexOfChild(content)
                val params = content.layoutParams
                root.removeView(content)
                root.addView(scroll(content).apply { isFillViewport = true }, index, params)
            }
        }
    }

    // Keep two columns even in short windows, but never nest scroll containers.
    internal fun dashboardPanes(parent: LinearLayout, leftWeight: Float): Pair<LinearLayout, LinearLayout> {
        val independent = parent.parent !is ScrollView
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        parent.addView(row, if (independent) LinearLayout.LayoutParams(-1, 0, 1f)
            else LinearLayout.LayoutParams(-1, -2))
        fun pane(weight: Float, gap: Int): LinearLayout {
            val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val panel = if (independent) scroll(content).apply { isFillViewport = true } else content
            row.addView(panel, LinearLayout.LayoutParams(0, if (independent) -1 else -2, weight)
                .apply { marginEnd = dp(gap) })
            return content
        }
        return pane(leftWeight, 8) to pane(1f - leftWeight, 0)
    }

    private fun expenseHome(db: Store, wide: Boolean) {
        val heading = ui.overviewHeading(body, pageLabel(Page.EXPENSES), Page.EXPENSES.icon)
        val car = db.cars().firstOrNull { it.id == db.activeId() && !it.archived }
        if (car == null) {
            ui.label(body, this@MainActivity.getString(R.string.text_create_your_car_profile_in_settings_64c85), color = ui.muted)
            return
        }
        val inline = resources.configuration.run { screenWidthDp >= 340 && fontScale <= 1.2f }
        ui.action(if (inline) heading else body, getString(R.string.text_add_expense_f53d1),
            primary = true, icon = R.drawable.ic_add) { expenseScreen.recordNew(db.expenses, car) }.apply {
            if (inline) {
                textSize = 13f
                ui.setActionIcon(this, R.drawable.ic_add, size = 16, gap = 4)
                setPadding(dp(8), dp(8), dp(8), dp(8))
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(8) }
            }
        }
        val (charts, transactions) = if (wide) dashboardPanes(body, 0.56f) else body to null
        reportScreen.dashboard(charts, db, car.id, transactions) { parent ->
            val history = ui.card(parent, compact = true)
            ui.label(history, getString(R.string.text_history_90ccd), 18f, medium = true)
            ui.navigationLink(history, getString(R.string.text_fuel_log_b42ab), R.drawable.ic_fuel) { fuelScreen.showHistory(car) }
            ui.navigationLink(history, getString(R.string.text_manual_expenses_beb82), R.drawable.ic_expenses) { expenseScreen.showHistory(car) }
        }
    }

    private fun openExpenseSource(entry: ExpenseEntry) = attempt {
        val db = store ?: error(this@MainActivity.getString(R.string.text_database_unavailable_3fded))
        val car = db.cars().firstOrNull { it.id == entry.carId } ?: error(this@MainActivity.getString(R.string.text_vehicle_unavailable_3513d))
        when (entry.source) {
            ExpenseSource.FUEL -> fuelScreen.showRecord(car, entry.id)
            ExpenseSource.MANUAL -> expenseScreen.showRecord(car, entry.id)
            ExpenseSource.SERVICE -> serviceScreen.open(car, entry.id)
        }
    }

    private fun home(db: Store) {
        val active = db.cars().firstOrNull { it.id == db.activeId() && !it.archived }
        if (active == null) {
            val card = ui.card(body, compact = true)
            ui.label(card, this@MainActivity.getString(R.string.text_no_active_car_c250a), 22f, medium = true)
            ui.label(card, this@MainActivity.getString(R.string.text_create_your_car_profile_to_get_started_c6900), color = ui.muted)
            ui.action(card, if (MULTI_VEHICLE_ENABLED) this@MainActivity.getString(R.string.text_add_car_22771) else this@MainActivity.getString(R.string.text_create_car_profile_24771), primary = true, icon = R.drawable.ic_add) {
                page = Page.SETTINGS
                render()
                attempt { vehicleForm(db, null) }
            }
            return
        }
        val wide = wideOverview
        val sections = LinearLayout(this).apply { orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL }
        body.addView(sections, LinearLayout.LayoutParams(-1, -2))
        fun section(first: Boolean) = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            sections.addView(this, if (wide) LinearLayout.LayoutParams(0, -2, 1f).apply {
                if (first) marginEnd = dp(6)
            } else LinearLayout.LayoutParams(-1, -2))
        }
        fun shortLabel(parent: LinearLayout, value: String, size: Float, color: Int = ui.primaryText, medium: Boolean = false) =
            ui.label(parent, value, size, color, medium).apply {
                maxLines = 1; ellipsize = TextUtils.TruncateAt.END
            }
        val left = section(true)
        val vehicle = ui.card(left, compact = true)
        val row = ui.row(vehicle).apply { gravity = Gravity.CENTER_VERTICAL }
        row.addView(ImageView(this).apply {
            val photo = photos.profileThumbnail(active.details.photoPath, dp(64))
            if (photo != null) { setImageBitmap(photo); scaleType = ImageView.ScaleType.CENTER_CROP }
            else { setImageResource(R.drawable.ic_garage); setColorFilter(ui.accentText) }
            contentDescription = this@MainActivity.getString(R.string.text_arg_photo_4e1af, active.details.label)
        }, LinearLayout.LayoutParams(dp(64), dp(64)).apply { marginEnd = dp(8) })
        val identity = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        row.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))
        shortLabel(identity, active.details.label, 18f, medium = true)
        shortLabel(identity, listOfNotNull(active.details.year.toString(), active.details.plate ?: active.details.fuelType).joinToString(" · "), 12f, ui.muted)
        shortLabel(vehicle, active.km?.let { displayUnits.km(it, grouped = true) } ?: this@MainActivity.getString(R.string.text_unknown_odometer_48de2), 30f, medium = true)
        db.latestReadingDate(active.id)?.let { shortLabel(vehicle, this@MainActivity.getString(R.string.text_recorded_arg_7e94c, displayDates.format(it)), 12f, ui.muted) }
        val readings = ui.row(vehicle)
        ui.compactAction(readings, this@MainActivity.getString(R.string.text_update_odometer_79ba6), true, icon = R.drawable.ic_odometer) { attempt { readingForm(db, active, null) } }
        ui.compactAction(readings, this@MainActivity.getString(R.string.text_odometer_history_a6c29), icon = R.drawable.ic_history) { attempt { history(db, active) } }

        val costs = ui.card(left, compact = true)
        val metrics = ui.row(costs)
        fun metric(label: String, value: String, confidence: FuelConfidence? = null) {
            val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            metrics.addView(group, LinearLayout.LayoutParams(0, -2, 1f))
            shortLabel(group, label, 12f, ui.muted)
            shortLabel(group, value, if (confidence == null) 18f else 16f, medium = true)
            confidence?.let { shortLabel(group, localText.label(it), 11f, ui.muted) }
        }
        try {
            val range = FuelPeriod.MONTH.range(today())
            val total = expenseSummary(db.expenseReport.entries(ExpenseFilter(active.id, range)))
            metric(if (total.incomplete > 0) this@MainActivity.getString(R.string.text_month_incomplete_15557) else this@MainActivity.getString(R.string.text_this_month_1b478), displayCurrency.format(total.known))
            val fuel = db.fuel.currentEstimates(active.id)
            metric(this@MainActivity.getString(R.string.text_long_term_0684e), fuel.longTerm.kmPerLiter?.let { displayUnits.economy(it) } ?: "—", fuel.longTerm.confidence)
            metric(this@MainActivity.getString(R.string.text_recent_76eec), fuel.recent.kmPerLiter?.let { displayUnits.economy(it) } ?: "—", fuel.recent.confidence)
        } catch (_: Exception) { metric(this@MainActivity.getString(R.string.text_expenses_8d437), this@MainActivity.getString(R.string.text_unavailable_2c9c1)) }

        val actions = section(false)
        val maintenance = ui.card(actions, compact = true)
        shortLabel(maintenance, this@MainActivity.getString(R.string.text_maintenance_status_a4855), 16f, medium = true)
        try {
            val dashboard = db.maintenance.dashboard(active.id)
            val counts = ui.row(maintenance)
            fun count(label: String, value: Int, color: Int) {
                val group = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    contentDescription = "$label: $value"
                }
                counts.addView(group, LinearLayout.LayoutParams(0, -2, 1f))
                shortLabel(group, value.toString(), 24f, color, true)
                shortLabel(group, label, 11f, ui.muted)
            }
            count(this@MainActivity.getString(R.string.text_overdue_07217), dashboard.count(DashboardStatus.OVERDUE), ui.overdue)
            count(this@MainActivity.getString(R.string.text_due_soon_73e92), dashboard.count(DashboardStatus.DUE) + dashboard.count(DashboardStatus.DUE_SOON), ui.due)
            count(this@MainActivity.getString(R.string.text_up_to_date_82fb1), dashboard.count(DashboardStatus.UP_TO_DATE), ui.accentText)
            if (dashboard.entries.isEmpty()) shortLabel(maintenance, this@MainActivity.getString(R.string.text_no_schedules_yet_00a68), 13f, ui.muted)
            else dashboard.filtered(DashboardFilter.ATTENTION).firstOrNull()?.let {
                shortLabel(maintenance, "${localText.scheduleName(it.templateId, it.name)} · ${localText.label(it.status)}", 13f, ui.muted)
            }
        } catch (_: Exception) { shortLabel(maintenance, this@MainActivity.getString(R.string.text_maintenance_summary_unavailable_a815a), 13f, ui.muted) }
        val quick = ui.card(actions, compact = true)
        val first = ui.row(quick)
        ui.compactAction(first, this@MainActivity.getString(R.string.text_record_fuel_5f1a8), true, icon = R.drawable.ic_fuel) { fuelScreen.recordNew(db.fuel, active) }
        ui.compactAction(first, this@MainActivity.getString(R.string.text_record_service_3b3b7), true, icon = R.drawable.ic_maintenance) { serviceScreen.recordNew(db.services, active) }
        val second = ui.row(quick)
        ui.compactAction(second, this@MainActivity.getString(R.string.text_add_expense_f53d1), icon = R.drawable.ic_expenses) { expenseScreen.recordNew(db.expenses, active) }
        ui.compactAction(second, this@MainActivity.getString(R.string.text_service_history_c9b5e), icon = R.drawable.ic_history) { serviceScreen.showHistory(active) }
        if (MULTI_VEHICLE_ENABLED) ui.action(quick, this@MainActivity.getString(R.string.text_switch_car_cfa93)) { page = Page.GARAGE; render() }
    }

    private fun quickTools(parent: LinearLayout) {
        val card = ui.card(parent)
        val available = inclinometerSensor(sensorManager(this)) != null
        ui.action(card, this@MainActivity.getString(R.string.text_inclinometer_58947), icon = R.drawable.ic_inclinometer) {
            startActivity(Intent(this, InclinometerActivity::class.java)
                .putExtra("dark", ui.dark))
        }.apply {
            isEnabled = available
        }
        if (!available) ui.label(card, getString(R.string.sensor_unavailable), 14f, ui.muted)
    }

    private fun garage(db: Store) {
        val cars = db.cars()
        val activeId = db.activeId()
        ui.action(body, this@MainActivity.getString(R.string.text_add_car_22771), primary = true, icon = R.drawable.ic_add) { attempt { vehicleForm(db, null) } }
        if (cars.none { !it.archived }) text(body, this@MainActivity.getString(R.string.text_no_active_cars_3ac4b))
        for (car in cars.filter { !it.archived }) {
            val card = ui.card(body)
            carHeader(card, car, car.id == activeId)
            ui.label(card, car.km?.let { displayUnits.km(it, grouped = true) } ?: this@MainActivity.getString(R.string.text_mileage_unavailable_cd87b), 24f, medium = true)
            if (car.id != activeId) ui.action(card, this@MainActivity.getString(R.string.text_select_85982), primary = true) { attempt { db.selectCar(car.id); render() } }
            ui.action(card, this@MainActivity.getString(R.string.text_options_6bf5d), icon = R.drawable.ic_settings) { }.apply {
                setOnClickListener {
                    PopupMenu(this@MainActivity, this).apply {
                        menu.add(this@MainActivity.getString(R.string.text_history_90ccd)).setOnMenuItemClickListener { attempt { history(db, car) }; true }
                        menu.add(this@MainActivity.getString(R.string.text_service_history_c9b5e)).setOnMenuItemClickListener { serviceScreen.showHistory(car); true }
                        menu.add(this@MainActivity.getString(R.string.text_service_book_pdf_633ce)).setOnMenuItemClickListener { openServiceBook(car.id); true }
                        menu.add(this@MainActivity.getString(R.string.text_fuel_log_b42ab)).setOnMenuItemClickListener { fuelScreen.showHistory(car); true }
                        menu.add(this@MainActivity.getString(R.string.text_manual_expenses_beb82)).setOnMenuItemClickListener { expenseScreen.showHistory(car); true }
                        menu.add(this@MainActivity.getString(R.string.text_edit_car_c7323)).setOnMenuItemClickListener { attempt { vehicleForm(db, car) }; true }
                        menu.add(this@MainActivity.getString(R.string.text_archive_2621c)).setOnMenuItemClickListener {
                            confirm(this@MainActivity.getString(R.string.text_archive_car_08097), this@MainActivity.getString(R.string.text_arg_and_its_history_will_be_kept_57a08, car.details.label)) {
                                db.archiveCar(car.id); render()
                            }; true
                        }
                        show()
                    }
                }
            }
        }
        val archived = cars.filter { it.archived }
        if (archived.isNotEmpty()) text(body, this@MainActivity.getString(R.string.text_archived_cars_4bc76), 20f)
        for (car in archived) {
            val card = ui.card(body)
            carHeader(card, car, false)
            ui.action(card, this@MainActivity.getString(R.string.text_view_arg_history_06289, car.details.label)) { attempt { history(db, car) } }
            ui.action(card, this@MainActivity.getString(R.string.text_service_history_c9b5e), icon = R.drawable.ic_history) { serviceScreen.showHistory(car) }
            ui.action(card, this@MainActivity.getString(R.string.text_service_book_pdf_633ce), icon = R.drawable.ic_document) { openServiceBook(car.id) }
            ui.action(card, this@MainActivity.getString(R.string.text_fuel_log_b42ab), icon = R.drawable.ic_fuel) { fuelScreen.showHistory(car) }
            ui.action(card, this@MainActivity.getString(R.string.text_manual_expenses_beb82), icon = R.drawable.ic_expenses) { expenseScreen.showHistory(car) }
        }
    }

    private fun carHeader(parent: LinearLayout, car: Car, active: Boolean) {
        val row = LinearLayout(this).apply { setPadding(0, dp(12), 0, dp(4)) }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            val photo = photos.profileThumbnail(car.details.photoPath, dp(72))
            if (photo != null) setImageBitmap(photo) else { setImageResource(R.drawable.ic_garage); setColorFilter(ui.accent) }
            contentDescription = this@MainActivity.getString(R.string.text_arg_photo_4e1af, car.details.label)
        }
        row.addView(image, LinearLayout.LayoutParams(dp(72), dp(72)))
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        ui.label(labels, car.details.label, 20f, medium = true)
        if (active) ui.label(labels, this@MainActivity.getString(R.string.text_active_vehicle_77deb), 14f, ui.accentText, medium = true)
        ui.label(labels, listOfNotNull("${car.details.brand} ${car.details.model}".takeUnless { it == car.details.label }, car.details.year.toString()).joinToString(" · "), 14f, ui.muted)
        car.details.plate?.let { ui.label(labels, it, 14f, ui.muted) }
        parent.addView(row)
    }

    private fun refreshReminderSettings() {
        val previousScroll = (body.parent as? ScrollView)?.scrollY ?: 0
        render()
        (body.parent as? ScrollView)?.let { view -> view.post { view.scrollTo(0, previousScroll) } }
    }

    private fun settings(db: Store) {
        val profile = ui.card(body)
        val car = db.cars().firstOrNull { it.id == db.activeId() && !it.archived }
        val profileTitle = ui.row(profile).apply { gravity = Gravity.CENTER_VERTICAL }
        ui.label(profileTitle, getString(R.string.text_car_profile_8c427), 20f, medium = true)
            .layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        if (car != null) {
            ui.iconAction(profileTitle, getString(R.string.text_edit_car_profile_ff289), R.drawable.ic_edit) { attempt { vehicleForm(db, car) } }
            carHeader(profile, car, false)
        } else ui.action(profile, getString(R.string.text_create_car_profile_24771), primary = true, icon = R.drawable.ic_add) {
            attempt { vehicleForm(db, null) }
        }
        val appearance = ui.card(body)
        ui.label(appearance, this@MainActivity.getString(R.string.text_appearance_41def), 20f, medium = true)
        val choices = listOf("system", "light", "dark")
        val selected = choices.indexOf(db.theme()).coerceAtLeast(0)
        val themeLabels = listOf(getString(R.string.text_system_bc079), getString(R.string.text_light_a36ef), getString(R.string.text_dark_ae1ef))
        ui.action(appearance, this@MainActivity.getString(R.string.text_theme_arg_4d185, themeLabels[selected])) {
            AlertDialog.Builder(this).setTitle(this@MainActivity.getString(R.string.text_theme_a797e)).setSingleChoiceItems(
                arrayOf(this@MainActivity.getString(R.string.text_system_bc079), this@MainActivity.getString(R.string.text_light_a36ef), this@MainActivity.getString(R.string.text_dark_ae1ef)), selected
            ) { dialog, choice ->
                dialog.dismiss()
                attempt { db.setTheme(choices[choice]); recreate() }
            }.setNegativeButton(this@MainActivity.getString(R.string.text_cancel_77dfd), null).show()
        }
        val regionalCard = ui.card(body)
        ui.label(regionalCard, getString(R.string.ui_regional_settings), 20f, medium = true)
        ui.settingAction(regionalCard, this@MainActivity.getString(R.string.text_date_format_arg_afb13, displayDates.pattern)) {
            val formats = DateDisplayFormat.entries
            AlertDialog.Builder(this).setTitle(this@MainActivity.getString(R.string.text_date_format_94ee8)).setSingleChoiceItems(
                formats.map { "${it.pattern} · ${it.format("2027-01-02", regional.locale())}" }.toTypedArray(), displayDates.ordinal
            ) { dialog, choice ->
                dialog.dismiss()
                attempt { db.setDateDisplayFormat(formats[choice]); render() }
            }.setNegativeButton(this@MainActivity.getString(R.string.text_cancel_77dfd), null).show()
        }
        val languageChoices = listOf("system", "en", "id")
        val languageLabels = listOf(getString(R.string.language_system), "English", "Bahasa Indonesia")
        ui.settingAction(regionalCard, getString(R.string.language_setting, languageLabels[languageChoices.indexOf(regional.language())])) {
            AlertDialog.Builder(this).setTitle(R.string.language_title).setSingleChoiceItems(
                languageLabels.toTypedArray(), languageChoices.indexOf(regional.language())
            ) { dialog, choice ->
                dialog.dismiss()
                regional.setLanguage(languageChoices[choice])
                ReminderScheduler.request(this)
                recreate()
            }.setNegativeButton(android.R.string.cancel, null).show()
        }
        fun unitChoice(title: String, selected: Int, labels: List<String>, change: (Int) -> Unit) {
            ui.settingAction(regionalCard, "$title: ${labels[selected]}") {
                AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(
                    labels.toTypedArray(), selected
                ) { dialog, choice ->
                    dialog.dismiss()
                    change(choice)
                    ReminderScheduler.request(this)
                    render()
                }.setNegativeButton(android.R.string.cancel, null).show()
            }
        }
        val units = displayUnits
        unitChoice(getString(R.string.unit_distance), units.distance.ordinal, DistanceUnit.entries.map { it.symbol }) {
            regional.setDistance(DistanceUnit.entries[it])
        }
        unitChoice(getString(R.string.unit_volume), units.volume.ordinal, VolumeUnit.entries.map { it.symbol }) {
            regional.setVolume(VolumeUnit.entries[it])
        }
        val currency = displayCurrency
        ui.settingAction(regionalCard, this@MainActivity.getString(R.string.text_currency_arg_6250b, currency.code)) {
            val codes = java.util.Currency.getAvailableCurrencies().filter { it.defaultFractionDigits >= 0 }
                .map { it.currencyCode }.sorted()
            AlertDialog.Builder(this).setTitle(this@MainActivity.getString(R.string.text_display_currency_fb2a7)).setSingleChoiceItems(
                codes.toTypedArray(), codes.indexOf(currency.code)
            ) { dialog, choice ->
                dialog.dismiss()
                regional.setCurrency(codes[choice])
                render()
            }.setNegativeButton(this@MainActivity.getString(R.string.text_cancel_77dfd), null)
                .setNeutralButton(this@MainActivity.getString(R.string.text_info_4b631)) { _, _ ->
                    AlertDialog.Builder(this).setMessage(this@MainActivity.getString(R.string.text_only_the_display_symbol_changes_amounts_ar_3af3a))
                        .setPositiveButton(this@MainActivity.getString(R.string.text_ok_9ce3b), null).show()
                }.show()
        }
        reminderSettings.render(body)
        val reports = ui.card(body)
        ui.label(reports, this@MainActivity.getString(R.string.text_reports_88bc3), 20f, medium = true)
        ui.action(reports, this@MainActivity.getString(R.string.text_service_book_pdf_633ce), icon = R.drawable.ic_document) { openServiceBook(car?.id) }.isEnabled = car != null || MULTI_VEHICLE_ENABLED
        val backup = ui.card(body)
        ui.label(backup, this@MainActivity.getString(R.string.text_backup_restore_3bdd4), 20f, medium = true)
        ui.label(backup, this@MainActivity.getString(R.string.text_back_up_records_photos_and_reminders_not_e_c1d86), 14f, ui.muted)
        ui.action(backup, this@MainActivity.getString(R.string.text_create_backup_60e77), primary = true, icon = R.drawable.ic_save) { openBackupPicker(false) }
        ui.action(backup, this@MainActivity.getString(R.string.text_restore_backup_a65ea), icon = R.drawable.ic_restore) { openBackupPicker(true) }
        val system = ui.card(body)
        ui.label(system, this@MainActivity.getString(R.string.text_system_bc079), 20f, medium = true)
        if (diagnostics.running) ui.label(system, this@MainActivity.getString(R.string.text_benchmark_running_press_back_to_stop_ac952), color = ui.muted)
        ui.action(system, this@MainActivity.getString(R.string.text_device_diagnostics_252c3), icon = R.drawable.ic_tools) {
            attempt {
                val pages = listOf("Home", "Maintenance", "Expenses", "Settings") +
                    if (car != null) listOf("Fuel Log") else emptyList()
                diagnostics.show(pages)
            }
        }
    }

    private fun benchmarkPage(name: String): Boolean {
        if (diagnosticState == null) {
            diagnosticState = Bundle().also {
                maintenanceScreen.saveState(it)
                reportScreen.saveState(it)
                fuelScreen.saveState(it)
            }
            maintenanceScreen.restoreState(null)
            reportScreen.restoreState(null)
        }
        serviceScreen.clear()
        expenseScreen.clear()
        fuelScreen.clear()
        reportScreen.clear()
        page = when (name) {
            "Home" -> Page.HOME
            "Maintenance" -> Page.MAINTENANCE
            "Expenses", "Fuel Log" -> Page.EXPENSES
            "Settings" -> Page.SETTINGS
            else -> return false
        }
        if (name == "Fuel Log") {
            val db = store ?: return false
            val car = db.cars().firstOrNull { it.id == db.activeId() && !it.archived } ?: return false
            fuelScreen.showHistory(car)
        } else render()
        return !renderFailed
    }

    private fun restoreDiagnosticPage() {
        diagnosticState?.let {
            maintenanceScreen.restoreState(it)
            reportScreen.restoreState(it)
            fuelScreen.restoreState(it)
        }
        diagnosticState = null
        page = Page.SETTINGS
        render()
    }

    private fun openServiceBook(carId: String? = null) {
        startActivity(Intent(this, ServiceBookActivity::class.java)
            .putExtra("dark", ui.dark).putExtra("carId", carId))
    }

    private fun openBackupPicker(restore: Boolean) = attempt {
        if (backupBusy) return@attempt
        val intent = Intent(if (restore) Intent.ACTION_OPEN_DOCUMENT else Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = if (restore) "*/*" else "application/octet-stream"
            if (!restore) putExtra(Intent.EXTRA_TITLE, "CarBuddy-${today()}.carbuddy")
        }
        startActivityForResult(intent, if (restore) RESTORE_REQUEST else BACKUP_REQUEST)
    }

    // A modal worker prevents writes while taking a closed SQLite snapshot or replacing it.
    private fun <T> backupJob(title: String, closeStore: Boolean, work: () -> T, onCloseFailure: () -> Unit = {}, done: (T) -> Unit) {
        backupBusy = true
        backupDialog = AlertDialog.Builder(this).setTitle(title)
            .setMessage(this@MainActivity.getString(R.string.text_please_wait_keep_carbuddy_open_b01c7)).setCancelable(false).show()
        try {
            if (closeStore) {
                store?.close()
                store = null
            }
        } catch (e: Exception) {
            backupDialog?.dismiss()
            backupDialog = null
            backupBusy = false
            onCloseFailure()
            Toast.makeText(this, this@MainActivity.localizedError(e) ?: this@MainActivity.getString(R.string.text_could_not_close_database_cbf9e), Toast.LENGTH_LONG).show()
            return
        }
        Thread {
            val result = runCatching(work)
            runOnUiThread {
                if (isDestroyed || isFinishing) {
                    (result.getOrNull() as? BackupPreview)?.close()
                    return@runOnUiThread
                }
                backupDialog?.dismiss()
                backupDialog = null
                backupBusy = false
                result.fold(onSuccess = done, onFailure = {
                    render()
                    AlertDialog.Builder(this).setTitle(this@MainActivity.getString(R.string.text_backup_restore_failed_f808f))
                        .setMessage(it.message ?: this@MainActivity.getString(R.string.text_could_not_complete_the_operation_b5a18)).setPositiveButton(this@MainActivity.getString(R.string.text_ok_9ce3b), null).show()
                })
            }
        }.start()
    }

    private fun confirmRestore(preview: BackupPreview) {
        pendingRestore = preview
        backupBusy = true
        fun discard() {
            pendingRestore?.close()
            pendingRestore = null
            backupBusy = false
            backupDialog = null
            render()
        }
        backupDialog = AlertDialog.Builder(this).setTitle(this@MainActivity.getString(R.string.text_replace_all_carbuddy_data_5cc35))
            .setMessage(this@MainActivity.getString(R.string.text_backup_arg_nvehicles_arg_nvehicle_photos_a_f7263, displayDates.timestamp(preview.createdAt), preview.vehicles, preview.photos.size))
            .setNegativeButton(this@MainActivity.getString(R.string.text_cancel_77dfd)) { _, _ -> discard() }
            .setOnCancelListener { discard() }
            .setPositiveButton(this@MainActivity.getString(R.string.text_replace_all_data_b7ef3)) { _, _ ->
                pendingRestore = null
                backupJob(this@MainActivity.getString(R.string.text_restoring_backup_42d5d), true, {
                    preview.use { BackupRestore.restore(applicationContext, it) }
                }, onCloseFailure = { preview.close() }) {
                    ReminderScheduler.request(applicationContext)
                    Toast.makeText(this, this@MainActivity.getString(R.string.text_backup_restored_52ad4), Toast.LENGTH_LONG).show()
                    // Reload theme, repositories and all view state from restored data.
                    page = Page.SETTINGS
                    recreate()
                }
            }.show()
    }

    private fun history(db: Store, previous: Car) {
        val car = db.cars().single { it.id == previous.id }
        historyCarId = car.id
        val root = column()
        root.setBackgroundColor(ui.background)
        ui.pageHeader(root, this@MainActivity.getString(R.string.text_odometer_history_a6c29)) { render() }
        if (MULTI_VEHICLE_ENABLED || car.archived) ui.label(root, car.details.label, 16f, ui.muted)
        if (!car.archived) ui.action(root, this@MainActivity.getString(R.string.text_update_odometer_79ba6), primary = true, icon = R.drawable.ic_odometer) { attempt { readingForm(db, car, null) } }
        val readings = db.readings(car.id)
        if (readings.isEmpty()) text(root, this@MainActivity.getString(R.string.text_no_readings_yet_b9766))
        for ((index, reading) in readings.withIndex()) {
            val card = ui.card(root)
            val title = "${displayDates.format(reading.date)} · ${displayUnits.km(reading.km)}"
            if (!car.archived && reading.source == "manual") {
                ui.recordHeader(card, title,
                    this@MainActivity.getString(R.string.text_edit_53016) to { attempt { readingForm(db, car, reading) } },
                    this@MainActivity.getString(R.string.text_delete_f6fdb) to {
                        confirm(this@MainActivity.getString(R.string.text_delete_reading_6d358), title) { db.deleteReading(car.id, reading.id); history(db, car) }
                    })
            } else ui.recordHeader(card, title)
            ui.label(card, reading.source + if (index == 0) this@MainActivity.getString(R.string.text_latest_reading_b8019) else "", 14f, if (index == 0) ui.accentText else ui.muted)
            reading.notes?.let { ui.label(card, it) }
        }
        setContentView(scroll(root).apply { fitsSystemWindows = true })
    }

    private fun vehicleForm(db: Store, car: Car?) {
        val old = car?.details
        val form = column()
        var selectedPath = old?.photoPath
        var stagedPath: String? = null
        var photoBusy = false
        var committed = false
        val photoView = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP; contentDescription = this@MainActivity.getString(R.string.text_vehicle_photo_751f0) }
        form.addView(photoView, LinearLayout.LayoutParams(dp(96), dp(96)))
        val photoRow = ui.row(form).apply { gravity = Gravity.CENTER_VERTICAL }
        val photoStatus = TextView(this)
        photoRow.addView(photoStatus, LinearLayout.LayoutParams(0, -2, 1f))
        lateinit var removePhoto: android.widget.ImageButton
        fun refreshPhoto() {
            val image = photos.profileThumbnail(selectedPath, dp(96))
            photoView.setImageBitmap(image)
            photoView.visibility = if (image == null) View.GONE else View.VISIBLE
            photoStatus.text = if (selectedPath == null) this@MainActivity.getString(R.string.text_no_photo_optional_b93d5) else this@MainActivity.getString(R.string.text_vehicle_photo_stored_locally_bd880)
            removePhoto.visibility = if (selectedPath == null) View.GONE else View.VISIBLE
        }
        removePhoto = ui.iconAction(photoRow, getString(R.string.text_remove_photo_c8f5e), R.drawable.ic_delete) {
            attempt {
                check(!photoBusy) { getString(R.string.text_please_wait_for_the_photo_46d80) }
                photos.remove(stagedPath); stagedPath = null; selectedPath = null; refreshPhoto()
            }
        }
        refreshPhoto()
        lateinit var dialog: AlertDialog
        button(form, this@MainActivity.getString(R.string.text_choose_photo_4a7ed)) {
            check(!photoBusy) { this@MainActivity.getString(R.string.text_please_wait_for_the_photo_46d80) }
            photoResult = { uri ->
                photoBusy = true
                photoStatus.text = this@MainActivity.getString(R.string.text_preparing_photo_7b0fe)
                Thread {
                    val result = runCatching { photos.save(uri) }
                    runOnUiThread {
                        photoBusy = false
                        if (!dialog.isShowing || isDestroyed) photos.remove(result.getOrNull())
                        else result.onSuccess { path ->
                            photos.remove(stagedPath)
                            stagedPath = path
                            selectedPath = path
                            refreshPhoto()
                        }.onFailure { photoStatus.text = it.message ?: this@MainActivity.getString(R.string.text_could_not_prepare_photo_c3f5f) }
                    }
                }.start()
            }
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE); type = "image/*"
            }, PHOTO_REQUEST)
        }
        ui.label(form, this@MainActivity.getString(R.string.text_vehicle_information_f7586), 20f, medium = true)
        val brand = field(form, this@MainActivity.getString(R.string.text_brand_62b4a), old?.brand)
        val model = field(form, this@MainActivity.getString(R.string.text_model_68c2c), old?.model)
        val year = field(form, this@MainActivity.getString(R.string.text_model_year_9ae36), old?.year?.toString(), true)
        val km = if (car == null) distanceField(form, this@MainActivity.getString(R.string.text_initial_odometer_arg_95cd1, displayUnits.distance.symbol), null) else null
        val date = if (car == null) dateField(form, this@MainActivity.getString(R.string.text_reading_date_ae5f7), today()) else null
        ui.label(form, this@MainActivity.getString(R.string.text_optional_details_da304), 20f, medium = true)
        val nickname = field(form, this@MainActivity.getString(R.string.text_nickname_ce2bd), old?.nickname)
        val plate = field(form, this@MainActivity.getString(R.string.text_plate_2db33), old?.plate)
        val transmission = field(form, this@MainActivity.getString(R.string.text_transmission_ace17), old?.transmission)
        val capacity = field(form, this@MainActivity.getString(R.string.text_engine_capacity_cc_e8836), old?.engineCapacity?.toString(), true)
        val fuel = field(form, this@MainActivity.getString(R.string.text_fuel_type_0e58d), old?.fuelType)
        val tank = field(form, this@MainActivity.getString(R.string.text_fuel_tank_capacity_arg_optional_e0563, displayUnits.volume.symbol), displayUnits.volumeInput(old?.fuelTankCapacityMl), true, decimal = true)
        val purchaseDate = dateField(form, this@MainActivity.getString(R.string.text_purchase_date_a40d8), old?.purchaseDate)
        val purchasePrice = field(form, this@MainActivity.getString(R.string.text_purchase_price_arg_56df0, displayCurrency.code), old?.purchasePrice?.toString(), true)
        dialog = saveForm(if (MULTI_VEHICLE_ENABLED) { if (car == null) this@MainActivity.getString(R.string.text_add_car_22771) else this@MainActivity.getString(R.string.text_edit_car_c7323) } else if (car == null) this@MainActivity.getString(R.string.text_create_car_profile_24771) else this@MainActivity.getString(R.string.text_edit_car_profile_ff289), form, extraDirty = { selectedPath != old?.photoPath || photoBusy }, onDismiss = {
            photoResult = null
            if (!committed) photos.remove(stagedPath)
        }) {
            check(!photoBusy) { this@MainActivity.getString(R.string.text_please_wait_for_the_photo_46d80) }
            val details = VehicleDetails(brand.value().orEmpty(), model.value().orEmpty(),
                year.value()?.toIntOrNull() ?: error(this@MainActivity.getString(R.string.text_enter_a_valid_model_year_2bf6d)), nickname.value(),
                plate.value(), transmission.value(), capacity.optionalNumber(), fuel.value(),
                readIsoDate(purchaseDate), purchasePrice.optionalNumber(), selectedPath, tank.value()?.let(displayUnits::readMl))
            if (car == null) db.addCar(details, readDistance(km!!) ?: error(this@MainActivity.getString(R.string.text_enter_a_valid_odometer_reading_4b314)), readIsoDate(date!!).orEmpty())
            else db.editCar(car.id, details)
            committed = true
            if (car == null && !MULTI_VEHICLE_ENABLED) page = Page.HOME
            val previousPath = old?.photoPath
            if (previousPath != null && previousPath != selectedPath) {
                runCatching { if (db.cars().none { it.details.photoPath == previousPath }) photos.remove(previousPath) }
            }
            render()
        }
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PerformanceDiagnostics.EXPORT_REQUEST) {
            diagnostics.onExportResult(resultCode, data)
            return
        }
        if ((requestCode == BACKUP_REQUEST || requestCode == RESTORE_REQUEST) && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            if (requestCode == BACKUP_REQUEST) {
                backupJob(this@MainActivity.getString(R.string.text_creating_backup_329ef), true, { BackupRestore.export(applicationContext, uri) }) {
                    render()
                    Toast.makeText(this, this@MainActivity.getString(R.string.text_backup_saved_40593), Toast.LENGTH_LONG).show()
                }
            } else {
                backupJob(this@MainActivity.getString(R.string.text_validating_backup_dbc1c), false, { BackupRestore.preview(applicationContext, uri) }, done = ::confirmRestore)
            }
            return
        }
        if (requestCode == PHOTO_REQUEST) {
            val callback = photoResult
            photoResult = null
            if (resultCode == RESULT_OK) data?.data?.let { callback?.invoke(it) }
        }
    }

    private fun readingForm(db: Store, car: Car, reading: Reading?) {
        val form = column()
        if (MULTI_VEHICLE_ENABLED) ui.label(form, car.details.label, 22f, medium = true)
        if (reading == null) ui.label(form, this@MainActivity.getString(R.string.text_last_recorded_arg_8ffaa, car.km?.let { displayUnits.km(it) } ?: this@MainActivity.getString(R.string.text_unknown_bc781)), 14f, ui.muted)
        val km = distanceField(form, this@MainActivity.getString(R.string.text_odometer_arg_4b167, displayUnits.distance.symbol), reading?.km)
        val date = dateField(form, this@MainActivity.getString(R.string.text_date_eb9a4), reading?.date ?: today())
        val notes = field(form, this@MainActivity.getString(R.string.text_notes_optional_4d56c), reading?.notes)
        saveForm(if (reading == null) this@MainActivity.getString(R.string.text_update_odometer_79ba6) else this@MainActivity.getString(R.string.text_edit_reading_b7af3), form) {
            if (reading == null) db.addReading(car.id, readDistance(km) ?: error(this@MainActivity.getString(R.string.text_enter_a_valid_odometer_reading_4b314)), readIsoDate(date).orEmpty(), notes.value())
            else db.editReading(car.id, reading.id, readDistance(km) ?: error(this@MainActivity.getString(R.string.text_enter_a_valid_odometer_reading_4b314)), readIsoDate(date).orEmpty(), notes.value())
            history(db, car)
        }
    }

    internal fun distanceField(parent: LinearLayout, label: String, km: Long?): EditText =
        field(parent, label, displayUnits.distanceInput(km), true)

    internal fun readDistance(edit: EditText): Long? =
        edit.text.toString().trim().takeIf { it.isNotEmpty() }?.let(displayUnits::readKm)

    internal fun dateField(parent: LinearLayout, label: String, value: String?): EditText =
        ui.dateInput(parent, label, value, displayDates)

    internal fun readIsoDate(edit: EditText): String? = displayDates.parse(edit.text.toString())

    internal fun field(parent: LinearLayout, label: String, value: String?, number: Boolean = false, decimal: Boolean = false): EditText {
        ui.label(parent, label, 14f, medium = true).apply { setPadding(0, dp(8), 0, 0) }
        return EditText(this).apply {
            minimumHeight = dp(48)
            setTextColor(ui.primaryText)
            setSingleLine(true)
            inputType = if (number) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT
            if (decimal) decimalInput()
            setText(value.orEmpty())
            parent.addView(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun EditText.value() = text.toString().trim().ifEmpty { null }
    private fun EditText.requiredNumber() = value()?.toLongOrNull() ?: error(this@MainActivity.getString(R.string.text_enter_a_valid_number_89c57))
    private fun EditText.optionalNumber() = value()?.let { it.toLongOrNull() ?: error(this@MainActivity.getString(R.string.text_enter_a_valid_number_89c57)) }

    internal fun saveForm(title: String, form: LinearLayout, extraDirty: () -> Boolean = { false },
                         onDismiss: () -> Unit = {}, positive: String = this@MainActivity.getString(R.string.text_save_efc00), action: () -> Unit): AlertDialog {
        val initial = formValues(form)
        val dialog = FormDialog(this, title, form, positive) { formValues(form) != initial || extraDirty() }
        activeForm = dialog
        dialog.setOnDismissListener {
            if (activeForm === dialog) activeForm = null
            onDismiss()
        }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener { dialog.cancel() }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val save = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                if (!save.isEnabled) return@setOnClickListener
                save.isEnabled = false
                try { action(); dialog.dismiss() }
                catch (e: Exception) {
                    save.isEnabled = true
                    Toast.makeText(this, this@MainActivity.localizedError(e) ?: this@MainActivity.getString(R.string.text_could_not_save_87513), Toast.LENGTH_LONG).show()
                }
            }
        }
        dialog.show()
        return dialog
    }

    internal fun confirm(title: String, message: String, action: () -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message).setNegativeButton(this@MainActivity.getString(R.string.text_cancel_77dfd), null)
            .setPositiveButton(this@MainActivity.getString(R.string.text_confirm_04a21)) { _, _ -> attempt(action) }.show()
    }

    internal fun attempt(action: () -> Unit) {
        try { action() }
        catch (e: Exception) { AlertDialog.Builder(this).setMessage(this@MainActivity.localizedError(e) ?: this@MainActivity.getString(R.string.text_operation_failed_c4e6e))
            .setPositiveButton(this@MainActivity.getString(R.string.text_ok_9ce3b), null).show() }
    }

    internal fun text(parent: LinearLayout, value: String, size: Float = 16f) {
        parent.addView(TextView(this).apply { text = value; textSize = size })
    }

    internal fun button(parent: LinearLayout, label: String, action: () -> Unit): Button =
        ui.action(parent, label) { attempt(action) }

    private fun goBack(): Boolean {
        if (diagnostics.running) { diagnostics.cancel(); return true }
        if (backupBusy) return true
        if (expenseScreen.backEditor()) return true
        if (fuelScreen.backEditor()) return true
        if (serviceScreen.backEditor()) return true
        if (expenseScreen.back()) { render(); return true }
        if (fuelScreen.back()) { render(); return true }
        if (serviceScreen.back()) { render(); return true }
        if (reportScreen.back()) { render(); return true }
        if (historyCarId != null) { render(); return true }
        if (page == Page.MAINTENANCE && maintenanceScreen.back()) { render(); return true }
        if (page != Page.HOME) { page = Page.HOME; render(); return true }
        return false
    }

    // API 33+ uses OnBackInvokedDispatcher above; keep the legacy path for API 24–32.
    @SuppressLint("GestureBackNavigation")
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        if (Build.VERSION.SDK_INT >= 33 || !goBack()) super.onBackPressed()
    }

    override fun onDestroy() {
        diagnostics.cancel(restorePage = false)
        backupDialog?.dismiss()
        pendingRestore?.close()
        pendingRestore = null
        activeForm?.dismiss()
        serviceScreen.dismissEditor()
        fuelScreen.dismissEditor()
        expenseScreen.dismissEditor()
        if (page == Page.MAINTENANCE) maintenanceScreen.dismissDialogs()
        photoResult = null
        store?.close()
        super.onDestroy()
    }

    private companion object {
        const val PHOTO_REQUEST = 100
        const val BACKUP_REQUEST = 102
        const val RESTORE_REQUEST = 103
    }
}

internal fun EditText.decimalInput() {
    keyListener = android.text.method.DigitsKeyListener.getInstance("0123456789.,")
    setRawInputType(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
}

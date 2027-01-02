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
    private enum class Page(val label: String, val icon: Int) {
        HOME("Home", R.drawable.ic_home), GARAGE("Garage", R.drawable.ic_garage),
        MAINTENANCE("Maintenance", R.drawable.ic_maintenance), EXPENSES("Expenses", R.drawable.ic_expenses), TOOLS("Tools", R.drawable.ic_tools), SETTINGS("Settings", R.drawable.ic_settings)
    }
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
            store?.diagnosticCounts() ?: "Current profile: unavailable"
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
            Toast.makeText(this, "An unsaved form was closed. Saved records are unchanged.", Toast.LENGTH_LONG).show()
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
            AlertDialog.Builder(this).setTitle("Open reminder?")
                .setMessage("Your current form and any unsaved changes will be closed.")
                .setNegativeButton("Keep editing", null)
                .setPositiveButton("Open reminder") { _, _ -> navigateReminder(route) }.show()
        } else navigateReminder(route)
    }

    private fun navigateReminder(route: ReminderRoute) = attempt {
        val db = store ?: Store(this) { ReminderScheduler.request(applicationContext) }.also { store = it }
        val car = db.cars().firstOrNull { it.id == route.vehicleId && !it.archived && (MULTI_VEHICLE_ENABLED || it.id == db.activeId()) }
        if (car == null) {
            Toast.makeText(this, "Vehicle unavailable or archived.", Toast.LENGTH_LONG).show()
            return@attempt
        }
        val schedule = route.scheduleId?.takeIf { id -> db.maintenance.schedules(car.id).any { it.id == id } }
        if (route.scheduleId != null && schedule == null) {
            Toast.makeText(this, "Schedule unavailable. Showing maintenance for this vehicle.", Toast.LENGTH_LONG).show()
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

    internal var displayDates = DateDisplayFormat.DEFAULT
    internal val regional by lazy { RegionalPreferences(this) }
    internal val displayCurrency get() = regional.currency()
        private set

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
                nav.addView(ui.navigation(destination.label, destination.icon, page == destination) {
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
        ui.iconAction(header, "Settings", R.drawable.ic_settings, selected = page == Page.SETTINGS) {
            serviceScreen.clear(); fuelScreen.clear(); expenseScreen.clear(); reportScreen.clear()
            if (page == Page.MAINTENANCE) maintenanceScreen.back()
            page = Page.SETTINGS; render()
        }
        if (page != Page.HOME && (page != Page.MAINTENANCE || maintenanceScreen.isOverview) && !serviceScreen.isOpen && !fuelScreen.isOpen && !expenseScreen.isOpen && !reportScreen.isOpen) text(body, page.label, 20f)
        try {
            val db = store ?: Store(this) { ReminderScheduler.request(applicationContext) }.also { store = it }
            displayDates = db.dateDisplayFormat()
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
            text(body, "Database error: ${e.message ?: "Could not open database"}")
            button(body, "Retry") { render() }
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
        val car = db.cars().firstOrNull { it.id == db.activeId() && !it.archived }
        if (car == null) {
            ui.label(body, "Create your car profile in Settings.", color = ui.muted)
            return
        }
        val shortcuts = ui.row(body)
        ui.compactAction(shortcuts, "Fuel Log") { fuelScreen.showHistory(car) }
        ui.compactAction(shortcuts, "Manual Expenses") { expenseScreen.showHistory(car) }
        ui.compactAction(shortcuts, "Add Expense", true) { expenseScreen.recordNew(db.expenses, car) }
        val (charts, transactions) = if (wide) dashboardPanes(body, 0.56f) else body to null
        reportScreen.dashboard(charts, db, car.id, transactions)
    }

    private fun openExpenseSource(entry: ExpenseEntry) = attempt {
        val db = store ?: error("Database unavailable.")
        val car = db.cars().firstOrNull { it.id == entry.carId } ?: error("Vehicle unavailable.")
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
            ui.label(card, "No active car", 22f, medium = true)
            ui.label(card, "Create your car profile to get started.", color = ui.muted)
            ui.action(card, if (MULTI_VEHICLE_ENABLED) "Add car" else "Create Car Profile", primary = true, icon = R.drawable.ic_add) {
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
            contentDescription = "${active.details.label} photo"
        }, LinearLayout.LayoutParams(dp(64), dp(64)).apply { marginEnd = dp(8) })
        val identity = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        row.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))
        shortLabel(identity, active.details.label, 18f, medium = true)
        shortLabel(identity, listOfNotNull(active.details.year.toString(), active.details.plate ?: active.details.fuelType).joinToString(" · "), 12f, ui.muted)
        shortLabel(vehicle, active.km?.let { String.format(Locale.US, "%,d km", it) } ?: "Unknown odometer", 30f, medium = true)
        db.latestReadingDate(active.id)?.let { shortLabel(vehicle, "Recorded ${displayDates.format(it)}", 12f, ui.muted) }
        val readings = ui.row(vehicle)
        ui.compactAction(readings, "Update odometer", true, icon = R.drawable.ic_odometer) { attempt { readingForm(db, active, null) } }
        ui.compactAction(readings, "Odometer history", icon = R.drawable.ic_history) { attempt { history(db, active) } }

        val costs = ui.card(left, compact = true)
        val metrics = ui.row(costs)
        fun metric(label: String, value: String, confidence: FuelConfidence? = null) {
            val group = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            metrics.addView(group, LinearLayout.LayoutParams(0, -2, 1f))
            shortLabel(group, label, 12f, ui.muted)
            shortLabel(group, value, if (confidence == null) 18f else 16f, medium = true)
            confidence?.let { shortLabel(group, it.label, 11f, ui.muted) }
        }
        try {
            val range = FuelPeriod.MONTH.range(today())
            val total = expenseSummary(db.expenseReport.entries(ExpenseFilter(active.id, range)))
            metric(if (total.incomplete > 0) "Month · incomplete" else "This month", displayCurrency.format(total.known))
            val fuel = db.fuel.currentEstimates(active.id)
            metric("Long-term", fuel.longTerm.kmPerLiter?.let { "${it.toPlainString()} km/L" } ?: "—", fuel.longTerm.confidence)
            metric("Recent", fuel.recent.kmPerLiter?.let { "${it.toPlainString()} km/L" } ?: "—", fuel.recent.confidence)
        } catch (_: Exception) { metric("Expenses", "Unavailable") }

        val actions = section(false)
        val maintenance = ui.card(actions, compact = true)
        shortLabel(maintenance, "Maintenance status", 16f, medium = true)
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
            count("Overdue", dashboard.count(DashboardStatus.OVERDUE), ui.overdue)
            count("Due / soon", dashboard.count(DashboardStatus.DUE) + dashboard.count(DashboardStatus.DUE_SOON), ui.due)
            count("Up to date", dashboard.count(DashboardStatus.UP_TO_DATE), ui.accentText)
            if (dashboard.entries.isEmpty()) shortLabel(maintenance, "No schedules yet.", 13f, ui.muted)
            else dashboard.filtered(DashboardFilter.ATTENTION).firstOrNull()?.let {
                shortLabel(maintenance, "${it.name} · ${it.status.label}", 13f, ui.muted)
            }
        } catch (_: Exception) { shortLabel(maintenance, "Maintenance summary unavailable.", 13f, ui.muted) }
        val quick = ui.card(actions, compact = true)
        val first = ui.row(quick)
        ui.compactAction(first, "Record Fuel", true, icon = R.drawable.ic_fuel) { fuelScreen.recordNew(db.fuel, active) }
        ui.compactAction(first, "Record Service", true, icon = R.drawable.ic_maintenance) { serviceScreen.recordNew(db.services, active) }
        val second = ui.row(quick)
        ui.compactAction(second, "Add Expense", icon = R.drawable.ic_expenses) { expenseScreen.recordNew(db.expenses, active) }
        ui.compactAction(second, "Service History", icon = R.drawable.ic_history) { serviceScreen.showHistory(active) }
        if (MULTI_VEHICLE_ENABLED) ui.action(quick, "Switch car") { page = Page.GARAGE; render() }
    }

    private fun quickTools(parent: LinearLayout) {
        val card = ui.card(parent)
        val available = inclinometerSensor(sensorManager(this)) != null
        ui.action(card, "Inclinometer", icon = R.drawable.ic_inclinometer) {
            startActivity(Intent(this, InclinometerActivity::class.java)
                .putExtra("dark", ui.dark))
        }.apply {
            isEnabled = available
        }
        if (!available) ui.label(card, SENSOR_UNAVAILABLE, 14f, ui.muted)
    }

    private fun garage(db: Store) {
        val cars = db.cars()
        val activeId = db.activeId()
        ui.action(body, "Add car", primary = true, icon = R.drawable.ic_add) { attempt { vehicleForm(db, null) } }
        if (cars.none { !it.archived }) text(body, "No active cars.")
        for (car in cars.filter { !it.archived }) {
            val card = ui.card(body)
            carHeader(card, car, car.id == activeId)
            ui.label(card, car.km?.let { String.format(Locale.US, "%,d km", it) } ?: "Mileage unavailable", 24f, medium = true)
            if (car.id != activeId) ui.action(card, "Select", primary = true) { attempt { db.selectCar(car.id); render() } }
            ui.action(card, "Options", icon = R.drawable.ic_settings) { }.apply {
                setOnClickListener {
                    PopupMenu(this@MainActivity, this).apply {
                        menu.add("History").setOnMenuItemClickListener { attempt { history(db, car) }; true }
                        menu.add("Service History").setOnMenuItemClickListener { serviceScreen.showHistory(car); true }
                        menu.add("Service Book PDF").setOnMenuItemClickListener { openServiceBook(car.id); true }
                        menu.add("Fuel Log").setOnMenuItemClickListener { fuelScreen.showHistory(car); true }
                        menu.add("Manual Expenses").setOnMenuItemClickListener { expenseScreen.showHistory(car); true }
                        menu.add("Edit car").setOnMenuItemClickListener { attempt { vehicleForm(db, car) }; true }
                        menu.add("Archive").setOnMenuItemClickListener {
                            confirm("Archive car?", "${car.details.label} and its history will be kept.") {
                                db.archiveCar(car.id); render()
                            }; true
                        }
                        show()
                    }
                }
            }
        }
        val archived = cars.filter { it.archived }
        if (archived.isNotEmpty()) text(body, "Archived cars", 20f)
        for (car in archived) {
            val card = ui.card(body)
            carHeader(card, car, false)
            ui.action(card, "View ${car.details.label} history") { attempt { history(db, car) } }
            ui.action(card, "Service History", icon = R.drawable.ic_history) { serviceScreen.showHistory(car) }
            ui.action(card, "Service Book PDF", icon = R.drawable.ic_document) { openServiceBook(car.id) }
            ui.action(card, "Fuel Log", icon = R.drawable.ic_fuel) { fuelScreen.showHistory(car) }
            ui.action(card, "Manual Expenses", icon = R.drawable.ic_expenses) { expenseScreen.showHistory(car) }
        }
    }

    private fun carHeader(parent: LinearLayout, car: Car, active: Boolean) {
        val row = LinearLayout(this).apply { setPadding(0, dp(12), 0, dp(4)) }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            val photo = photos.profileThumbnail(car.details.photoPath, dp(72))
            if (photo != null) setImageBitmap(photo) else { setImageResource(R.drawable.ic_garage); setColorFilter(ui.accent) }
            contentDescription = "${car.details.label} photo"
        }
        row.addView(image, LinearLayout.LayoutParams(dp(72), dp(72)))
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        ui.label(labels, car.details.label, 20f, medium = true)
        if (active) ui.label(labels, "Active vehicle", 14f, ui.accentText, medium = true)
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
        ui.label(profile, "Car Profile", 20f, medium = true)
        if (car != null) carHeader(profile, car, false)
        ui.action(profile, if (car == null) "Create Car Profile" else "Edit Car Profile", primary = true,
            icon = if (car == null) R.drawable.ic_add else R.drawable.ic_edit) {
            attempt { vehicleForm(db, car) }
        }
        val appearance = ui.card(body)
        ui.label(appearance, "Appearance", 20f, medium = true)
        val choices = listOf("system", "light", "dark")
        val selected = choices.indexOf(db.theme()).coerceAtLeast(0)
        ui.action(appearance, "Theme: ${choices[selected].replaceFirstChar { it.titlecase(Locale.US) }}") {
            AlertDialog.Builder(this).setTitle("Theme").setSingleChoiceItems(
                arrayOf("System", "Light", "Dark"), selected
            ) { dialog, choice ->
                dialog.dismiss()
                attempt { db.setTheme(choices[choice]); recreate() }
            }.setNegativeButton("Cancel", null).show()
        }
        ui.action(appearance, "Date format: ${displayDates.pattern}") {
            val formats = DateDisplayFormat.entries
            AlertDialog.Builder(this).setTitle("Date format").setSingleChoiceItems(
                formats.map { "${it.pattern} · ${it.format("2027-01-02")}" }.toTypedArray(), displayDates.ordinal
            ) { dialog, choice ->
                dialog.dismiss()
                attempt { db.setDateDisplayFormat(formats[choice]); render() }
            }.setNegativeButton("Cancel", null).show()
        }
        val currency = displayCurrency
        ui.action(appearance, "Currency: ${currency.code}") {
            val codes = java.util.Currency.getAvailableCurrencies().filter { it.defaultFractionDigits >= 0 }
                .map { it.currencyCode }.sorted()
            AlertDialog.Builder(this).setTitle("Display currency").setSingleChoiceItems(
                codes.toTypedArray(), codes.indexOf(currency.code)
            ) { dialog, choice ->
                dialog.dismiss()
                regional.setCurrency(codes[choice])
                render()
            }.setNegativeButton("Cancel", null)
                .setNeutralButton("Info") { _, _ ->
                    AlertDialog.Builder(this).setMessage("Only the display symbol changes. Amounts are not converted.")
                        .setPositiveButton("OK", null).show()
                }.show()
        }
        reminderSettings.render(body)
        val reports = ui.card(body)
        ui.label(reports, "Reports", 20f, medium = true)
        ui.action(reports, "Service Book PDF", icon = R.drawable.ic_document) { openServiceBook(car?.id) }.isEnabled = car != null || MULTI_VEHICLE_ENABLED
        val backup = ui.card(body)
        ui.label(backup, "Backup & Restore", 20f, medium = true)
        ui.label(backup, "Back up records, photos and reminders. Not encrypted; keep it private.", 14f, ui.muted)
        ui.action(backup, "Create backup", primary = true, icon = R.drawable.ic_save) { openBackupPicker(false) }
        ui.action(backup, "Restore backup", icon = R.drawable.ic_restore) { openBackupPicker(true) }
        val system = ui.card(body)
        ui.label(system, "System", 20f, medium = true)
        if (diagnostics.running) ui.label(system, "Benchmark running. Press Back to stop.", color = ui.muted)
        ui.action(system, "Device diagnostics", icon = R.drawable.ic_tools) {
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
            .setMessage("Please wait. Keep CarBuddy open.").setCancelable(false).show()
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
            Toast.makeText(this, e.message ?: "Could not close database.", Toast.LENGTH_LONG).show()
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
                    AlertDialog.Builder(this).setTitle("Backup / restore failed")
                        .setMessage(it.message ?: "Could not complete the operation.").setPositiveButton("OK", null).show()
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
        backupDialog = AlertDialog.Builder(this).setTitle("Replace all CarBuddy data?")
            .setMessage("Backup: ${displayDates.timestamp(preview.createdAt)}\nVehicles: ${preview.vehicles}\nVehicle photos: ${preview.photos.size}\n\nAll current records, photos and settings will be replaced. This cannot be undone without another backup.")
            .setNegativeButton("Cancel") { _, _ -> discard() }
            .setOnCancelListener { discard() }
            .setPositiveButton("Replace all data") { _, _ ->
                pendingRestore = null
                backupJob("Restoring backup", true, {
                    preview.use { BackupRestore.restore(applicationContext, it) }
                }, onCloseFailure = { preview.close() }) {
                    ReminderScheduler.request(applicationContext)
                    Toast.makeText(this, "Backup restored.", Toast.LENGTH_LONG).show()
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
        ui.pageHeader(root, "Odometer history") { render() }
        if (MULTI_VEHICLE_ENABLED || car.archived) ui.label(root, car.details.label, 16f, ui.muted)
        if (!car.archived) ui.action(root, "Add reading", primary = true, icon = R.drawable.ic_add) { attempt { readingForm(db, car, null) } }
        val readings = db.readings(car.id)
        if (readings.isEmpty()) text(root, "No readings yet.")
        for ((index, reading) in readings.withIndex()) {
            val card = ui.card(root)
            val title = "${displayDates.format(reading.date)} · ${reading.km} km"
            if (!car.archived && reading.source == "manual") {
                ui.recordHeader(card, title,
                    "Edit" to { attempt { readingForm(db, car, reading) } },
                    "Delete" to {
                        confirm("Delete reading?", title) { db.deleteReading(car.id, reading.id); history(db, car) }
                    })
            } else ui.recordHeader(card, title)
            ui.label(card, reading.source + if (index == 0) " · Latest reading" else "", 14f, if (index == 0) ui.accentText else ui.muted)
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
        val photoView = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP; contentDescription = "Vehicle photo" }
        form.addView(photoView, LinearLayout.LayoutParams(dp(96), dp(96)))
        val photoStatus = TextView(this)
        form.addView(photoStatus)
        fun refreshPhoto() {
            val image = photos.profileThumbnail(selectedPath, dp(96))
            photoView.setImageBitmap(image)
            photoView.visibility = if (image == null) View.GONE else View.VISIBLE
            photoStatus.text = if (selectedPath == null) "No photo (optional)" else "Vehicle photo stored locally"
        }
        refreshPhoto()
        lateinit var dialog: AlertDialog
        button(form, "Choose photo") {
            check(!photoBusy) { "Please wait for the photo." }
            photoResult = { uri ->
                photoBusy = true
                photoStatus.text = "Preparing photo…"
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
                        }.onFailure { photoStatus.text = it.message ?: "Could not prepare photo." }
                    }
                }.start()
            }
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE); type = "image/*"
            }, PHOTO_REQUEST)
        }
        button(form, "Remove photo") {
            check(!photoBusy) { "Please wait for the photo." }
            photos.remove(stagedPath); stagedPath = null; selectedPath = null; refreshPhoto()
        }
        ui.label(form, "Vehicle information", 20f, medium = true)
        val brand = field(form, "Brand", old?.brand)
        val model = field(form, "Model", old?.model)
        val year = field(form, "Model year", old?.year?.toString(), true)
        val km = if (car == null) field(form, "Initial odometer km", null, true) else null
        val date = if (car == null) dateField(form, "Reading date", today()) else null
        ui.label(form, "Optional details", 20f, medium = true)
        val nickname = field(form, "Nickname", old?.nickname)
        val plate = field(form, "Plate", old?.plate)
        val transmission = field(form, "Transmission", old?.transmission)
        val capacity = field(form, "Engine capacity cc", old?.engineCapacity?.toString(), true)
        val fuel = field(form, "Fuel type", old?.fuelType)
        val tank = field(form, "Fuel tank capacity (L, optional)", old?.fuelTankCapacityMl?.let(::litersLabel), true).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val purchaseDate = dateField(form, "Purchase date", old?.purchaseDate)
        val purchasePrice = field(form, "Purchase price (${displayCurrency.code})", old?.purchasePrice?.toString(), true)
        dialog = saveForm(if (MULTI_VEHICLE_ENABLED) { if (car == null) "Add car" else "Edit car" } else if (car == null) "Create Car Profile" else "Edit Car Profile", form, extraDirty = { selectedPath != old?.photoPath || photoBusy }, onDismiss = {
            photoResult = null
            if (!committed) photos.remove(stagedPath)
        }) {
            check(!photoBusy) { "Please wait for the photo." }
            val details = VehicleDetails(brand.value().orEmpty(), model.value().orEmpty(),
                year.value()?.toIntOrNull() ?: error("Enter a valid model year."), nickname.value(),
                plate.value(), transmission.value(), capacity.optionalNumber(), fuel.value(),
                readIsoDate(purchaseDate), purchasePrice.optionalNumber(), selectedPath, tank.value()?.let(::parseQuantity))
            if (car == null) db.addCar(details, km!!.requiredNumber(), readIsoDate(date!!).orEmpty())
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
                backupJob("Creating backup", true, { BackupRestore.export(applicationContext, uri) }) {
                    render()
                    Toast.makeText(this, "Backup saved.", Toast.LENGTH_LONG).show()
                }
            } else {
                backupJob("Validating backup", false, { BackupRestore.preview(applicationContext, uri) }, done = ::confirmRestore)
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
        if (reading == null) ui.label(form, "Last recorded: ${car.km?.let { "$it km" } ?: "Unknown"}", 14f, ui.muted)
        val km = field(form, "Odometer km", reading?.km?.toString(), true)
        val date = dateField(form, "Date", reading?.date ?: today())
        val notes = field(form, "Notes (optional)", reading?.notes)
        saveForm(if (reading == null) "Add reading" else "Edit reading", form) {
            if (reading == null) db.addReading(car.id, km.requiredNumber(), readIsoDate(date).orEmpty(), notes.value())
            else db.editReading(car.id, reading.id, km.requiredNumber(), readIsoDate(date).orEmpty(), notes.value())
            history(db, car)
        }
    }

    internal fun dateField(parent: LinearLayout, label: String, value: String?): EditText =
        ui.dateInput(parent, label, value, displayDates)

    internal fun readIsoDate(edit: EditText): String? = displayDates.parse(edit.text.toString())

    internal fun field(parent: LinearLayout, label: String, value: String?, number: Boolean = false): EditText {
        ui.label(parent, label, 14f, medium = true).apply { setPadding(0, dp(8), 0, 0) }
        return EditText(this).apply {
            minimumHeight = dp(48)
            setTextColor(ui.primaryText)
            setSingleLine(true)
            inputType = if (number) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT
            setText(value.orEmpty())
            parent.addView(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun EditText.value() = text.toString().trim().ifEmpty { null }
    private fun EditText.requiredNumber() = value()?.toLongOrNull() ?: error("Enter a valid number.")
    private fun EditText.optionalNumber() = value()?.let { it.toLongOrNull() ?: error("Enter a valid number.") }

    internal fun saveForm(title: String, form: LinearLayout, extraDirty: () -> Boolean = { false },
                         onDismiss: () -> Unit = {}, positive: String = "Save", action: () -> Unit): AlertDialog {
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
                    Toast.makeText(this, e.message ?: "Could not save", Toast.LENGTH_LONG).show()
                }
            }
        }
        dialog.show()
        return dialog
    }

    internal fun confirm(title: String, message: String, action: () -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message).setNegativeButton("Cancel", null)
            .setPositiveButton("Confirm") { _, _ -> attempt(action) }.show()
    }

    internal fun attempt(action: () -> Unit) {
        try { action() }
        catch (e: Exception) { AlertDialog.Builder(this).setMessage(e.message ?: "Operation failed")
            .setPositiveButton("OK", null).show() }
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

package com.carousis.carbuddy.prototype

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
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
import com.carousis.carbuddy.diagnostics.DeviceDiagnostics
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {
    private enum class Page(val label: String, val icon: Int) {
        HOME("Home", R.drawable.ic_home), GARAGE("Garage", R.drawable.ic_garage),
        MAINTENANCE("Maintenance", R.drawable.ic_maintenance), EXPENSES("Expenses", R.drawable.ic_expenses), SETTINGS("Settings", R.drawable.ic_settings)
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
    private var resumedOnce = false
    private val reportScreen by lazy { ExpenseReportScreen(this, ::render, ::openExpenseSource) }
    private val expenseScreen by lazy { ExpenseScreen(this, ::render) }
    private val fuelScreen by lazy { FuelScreen(this, ::render) }
    internal val serviceScreen by lazy { ServiceScreen(this, ::render) }
    private val maintenanceScreen: MaintenanceScreen by lazy { MaintenanceScreen(this, ::render) { page = Page.GARAGE; render() } }
    private val reminderSettings by lazy { ReminderSettingsScreen(this, ::refreshReminderSettings) }
    private val photos by lazy { PhotoStore(applicationContext) }
    private var photoResult: ((Uri) -> Unit)? = null
    private var activeForm: AlertDialog? = null
    private var backupBusy = false
    private var backupDialog: AlertDialog? = null
    private var pendingRestore: BackupPreview? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // Use the persisted preference before inflating views. A failed DB open still gets a retry screen.
        val preference = try { Store(this) { ReminderScheduler.request(applicationContext) }.also { store = it }.theme() } catch (_: Exception) { "system" }
        val dark = preference == "dark" || (preference == "system" &&
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        setTheme(if (dark) R.style.CarBuddyDark else R.style.CarBuddyLight)
        super.onCreate(savedInstanceState)
        ui = UiStyle(this, dark)
        page = Page.entries.firstOrNull { it.name == savedInstanceState?.getString("page") } ?: Page.HOME
        maintenanceScreen.restoreState(savedInstanceState)
        serviceScreen.restoreState(savedInstanceState)
        fuelScreen.restoreState(savedInstanceState)
        expenseScreen.restoreState(savedInstanceState)
        reportScreen.restoreState(savedInstanceState)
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
                DeviceDiagnostics.recordFirstFrame()
                root.post {
                    if (observer.isAlive) observer.removeOnDrawListener(this)
                    else root.viewTreeObserver.removeOnDrawListener(this)
                }
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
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
        val car = db.cars().firstOrNull { it.id == route.vehicleId && !it.archived }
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
        if (db.activeId() != car.id) db.selectCar(car.id)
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
            else if (serviceScreen.isOpen || fuelScreen.isOpen || expenseScreen.isOpen || reportScreen.isOpen || page == Page.EXPENSES || page == Page.HOME ||
                (page == Page.MAINTENANCE && !maintenanceScreen.hasDialog)) render()
        }
        resumedOnce = true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == ReminderSettingsScreen.PERMISSION_REQUEST) ReminderScheduler.request(this)
        if (requestCode == ReminderSettingsScreen.PERMISSION_REQUEST && page == Page.SETTINGS && !serviceScreen.isEditing) refreshReminderSettings()
    }

    override fun onSaveInstanceState(outState: Bundle) {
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

    private fun render() {
        if (backupBusy) return
        if (serviceScreen.isEditing || fuelScreen.isEditing || expenseScreen.isEditing) return
        historyCarId = null
        body = column()
        val rail = wideNavigation
        val root = LinearLayout(this).apply {
            orientation = if (rail) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(ui.background)
            val nav = LinearLayout(this@MainActivity).apply {
                orientation = if (rail) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
                setBackgroundColor(ui.surface)
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }
            for (destination in Page.entries) {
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
            val content = scroll(body).apply { isFillViewport = true }
            if (rail) {
                addView(scroll(nav).apply { setBackgroundColor(ui.surface) }, LinearLayout.LayoutParams(dp(railWidth), -1))
                addView(content, LinearLayout.LayoutParams(0, -1, 1f))
            } else {
                addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
                addView(nav, LinearLayout.LayoutParams(-1, -2))
            }
        }
        setContentView(root)
        ui.label(body, "CarBuddy", 28f, medium = true).apply { setPadding(0, 0, 0, dp(16)) }
        if (page != Page.HOME && !serviceScreen.isOpen && !fuelScreen.isOpen && !expenseScreen.isOpen && !reportScreen.isOpen) text(body, page.label, 20f)
        try {
            val db = store ?: Store(this) { ReminderScheduler.request(applicationContext) }.also { store = it }
            if (serviceScreen.render(body, db)) return
            if (fuelScreen.isOpen) { fuelScreen.render(body, db); return }
            if (expenseScreen.isOpen) { expenseScreen.render(body, db); return }
            if (reportScreen.isOpen) { reportScreen.render(body, db); return }
            when (page) {
                Page.HOME -> home(db)
                Page.GARAGE -> garage(db)
                Page.MAINTENANCE -> maintenanceScreen.render(body, db)
                Page.EXPENSES -> expenseHome(db)
                Page.SETTINGS -> settings(db)
            }
        } catch (e: Exception) {
            text(body, "Database error: ${e.message ?: "Could not open database"}")
            button(body, "Retry") { render() }
        }
    }

    private fun expenseHome(db: Store) {
        val car = db.cars().firstOrNull { it.id == db.activeId() && !it.archived }
        if (car == null) {
            ui.label(body, "No active vehicle. Add or select a car in Garage.", color = ui.muted)
            ui.action(body, "All Expenses") { reportScreen.show(null) }
            ui.action(body, "Statistics") { reportScreen.show(null, true) }
            return
        }
        ui.label(body, car.details.label, 18f, medium = true)
        ui.action(body, "Fuel Log") { fuelScreen.showHistory(car) }
        ui.action(body, "Manual Expenses") { expenseScreen.showHistory(car) }
        ui.action(body, "All Expenses") { reportScreen.show(car.id) }
        ui.action(body, "Statistics") { reportScreen.show(car.id, true) }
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
        val activeId = db.activeId()
        val active = db.cars().firstOrNull { it.id == activeId && !it.archived }
        if (active == null) {
            val card = ui.card(body)
            ui.label(card, "No active car", 22f, medium = true)
            ui.label(card, "Add or select a car to get started.", color = ui.muted)
            ui.action(card, "Add car", primary = true) { attempt { vehicleForm(db, null) } }
            ui.action(card, "My garage") { page = Page.GARAGE; render() }
            quickTools(body)
            return
        }

        // Independent card columns leave room for real future shortcuts, without
        // creating placeholder tools or adding a framework. Narrow screens stack.
        val contentWidth = resources.configuration.screenWidthDp - (if (wideNavigation) railWidth else 0)
        val wide = contentWidth >= 720 && resources.configuration.fontScale <= 1.3f
        val sections = LinearLayout(this).apply {
            orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        }
        body.addView(sections, LinearLayout.LayoutParams(-1, -2))
        fun section(first: Boolean) = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            sections.addView(this, if (wide) LinearLayout.LayoutParams(0, -2, 1f).apply {
                if (first) marginEnd = ui.dimension(R.dimen.card_gap)
            } else LinearLayout.LayoutParams(-1, -2))
        }
        val left = section(true)
        val vehicle = ui.card(left)
        val details = active.details
        val titleRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        vehicle.addView(titleRow, LinearLayout.LayoutParams(-1, -2))
        val labels = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, dp(12), 0)
        }
        titleRow.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        ui.label(labels, "Active vehicle", 13f, ui.accentText, medium = true)
        ui.label(labels, details.label, 24f, medium = true)
        val description = listOfNotNull(
            if (details.nickname != null) "${details.brand} ${details.model}" else null,
            details.year.toString(), details.transmission, details.plate
        ).joinToString(" · ")
        ui.label(labels, description, 14f, ui.muted)
        val photo = photos.thumbnail(details.photoPath)
        titleRow.addView(ImageView(this).apply {
            if (photo != null) {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageBitmap(photo)
                contentDescription = "${details.label} photo"
            } else {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(16), dp(16), dp(16), dp(16))
                setImageResource(R.drawable.ic_garage)
                setColorFilter(ui.accent)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
        }, LinearLayout.LayoutParams(dp(80), dp(80)))

        ui.label(vehicle, "Current odometer", 14f, ui.muted).apply { setPadding(0, dp(20), 0, 0) }
        ui.label(vehicle, active.km?.let { String.format(Locale.US, "%,d km", it) } ?: "Unknown",
            34f, medium = true)
        db.latestReadingDate(active.id)?.let { ui.label(vehicle, "Recorded $it", 14f, ui.muted) }
        ui.action(vehicle, "Add odometer reading", primary = true) { attempt { readingForm(db, active, null) } }
        ui.action(vehicle, "Odometer history") { attempt { history(db, active) } }

        val costs = ui.card(left)
        ui.label(costs, "This month", 20f, medium = true)
        try {
            val range = FuelPeriod.MONTH.range(today())
            val entries = db.expenseReport.entries(ExpenseFilter(active.id, range))
            val total = expenseSummary(entries)
            ui.label(costs, if (total.incomplete > 0) "Known expenses (incomplete)" else "Total expenses", 14f, ui.muted)
            ui.label(costs, expenseMoney(total.known), 24f, medium = true)
            val fuel = db.fuel.statistics(active.id, range)
            ui.label(costs, "Estimated fuel efficiency: ${fuel.estimatedKmPerLiter?.let { it.toPlainString() + " km/L" } ?: "Insufficient data"}", 14f, ui.muted)
        } catch (_: Exception) {
            ui.label(costs, "Expense summary unavailable.", 14f, ui.muted)
        }
        ui.action(costs, "View expenses") { reportScreen.show(active.id) }

        val actions = section(false)
        val maintenance = ui.card(actions)
        ui.label(maintenance, "Maintenance", 20f, medium = true)
        // The existing repository/engine is the only source of status. Keep
        // mileage actions usable even if this optional snapshot cannot load.
        try {
            val dashboard = db.maintenance.dashboard(active.id)
            if (dashboard.entries.isEmpty()) {
                ui.label(maintenance, "No schedules yet.", color = ui.muted)
            } else {
                val counts = LinearLayout(this)
                maintenance.addView(counts, LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(12)
                    bottomMargin = dp(8)
                })
                fun count(label: String, value: Int, color: Int) {
                    val group = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_HORIZONTAL
                        contentDescription = "$label: $value"
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                    }
                    counts.addView(group, LinearLayout.LayoutParams(0, -2, 1f))
                    ui.label(group, value.toString(), 26f, color, medium = true).apply {
                        gravity = Gravity.CENTER
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }
                    ui.label(group, label, 13f, ui.muted).apply {
                        gravity = Gravity.CENTER
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }
                }
                count("Overdue", dashboard.count(DashboardStatus.OVERDUE), ui.overdue)
                count("Due / soon", dashboard.count(DashboardStatus.DUE) +
                    dashboard.count(DashboardStatus.DUE_SOON), ui.due)
                count("Up to date", dashboard.count(DashboardStatus.UP_TO_DATE), ui.accentText)
                val other = listOf(DashboardStatus.NOT_SCHEDULED, DashboardStatus.DISABLED)
                    .mapNotNull { status -> dashboard.count(status).takeIf { it > 0 }?.let { "${status.label}: $it" } }
                if (other.isNotEmpty()) ui.label(maintenance, other.joinToString(" · "), 14f, ui.muted)
                dashboard.filtered(DashboardFilter.ATTENTION).firstOrNull()?.let {
                    ui.label(maintenance, "${it.name} · ${it.status.label}", 15f)
                }
            }
        } catch (_: Exception) {
            ui.label(maintenance, "Maintenance summary unavailable.", color = ui.muted)
        }
        ui.action(maintenance, "Maintenance") { page = Page.MAINTENANCE; render() }

        val service = ui.card(actions)
        ui.label(service, "Service", 20f, medium = true)
        serviceScreen.actions(service, db.services, active)

        quickTools(actions)

        val switch = ui.card(actions)
        ui.action(switch, "Switch car") { page = Page.GARAGE; render() }
    }

    private fun quickTools(parent: LinearLayout) {
        val card = ui.card(parent)
        ui.label(card, "Quick Tools", 20f, medium = true)
        val available = inclinometerSensor(sensorManager(this)) != null
        ui.action(card, "Inclinometer") {
            startActivity(Intent(this, InclinometerActivity::class.java)
                .putExtra("dark", ui.dark))
        }.apply {
            isEnabled = available
            if (!available) setTextColor(ui.muted)
        }
        if (!available) ui.label(card, SENSOR_UNAVAILABLE, 14f, ui.muted)
    }

    private fun garage(db: Store) {
        val cars = db.cars()
        val activeId = db.activeId()
        ui.action(body, "Add car", primary = true) { attempt { vehicleForm(db, null) } }
        if (cars.none { !it.archived }) text(body, "No active cars.")
        for (car in cars.filter { !it.archived }) {
            val card = ui.card(body)
            carHeader(card, car, car.id == activeId)
            ui.label(card, car.km?.let { String.format(Locale.US, "%,d km", it) } ?: "Mileage unavailable", 24f, medium = true)
            if (car.id != activeId) ui.action(card, "Select", primary = true) { attempt { db.selectCar(car.id); render() } }
            ui.action(card, "Options") { }.apply {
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
            ui.action(card, "Service History") { serviceScreen.showHistory(car) }
            ui.action(card, "Service Book PDF") { openServiceBook(car.id) }
            ui.action(card, "Fuel Log") { fuelScreen.showHistory(car) }
            ui.action(card, "Manual Expenses") { expenseScreen.showHistory(car) }
        }
    }

    private fun carHeader(parent: LinearLayout, car: Car, active: Boolean) {
        val row = LinearLayout(this).apply { setPadding(0, dp(12), 0, dp(4)) }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            val photo = photos.thumbnail(car.details.photoPath)
            if (photo != null) setImageBitmap(photo) else { setImageResource(R.drawable.ic_garage); setColorFilter(ui.accent) }
            contentDescription = "${car.details.label} photo"
        }
        row.addView(image, LinearLayout.LayoutParams(dp(72), dp(72)))
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        ui.label(labels, car.details.label, 20f, medium = true)
        if (active) ui.label(labels, "Active vehicle", 14f, ui.accentText, medium = true)
        ui.label(labels, "${car.details.brand} ${car.details.model} · ${car.details.year}", 14f, ui.muted)
        car.details.plate?.let { ui.label(labels, it, 14f, ui.muted) }
        parent.addView(row)
    }

    private fun refreshReminderSettings() {
        val previousScroll = (body.parent as? ScrollView)?.scrollY ?: 0
        render()
        (body.parent as? ScrollView)?.let { view -> view.post { view.scrollTo(0, previousScroll) } }
    }

    private fun settings(db: Store) {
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
        reminderSettings.render(body)
        val reports = ui.card(body)
        ui.label(reports, "Reports", 20f, medium = true)
        ui.action(reports, "Service Book PDF") { openServiceBook() }
        val backup = ui.card(body)
        ui.label(backup, "Backup & Restore", 20f, medium = true)
        ui.label(backup, "Save all vehicles, records, photos and app settings. Choose a local folder. Backup files are not encrypted; keep them private.", 14f, ui.muted)
        ui.action(backup, "Create backup", primary = true) { openBackupPicker(false) }
        ui.action(backup, "Restore backup") { openBackupPicker(true) }
        val system = ui.card(body)
        ui.label(system, "System", 20f, medium = true)
        ui.label(system, "Offline by design", 14f, ui.muted)
        ui.action(system, "Device diagnostics") { attempt { DeviceDiagnostics.show(this, "Android first draw callback") } }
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
            .setMessage("Backup: ${preview.createdAt}\nVehicles: ${preview.vehicles}\nVehicle photos: ${preview.photos.size}\n\nAll current records, photos and settings will be replaced. This cannot be undone without another backup.")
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
        ui.label(root, "Odometer history", 26f, medium = true)
        ui.label(root, car.details.label, 16f, ui.muted)
        ui.action(root, "Back") { render() }
        if (!car.archived) ui.action(root, "Add reading", primary = true) { attempt { readingForm(db, car, null) } }
        val readings = db.readings(car.id)
        if (readings.isEmpty()) text(root, "No readings yet.")
        for ((index, reading) in readings.withIndex()) {
            val card = ui.card(root)
            ui.label(card, "${reading.date} · ${reading.km} km", if (index == 0) 24f else 18f, medium = true)
            ui.label(card, reading.source + if (index == 0) " · Latest reading" else "", 14f, if (index == 0) ui.accentText else ui.muted)
            reading.notes?.let { ui.label(card, it) }
            if (!car.archived && reading.source == "manual") {
                ui.action(card, "Edit") { attempt { readingForm(db, car, reading) } }
                ui.action(card, "Delete") {
                    confirm("Delete reading?", "${reading.date} · ${reading.km} km") {
                        db.deleteReading(car.id, reading.id); history(db, car)
                    }
                }
            }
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
            val image = photos.thumbnail(selectedPath)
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
        val purchaseDate = dateField(form, "Purchase date", old?.purchaseDate)
        val purchasePrice = field(form, "Purchase price IDR", old?.purchasePrice?.toString(), true)
        dialog = saveForm(if (car == null) "Add car" else "Edit car", form, extraDirty = { selectedPath != old?.photoPath || photoBusy }, onDismiss = {
            photoResult = null
            if (!committed) photos.remove(stagedPath)
        }) {
            check(!photoBusy) { "Please wait for the photo." }
            val details = VehicleDetails(brand.value().orEmpty(), model.value().orEmpty(),
                year.value()?.toIntOrNull() ?: error("Enter a valid model year."), nickname.value(),
                plate.value(), transmission.value(), capacity.optionalNumber(), fuel.value(),
                purchaseDate.value(), purchasePrice.optionalNumber(), selectedPath)
            if (car == null) db.addCar(details, km!!.requiredNumber(), date!!.value().orEmpty())
            else db.editCar(car.id, details)
            committed = true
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
        ui.label(form, car.details.label, 22f, medium = true)
        if (reading == null) ui.label(form, "Last recorded: ${car.km?.let { "$it km" } ?: "Unknown"}", 14f, ui.muted)
        val km = field(form, "Odometer km", reading?.km?.toString(), true)
        val date = dateField(form, "Date", reading?.date ?: today())
        val notes = field(form, "Notes (optional)", reading?.notes)
        saveForm(if (reading == null) "Add reading" else "Edit reading", form) {
            if (reading == null) db.addReading(car.id, km.requiredNumber(), date.value().orEmpty(), notes.value())
            else db.editReading(car.id, reading.id, km.requiredNumber(), date.value().orEmpty(), notes.value())
            history(db, car)
        }
    }

    internal fun dateField(parent: LinearLayout, label: String, value: String?): EditText {
        val edit = field(parent, "$label (YYYY-MM-DD)", value)
        button(parent, "Pick $label") {
            val calendar = Calendar.getInstance()
            val raw = edit.value()
            if (raw != null && validDate(raw) && raw >= "1886-01-01" && raw <= today()) {
                calendar.set(raw.substring(0, 4).toInt(), raw.substring(5, 7).toInt() - 1, raw.substring(8, 10).toInt())
            }
            DatePickerDialog(this, { _, y, m, d -> edit.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)) },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).apply {
                datePicker.minDate = Calendar.getInstance().apply { clear(); set(1886, 0, 1) }.timeInMillis
                datePicker.maxDate = System.currentTimeMillis()
                show()
            }
        }
        return edit
    }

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
                try { action(); dialog.dismiss() }
                catch (e: Exception) { Toast.makeText(this, e.message ?: "Could not save", Toast.LENGTH_LONG).show() }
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

    internal fun button(parent: LinearLayout, label: String, action: () -> Unit): Button = Button(this).apply {
        text = label; isAllCaps = false; setOnClickListener { attempt(action) }; parent.addView(this)
    }

    private fun goBack(): Boolean {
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

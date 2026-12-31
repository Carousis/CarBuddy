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
    private enum class Page(val label: String) { HOME("Home"), GARAGE("Garage"), MAINTENANCE("Maintenance"), SETTINGS("Settings") }
    private var page = Page.HOME
    private var store: Store? = null
    private lateinit var body: LinearLayout
    private var showingHistory = false
    private var resumedOnce = false
    private val maintenanceScreen: MaintenanceScreen by lazy { MaintenanceScreen(this, ::render) { page = Page.GARAGE; render() } }
    private val photos by lazy { PhotoStore(applicationContext) }
    private var photoResult: ((Uri) -> Unit)? = null
    private var activeForm: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // Use the persisted preference before inflating views. A failed DB open still gets a retry screen.
        val preference = try { Store(this).also { store = it }.theme() } catch (_: Exception) { "system" }
        val dark = preference == "dark" || (preference == "system" &&
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        setTheme(if (dark) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar)
        super.onCreate(savedInstanceState)
        page = Page.entries.firstOrNull { it.name == savedInstanceState?.getString("page") } ?: Page.HOME
        render()
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) {
                if (!goBack()) finish()
            }
        }
        val root = body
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

    override fun onResume() {
        super.onResume()
        if (resumedOnce && page == Page.MAINTENANCE) render()
        resumedOnce = true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("page", page.name)
        super.onSaveInstanceState(outState)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    internal fun column() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
    }

    internal fun scroll(content: View) = ScrollView(this).apply { addView(content) }

    private fun render() {
        showingHistory = false
        body = column()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(scroll(body), LinearLayout.LayoutParams(-1, 0, 1f))
            val nav = LinearLayout(this@MainActivity)
            for (destination in Page.entries) {
                nav.addView(Button(this@MainActivity).apply {
                    text = destination.label
                    isAllCaps = false
                    textSize = 12f
                    minWidth = 0
                    minimumWidth = 0
                    setPadding(dp(2), 0, dp(2), 0)
                    isEnabled = page != destination
                    setOnClickListener {
                        if (page == Page.MAINTENANCE) maintenanceScreen.back()
                        page = destination; render()
                    }
                }, LinearLayout.LayoutParams(0, -2, 1f))
            }
            addView(nav)
        }
        setContentView(root)
        text(body, "CarBuddy", 26f)
        text(body, page.label, 20f)
        try {
            val db = store ?: Store(this).also { store = it }
            when (page) {
                Page.HOME -> home(db)
                Page.GARAGE -> garage(db)
                Page.MAINTENANCE -> maintenanceScreen.render(body, db)
                Page.SETTINGS -> settings(db)
            }
        } catch (e: Exception) {
            text(body, "Database error: ${e.message ?: "Could not open database"}")
            button(body, "Retry") { render() }
        }
    }

    private fun home(db: Store) {
        val cars = db.cars()
        val active = cars.firstOrNull { it.id == db.activeId() && !it.archived }
        if (active == null) {
            text(body, "No active car. Add or select a car to get started.")
            button(body, "Add car") { vehicleForm(db, null) }
            button(body, "My garage") { page = Page.GARAGE; render() }
        } else {
            carHeader(body, active, true)
            text(body, "Odometer: ${active.km?.let { "$it km" } ?: "Unknown"}", 22f)
            db.readings(active.id).firstOrNull()?.let { text(body, "Recorded ${it.date}") }
            button(body, "Add odometer reading") { readingForm(db, active, null) }
            button(body, "Odometer history") { history(db, active) }
            button(body, "Maintenance") { page = Page.MAINTENANCE; render() }
            button(body, "Switch car") { page = Page.GARAGE; render() }
        }
        text(body, "Database ready · stored on this device", 14f)
    }

    private fun garage(db: Store) {
        val cars = db.cars()
        val activeId = db.activeId()
        button(body, "Add car") { vehicleForm(db, null) }
        if (cars.none { !it.archived }) text(body, "No active cars.")
        for (car in cars.filter { !it.archived }) {
            carHeader(body, car, car.id == activeId)
            text(body, car.km?.let { "$it km" } ?: "Mileage unavailable")
            val actions = LinearLayout(this)
            body.addView(actions)
            if (car.id != activeId) button(actions, "Select") { db.selectCar(car.id); render() }
            button(actions, "Options") { }.apply {
                setOnClickListener {
                    PopupMenu(this@MainActivity, this).apply {
                        menu.add("History").setOnMenuItemClickListener { attempt { history(db, car) }; true }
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
            carHeader(body, car, false)
            button(body, "View ${car.details.label} history") { history(db, car) }
        }
    }

    private fun carHeader(parent: LinearLayout, car: Car, active: Boolean) {
        val row = LinearLayout(this).apply { setPadding(0, dp(12), 0, dp(4)) }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            val photo = photos.thumbnail(car.details.photoPath)
            if (photo != null) setImageBitmap(photo) else setImageResource(android.R.drawable.ic_menu_gallery)
            contentDescription = "${car.details.label} photo"
        }
        row.addView(image, LinearLayout.LayoutParams(dp(72), dp(72)))
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        text(labels, car.details.label + if (active) " · Active" else "", 20f)
        text(labels, "${car.details.brand} ${car.details.model} · ${car.details.year}")
        car.details.plate?.let { text(labels, it) }
        parent.addView(row)
    }

    private fun settings(db: Store) {
        text(body, "Appearance", 18f)
        val choices = listOf("system", "light", "dark")
        val selected = choices.indexOf(db.theme()).coerceAtLeast(0)
        button(body, "Theme: ${choices[selected].replaceFirstChar { it.titlecase(Locale.US) }}") {
            AlertDialog.Builder(this).setTitle("Theme").setSingleChoiceItems(
                arrayOf("System", "Light", "Dark"), selected
            ) { dialog, choice ->
                dialog.dismiss()
                attempt { db.setTheme(choices[choice]); recreate() }
            }.setNegativeButton("Cancel", null).show()
        }
        text(body, "Offline by design · Kotlin migration K3", 14f)
        button(body, "Device diagnostics") { DeviceDiagnostics.show(this, "Android first draw callback") }
    }

    private fun history(db: Store, previous: Car) {
        val car = db.cars().single { it.id == previous.id }
        showingHistory = true
        val root = column()
        text(root, "${car.details.label} · Odometer history", 22f)
        button(root, "Back") { render() }
        if (!car.archived) button(root, "Add reading") { readingForm(db, car, null) }
        val readings = db.readings(car.id)
        if (readings.isEmpty()) text(root, "No readings yet.")
        for ((index, reading) in readings.withIndex()) {
            text(root, "${reading.date} · ${reading.km} km", 18f)
            text(root, reading.source + if (index == 0) " · Latest reading" else "", 14f)
            reading.notes?.let { text(root, it) }
            if (!car.archived && reading.source == "manual") {
                val actions = LinearLayout(this)
                root.addView(actions)
                button(actions, "Edit") { readingForm(db, car, reading) }
                button(actions, "Delete") {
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
        val brand = field(form, "Brand", old?.brand)
        val model = field(form, "Model", old?.model)
        val year = field(form, "Model year", old?.year?.toString(), true)
        val km = if (car == null) field(form, "Initial odometer km", null, true) else null
        val date = if (car == null) dateField(form, "Reading date", today()) else null
        text(form, "Optional details", 18f)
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
        if (requestCode == PHOTO_REQUEST) {
            val callback = photoResult
            photoResult = null
            if (resultCode == RESULT_OK) data?.data?.let { callback?.invoke(it) }
        }
    }

    private fun readingForm(db: Store, car: Car, reading: Reading?) {
        val form = column()
        text(form, car.details.label, 18f)
        if (reading == null) text(form, "Last recorded: ${car.km?.let { "$it km" } ?: "Unknown"}", 14f)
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
        text(parent, label)
        return EditText(this).apply {
            setSingleLine(true)
            inputType = if (number) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT
            setText(value.orEmpty())
            parent.addView(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun EditText.value() = text.toString().trim().ifEmpty { null }
    private fun EditText.requiredNumber() = value()?.toLongOrNull() ?: error("Enter a valid number.")
    private fun EditText.optionalNumber() = value()?.let { it.toLongOrNull() ?: error("Enter a valid number.") }

    private fun saveForm(title: String, form: LinearLayout, extraDirty: () -> Boolean = { false },
                         onDismiss: () -> Unit = {}, action: () -> Unit): AlertDialog {
        val initial = formValues(form)
        val dialog = FormDialog(this, title, form, "Save") { formValues(form) != initial || extraDirty() }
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
        if (showingHistory) { render(); return true }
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
        activeForm?.dismiss()
        if (page == Page.MAINTENANCE) maintenanceScreen.dismissDialogs()
        photoResult = null
        store?.close()
        super.onDestroy()
    }

    private companion object { const val PHOTO_REQUEST = 100 }
}

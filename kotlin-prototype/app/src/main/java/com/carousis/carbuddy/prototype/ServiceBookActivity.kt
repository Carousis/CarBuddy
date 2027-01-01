package com.carousis.carbuddy.prototype

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.InputType
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

class ServiceBookActivity : Activity() {
    private lateinit var ui: UiStyle
    private var cars = emptyList<Car>()
    private var selectedId = ""
    private var full = true
    private var start = ""
    private var end = ""
    private var odometer = true
    private var services = true
    private var expenses = true
    private var maintenance = true
    private var photo = false
    private var preview: BookPdf? = null
    private var previewImage: Bitmap? = null
    private var busy = false
    private var progress: AlertDialog? = null

    private lateinit var allHistory: CheckBox
    private lateinit var startField: EditText
    private lateinit var endField: EditText
    private lateinit var odometerBox: CheckBox
    private lateinit var serviceBox: CheckBox
    private lateinit var expenseBox: CheckBox
    private lateinit var maintenanceBox: CheckBox
    private lateinit var photoBox: CheckBox

    override fun onCreate(state: Bundle?) {
        val dark = intent.getBooleanExtra("dark", false)
        setTheme(if (dark) R.style.CarBuddyDark else R.style.CarBuddyLight)
        super.onCreate(state)
        ui = UiStyle(this, dark)
        try {
            Store(this).use { db ->
                cars = if (MULTI_VEHICLE_ENABLED) db.cars() else db.cars().filter { it.id == db.activeId() && !it.archived }
                selectedId = if (MULTI_VEHICLE_ENABLED) state?.getString("car") ?: intent.getStringExtra("carId") ?: db.activeId().orEmpty()
                    else db.activeId().orEmpty()
            }
            if (cars.none { it.id == selectedId }) selectedId = cars.firstOrNull()?.id.orEmpty()
            start = state?.getString("start") ?: today().take(4) + "-01-01"
            end = state?.getString("end") ?: today()
            full = state?.getBoolean("full", true) ?: true
            odometer = state?.getBoolean("odometer", true) ?: true
            services = state?.getBoolean("services", true) ?: true
            expenses = state?.getBoolean("expenses", true) ?: true
            maintenance = state?.getBoolean("maintenance", true) ?: true
            photo = state?.getBoolean("photo", false) ?: false
            state?.getString("pdf")?.let { name ->
                preview = runCatching { BookPdf(BookFiles.resolve(this, name), state?.getInt("pages") ?: 1) }.getOrNull()
            }
            if (preview != null) showPreview() else showForm()
        } catch (e: Exception) {
            val body = body()
            ui.label(body, "Could not open service book: ${e.message ?: "Database unavailable."}")
            ui.action(body, "Back", icon = R.drawable.ic_back) { finish() }
        }
    }

    private fun body(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = ui.dimension(R.dimen.page_padding)
            setPadding(padding, padding, padding, padding)
        }
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            isFillViewport = true
            setBackgroundColor(ui.background)
            addView(root)
        })
        return root
    }

    private fun showForm() {
        preview = null
        previewImage?.recycle()
        previewImage = null
        val root = body()
        ui.label(root, "Service Book PDF", 28f, medium = true)
        if (cars.isEmpty()) {
            ui.label(root, "Add a vehicle to create a service book.", color = ui.muted)
            ui.action(root, "Back", icon = R.drawable.ic_back) { finish() }
            return
        }
        val card = ui.card(root)
        ui.label(card, "Vehicle", 16f, ui.muted)
        fun label(car: Car) = car.details.label + " · " + car.details.year +
            (car.details.plate?.let { " · $it" } ?: "") + if (car.archived) " (Archived)" else ""
        if (!MULTI_VEHICLE_ENABLED) ui.label(card, label(cars.first { it.id == selectedId }), 18f, medium = true)
        else {
            val vehicle = ui.action(card, label(cars.first { it.id == selectedId })) { }
            vehicle.setOnClickListener {
                AlertDialog.Builder(this).setTitle("Select vehicle")
                    .setSingleChoiceItems(cars.map(::label).toTypedArray(), cars.indexOfFirst { it.id == selectedId }) { dialog, which ->
                        selectedId = cars[which].id
                        vehicle.text = label(cars[which])
                        dialog.dismiss()
                    }.setNegativeButton("Cancel", null).show()
            }
        }
        allHistory = check(card, "Full history", full)
        val dates = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        card.addView(dates)
        startField = dateField(dates, "From (YYYY-MM-DD)", start)
        endField = dateField(dates, "To (YYYY-MM-DD)", end)
        dates.visibility = if (full) View.GONE else View.VISIBLE
        allHistory.setOnCheckedChangeListener { _, checked -> dates.visibility = if (checked) View.GONE else View.VISIBLE }
        val sections = ui.card(root)
        ui.label(sections, "Include in report", 20f, medium = true)
        ui.label(sections, "Vehicle profile is always included. Maintenance status uses today's data.", 14f, ui.muted)
        odometerBox = check(sections, "Odometer history", odometer)
        serviceBox = check(sections, "Service records and items", services)
        expenseBox = check(sections, "Operating expenses", expenses)
        maintenanceBox = check(sections, "Maintenance status", maintenance)
        photoBox = check(sections, "Vehicle photo", photo)
        ui.label(root, "The PDF may contain private vehicle information. Share only with intended recipients.", 14f, ui.muted)
        ui.action(root, "Generate preview", primary = true, icon = R.drawable.ic_document) { generate() }
        ui.action(root, "Back", icon = R.drawable.ic_back) { finish() }
    }

    private fun check(parent: LinearLayout, label: String, checked: Boolean) = CheckBox(this).apply {
        text = label
        isChecked = checked
        textSize = 16f
        setTextColor(ui.primaryText)
        minHeight = ui.dp(48)
        parent.addView(this)
    }

    private fun dateField(parent: LinearLayout, label: String, value: String) = EditText(this).apply {
        hint = label
        setText(value)
        inputType = InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE
        isSingleLine = true
        ui.label(parent, label, 14f, ui.muted)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
    }

    private fun captureForm() {
        if (!::allHistory.isInitialized || preview != null) return
        full = allHistory.isChecked
        start = startField.text.toString().trim()
        end = endField.text.toString().trim()
        odometer = odometerBox.isChecked
        services = serviceBox.isChecked
        expenses = expenseBox.isChecked
        maintenance = maintenanceBox.isChecked
        photo = photoBox.isChecked
    }

    private fun generate() {
        captureForm()
        val options = ServiceBookOptions(selectedId, if (full) null else start to end,
            odometer, services, expenses, maintenance, photo)
        try { options.validate() } catch (e: Exception) { errorMessage(e); return }
        job("Generating service book", {
            val app = applicationContext
            val book = Store(app).use { it.serviceBook(options) }
            val pdf = ServiceBookPdf.generate(app, book)
            pdf to ServiceBookPdf.firstPage(pdf.file)
        }) { (pdf, image) ->
            preview = pdf
            previewImage = image
            showPreview()
        }
    }

    private fun showPreview() {
        val pdf = preview ?: return showForm()
        val root = body()
        ui.label(root, "Service Book preview", 26f, medium = true)
        ui.label(root, "${pdf.pages} page(s) · A4 PDF", 16f, ui.muted)
        previewImage?.let { bitmap ->
            root.addView(ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(bitmap)
                contentDescription = "First page preview"
            }, LinearLayout.LayoutParams(-1, ui.dp(360)))
            ui.label(root, "First page preview", 14f, ui.muted)
        } ?: ui.label(root, "PDF is ready. Open or share to view all pages.", 14f, ui.muted)
        ui.action(root, "Save PDF", primary = true, icon = R.drawable.ic_save) {
            attempt {
                startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_TITLE, "CarBuddy-Service-Book-${today()}.pdf")
                }, SAVE_REQUEST)
            }
        }
        ui.action(root, "Open PDF", icon = R.drawable.ic_document) { attempt { openOrShare(pdf, false) } }
        ui.action(root, "Share PDF", icon = R.drawable.ic_share) { attempt { openOrShare(pdf, true) } }
        ui.action(root, "Print PDF", icon = R.drawable.ic_print) { attempt {
            val print = getSystemService(PRINT_SERVICE) as PrintManager
            print.print("CarBuddy Service Book", BookPrintAdapter(pdf), PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
        } }
        ui.action(root, "Change options", icon = R.drawable.ic_settings) { showForm() }
        ui.action(root, "Back", icon = R.drawable.ic_back) { finish() }
    }

    private fun openOrShare(pdf: BookPdf, share: Boolean) {
        val uri = Uri.Builder().scheme("content").authority(packageName + ".servicebook")
            .appendPath(pdf.file.name).build()
        val action = Intent(if (share) Intent.ACTION_SEND else Intent.ACTION_VIEW).apply {
            if (share) {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
            } else setDataAndType(uri, "application/pdf")
            clipData = ClipData.newRawUri("Service Book PDF", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(action, if (share) "Share service book" else "Open service book"))
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != SAVE_REQUEST || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val pdf = preview ?: return
        job("Saving PDF", {
            contentResolver.openOutputStream(uri, "wt")?.use { output ->
                pdf.file.inputStream().use { it.copyTo(output) }
            } ?: error("Could not open destination.")
        }) { Toast.makeText(this, "PDF saved.", Toast.LENGTH_LONG).show() }
    }

    private fun attempt(action: () -> Unit) {
        try { action() } catch (e: Exception) { errorMessage(e) }
    }

    private fun errorMessage(e: Throwable) {
        AlertDialog.Builder(this).setTitle("Service book unavailable")
            .setMessage(e.message ?: "Operation failed.").setPositiveButton("OK", null).show()
    }

    private fun <T> job(title: String, work: () -> T, completed: (T) -> Unit) {
        if (busy) return
        busy = true
        progress = AlertDialog.Builder(this).setTitle(title).setMessage("Please wait…")
            .setCancelable(false).show()
        Thread {
            val result = runCatching(work)
            runOnUiThread {
                if (isDestroyed || isFinishing) {
                    (result.getOrNull() as? Pair<*, *>)?.second?.let { (it as? Bitmap)?.recycle() }
                    return@runOnUiThread
                }
                progress?.dismiss()
                progress = null
                busy = false
                result.fold(onSuccess = completed, onFailure = ::errorMessage)
            }
        }.start()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        captureForm()
        outState.putString("car", selectedId)
        outState.putString("start", start); outState.putString("end", end)
        outState.putBoolean("full", full); outState.putBoolean("odometer", odometer)
        outState.putBoolean("services", services); outState.putBoolean("expenses", expenses)
        outState.putBoolean("maintenance", maintenance); outState.putBoolean("photo", photo)
        preview?.let { outState.putString("pdf", it.file.name); outState.putInt("pages", it.pages) }
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        progress?.dismiss()
        previewImage?.recycle()
        super.onDestroy()
    }

    private companion object { const val SAVE_REQUEST = 200 }
}

/** Print the existing A4 PDF through Android's print framework, without regenerating records. */
private class BookPrintAdapter(private val pdf: BookPdf) : PrintDocumentAdapter() {
    override fun onLayout(oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?,
                          cancellationSignal: CancellationSignal, callback: LayoutResultCallback, extras: Bundle?) {
        if (cancellationSignal.isCanceled) callback.onLayoutCancelled()
        else callback.onLayoutFinished(PrintDocumentInfo.Builder("CarBuddy-Service-Book.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(pdf.pages).build(),
            oldAttributes != newAttributes)
    }

    override fun onWrite(pages: Array<out PageRange>, destination: ParcelFileDescriptor,
                         cancellationSignal: CancellationSignal, callback: WriteResultCallback) {
        Thread {
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(destination).use { output ->
                    pdf.file.inputStream().use { input ->
                        val buffer = ByteArray(32 * 1024)
                        while (!cancellationSignal.isCanceled) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                        }
                    }
                }
                if (cancellationSignal.isCanceled) callback.onWriteCancelled()
                else callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                if (cancellationSignal.isCanceled) callback.onWriteCancelled()
                else callback.onWriteFailed(e.message ?: "Could not print PDF.")
            }
        }.start()
    }
}

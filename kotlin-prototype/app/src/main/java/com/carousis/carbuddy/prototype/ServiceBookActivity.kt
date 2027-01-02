package com.carousis.carbuddy.prototype

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.Context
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
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

class ServiceBookActivity : Activity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(RegionalPreferences(newBase).localizedContext(newBase))
    }


    private lateinit var ui: UiStyle
    private var displayDates = DisplayDates()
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
                displayDates = DisplayDates(db.dateDisplayFormat(), RegionalPreferences(this).locale())
                cars = if (MULTI_VEHICLE_ENABLED) db.cars() else db.cars().filter { it.id == db.activeId() && !it.archived }
                selectedId = if (MULTI_VEHICLE_ENABLED) state?.getString("car") ?: intent.getStringExtra("carId") ?: db.activeId().orEmpty()
                    else db.activeId().orEmpty()
            }
            if (cars.none { it.id == selectedId }) selectedId = cars.firstOrNull()?.id.orEmpty()
            start = state?.getString("start") ?: displayDates.format(today().take(4) + "-01-01")
            end = state?.getString("end") ?: displayDates.format(today())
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
            ui.label(body, this@ServiceBookActivity.getString(R.string.text_could_not_open_service_book_arg_b53fa, this@ServiceBookActivity.localizedError(e) ?: this@ServiceBookActivity.getString(R.string.text_database_unavailable_3fded)))
            ui.action(body, this@ServiceBookActivity.getString(R.string.text_back_b52b3), icon = R.drawable.ic_back) { finish() }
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
        ui.label(root, this@ServiceBookActivity.getString(R.string.text_service_book_pdf_633ce), 28f, medium = true)
        if (cars.isEmpty()) {
            ui.label(root, this@ServiceBookActivity.getString(R.string.text_add_a_vehicle_to_create_a_service_book_7e2c1), color = ui.muted)
            ui.action(root, this@ServiceBookActivity.getString(R.string.text_back_b52b3), icon = R.drawable.ic_back) { finish() }
            return
        }
        val card = ui.card(root)
        ui.label(card, this@ServiceBookActivity.getString(R.string.text_vehicle_9bb28), 16f, ui.muted)
        fun label(car: Car) = car.details.label + " · " + car.details.year +
            (car.details.plate?.let { " · $it" } ?: "") + if (car.archived) this@ServiceBookActivity.getString(R.string.text_archived_f86e3) else ""
        if (!MULTI_VEHICLE_ENABLED) ui.label(card, label(cars.first { it.id == selectedId }), 18f, medium = true)
        else {
            val vehicle = ui.action(card, label(cars.first { it.id == selectedId })) { }
            vehicle.setOnClickListener {
                AlertDialog.Builder(this).setTitle(this@ServiceBookActivity.getString(R.string.text_select_vehicle_cb380))
                    .setSingleChoiceItems(cars.map(::label).toTypedArray(), cars.indexOfFirst { it.id == selectedId }) { dialog, which ->
                        selectedId = cars[which].id
                        vehicle.text = label(cars[which])
                        dialog.dismiss()
                    }.setNegativeButton(this@ServiceBookActivity.getString(R.string.text_cancel_77dfd), null).show()
            }
        }
        allHistory = check(card, this@ServiceBookActivity.getString(R.string.text_full_history_bde98), full)
        val dates = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        card.addView(dates)
        startField = ui.dateInput(dates, this@ServiceBookActivity.getString(R.string.text_from_3f660), start, displayDates, raw = true)
        endField = ui.dateInput(dates, this@ServiceBookActivity.getString(R.string.text_to_ae79e), end, displayDates, raw = true)
        dates.visibility = if (full) View.GONE else View.VISIBLE
        allHistory.setOnCheckedChangeListener { _, checked -> dates.visibility = if (checked) View.GONE else View.VISIBLE }
        val sections = ui.card(root)
        ui.label(sections, this@ServiceBookActivity.getString(R.string.text_include_in_report_279f6), 20f, medium = true)
        ui.label(sections, this@ServiceBookActivity.getString(R.string.text_vehicle_profile_is_always_included_mainten_e2b84), 14f, ui.muted)
        odometerBox = check(sections, this@ServiceBookActivity.getString(R.string.text_odometer_history_a6c29), odometer)
        serviceBox = check(sections, this@ServiceBookActivity.getString(R.string.text_service_records_and_items_5def2), services)
        expenseBox = check(sections, this@ServiceBookActivity.getString(R.string.text_operating_expenses_4c565), expenses)
        maintenanceBox = check(sections, this@ServiceBookActivity.getString(R.string.text_maintenance_status_a4855), maintenance)
        photoBox = check(sections, this@ServiceBookActivity.getString(R.string.text_vehicle_photo_751f0), photo)
        ui.label(root, this@ServiceBookActivity.getString(R.string.text_the_pdf_may_contain_private_vehicle_inform_13943), 14f, ui.muted)
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_generate_preview_bc6b3), primary = true, icon = R.drawable.ic_document) { generate() }
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_back_b52b3), icon = R.drawable.ic_back) { finish() }
    }

    private fun check(parent: LinearLayout, label: String, checked: Boolean) = CheckBox(this).apply {
        text = label
        isChecked = checked
        textSize = 16f
        setTextColor(ui.primaryText)
        minHeight = ui.dp(48)
        parent.addView(this)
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
        val options = try {
            val range = if (full) null else
                (displayDates.parse(start) ?: error(this@ServiceBookActivity.getString(R.string.text_enter_the_start_date_7462e))) to
                    (displayDates.parse(end) ?: error(this@ServiceBookActivity.getString(R.string.text_enter_the_end_date_b3734)))
            ServiceBookOptions(selectedId, range, odometer, services, expenses, maintenance, photo).also { it.validate() }
        } catch (e: Exception) { errorMessage(e); return }
        job(this@ServiceBookActivity.getString(R.string.text_generating_service_book_2f4c5), {
            val app = applicationContext
            val book = Store(app).use { it.serviceBook(options) }
            val pdf = ServiceBookPdf.generate(app, book, displayDates.choice)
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
        ui.label(root, this@ServiceBookActivity.getString(R.string.text_service_book_preview_a80fc), 26f, medium = true)
        ui.label(root, this@ServiceBookActivity.getString(R.string.text_arg_page_s_a4_pdf_61e0e, pdf.pages), 16f, ui.muted)
        previewImage?.let { bitmap ->
            root.addView(ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(bitmap)
                contentDescription = this@ServiceBookActivity.getString(R.string.text_first_page_preview_d24b7)
            }, LinearLayout.LayoutParams(-1, ui.dp(360)))
            ui.label(root, this@ServiceBookActivity.getString(R.string.text_first_page_preview_d24b7), 14f, ui.muted)
        } ?: ui.label(root, this@ServiceBookActivity.getString(R.string.text_pdf_is_ready_open_or_share_to_view_all_pag_c4376), 14f, ui.muted)
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_save_pdf_9bab2), primary = true, icon = R.drawable.ic_save) {
            attempt {
                startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_TITLE, "CarBuddy-Service-Book-${today()}.pdf")
                }, SAVE_REQUEST)
            }
        }
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_open_pdf_40fdb), icon = R.drawable.ic_document) { attempt { openOrShare(pdf, false) } }
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_share_pdf_a951f), icon = R.drawable.ic_share) { attempt { openOrShare(pdf, true) } }
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_print_pdf_c79c4), icon = R.drawable.ic_print) { attempt {
            val print = getSystemService(PRINT_SERVICE) as PrintManager
            print.print(this@ServiceBookActivity.getString(R.string.text_carbuddy_service_book_c8557), BookPrintAdapter(pdf, this@ServiceBookActivity), PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
        } }
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_change_options_6f95f), icon = R.drawable.ic_settings) { showForm() }
        ui.action(root, this@ServiceBookActivity.getString(R.string.text_back_b52b3), icon = R.drawable.ic_back) { finish() }
    }

    private fun openOrShare(pdf: BookPdf, share: Boolean) {
        val uri = Uri.Builder().scheme("content").authority(packageName + ".servicebook")
            .appendPath(pdf.file.name).build()
        val action = Intent(if (share) Intent.ACTION_SEND else Intent.ACTION_VIEW).apply {
            if (share) {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
            } else setDataAndType(uri, "application/pdf")
            clipData = ClipData.newRawUri(this@ServiceBookActivity.getString(R.string.text_service_book_pdf_633ce), uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(action, if (share) this@ServiceBookActivity.getString(R.string.text_share_service_book_75c9f) else this@ServiceBookActivity.getString(R.string.text_open_service_book_68d1f)))
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != SAVE_REQUEST || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val pdf = preview ?: return
        job(this@ServiceBookActivity.getString(R.string.text_saving_pdf_5861f), {
            contentResolver.openOutputStream(uri, "wt")?.use { output ->
                pdf.file.inputStream().use { it.copyTo(output) }
            } ?: error(this@ServiceBookActivity.getString(R.string.text_could_not_open_destination_85afc))
        }) { Toast.makeText(this, this@ServiceBookActivity.getString(R.string.text_pdf_saved_2f3cc), Toast.LENGTH_LONG).show() }
    }

    private fun attempt(action: () -> Unit) {
        try { action() } catch (e: Exception) { errorMessage(e) }
    }

    private fun errorMessage(e: Throwable) {
        AlertDialog.Builder(this).setTitle(this@ServiceBookActivity.getString(R.string.text_service_book_unavailable_77b21))
            .setMessage(this@ServiceBookActivity.localizedError(e) ?: this@ServiceBookActivity.getString(R.string.text_operation_failed_5cbfc)).setPositiveButton(this@ServiceBookActivity.getString(R.string.text_ok_9ce3b), null).show()
    }

    private fun <T> job(title: String, work: () -> T, completed: (T) -> Unit) {
        if (busy) return
        busy = true
        progress = AlertDialog.Builder(this).setTitle(title).setMessage(this@ServiceBookActivity.getString(R.string.text_please_wait_5afec))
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
private class BookPrintAdapter(private val pdf: BookPdf, private val context: Context) : PrintDocumentAdapter() {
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
                else callback.onWriteFailed(context.localizedError(e) ?: context.getString(R.string.error_print_pdf))
            }
        }.start()
    }
}

package com.carousis.carbuddy.prototype

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

internal data class BookPdf(val file: File, val pages: Int)

internal object BookFiles {
    private val namePattern = Regex("^service-book-[a-f0-9-]{36}\\.pdf$")
    fun directory(context: Context) = File(context.cacheDir, "service-books").apply {
        check(isDirectory || mkdirs()) { "PDF storage unavailable." }
    }
    fun create(context: Context): File {
        val dir = directory(context)
        val expired = System.currentTimeMillis() - 24L * 60 * 60 * 1000
        dir.listFiles()?.filter { namePattern.matches(it.name) && it.lastModified() < expired }?.forEach { it.delete() }
        return File(dir, "service-book-${UUID.randomUUID()}.pdf")
    }
    fun resolve(context: Context, name: String): File {
        require(namePattern.matches(name)) { "Invalid PDF name." }
        return File(directory(context), name).also { require(it.isFile) { "PDF is no longer available. Generate it again." } }
    }
}

/** A4, monochrome-readable native Canvas PDF. Page count limit bounds memory on low-RAM devices. */
internal object ServiceBookPdf {
    fun generate(context: Context, book: ServiceBookSnapshot, format: DateDisplayFormat = DateDisplayFormat.DEFAULT): BookPdf {
        val regional = RegionalPreferences(context)
        val strings = regional.localizedContext(context)
        val dates = DisplayDates(format, regional.locale())
        val file = BookFiles.create(context)
        val document = PdfDocument()
        var page: PdfDocument.Page? = null
        var count = 0
        var y = 0f
        var vehiclePhoto: Bitmap? = null
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val left = 42f
        val right = 553f
        val bottom = 780f

        fun style(size: Float, bold: Boolean = false, color: Int = Color.BLACK) {
            paint.color = color
            paint.textSize = size
            paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            paint.style = Paint.Style.FILL
        }
        fun finishPage() {
            page?.let { p ->
                style(9f, color = 0xff52606d.toInt())
                p.canvas.drawText("CarBuddy · ${dates.format(book.generated)}", left, 814f, paint)
                val footer = strings.getString(R.string.text_page_arg_6654d, count)
                p.canvas.drawText(footer, right - paint.measureText(footer), 814f, paint)
                document.finishPage(p)
                page = null
            }
        }
        fun nextPage() {
            finishPage()
            require(count < 200) { strings.getString(R.string.text_report_exceeds_200_pages_choose_a_shorter__8c207) }
            count++
            val p = document.startPage(PdfDocument.PageInfo.Builder(595, 842, count).create())
            page = p
            style(19f, true, 0xff172b3c.toInt())
            p.canvas.drawText(strings.getString(R.string.text_carbuddy_service_book_c8557), left, 45f, paint)
            style(10f, color = 0xff52606d.toInt())
            val subtitle = "${book.car.details.label} · ${dates.format(book.generated)}".replace('\n', ' ')
            val fit = paint.breakText(subtitle, true, right - left, null)
            p.canvas.drawText(subtitle.take(fit), left, 62f, paint)
            paint.color = 0xffadbac5.toInt()
            p.canvas.drawLine(left, 72f, right, 72f, paint)
            y = 94f
        }
        fun ensure(height: Float) { if (page == null || y + height > bottom) nextPage() }
        fun drawLine(line: BookLine) {
            val size = if (line.heading) 14f else 11f
            val step = if (line.heading) 20f else 16f
            if (line.heading) {
                ensure(step + 20f)
                y += 10f
            }
            for (paragraph in line.text.replace("\r\n", "\n").replace('\r', '\n').split('\n')) {
                var rest = paragraph
                do {
                    ensure(step)
                    style(size, line.heading || line.bold, if (line.heading) 0xff172b3c.toInt() else Color.BLACK)
                    val fit = paint.breakText(rest, true, right - left, null)
                    val cut = wrapCut(rest, fit)
                    page!!.canvas.drawText(rest.take(cut), left, y, paint)
                    y += step
                    rest = rest.drop(cut).trimStart()
                } while (rest.isNotEmpty())
            }
            if (line.heading) y += 2f
        }

        try {
            nextPage()
            if (book.options.photo) {
                val photo = PhotoStore(context).thumbnail(book.car.details.photoPath)
                vehiclePhoto = photo
                if (photo == null) drawLine(BookLine(strings.getString(R.string.text_vehicle_photo_unavailable_4fb8b)))
                else {
                    ensure(125f)
                    val height = 112f
                    val width = minOf(180f, height * photo.width / photo.height)
                    val actualHeight = width * photo.height / photo.width
                    page!!.canvas.drawBitmap(photo, null, RectF(left, y, left + width, y + actualHeight), paint)
                    y += actualHeight + 10f
                }
            }
            serviceBookLines(book, format, regional.currency(), regional.units(), ResourceText(strings)).forEach(::drawLine)
            finishPage()
            FileOutputStream(file).use { output ->
                document.writeTo(output)
                output.fd.sync()
            }
            require(file.length() > 0) { strings.getString(R.string.text_pdf_generation_failed_ab82f) }
            return BookPdf(file, count)
        } catch (e: Exception) {
            finishPage()
            file.delete()
            throw e
        } finally {
            document.close()
            vehiclePhoto?.recycle()
        }
    }

    fun firstPage(file: File): Bitmap? = try {
        val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = try { PdfRenderer(fd) } catch (e: Exception) { fd.close(); throw e }
        renderer.use {
            renderer.openPage(0).use { page ->
                    val width = 420
                    val bitmap = Bitmap.createBitmap(width, width * page.height / page.width, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    try {
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    } catch (e: Exception) { bitmap.recycle(); throw e }
            }
        }
    } catch (_: Exception) { null }
}

/** Prefer a word boundary but always advance, even on an unbroken long token. */
internal fun wrapCut(text: String, fitting: Int): Int {
    if (text.isEmpty()) return 0
    var limit = fitting.coerceIn(1, text.length)
    if (limit < text.length && Character.isHighSurrogate(text[limit - 1]) && Character.isLowSurrogate(text[limit])) {
        limit = if (limit == 1) 2 else limit - 1
    }
    if (limit == text.length) return limit
    val space = text.lastIndexOf(' ', limit - 1)
    return if (space > 0) space + 1 else limit
}

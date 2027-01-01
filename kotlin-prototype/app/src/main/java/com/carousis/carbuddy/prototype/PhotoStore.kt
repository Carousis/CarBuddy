package com.carousis.carbuddy.prototype

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

internal class PhotoStore(private val context: Context) {
    private fun file(path: String): File {
        require(validPhotoPath(path)) { "Invalid vehicle photo path." }
        return File(context.filesDir, path)
    }

    // Called on a worker thread. Copy with a hard limit, then decode a bounded bitmap.
    fun save(uri: Uri): String {
        val source = File.createTempFile("car-photo-", ".tmp", context.cacheDir)
        val path = "vehicle_photos/${UUID.randomUUID()}.png"
        val target = file(path)
        try {
            val input = context.contentResolver.openInputStream(uri) ?: error("Could not open photo.")
            input.use { stream ->
                source.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val count = stream.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= 20L * 1024 * 1024) { "The image is too large (20 MB limit)." }
                        output.write(buffer, 0, count)
                    }
                }
            }
            val bitmap = decode(source, 1200) ?: error("Could not decode photo.")
            try {
                val oriented = orient(bitmap, source)
                try {
                    check(target.parentFile!!.isDirectory || target.parentFile!!.mkdirs())
                    FileOutputStream(target).use { output ->
                        check(oriented.compress(Bitmap.CompressFormat.PNG, 100, output)) { "Could not save photo." }
                        output.fd.sync()
                    }
                } finally { if (oriented !== bitmap) oriented.recycle() }
            } finally { bitmap.recycle() }
            return path
        } catch (e: Exception) {
            target.delete()
            throw e
        } finally { source.delete() }
    }

    private fun decode(source: File, limit: Int, cropSize: Int = 0): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while ((maxOf(bounds.outWidth, bounds.outHeight).toLong() + sample - 1) / sample > limit) sample *= 2
        // For a square center crop, the shorter side must cover the physical view pixels.
        if (cropSize > 0) {
            val shortSide = minOf(bounds.outWidth, bounds.outHeight)
            while (shortSide.toLong() / (sample * 2L) >= cropSize) sample *= 2
        }
        return BitmapFactory.decodeFile(source.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    private fun orient(bitmap: Bitmap, source: File): Bitmap {
        val orientation = try {
            ExifInterface(source.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } catch (_: Exception) { ExifInterface.ORIENTATION_NORMAL }
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.setRotate(-90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        }
        return if (matrix.isIdentity) bitmap else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun thumbnail(path: String?): Bitmap? = try { path?.let { decode(file(it), 216) } } catch (_: Exception) { null }

    // UI avatars: decode enough detail for the actual screen density, then retain only the square.
    fun profileThumbnail(path: String?, sizePx: Int): Bitmap? {
        if (path == null) return null
        val size = sizePx.coerceIn(1, 512)
        return try {
            val bitmap = decode(file(path), 1200, size) ?: return null
            try {
                val side = minOf(bitmap.width, bitmap.height)
                val outputSize = minOf(side, size) // Do not invent detail in an already small photo.
                val x = (bitmap.width - side) / 2
                val y = (bitmap.height - side) / 2
                Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888).apply {
                    Canvas(this).drawBitmap(bitmap, Rect(x, y, x + side, y + side),
                        Rect(0, 0, outputSize, outputSize), Paint(Paint.FILTER_BITMAP_FLAG))
                }
            } finally { bitmap.recycle() }
        } catch (_: Exception) { null }
    }

    fun remove(path: String?) {
        try { path?.let { file(it).delete() } } catch (_: Exception) { /* A leftover file is safer than a failed save. */ }
    }
}

package com.carousis.carbuddy.prototype

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File

/** Read-only grants for generated service books only. Never exposes the database or backup files. */
class ServiceBookProvider : ContentProvider() {
    override fun onCreate() = true

    private fun file(uri: Uri): File {
        val app = requireNotNull(context)
        require(uri.authority == app.packageName + ".servicebook" && uri.pathSegments.size == 1)
        return BookFiles.resolve(app, uri.pathSegments.single())
    }

    override fun getType(uri: Uri): String {
        file(uri)
        return "application/pdf"
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor {
        val pdf = file(uri)
        val columns = projection?.toList()?.toTypedArray()
            ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        return MatrixCursor(columns).apply {
            addRow(columns.map {
                when (it) {
                    OpenableColumns.DISPLAY_NAME -> "CarBuddy-Service-Book.pdf"
                    OpenableColumns.SIZE -> pdf.length()
                    else -> null
                }
            }.toTypedArray())
        }
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        require(mode == "r") { "Read-only PDF." }
        return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException()
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException()
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException()
}

package com.carousis.carbuddy.prototype

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/** Main UI closes its Store; reminder reconciliation uses the same monitor. */
internal object BackupRestore {
    private const val SETTINGS_ID = "00000000-0000-4000-8000-000000000001"
    val lock = Any()
    var openStores = 0
        private set

    fun storeOpened() { openStores++ }
    fun storeClosed() { openStores-- }

    private fun database(context: Context) = context.getDatabasePath("carbuddy.sqlite")
    private fun journal(context: Context) = File(context.filesDir, "restore-journal")
    private fun marker(context: Context) = File(journal(context), "pending")
    private fun assertClosed() = check(openStores == 0) { "Close other CarBuddy screens before backup or restore." }

    // Closed SQLite connections plus explicit checkpoint ensure the copy contains committed WAL data.
    private fun checkpoint(context: Context): File {
        assertClosed()
        val file = database(context)
        check(file.isFile) { "Database unavailable." }
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE) { /* Preserve corrupt originals. */ }.use { db ->
            db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use {
                check(it.moveToFirst() && it.getInt(0) == 0) { "Database is busy." }
            }
            db.rawQuery("PRAGMA journal_mode=DELETE", null).use {
                check(it.moveToFirst() && it.getString(0).equals("delete", true)) { "Database is busy." }
            }
        }
        check(listOf("-wal", "-shm", "-journal").none { File(file.path + it).exists() }) { "Database is busy." }
        return file
    }

    private fun dateFormat(file: File): DateDisplayFormat =
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY) { /* Preserve corrupt input. */ }.use { db ->
            db.rawQuery("SELECT date_format FROM app_settings WHERE id=?", arrayOf(SETTINGS_ID)).use {
                DateDisplayFormat.fromPattern(if (it.moveToFirst()) it.getString(0) else null)
            }
        }

    private fun setDateFormat(db: SQLiteDatabase, format: DateDisplayFormat) {
        // A restored archive can have no settings row. Never alter its active vehicle/theme.
        if (format != DateDisplayFormat.DEFAULT) {
            db.execSQL("INSERT OR IGNORE INTO app_settings (id, updated_at) VALUES (?, ?)",
                arrayOf<Any>(SETTINGS_ID, System.currentTimeMillis() / 1000))
        }
        db.execSQL("UPDATE app_settings SET date_format=? WHERE id=?", arrayOf(format.pattern, SETTINGS_ID))
    }

    fun snapshot(context: Context, archive: File) = synchronized(lock) {
        recover(context)
        val db = checkpoint(context)
        // Keep the v10 schema for compatibility, but omit the device's date preference.
        // The live DB is never modified by the export.
        val folder = BackupArchive.temp(context)
        try {
            val portable = if (dateFormat(db) == DateDisplayFormat.DEFAULT) db else {
                File(folder, "database.sqlite").also { copy ->
                    copySynced(db, copy)
                    SQLiteDatabase.openDatabase(copy.path, null, SQLiteDatabase.OPEN_READWRITE).use {
                        setDateFormat(it, DateDisplayFormat.DEFAULT)
                    }
                }
            }
            FileOutputStream(archive).use { output ->
                BackupArchive.write(context, portable, ReminderPreferences(context).load(), output)
            }
        } finally { folder.deleteRecursively() }
        require(archive.length() <= 512L * 1024 * 1024) { "Backup exceeds 512 MiB." }
    }

    fun export(context: Context, uri: Uri) {
        val temp = BackupArchive.temp(context)
        try {
            val archive = File(temp, "backup.carbuddy")
            snapshot(context, archive)
            // The archive is now independent; a slow document provider need not hold the DB lock.
            context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                archive.inputStream().use { it.copyTo(output) }
            } ?: error("Could not open backup destination.")
        } finally { temp.deleteRecursively() }
    }

    fun preview(context: Context, uri: Uri): BackupPreview =
        context.contentResolver.openInputStream(uri)?.use { BackupArchive.read(context, it) }
            ?: error("Could not open backup.")

    /** Recover interrupted pre-commit restore before any Store or reminder preference is read. */
    fun recover(context: Context) = synchronized(lock) {
        if (!marker(context).exists()) {
            // Leftover original snapshot after a completed transaction is private but unnecessary.
            journal(context).deleteRecursively()
            return@synchronized
        }
        assertClosed()
        val folder = journal(context)
        val old = File(folder, "original.sqlite")
        check(old.isFile) { "Restore recovery data is missing." }
        val previous = readReminderJson(JSONObject(File(folder, "reminders.json").readText()))
        replaceDatabase(context, old)
        ReminderPreferences(context).save(previous, sync = true)
        check(marker(context).delete()) { "Could not finish restore recovery." }
        folder.deleteRecursively()
    }

    private fun replaceDatabase(context: Context, source: File) {
        val target = database(context)
        check(listOf("-wal", "-shm", "-journal").none { File(target.path + it).exists() }) { "Database has unexpected sidecar files; recovery data retained." }
        val replacement = File(target.parentFile, "carbuddy-restore.tmp")
        try {
            copySynced(source, replacement)
            // Same filesystem and directory: rename replaces the original atomically.
            check(replacement.renameTo(target)) { "Could not replace database." }
        } finally { replacement.delete() }
    }

    fun restore(context: Context, preview: BackupPreview, beforeCommit: () -> Unit = {}) = synchronized(lock) {
        recover(context)
        val original = checkpoint(context)
        val oldPhotos = BackupArchive.photoPaths(original)
        val localDateFormat = dateFormat(original)
        val folder = journal(context)
        check(!folder.exists() || folder.deleteRecursively()) { "Could not prepare restore." }
        check(folder.mkdirs())
        val added = mutableListOf<File>()
        var committed = false
        try {
            // Do not alter the old photos: remap restored photos to fresh names in the staged DB.
            val staged = File(preview.folder, "database.sqlite")
            SQLiteDatabase.openDatabase(staged.path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
                db.inTransaction {
                    setDateFormat(db, localDateFormat)
                    for (path in preview.photos) {
                        val newPath = "vehicle_photos/${UUID.randomUUID()}.png"
                        val destination = File(context.filesDir, newPath)
                        check(!destination.exists())
                        added.add(destination)
                        copySynced(File(preview.folder, path), destination)
                        db.execSQL("UPDATE vehicles SET photo_path=? WHERE photo_path=?", arrayOf(newPath, path))
                    }
                }
            }
            check(listOf("-wal", "-shm", "-journal").none { File(staged.path + it).exists() }) { "Staged database is busy." }
            copySynced(original, File(folder, "original.sqlite"))
            writeSynced(File(folder, "reminders.json"), reminderJson(ReminderPreferences(context).load()).toString())
            // Journal is prepared before the active database or settings can be changed.
            writeSynced(marker(context), "pending")
            replaceDatabase(context, staged)
            ReminderPreferences(context).save(preview.reminders, sync = true)
            beforeCommit() // Test seam for a failure after both replacements.
            check(marker(context).delete()) { "Could not commit restore." }
            committed = true
        } catch (e: Exception) {
            // If recovery itself fails, retain the journal and originals; later startup retries.
            recover(context)
            throw e
        } finally {
            if (!committed && !marker(context).exists()) added.forEach { it.delete() }
            if (!marker(context).exists()) folder.deleteRecursively()
        }
        // Only after the commit point; unused originals are safe to remove now.
        oldPhotos.forEach { File(context.filesDir, it).delete() }
        // Estimation reset is local display state, not part of a portable backup.
        // A restored dataset starts with a fresh rolling window, not a stale device cutoff.
        try {
            context.getSharedPreferences("fuel_estimation", Context.MODE_PRIVATE).edit().clear().commit()
        } catch (_: Exception) { /* The restored records remain intact. */ }
        // Rebuild device-specific notifications instead of importing stale delivery/permission state.
        try {
            context.getSharedPreferences("reminder_delivery", Context.MODE_PRIVATE).edit().clear().commit()
            ReminderNotifications(context).cancelAutomatic()
            ReminderNotifications(context).cancelTest()
        } catch (_: Exception) { /* Next reconciliation retries. */ }
    }
}

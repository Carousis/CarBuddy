package com.carousis.carbuddy.prototype

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

private const val MAX_ARCHIVE = 512L * 1024 * 1024
private const val MAX_DB = 256L * 1024 * 1024
private const val MAX_PHOTO = 16L * 1024 * 1024
private const val MAX_MANIFEST = 64L * 1024
private const val MAX_ENTRIES = 1002

internal fun copyLimited(input: InputStream, output: OutputStream, limit: Long, crc: CRC32? = null): Long {
    val buffer = ByteArray(32 * 1024)
    var total = 0L
    while (true) {
        val count = input.read(buffer)
        if (count < 0) return total
        total += count
        require(total <= limit) { "Backup exceeds the supported size limit." }
        output.write(buffer, 0, count)
        crc?.update(buffer, 0, count)
    }
}

internal fun copySynced(source: File, destination: File) {
    check(destination.parentFile!!.isDirectory || destination.parentFile!!.mkdirs())
    source.inputStream().use { input ->
        FileOutputStream(destination).use { output ->
            input.copyTo(output)
            output.fd.sync()
        }
    }
}

internal fun writeSynced(file: File, value: String) {
    FileOutputStream(file).use { output ->
        output.write(value.toByteArray(Charsets.UTF_8))
        output.fd.sync()
    }
}

internal fun reminderJson(value: ReminderSettings) = JSONObject().apply {
    put("enabled", value.enabled); put("upcoming", value.upcoming); put("due", value.due)
    put("overdue", value.overdue); put("upcomingDays", value.upcomingDays)
    put("upcomingKm", value.upcomingKm); put("overdueRepeatDays", value.overdueRepeatDays)
    put("hour", value.hour); put("minute", value.minute)
    put("odometer", value.odometer); put("odometerDays", value.odometerDays)
}

internal fun readReminderJson(json: JSONObject): ReminderSettings {
    fun bool(key: String) = json.get(key) as? Boolean ?: error("Invalid reminder setting.")
    fun int(key: String) = json.get(key) as? Int ?: error("Invalid reminder setting.")
    return ReminderSettings(bool("enabled"), bool("upcoming"), bool("due"), bool("overdue"),
        int("upcomingDays"), int("upcomingKm"), int("overdueRepeatDays"), int("hour"),
        int("minute"), bool("odometer"), int("odometerDays")).also { validateReminderSettings(it) }
}

internal data class BackupPreview(val folder: File, val createdAt: String, val vehicles: Int,
                                  val photos: Set<String>, val reminders: ReminderSettings) : AutoCloseable {
    override fun close() { folder.deleteRecursively() }
}

/** Only this app's v1 format/schema v8–v10 is supported. Never extract arbitrary ZIP paths. */
internal object BackupArchive {
    fun temp(context: Context): File = File(context.cacheDir, "carbuddy-" + java.util.UUID.randomUUID()).apply { check(mkdir()) }

    fun write(context: Context, database: File, settings: ReminderSettings, output: OutputStream) {
        val validation = temp(context)
        try { validateDatabase(context, database, validation, 10) } finally { validation.deleteRecursively() }
        validateReminderSettings(settings)
        val photos = photoPaths(database)
        require(photos.size <= MAX_ENTRIES - 2) { "Too many photos for one backup." }
        val manifest = JSONObject().apply {
            put("format", "CarBuddy"); put("version", 1); put("schema", 10)
            put("createdAt", java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", java.util.Locale.US)
                .format(java.util.Date()))
            put("reminders", reminderJson(settings))
        }
        ZipOutputStream(output).use { zip ->
            var total = 0L
            fun add(name: String, file: File, limit: Long) {
                require(file.isFile) { "A referenced backup file is missing." }
                zip.putNextEntry(ZipEntry(name))
                total += file.inputStream().use { copyLimited(it, zip, limit) }
                require(total <= MAX_ARCHIVE) { "Backup exceeds 512 MiB." }
                zip.closeEntry()
            }
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            add("database.sqlite", database, MAX_DB)
            photos.sorted().forEach {
                val file = File(context.filesDir, it)
                require(file.isFile) { "A referenced backup file is missing." }
                validatePhoto(file)
                add(it, file, MAX_PHOTO)
            }
        }
    }

    fun read(context: Context, input: InputStream): BackupPreview {
        val folder = temp(context)
        try {
            val archive = File(folder, "archive.zip")
            FileOutputStream(archive).use { copyLimited(input, it, MAX_ARCHIVE); it.fd.sync() }
            val seen = mutableSetOf<String>()
            var total = 0L
            ZipFile(archive).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    val limit = when {
                        name == "manifest.json" -> MAX_MANIFEST
                        name == "database.sqlite" -> MAX_DB
                        validPhotoPath(name) -> MAX_PHOTO
                        else -> error("Unsupported backup entry.")
                    }
                    require(!entry.isDirectory && seen.add(name) && seen.size <= MAX_ENTRIES) { "Invalid or duplicate backup entry." }
                    require(entry.size in 0..limit) { "Invalid backup entry size." }
                    val file = File(folder, name)
                    check(file.parentFile!!.isDirectory || file.parentFile!!.mkdirs())
                    val crc = CRC32()
                    val count = zip.getInputStream(entry).use { stream ->
                        FileOutputStream(file).use { output ->
                            copyLimited(stream, output, minOf(limit, MAX_ARCHIVE - total), crc).also { output.fd.sync() }
                        }
                    }
                    require(count == entry.size && crc.value == entry.crc) { "Corrupt backup entry." }
                    total += count
                }
            }
            require(seen.containsAll(listOf("manifest.json", "database.sqlite"))) { "Incomplete backup." }
            val manifest = JSONObject(File(folder, "manifest.json").readText())
            require(manifest.get("format") == "CarBuddy" && manifest.get("version") == 1 &&
                manifest.get("schema") in listOf(8, 9, 10)) { "Unsupported backup version or schema." }
            val reminders = readReminderJson(manifest.getJSONObject("reminders"))
            val database = File(folder, "database.sqlite")
            val version = manifest.getInt("schema")
            val vehicles = validateDatabase(context, database, folder, version)
            if (version < 10) {
                SQLiteDatabase.openDatabase(database.path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
                    db.setForeignKeyConstraintsEnabled(true)
                    val helper = NativeDatabase(context)
                    try { db.inTransaction { helper.onUpgrade(db, version, 10); db.version = 10 } }
                    finally { helper.close() }
                }
                validateDatabase(context, database, folder, 10)
            }
            val photos = photoPaths(database)
            require(seen == photos + setOf("manifest.json", "database.sqlite")) { "Missing or unexpected vehicle photos." }
            photos.forEach { validatePhoto(File(folder, it)) }
            archive.delete()
            return BackupPreview(folder, manifest.getString("createdAt").take(80), vehicles, photos, reminders)
        } catch (e: Exception) {
            folder.deleteRecursively()
            throw e
        }
    }

    private fun validatePhoto(file: File) {
        val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(file.path, options)
        require(options.outMimeType == "image/png" && options.outWidth in 1..1200 && options.outHeight in 1..1200) {
            "Invalid vehicle photo."
        }
    }

    private fun open(file: File) = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY) { /* Do not delete input on corruption. */ }

    fun photoPaths(file: File): Set<String> = open(file).use { db ->
        db.rawQuery("SELECT count(*) FROM service_attachments", null).use {
            check(it.moveToFirst() && it.getInt(0) == 0) { "Service attachments are not supported by this backup format." }
        }
        db.rawQuery("SELECT photo_path FROM vehicles WHERE photo_path IS NOT NULL", null).use { cursor ->
            buildSet {
                while (cursor.moveToNext()) {
                    val path = cursor.getString(0)
                    require(validPhotoPath(path)) { "Invalid vehicle photo path." }
                    add(path)
                }
            }
        }
    }

    private fun schema(db: SQLiteDatabase): List<List<String?>> =
        db.rawQuery("SELECT type,name,tbl_name,sql FROM sqlite_master WHERE name NOT LIKE 'sqlite_%' ORDER BY type,name", null)
            .use { cursor -> buildList {
                while (cursor.moveToNext()) add((0..3).map { cursor.getString(it) })
            } }

    private fun validateDatabase(context: Context, file: File, folder: File, version: Int): Int {
        // Compare against the native schema itself, not untrusted manifest declarations.
        val expected = File(folder, "expected.sqlite")
        val expectedSchema = SQLiteDatabase.openOrCreateDatabase(expected, null).use { db ->
            val helper = NativeDatabase(context)
            try {
                db.setForeignKeyConstraintsEnabled(true)
                db.inTransaction { helper.createSchema(db, version) }
            } finally { helper.close() }
            schema(db)
        }
        expected.delete()
        return open(file).use { db ->
            require(db.version == version && schema(db) == expectedSchema) { "Unsupported database structure." }
            db.rawQuery("PRAGMA integrity_check", null).use {
                require(it.moveToFirst() && it.getString(0) == "ok" && !it.moveToNext()) { "Database integrity check failed." }
            }
            db.rawQuery("PRAGMA foreign_key_check", null).use { require(!it.moveToFirst()) { "Database has invalid references." } }
            db.rawQuery("SELECT count(*) FROM vehicles", null).use { it.moveToFirst(); it.getInt(0) }
        }
    }
}

package com.carousis.carbuddy.prototype

import android.content.Context
import android.graphics.Bitmap
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.SQLiteMode
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BackupRestoreTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val dbFile get() = context.getDatabasePath("carbuddy.sqlite")
    private val originalPhoto = "vehicle_photos/abcd.png"

    @Before fun setup() {
        context.deleteDatabase("carbuddy.sqlite")
        File(context.filesDir, "restore-journal").deleteRecursively()
        File(context.filesDir, "vehicle_photos").deleteRecursively()
        ReminderPreferences(context).save(ReminderSettings(), sync = true)
        context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After fun cleanup() {
        context.deleteDatabase("carbuddy.sqlite")
        File(context.filesDir, "restore-journal").deleteRecursively()
        File(context.filesDir, "vehicle_photos").deleteRecursively()
        ReminderPreferences(context).save(ReminderSettings(), sync = true)
        context.getSharedPreferences("regional", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun fixture(photo: Boolean = false) {
        NativeDatabase(context).also { helper ->
            try {
                val db = helper.writableDatabase
                db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at,photo_path) VALUES ('a','Suzuki','Aerio',2004,1,1,?)",
                    arrayOf(if (photo) originalPhoto else null))
                db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',123456,'2026-12-31',1,1,1)")
            } finally { helper.close() }
        }
        if (photo) {
            val file = File(context.filesDir, originalPhoto)
            file.parentFile!!.mkdirs()
            val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
            try { file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) } }
            finally { bitmap.recycle() }
        }
    }

    private fun archive(settings: ReminderSettings): ByteArray {
        ReminderPreferences(context).save(settings, sync = true)
        val temporary = File.createTempFile("backup-test-", ".carbuddy", context.cacheDir)
        return try {
            BackupRestore.snapshot(context, temporary)
            temporary.readBytes()
        } finally { temporary.delete() }
    }

    private fun updateBrand(brand: String) {
        val helper = NativeDatabase(context)
        try { helper.writableDatabase.execSQL("UPDATE vehicles SET brand=?", arrayOf(brand)) }
        finally { helper.close() }
    }

    private fun brand() = Store(context).use { it.cars().single().details.brand }

    @Test fun roundTripReplacesRecordsPhotosAndSettings() {
        fixture(photo = true)
        val settings = ReminderSettings(enabled = true, hour = 11, upcomingDays = 14)
        val bytes = archive(settings)
        updateBrand("Changed")
        val oldPhoto = File(context.filesDir, originalPhoto)
        val contents = oldPhoto.readBytes()
        BackupArchive.read(context, ByteArrayInputStream(bytes)).use { preview ->
            assertEquals(1, preview.vehicles)
            assertEquals(setOf(originalPhoto), preview.photos)
            BackupRestore.restore(context, preview)
        }
        Store(context).use {
            val car = it.cars().single()
            assertEquals("Suzuki", car.details.brand)
            assertEquals(123456L, car.km!!)
            assertNotEquals(originalPhoto, car.details.photoPath)
            assertArrayEquals(contents, File(context.filesDir, car.details.photoPath!!).readBytes())
        }
        assertEquals(settings, ReminderPreferences(context).load())
        assertFalse(oldPhoto.exists())
    }

    @Test fun personalProfileRoundTripRestoresActiveCarAndLinkedRecordsIntoEmptyDatabase() {
        assertFalse(MULTI_VEHICLE_ENABLED)
        val day = "2024-12-03"
        val range = "2024-12-01" to "2024-12-31"
        val settings = ReminderSettings(enabled = true, hour = 11)
        val carId = Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004, fuelTankCapacityMl = 40000), 100, range.first)
            val id = store.activeId()!!
            store.setTheme("dark")
            store.setDateDisplayFormat(DateDisplayFormat.TEXT)
            val oil = store.maintenance.saveSchedule(id, MaintenancePlan("Oil", intervalKm = 100, initialKm = 100))
            val purchase = store.expenses.save(id, "2024-12-02", "Spare Parts", "Part", 50000, null)
            store.fuel.save(id, day, 200, "Gas", 20000, 200000, null, levelBefore = 25, filledFull = true)
            store.services.save(id, day, 200, null, null, listOf(
                ServiceItem("Part", ItemCategory.PART, 1000, 50000, purchase),
                ServiceItem("Labor", ItemCategory.LABOR, 1000, 30000)
            ), scheduleIds = setOf(oil))
            id
        }
        val before = Store(context).use { it.serviceBook(ServiceBookOptions(carId, range)) }
        val regional = RegionalPreferences(context)
        regional.setLanguage("id")
        regional.setDistance(DistanceUnit.MI)
        regional.setVolume(VolumeUnit.UK_GALLON)
        assertEquals("280000", expenseSummary(before.expenses).known.toString())
        // V1/schema-v10 archive writer. Use only the test application's DB.
        val bytes = archive(settings)
        // Export must not change the original device preference.
        Store(context).use { assertEquals(DateDisplayFormat.TEXT, it.dateDisplayFormat()) }
        assertTrue(context.deleteDatabase("carbuddy.sqlite"))
        ReminderPreferences(context).save(ReminderSettings(), sync = true)
        Store(context).use {
            assertNull(it.activeId()); assertTrue(it.cars().isEmpty())
            it.setDateDisplayFormat(DateDisplayFormat.MDY)
        }
        regional.setLanguage("en")
        regional.setCurrency("USD")
        regional.setDistance(DistanceUnit.KM)
        regional.setVolume(VolumeUnit.LITER)
        val preferences = context.getSharedPreferences("fuel_estimation", Context.MODE_PRIVATE)
        preferences.edit().putLong("$carId.time", 2000000000L).putString("$carId.date", "2033-05-18").commit()
        BackupArchive.read(context, ByteArrayInputStream(bytes)).use { preview ->
            assertEquals(1, preview.vehicles)
            android.database.sqlite.SQLiteDatabase.openDatabase(
                File(preview.folder, "database.sqlite").path, null,
                android.database.sqlite.SQLiteDatabase.OPEN_READONLY
            ).use { db ->
                db.rawQuery("SELECT date_format FROM app_settings", null).use {
                    assertTrue(it.moveToFirst())
                    assertEquals(DateDisplayFormat.DEFAULT.pattern, it.getString(0))
                }
            }
            BackupRestore.restore(context, preview)
        }
        assertFalse(preferences.contains("$carId.time"))
        assertEquals("USD", regional.currency().code)
        assertEquals("en", regional.language())
        assertEquals(DistanceUnit.KM, regional.units().distance)
        assertEquals(VolumeUnit.LITER, regional.units().volume)
        assertEquals("km/L", regional.units().efficiencySymbol)
        // A new Store simulates restarting the app after restore.
        Store(context).use { store ->
            assertEquals(carId, store.activeId())
            assertEquals(40000L, store.cars().single().details.fuelTankCapacityMl!!)
            assertEquals(25, store.fuel.history(carId).single().levelBefore!!)
            assertTrue(store.fuel.history(carId).single().filledFull)
            assertEquals("dark", store.theme())
            assertEquals(DateDisplayFormat.MDY, store.dateDisplayFormat())
            assertEquals(1, store.cars().size)
            val after = store.serviceBook(ServiceBookOptions(carId, range))
            assertEquals(before, after)
            assertEquals("280000", expenseSummary(after.expenses).known.toString())
            assertEquals(300L, store.maintenance.due(carId, store.maintenance.schedules(carId).single().id).dueKm!!)
        }
        assertEquals(settings, ReminderPreferences(context).load())
    }

    @Test fun legacyV10ArchiveWithSourceDateFormatPreservesDestinationDateAndUnits() {
        fixture()
        Store(context).use { it.setDateDisplayFormat(DateDisplayFormat.TEXT) }
        // Simulate the older v10 writer, before it neutralized source date preference.
        val bytes = ByteArrayOutputStream().also {
            BackupArchive.write(context, dbFile, ReminderSettings(), it)
        }.toByteArray()
        Store(context).use { it.setDateDisplayFormat(DateDisplayFormat.MDY) }
        val regional = RegionalPreferences(context)
        regional.setLanguage("id")
        regional.setDistance(DistanceUnit.MI)
        regional.setVolume(VolumeUnit.US_GALLON)
        BackupArchive.read(context, ByteArrayInputStream(bytes)).use { preview ->
            android.database.sqlite.SQLiteDatabase.openDatabase(
                File(preview.folder, "database.sqlite").path, null,
                android.database.sqlite.SQLiteDatabase.OPEN_READONLY
            ).use { db ->
                db.rawQuery("SELECT date_format FROM app_settings", null).use {
                    assertTrue(it.moveToFirst())
                    assertEquals(DateDisplayFormat.TEXT.pattern, it.getString(0))
                }
            }
            BackupRestore.restore(context, preview)
        }
        Store(context).use {
            assertEquals(DateDisplayFormat.MDY, it.dateDisplayFormat())
            assertEquals(123456L, it.cars().single().km!!)
        }
        assertEquals("id", regional.language())
        assertEquals(DistanceUnit.MI, regional.units().distance)
        assertEquals(VolumeUnit.US_GALLON, regional.units().volume)
    }

    @Test fun legacyV8ArchiveIsValidatedAndMigratedWithoutGuessingFuelMetadata() {
        val legacy = File.createTempFile("v8-backup-", ".sqlite", context.cacheDir)
        try {
            android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(legacy, null).use { db ->
                val helper = NativeDatabase(context)
                try { db.inTransaction { helper.createSchema(db, 8); db.version = 8 } }
                finally { helper.close() }
                db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','One',2004,1,1)")
                db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',123456,'2024-12-01',1,1,1)")
                db.execSQL("INSERT INTO fuel_records(id,vehicle_id,date,odometer_reading_id,fuel_type,volume_ml,total_price_idr,created_at,updated_at) VALUES ('f','a','2024-12-01','r','Gas',20000,200000,1,1)")
            }
            val manifest = org.json.JSONObject().apply {
                put("format", "CarBuddy"); put("version", 1); put("schema", 8)
                put("createdAt", "2027-01-01"); put("reminders", reminderJson(ReminderSettings()))
            }
            val bytes = ByteArrayOutputStream()
            ZipOutputStream(bytes).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json")); zip.write(manifest.toString().toByteArray()); zip.closeEntry()
                zip.putNextEntry(ZipEntry("database.sqlite")); legacy.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
            }
            fixture()
            BackupArchive.read(context, ByteArrayInputStream(bytes.toByteArray())).use { preview ->
                assertEquals(1, preview.vehicles)
                BackupRestore.restore(context, preview)
            }
            Store(context).use { store ->
                assertEquals(DateDisplayFormat.DEFAULT, store.dateDisplayFormat())
                assertNull(store.cars().single().details.fuelTankCapacityMl)
                val record = store.fuel.history("a").single()
                assertNull(record.levelBefore)
                assertFalse(record.filledFull)
                assertEquals(20000L, record.volumeMl)
            }
        } finally { legacy.delete() }
    }

    @Test fun injectedFailureRollsBackDatabaseSettingsAndPhotos() {
        fixture(photo = true)
        val bytes = archive(ReminderSettings(enabled = true, hour = 11))
        updateBrand("Keep me")
        val prior = ReminderSettings(hour = 15)
        ReminderPreferences(context).save(prior, sync = true)
        BackupArchive.read(context, ByteArrayInputStream(bytes)).use { preview ->
            try {
                BackupRestore.restore(context, preview) { error("Injected failure") }
                fail("Expected failure")
            } catch (e: IllegalStateException) { assertEquals("Injected failure", e.message) }
        }
        assertEquals("Keep me", brand())
        assertEquals(prior, ReminderPreferences(context).load())
        assertTrue(File(context.filesDir, originalPhoto).isFile)
        assertFalse(File(context.filesDir, "restore-journal/pending").exists())
    }

    @Test fun pendingJournalRecoversBeforeStoreOpens() {
        fixture()
        val journal = File(context.filesDir, "restore-journal").apply { mkdirs() }
        copySynced(dbFile, File(journal, "original.sqlite"))
        val prior = ReminderSettings(hour = 11)
        writeSynced(File(journal, "reminders.json"), reminderJson(prior).toString())
        writeSynced(File(journal, "pending"), "pending")
        updateBrand("Interrupted")
        ReminderPreferences(context).save(ReminderSettings(hour = 20), sync = true)
        assertEquals("Suzuki", brand())
        assertEquals(prior, ReminderPreferences(context).load())
        assertFalse(journal.exists())
    }

    @Test fun truncatedAndTraversalArchivesDoNotTouchCurrentData() {
        fixture()
        val bytes = archive(ReminderSettings())
        val malicious = ByteArrayOutputStream().also { output ->
            ZipOutputStream(output).use { zip ->
                zip.putNextEntry(ZipEntry("../escape"))
                zip.write(byteArrayOf(1))
                zip.closeEntry()
            }
        }.toByteArray()
        for (bad in listOf(bytes.copyOf(bytes.size / 2), malicious)) {
            try {
                BackupArchive.read(context, ByteArrayInputStream(bad)).close()
                fail("Expected invalid archive")
            } catch (_: Exception) { /* rejected */ }
            assertEquals("Suzuki", brand())
        }
        assertFalse(File(context.cacheDir, "escape").exists())
    }

    @Test fun missingReferencedPhotoFailsExportRatherThanSilentlyLosingIt() {
        fixture(photo = true)
        File(context.filesDir, originalPhoto).delete()
        try {
            archive(ReminderSettings())
            fail("Expected missing-photo failure")
        } catch (_: IllegalArgumentException) { /* missing photo rejected */ }
        assertEquals("Suzuki", brand())
    }

    @Test fun rejectsUnsupportedSchemaWithoutChangingCurrentDatabase() {
        fixture()
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write("""{"format":"CarBuddy","version":1,"schema":99}""".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("database.sqlite"))
            dbFile.inputStream().use { it.copyTo(zip) }
            zip.closeEntry()
        }
        try {
            BackupArchive.read(context, ByteArrayInputStream(output.toByteArray())).close()
            fail("Expected unsupported schema")
        } catch (_: IllegalArgumentException) { /* rejected */ }
        assertEquals("Suzuki", brand())
    }
}

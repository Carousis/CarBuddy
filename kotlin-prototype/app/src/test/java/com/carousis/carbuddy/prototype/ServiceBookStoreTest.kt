package com.carousis.carbuddy.prototype

import android.content.Context
import android.net.Uri
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ServiceBookStoreTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Before fun setup() {
        context.deleteDatabase("carbuddy.sqlite")
        File(context.filesDir, "restore-journal").deleteRecursively()
    }
    @After fun cleanup() {
        context.deleteDatabase("carbuddy.sqlite")
        File(context.cacheDir, "service-books").deleteRecursively()
    }

    @Test fun explicitVehicleAndRangeNeverIncludeOtherCars() {
        val helper = NativeDatabase(context)
        try {
            val db = helper.writableDatabase
            db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at,archived_at) VALUES ('a','Suzuki','Aerio',2004,1,1,2),('b','OTHER SECRET','Car',2010,1,1,NULL)")
            db.execSQL("INSERT INTO app_settings(id,theme,updated_at,active_vehicle_id) VALUES ('00000000-0000-4000-8000-000000000001','dark',1,'b')")
            db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r1','a',100,'2026-11-30',1,1,1),('r2','a',200,'2026-12-12',2,1,1),('r3','b',999,'2026-12-12',1,1,1)")
            db.execSQL("INSERT INTO service_records(id,vehicle_id,service_date,odometer_reading_id,workshop_name,created_at,updated_at) VALUES ('s1','a','2026-12-12','r2','Workshop A',1,1),('s2','b','2026-12-12','r3','OTHER SECRET',1,1)")
            db.execSQL("INSERT INTO service_items(id,service_record_id,name,category,unit_price) VALUES ('i1','s1','Oil','parts',50000),('i2','s2','OTHER SECRET','parts',90000)")
            db.execSQL("INSERT INTO fuel_records(id,vehicle_id,date,odometer_reading_id,fuel_type,volume_ml,total_price_idr,created_at,updated_at) VALUES ('f1','a','2026-12-12','r2','Gas',10000,100000,1,1),('f2','b','2026-12-12','r3','OTHER SECRET',10000,900000,1,1)")
        } finally { helper.close() }
        Store(context).use { store ->
            val filter = ServiceBookOptions("a", "2026-12-01" to "2026-12-31")
            val book = store.serviceBook(filter)
            assertTrue(book.car.archived)
            assertEquals(listOf("r2"), book.readings.map { it.id })
            assertEquals(listOf("s1"), book.services.map { it.id })
            assertTrue(book.expenses.all { it.carId == "a" })
            assertEquals(150000L, expenseSummary(book.expenses).known.longValueExact())
            val text = serviceBookLines(book).joinToString("\n") { it.text }
            assertFalse(text.contains("OTHER SECRET"))
            assertTrue(text.contains("Archived vehicle"))
            assertEquals(2, store.serviceBook(filter.copy(range = null)).readings.size)
            val excluded = store.serviceBook(filter.copy(odometer = false, services = false, expenses = false, maintenance = false))
            assertTrue(excluded.readings.isEmpty() && excluded.services.isEmpty() && excluded.expenses.isEmpty())
            assertFalse(serviceBookLines(excluded).any { it.heading && it.text == "Service history" })
            assertEquals("b", store.activeId())
        }
    }

    @Test fun pdfCacheRejectsOtherPathsAndProviderIsReadOnly() {
        val pdf = BookFiles.create(context)
        pdf.writeText("%PDF-test")
        assertEquals(pdf, BookFiles.resolve(context, pdf.name))
        try { BookFiles.resolve(context, "../carbuddy.sqlite"); fail("Expected invalid path") }
        catch (_: IllegalArgumentException) { }
        val uri = Uri.Builder().scheme("content").authority(context.packageName + ".servicebook")
            .appendPath(pdf.name).build()
        val appContext = context
        val provider = ServiceBookProvider().apply {
            attachInfo(appContext, android.content.pm.ProviderInfo().apply {
                authority = appContext.packageName + ".servicebook"
                packageName = appContext.packageName
                name = ServiceBookProvider::class.java.name
                applicationInfo = appContext.applicationInfo
                exported = false
                grantUriPermissions = true
            })
        }
        assertEquals("application/pdf", provider.getType(uri))
        android.os.ParcelFileDescriptor.AutoCloseInputStream(provider.openFile(uri, "r")).use {
            assertEquals("%PDF-test", it.bufferedReader().readText())
        }
        try { provider.openFile(uri, "w").close(); fail("Expected write rejection") }
        catch (_: IllegalArgumentException) { }
    }
}

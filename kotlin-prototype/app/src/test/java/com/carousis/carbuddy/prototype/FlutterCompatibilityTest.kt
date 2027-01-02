package com.carousis.carbuddy.prototype

import android.content.Context
import android.database.sqlite.SQLiteDatabase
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

// Only synthetic files in Robolectric's private temporary app directories.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class FlutterCompatibilityTest {
    private lateinit var context: Context
    private lateinit var flutterDir: File
    private lateinit var flutterDb: File
    private val photoPath = "vehicle_photos/abcdef.png"

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        flutterDir = File(context.cacheDir, "k4-synthetic-flutter")
        flutterDir.deleteRecursively()
        flutterDir.mkdirs()
        flutterDb = File(flutterDir, "carbuddy.sqlite")
    }

    @After fun tearDown() {
        context.deleteDatabase("carbuddy.sqlite")
        flutterDir.deleteRecursively()
    }

    private fun createFixture() {
        SQLiteDatabase.openOrCreateDatabase(flutterDb, null).use { db ->
            context.assets.open("schema-v4.sql").bufferedReader().useLines { lines ->
                lines.filter { it.isNotBlank() }.forEach { db.execSQL(it) }
            }
            db.execSQL("PRAGMA user_version=4")
            db.execSQL("PRAGMA foreign_keys=ON")
            db.execSQL("INSERT INTO vehicles(id,brand,model,year,photo_path,created_at,updated_at) VALUES ('a','Suzuki','Aerio',2004,?,1,1)", arrayOf(photoPath))
            db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',185000,'2024-12-30',0,1,1)")
            db.execSQL("INSERT INTO app_settings(id,theme,updated_at,active_vehicle_id) VALUES ('00000000-0000-4000-8000-000000000001','dark',1,'a')")
            db.execSQL("INSERT INTO maintenance_schedules(id,vehicle_id,name,interval_km,initial_km,created_at,updated_at) VALUES ('oil','a','Oil',5000,180000,1,1)")
            db.execSQL("INSERT INTO maintenance_events(id,schedule_id,completed_date,created_at,updated_at) VALUES ('event','oil','2024-12-29',1,1)")
        }
        File(flutterDir, photoPath).apply {
            parentFile!!.mkdirs()
            writeText("synthetic photo bytes")
        }
    }

    @Test fun differentPathsAreNotAutomaticallyMigrated() {
        createFixture()
        // Native app's actual location is context.getDatabasePath and filesDir;
        // Flutter documents are represented by an isolated synthetic directory.
        assertNotEquals(flutterDb.canonicalPath, context.getDatabasePath("carbuddy.sqlite").canonicalPath)
        assertNotEquals(File(flutterDir, photoPath).canonicalPath, File(context.filesDir, photoPath).canonicalPath)
        Store(context).use { store ->
            assertTrue(store.cars().isEmpty())
            assertNull(store.activeId())
        }
        SQLiteDatabase.openDatabase(flutterDb.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery("SELECT brand,photo_path FROM vehicles WHERE id='a'", null).use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("Suzuki", c.getString(0))
                assertEquals(photoPath, c.getString(1))
            }
        }
        assertEquals("synthetic photo bytes", File(flutterDir, photoPath).readText())
    }

    @Test fun v4FixtureAtNativePathIsReadWithoutReinitializing() {
        createFixture()
        val target = context.getDatabasePath("carbuddy.sqlite")
        target.parentFile!!.mkdirs()
        flutterDb.copyTo(target)
        Store(context).use { store ->
            assertEquals("a", store.activeId())
            assertEquals("dark", store.theme())
            assertEquals(185000L, store.cars().single().km!!)
            assertEquals(photoPath, store.cars().single().details.photoPath)
            val detail = store.maintenance.scheduleDetail("a", "oil")
            assertEquals("2024-12-29", detail.completedDate)
            assertNull(detail.completedKm)
            assertTrue(detail.entry.due.missingKm)
        }
        SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            assertEquals(10, db.version)
            db.rawQuery("PRAGMA integrity_check", null).use { assertTrue(it.moveToFirst()); assertEquals("ok", it.getString(0)) }
            db.rawQuery("PRAGMA foreign_key_check", null).use { assertEquals(0, it.count) }
            db.rawQuery("SELECT count(*) FROM maintenance_events", null).use { assertTrue(it.moveToFirst()); assertEquals(1, it.getInt(0)) }
        }
        assertTrue(flutterDb.exists())
        assertTrue(File(flutterDir, photoPath).exists())
    }

    @Test fun v5NativeUpgradePreservesExistingData() {
        createFixture()
        val target = context.getDatabasePath("carbuddy.sqlite")
        target.parentFile!!.mkdirs()
        flutterDb.copyTo(target)
        SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            context.assets.open("migration-v4-v5.sql").bufferedReader().useLines { lines ->
                lines.filter { it.isNotBlank() }.forEach { db.execSQL(it) }
            }
            db.version = 5
        }
        Store(context).use { store ->
            assertEquals("a", store.activeId())
            assertEquals(185000L, store.cars().single().km!!)
            assertTrue(store.fuel.history("a").isEmpty())
            assertEquals("2024-12-29", store.maintenance.scheduleDetail("a", "oil").completedDate)
        }
        SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            assertEquals(10, db.version)
            db.rawQuery("PRAGMA foreign_key_check", null).use { assertEquals(0, it.count) }
        }
    }

    @Test fun unsupportedVersionDoesNotResetExistingDatabase() {
        createFixture()
        val target = context.getDatabasePath("carbuddy.sqlite")
        target.parentFile!!.mkdirs()
        flutterDb.copyTo(target)
        SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.version = 3 }
        val helper = NativeDatabase(context)
        try {
            assertThrows(IllegalStateException::class.java) { helper.writableDatabase }
        } finally {
            helper.close()
        }
        SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            assertEquals(3, db.version)
            db.rawQuery("SELECT brand FROM vehicles WHERE id='a'", null).use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("Suzuki", c.getString(0))
            }
        }
    }
}

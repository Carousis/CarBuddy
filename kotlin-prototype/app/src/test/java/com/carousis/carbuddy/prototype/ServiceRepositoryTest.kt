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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ServiceRepositoryTest {
    private lateinit var context: Context
    private lateinit var helper: NativeDatabase
    private lateinit var db: SQLiteDatabase
    private lateinit var repo: ServiceRepository
    private val mixed = listOf(ServiceItem("Parts", ItemCategory.PART, 1500, 10001),
        ServiceItem("Labor", ItemCategory.LABOR, 1000, null),
        ServiceItem("Package", ItemCategory.COMBINED, 1000, 0))

    @Before fun setup() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        helper = NativeDatabase(context)
        db = helper.writableDatabase
        repo = ServiceRepository(db, { "2024-12-31" }, { 100 })
        db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','One',2004,1,1),('b','B','Two',2010,1,1)")
        db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('ra','a',100,'2024-12-01',1,1,1),('rb','b',100,'2024-12-01',1,1,1)")
    }

    @After fun teardown() { helper.close(); context.deleteDatabase("carbuddy.sqlite") }

    @Test fun mixedItemsAndUnknownPriceSurviveSaveAndEdit() {
        val id = repo.save("a", "2024-12-02", 120, "Shop", null, mixed)
        val first = repo.records("a").single()
        assertEquals(mixed, first.items)
        assertEquals(ServiceTotal(15002, true), serviceTotal(first.items))
        assertTrue(repo.records("b").isEmpty())
        assertThrows(IllegalStateException::class.java) {
            repo.save("b", "2024-12-02", 120, null, null, mixed, id)
        }
        repo.save("a", "2024-12-03", 130, null, "Corrected", emptyList(), id)
        val edited = repo.records("a").single()
        assertEquals(id, edited.id)
        assertEquals(130L, edited.km!!)
        assertEquals(ServiceTotal(0, true), serviceTotal(edited.items))
        assertEquals(listOf(100L, 130L), db.vehicleReadings("a").map { it.km }.sorted())
        assertEquals(0, db.rawQuery("PRAGMA foreign_key_check", null).use { it.count })
    }

    @Test fun invalidEditsRollbackAndSharedManualReadingsStay() {
        val id = repo.save("a", "2024-12-01", 100, null, null, mixed)
        val other = repo.save("a", "2024-12-01", 100, null, null, emptyList())
        assertEquals("ra", repo.records("a").first().readingId)
        val before = repo.records("a")
        assertThrows(IllegalArgumentException::class.java) {
            repo.save("a", "2024-12-03", null, null, null, mixed, id)
        }
        assertThrows(IllegalArgumentException::class.java) {
            repo.save("a", "2024-12-03", 90, null, null, mixed, id)
        }
        assertEquals(before, repo.records("a"))
        repo.save("a", "2024-12-03", 130, null, null, mixed, id)
        assertEquals("ra", repo.records("a").single { it.id == other }.readingId)
        assertTrue(db.vehicleReadings("a").any { it.id == "ra" })
        val maintenance = MaintenanceRepository(db, { "2024-12-31" }, { 100 })
        val schedule = maintenance.saveSchedule("a", MaintenancePlan("Oil", intervalKm = 1000))
        maintenance.saveCompletion("a", schedule, "2024-12-03", 130, null)
        val linked = repo.records("a").single { !it.editable }
        assertThrows(IllegalStateException::class.java) {
            repo.save("a", "2024-12-03", 130, null, null, mixed, linked.id)
        }
        repo.save("a", "2024-12-04", 140, null, null, mixed, id)
        assertEquals(130L, maintenance.completionHistory("a", schedule).single().km!!)
        assertTrue(db.vehicleReadings("a").any { it.id == linked.readingId })
    }
}

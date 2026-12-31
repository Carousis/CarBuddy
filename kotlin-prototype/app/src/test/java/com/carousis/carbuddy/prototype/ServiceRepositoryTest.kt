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
        val linked = repo.records("a").single { schedule in it.scheduleIds }
        assertTrue(linked.editable)
        // Quick Complete remains linked and editable through the richer form.
        repo.save("a", "2024-12-03", 130, null, null, mixed, linked.id)
        assertFalse(maintenance.completionHistory("a", schedule).single().correctable)
        repo.save("a", "2024-12-04", 140, null, null, mixed, id)
        assertEquals(130L, maintenance.completionHistory("a", schedule).single().km!!)
        assertTrue(db.vehicleReadings("a").any { it.id == linked.readingId })
    }

    @Test fun multiTaskEditPreservesEventIdsAndOnlyResetsChangedCycles() {
        val maintenance = MaintenanceRepository(db, { "2024-12-31" }, { 100 })
        val oil = maintenance.saveSchedule("a", MaintenancePlan("Oil", intervalKm = 100, initialKm = 0))
        val filter = maintenance.saveSchedule("a", MaintenancePlan("Filter", intervalKm = 200, initialKm = 0))
        val other = maintenance.saveSchedule("a", MaintenancePlan("Other", intervalKm = 300, initialKm = 0))
        assertEquals(DashboardStatus.DUE, repo.maintenanceOptions("a").first { it.schedule.id == oil }.status)
        val id = repo.save("a", "2024-12-02", 120, "Shop", null, mixed, scheduleIds = setOf(oil, filter))
        val saved = repo.records("a").single()
        assertEquals(setOf(oil, filter), saved.scheduleIds)
        val oilEvent = maintenance.completionHistory("a", oil).single()
        val filterEvent = maintenance.completionHistory("a", filter).single()
        assertEquals(id, oilEvent.serviceId)
        assertEquals(saved.readingId, oilEvent.readingId)
        assertEquals(saved.readingId, filterEvent.readingId)
        assertEquals(220L, maintenance.due("a", oil).dueKm!!)
        assertEquals(320L, maintenance.due("a", filter).dueKm!!)
        assertTrue(maintenance.completionHistory("a", other).isEmpty())
        assertEquals(300L, maintenance.due("a", other).dueKm!!)
        assertFalse(oilEvent.correctable)
        assertThrows(IllegalStateException::class.java) { maintenance.removeCompletion("a", oil, oilEvent.id) }
        for (event in listOf(oil to oilEvent, filter to filterEvent)) {
            db.execSQL("INSERT INTO maintenance_snoozes(schedule_id,baseline_event_id,snoozed_until) VALUES (?,?,1000)",
                arrayOf(event.first, event.second.id))
        }
        // Price/notes-only edits do not reset the unchanged cycle.
        repo.save("a", "2024-12-02", 120, "Shop", "Updated", mixed, id)
        assertEquals(oilEvent.id, maintenance.completionHistory("a", oil).single().id)
        assertEquals(2, count("maintenance_snoozes"))
        // Move the service and replace one selected task.
        repo.save("a", "2024-12-03", 130, "Shop", "Updated", mixed, id, setOf(oil, other))
        assertEquals(oilEvent.id, maintenance.completionHistory("a", oil).single().id)
        assertEquals(230L, maintenance.due("a", oil).dueKm!!)
        assertEquals(430L, maintenance.due("a", other).dueKm!!)
        assertEquals(200L, maintenance.due("a", filter).dueKm!!)
        assertTrue(maintenance.completionHistory("a", filter).isEmpty())
        assertEquals(0, count("maintenance_snoozes"))
        assertEquals(2, db.vehicleReadings("a").size)
        repo.save("a", "2024-12-03", 130, "Shop", null, mixed, id, emptySet())
        assertTrue(repo.records("a").single().scheduleIds.isEmpty())
        assertTrue(maintenance.completionHistory("a", oil).isEmpty())
        assertEquals(1, count("service_records"))
        assertEquals(mixed, repo.records("a").single().items)
    }

    @Test fun selectionRejectsDuplicatesDisabledForeignAndRollsBackMidWrite() {
        val maintenance = MaintenanceRepository(db, { "2024-12-31" }, { 100 })
        val oil = maintenance.saveSchedule("a", MaintenancePlan("Oil", intervalKm = 100))
        val filter = maintenance.saveSchedule("a", MaintenancePlan("Filter", intervalKm = 200))
        val foreign = maintenance.saveSchedule("b", MaintenancePlan("Foreign", intervalKm = 100))
        val disabled = maintenance.saveSchedule("a", MaintenancePlan("Disabled", intervalKm = 100, enabled = false))
        for (invalid in listOf(foreign, disabled)) {
            assertThrows(IllegalStateException::class.java) {
                repo.save("a", "2024-12-02", 120, null, null, mixed, scheduleIds = setOf(oil, invalid))
            }
        }
        assertEquals(0, count("service_records"))
        val quick = maintenance.saveCompletion("a", oil, "2024-12-02", 120, null)
        assertThrows(IllegalArgumentException::class.java) {
            repo.save("a", "2024-12-02", 120, null, null, mixed, scheduleIds = setOf(oil, filter))
        }
        assertEquals(1, count("maintenance_events"))
        val before = repo.records("a")
        // SQLite rejects the second task after the first write, forcing a full rollback.
        db.execSQL("CREATE TRIGGER reject_filter BEFORE INSERT ON maintenance_events WHEN NEW.schedule_id='$filter' BEGIN SELECT RAISE(ABORT,'synthetic failure'); END")
        assertThrows(android.database.sqlite.SQLiteException::class.java) {
            repo.save("a", "2024-12-03", 130, null, null, mixed, scheduleIds = linkedSetOf(oil, filter))
        }
        assertEquals(before, repo.records("a"))
        assertEquals(1, count("maintenance_events"))
        assertEquals(2, db.vehicleReadings("a").size)
        val id = before.single().id
        assertThrows(android.database.sqlite.SQLiteException::class.java) {
            repo.save("a", "2024-12-04", 140, "Shop", null, mixed, id, setOf(oil, filter))
        }
        assertEquals(before, repo.records("a"))
        assertEquals(quick, maintenance.completionHistory("a", oil).single().id)
        assertEquals(2, db.vehicleReadings("a").size)
        db.execSQL("DROP TRIGGER reject_filter")
        maintenance.setScheduleEnabled("a", oil, false)
        repo.save("a", "2024-12-02", 120, null, "Correction", mixed, id, setOf(oil))
        assertEquals(setOf(oil), repo.records("a").single().scheduleIds)
    }

    @Test fun historyIsScopedOrderedAndPagedAndProtectedItemsRemainReadable() {
        val oldest = repo.save("a", "2024-12-01", 100, null, null, emptyList())
        val middle = repo.save("a", "2024-12-02", 120, "Shop", null, mixed)
        val newest = repo.save("a", "2024-12-03", 130, null, null, mixed)
        repo.save("b", "2024-12-03", 200, null, null, emptyList())
        assertEquals(listOf(newest, middle), repo.history("a", 0, 2).map { it.id })
        assertEquals(listOf(oldest), repo.history("a", 2, 2).map { it.id })
        assertNull(repo.record("b", newest))
        db.execSQL("INSERT INTO service_items(id,service_record_id,name,category,unit_price,brand) VALUES ('legacy',?,'Legacy','other',0,'Original')", arrayOf(oldest))
        val protected = repo.record("a", oldest)!!
        assertFalse(protected.editable)
        assertEquals(ItemCategory.OTHER, protected.items.single().category)
        assertEquals(ServiceTotal(0, false), serviceTotal(protected.items))
        assertThrows(IllegalStateException::class.java) { repo.delete("a", oldest) }
        assertThrows(IllegalStateException::class.java) {
            repo.save("a", "2024-12-01", 100, null, null, emptyList(), oldest)
        }
        assertEquals(1, count("service_items") - mixed.size * 2)
        db.execSQL("UPDATE vehicles SET archived_at=1 WHERE id='a'")
        assertEquals(3, repo.history("a", 0, 20).size)
        assertThrows(IllegalStateException::class.java) { repo.delete("a", newest) }
    }

    @Test fun deleteRecalculatesLinkedCyclesAndKeepsSharedAndManualReadings() {
        val maintenance = MaintenanceRepository(db, { "2024-12-31" }, { 100 })
        val oil = maintenance.saveSchedule("a", MaintenancePlan("Oil", intervalKm = 100, initialKm = 0))
        val filter = maintenance.saveSchedule("a", MaintenancePlan("Filter", intervalKm = 200, initialKm = 0))
        val older = maintenance.saveCompletion("a", oil, "2024-12-01", 100, null)
        val record = repo.save("a", "2024-12-02", 120, null, null, mixed, scheduleIds = setOf(oil, filter))
        val shared = repo.save("a", "2024-12-02", 120, null, null, emptyList())
        val latest = maintenance.completionHistory("a", oil).first()
        db.execSQL("INSERT INTO maintenance_snoozes(schedule_id,baseline_event_id,snoozed_until) VALUES (?,?,1000)",
            arrayOf(oil, latest.id))
        assertThrows(IllegalStateException::class.java) { repo.delete("b", record) }
        repo.delete("a", record)
        assertNull(repo.record("a", record))
        assertEquals(older, maintenance.completionHistory("a", oil).single().id)
        assertEquals(200L, maintenance.due("a", oil).dueKm!!)
        assertEquals(200L, maintenance.due("a", filter).dueKm!!)
        assertTrue(maintenance.completionHistory("a", filter).isEmpty())
        assertEquals(0, count("service_items"))
        assertEquals(0, count("maintenance_snoozes"))
        assertEquals(2, db.vehicleReadings("a").size)
        assertEquals(latest.readingId, repo.record("a", shared)!!.readingId)
        // Removing the last reference would delete the service-only reading. Force failure there.
        db.execSQL("CREATE TRIGGER reject_reading_delete BEFORE DELETE ON odometer_readings WHEN OLD.id='${latest.readingId}' BEGIN SELECT RAISE(ABORT,'synthetic failure'); END")
        assertThrows(android.database.sqlite.SQLiteException::class.java) { repo.delete("a", shared) }
        assertNotNull(repo.record("a", shared))
        assertEquals(2, db.vehicleReadings("a").size)
        db.execSQL("DROP TRIGGER reject_reading_delete")
        repo.delete("a", shared)
        assertEquals(listOf("ra"), db.vehicleReadings("a").map { it.id })
        assertEquals(1, count("maintenance_events"))
        assertEquals(0, db.rawQuery("PRAGMA foreign_key_check", null).use { it.count })
    }

    private fun count(table: String): Int = db.rawQuery("SELECT count(*) FROM $table", null).use {
        it.moveToFirst(); it.getInt(0)
    }
}

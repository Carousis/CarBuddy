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
class MaintenanceRepositoryTest {
    private lateinit var context: Context
    private lateinit var helper: NativeDatabase
    private lateinit var db: SQLiteDatabase
    private lateinit var repo: MaintenanceRepository
    private val plan = MaintenancePlan("Oil", 5000, 6, "month", "2024-10-01", 180000, 500)

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        helper = NativeDatabase(context)
        db = helper.writableDatabase
        repo = MaintenanceRepository(db, { "2024-12-30" }, { 100 })
        db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','One',2004,1,1),('b','B','Two',2010,1,1)")
        db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('ra','a',185000,'2024-12-30',1,1,1),('rb','b',1000,'2024-12-30',1,1,1)")
    }

    @After fun tearDown() { helper.close(); context.deleteDatabase("carbuddy.sqlite") }

    @Test fun snoozeNeverChangesDueAndIsBoundToCurrentCycle() {
        var clock = 100L
        var changes = 0
        val reminders = MaintenanceRepository(db, { "2024-12-30" }, { clock }) { changes++ }
        val id = reminders.saveSchedule("a", plan)
        val initial = reminders.scheduleDetail("a", id)
        val cycle = reminderCycle(initial)
        reminders.snooze("a", id, cycle, 1000L)
        assertEquals(1000L, reminders.scheduleDetail("a", id).snoozedUntil!!)
        assertEquals(initial.entry.due, reminders.due("a", id))
        assertEquals(initial.entry.status, reminders.dashboard("a").entries.single().status)
        assertEquals(1000L, reminders.dashboard("a").entries.single().snoozedUntil!!)
        assertThrows(IllegalStateException::class.java) { reminders.snooze("b", id, cycle, 1200L) }
        assertThrows(IllegalArgumentException::class.java) { reminders.snooze("a", id, cycle, clock) }
        assertEquals(2, changes)
        clock = 1000L
        assertNull(reminders.scheduleDetail("a", id).snoozedUntil)
        reminders.snooze("a", id, cycle, 2000L)
        reminders.cancelSnooze("a", id, cycle)
        assertNull(reminders.scheduleDetail("a", id).snoozedUntil)

        reminders.snooze("a", id, cycle, 2000L)
        reminders.saveCompletion("a", id, "2024-12-30", 185000, null)
        val completed = reminders.scheduleDetail("a", id)
        assertNotNull(completed.completionId)
        assertNull(completed.snoozedUntil)
        assertThrows(IllegalStateException::class.java) { reminders.snooze("a", id, cycle, 2000L) }
        reminders.snooze("a", id, reminderCycle(completed), 2000L)
        reminders.setScheduleEnabled("a", id, false)
        assertNull(reminders.scheduleDetail("a", id).snoozedUntil)
        assertThrows(IllegalStateException::class.java) {
            reminders.snooze("a", id, reminderCycle(completed), 2000L)
        }
    }

    @Test fun templateIdentityAndIndependentCopies() {
        assertEquals(10, repo.templates().size)
        val template = repo.scheduleTemplates("a").first()
        val copy = MaintenancePlan("My task", intervalKm = 4000)
        val id = repo.saveSchedule("a", copy, templateId = template.id)
        assertEquals(MaintenanceStatus.NOT_SCHEDULED, repo.due("a", id).status)
        assertTrue(repo.scheduleTemplates("a").first { it.id == template.id }.added)
        assertFalse(repo.scheduleTemplates("b").first { it.id == template.id }.added)
        assertThrows(IllegalStateException::class.java) { repo.saveSchedule("a", copy, templateId = template.id) }
        repo.setScheduleEnabled("a", id, false)
        assertThrows(IllegalStateException::class.java) { repo.saveSchedule("a", copy, templateId = template.id) }
        repo.saveSchedule("b", copy, templateId = template.id)
        repo.saveSchedule("a", copy); repo.saveSchedule("a", copy)
        assertEquals(2, repo.schedules("a").count { it.templateId == null })
        repo.saveTemplate(MaintenancePlan("Changed", intervalKm = 9000), template.id)
        assertEquals(4000L, repo.schedules("b").single().plan.intervalKm!!)
        assertThrows(IllegalStateException::class.java) { repo.saveSchedule("a", copy, templateId = "missing") }
        helper.close()
        helper = NativeDatabase(context); db = helper.writableDatabase
        assertEquals(9000L, MaintenanceRepository(db).templates().first { it.id == template.id }.plan.intervalKm!!)
        assertEquals(10, MaintenanceRepository(db).templates().size)
    }

    @Test fun explicitCarOwnershipAndArchivedProtection() {
        val id = repo.saveSchedule("a", plan)
        assertTrue(repo.schedules("b").isEmpty())
        assertEquals(MaintenanceStatus.DUE, repo.due("a", id).status)
        assertThrows(IllegalStateException::class.java) { repo.saveSchedule("b", plan, id = id) }
        assertThrows(IllegalStateException::class.java) { repo.due("b", id) }
        assertThrows(IllegalStateException::class.java) { repo.setScheduleEnabled("b", id, false) }
        db.execSQL("UPDATE vehicles SET archived_at=1 WHERE id='a'")
        assertEquals(MaintenanceStatus.NOT_SCHEDULED, repo.due("a", id).status)
        assertEquals(DashboardStatus.DISABLED, repo.scheduleDetail("a", id).entry.status)
        assertThrows(IllegalStateException::class.java) { repo.saveSchedule("a", plan) }
        assertThrows(IllegalStateException::class.java) { repo.setScheduleEnabled("a", id, false) }
    }

    @Test fun latestCompletionInvalidatesOldOverrideAndPreservesHistory() {
        val template = repo.templates().first()
        val id = repo.saveSchedule("a", plan, templateId = template.id)
        db.execSQL("INSERT INTO maintenance_adjustments(schedule_id,original_due_date,original_due_km,adjusted_due_km,created_at) VALUES (?,'2025-04-01',185000,186000,1)", arrayOf(id))
        assertEquals(186000L, repo.due("a", id).dueKm!!)
        db.execSQL("INSERT INTO maintenance_events(id,schedule_id,completed_date,created_at,updated_at) VALUES ('latest',?,'2024-12-20',1,1),('older',?,'2024-11-20',2,2)", arrayOf(id,id))
        val detail = repo.scheduleDetail("a", id)
        assertEquals("2024-12-20", detail.baselineDate)
        assertNull(detail.baselineKm)
        assertEquals("2025-06-20", detail.entry.due.dueDate)
        assertTrue(detail.entry.due.missingKm)
        assertNull(detail.entry.due.dueKm)
        repo.setScheduleEnabled("a", id, false)
        assertEquals(DashboardStatus.DISABLED, repo.scheduleDetail("a", id).entry.status)
        repo.saveSchedule("a", plan.copy(name = "Edited", intervalValue = 3, enabled = false), id = id)
        assertEquals(template.id, repo.schedules("a").single().templateId)
        assertEquals(180000L, repo.schedules("a").single().plan.initialKm!!)
        repo.setScheduleEnabled("a", id, true)
        assertEquals("2025-03-20", repo.due("a", id).dueDate)
        db.rawQuery("SELECT count(*) FROM maintenance_events", null).use { assertTrue(it.moveToFirst()); assertEquals(2, it.getInt(0)) }
    }

    @Test fun intervalOrEnableEditClearsCycleButNameAndWarningsDoNot() {
        val id = repo.saveSchedule("a", plan)
        db.execSQL("INSERT INTO maintenance_adjustments(schedule_id,original_due_date,original_due_km,adjusted_due_km,created_at) VALUES (?,'2025-04-01',185000,186000,1)", arrayOf(id))
        db.execSQL("INSERT INTO maintenance_snoozes(schedule_id,snoozed_until) VALUES (?,1000)", arrayOf(id))
        repo.saveSchedule("a", plan.copy(name = "Renamed", warningKm = 1000), id = id)
        assertEquals(186000L, repo.due("a", id).dueKm!!)
        repo.saveSchedule("a", plan.copy(intervalKm = 10000), id = id)
        assertEquals(190000L, repo.due("a", id).dueKm!!)
        for (table in listOf("maintenance_adjustments", "maintenance_snoozes")) {
            db.rawQuery("SELECT count(*) FROM $table", null).use { assertTrue(it.moveToFirst()); assertEquals(0, it.getInt(0)) }
        }
    }

    @Test fun completionMileageMustBelongToSameCarAndDate() {
        val id = repo.saveSchedule("a", plan)
        db.execSQL("INSERT INTO maintenance_events(id,schedule_id,completed_date,odometer_reading_id,created_at,updated_at) VALUES ('event',?,'2024-12-30','rb',1,1)", arrayOf(id))
        assertThrows(IllegalStateException::class.java) { repo.due("a", id) }
        db.execSQL("UPDATE maintenance_events SET odometer_reading_id='ra',completed_date='2024-12-29' WHERE id='event'")
        assertThrows(IllegalStateException::class.java) { repo.due("a", id) }
        db.execSQL("UPDATE maintenance_events SET completed_date='2024-12-30' WHERE id='event'")
        assertEquals(190000L, repo.due("a", id).dueKm!!)
    }

    @Test fun dashboardRefreshAndThemeDoNotLeakAcrossCars() {
        val id = repo.saveSchedule("a", plan)
        db.execSQL("UPDATE odometer_readings SET reading_km=185001 WHERE id='ra'")
        assertEquals(DashboardStatus.OVERDUE, repo.dashboard("a").entries.single().status)
        assertEquals(1000L, repo.dashboard("b").currentKm!!)
        assertTrue(repo.dashboard("b").entries.isEmpty())
        repo.setScheduleEnabled("a", id, false)
        assertEquals(DashboardStatus.DISABLED, repo.dashboard("a").entries.single().status)
        Store(context).use { store ->
            store.selectCar("a")
            store.setTheme("dark")
            store.editCar("a", store.cars().first { it.id == "a" }.details.copy(photoPath = "vehicle_photos/abcdef.png"))
        }
        Store(context).use { store ->
            assertEquals("a", store.activeId()); assertEquals("dark", store.theme())
            assertEquals("vehicle_photos/abcdef.png", store.cars().first { it.id == "a" }.details.photoPath)
            assertNull(store.cars().first { it.id == "b" }.details.photoPath)
            store.selectCar("b"); assertEquals("dark", store.theme())
        }
        assertFalse(validPhotoPath("../x.png"))
    }

    @Test fun reviewMatchesSavedScheduleWithoutCreatingReadingsOrEvents() {
        val draft = MaintenancePlan("Oil", intervalKm = 5000, intervalValue = 1, intervalUnit = "month")
            .withTrackingBasis(false, true, "2024-12-30", 185000, null, null)
        val preview = previewSchedule(draft, "2024-12-30", 185000, null)
        val id = repo.saveSchedule("a", draft)
        assertEquals(preview, repo.due("a", id))
        val detail = repo.scheduleDetail("a", id)
        val edit = draft.copy(name = "Updated").withTrackingBasis(true, false, "2024-12-30", 185000, "2024-11-30", 180000)
        val editedPreview = previewSchedule(edit, "2024-12-30", 185000, detail)
        repo.saveSchedule("a", edit, id = id)
        assertEquals(editedPreview, repo.due("a", id))
        assertEquals(DashboardStatus.DUE, repo.dashboard("a").entries.single().status)
        for ((table, count) in listOf("odometer_readings" to 2, "maintenance_events" to 0, "service_records" to 0)) {
            db.rawQuery("SELECT count(*) FROM $table", null).use {
                assertTrue(it.moveToFirst())
                assertEquals(count, it.getInt(0))
            }
        }
    }

    private fun count(table: String): Int = db.rawQuery("SELECT count(*) FROM $table", null).use {
        it.moveToFirst(); it.getInt(0)
    }

    @Test fun quickCompleteRequiresMileageAndReusesReading() {
        val schedule = repo.saveSchedule("a", plan)
        val other = repo.saveSchedule("a", plan.copy(name = "Other"))
        db.execSQL("INSERT INTO maintenance_adjustments(schedule_id,original_due_date,original_due_km,adjusted_due_km,created_at) VALUES (?,'2025-04-01',185000,186000,1)", arrayOf(schedule))
        assertThrows(IllegalArgumentException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-30", null, null)
        }
        assertEquals(0, count("maintenance_events"))
        assertEquals(0, count("service_records"))
        assertEquals(2, count("odometer_readings"))
        assertEquals(186000L, repo.due("a", schedule).dueKm!!)
        val first = repo.saveCompletion("a", schedule, "2024-12-30", 185000, "Oil")
        assertEquals(0, count("maintenance_adjustments"))
        assertEquals("ra", repo.completionHistory("a", schedule).single().readingId)
        assertEquals(190000L, repo.due("a", schedule).dueKm!!)
        assertEquals("2025-06-30", repo.due("a", schedule).dueDate)
        assertEquals(185000L, repo.due("a", other).dueKm!!)
        assertEquals(2, count("odometer_readings"))
        assertEquals(1, count("service_records"))
        assertEquals(0, count("service_items"))
        db.rawQuery("SELECT s.odometer_reading_id FROM service_records s JOIN maintenance_events e ON e.service_record_id=s.id WHERE s.odometer_reading_id=e.odometer_reading_id", null).use {
            assertTrue(it.moveToFirst()); assertEquals("ra", it.getString(0))
        }
        assertThrows(IllegalArgumentException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-30", 185000, null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-30", null, "Unknown", first)
        }
        assertEquals(190000L, repo.due("a", schedule).dueKm!!)
        assertEquals("ra", repo.completionHistory("a", schedule).single().readingId)
        assertEquals("2025-06-30", repo.due("a", schedule).dueDate)
        assertEquals(2, count("odometer_readings"))
        repo.removeCompletion("a", schedule, first)
        assertEquals(185000L, repo.due("a", schedule).dueKm!!)
        assertEquals(2, count("odometer_readings"))
        assertEquals(0, count("service_records"))
    }

    @Test fun legacyCompletionWithUnknownMileageRemainsReadableAndCanBeCorrected() {
        val schedule = repo.saveSchedule("a", plan)
        // A simple completion saved by .00 before mileage was required.
        db.execSQL("INSERT INTO service_records(id,vehicle_id,service_date,created_at,updated_at) VALUES ('old-service','a','2024-12-30',1,1)")
        db.execSQL("INSERT INTO maintenance_events(id,schedule_id,service_record_id,completed_date,created_at,updated_at) VALUES ('old-event',?,'old-service','2024-12-30',1,1)", arrayOf(schedule))
        assertNull(repo.completionHistory("a", schedule).single().km)
        assertTrue(repo.due("a", schedule).missingKm)
        repo.saveCompletion("a", schedule, "2024-12-30", 185000, null, "old-event")
        assertEquals("old-service", repo.completionHistory("a", schedule).single().serviceId)
        assertEquals("ra", repo.completionHistory("a", schedule).single().readingId)
        assertEquals(190000L, repo.due("a", schedule).dueKm!!)
        assertEquals(2, count("odometer_readings"))
    }

    @Test fun correctionPreservesSharedAndManualReadingsAndRecalculatesLatestCycle() {
        val schedule = repo.saveSchedule("a", plan)
        val other = repo.saveSchedule("a", plan.copy(name = "Other"))
        val older = repo.saveCompletion("a", schedule, "2024-11-30", 181000, null)
        val latest = repo.saveCompletion("a", schedule, "2024-12-30", 185100, null)
        val shared = repo.saveCompletion("a", other, "2024-12-30", 185100, null)
        val latestRow = repo.completionHistory("a", schedule).first()
        val oldReading = latestRow.readingId
        assertEquals(oldReading, repo.completionHistory("a", other).single().readingId)
        db.execSQL("INSERT INTO maintenance_adjustments(schedule_id,baseline_event_id,original_due_date,original_due_km,adjusted_due_km,created_at) VALUES (?,?,'2025-06-30',190100,191100,1)", arrayOf(schedule, latest))
        db.execSQL("INSERT INTO maintenance_snoozes(schedule_id,baseline_event_id,snoozed_until) VALUES (?,?,1000)", arrayOf(schedule, latest))
        val backdated = repo.saveCompletion("a", schedule, "2024-10-30", 180000, "Older historical")
        assertEquals(latest, repo.completionHistory("a", schedule).first().id)
        assertEquals(191100L, repo.due("a", schedule).dueKm!!)
        repo.removeCompletion("a", schedule, backdated)
        repo.saveCompletion("a", schedule, "2024-11-30", 182000, "Corrected older", older)
        assertEquals(191100L, repo.due("a", schedule).dueKm!!)
        assertEquals(1, count("maintenance_snoozes"))
        assertEquals(4, count("odometer_readings"))
        repo.saveCompletion("a", schedule, "2024-12-30", 185200, "Corrected latest", latest)
        assertEquals(latestRow.serviceId, repo.completionHistory("a", schedule).first().serviceId)
        assertEquals(190200L, repo.due("a", schedule).dueKm!!)
        assertEquals(190100L, repo.due("a", other).dueKm!!)
        assertEquals(0, count("maintenance_adjustments"))
        assertEquals(0, count("maintenance_snoozes"))
        assertEquals(5, count("odometer_readings"))
        repo.removeCompletion("a", schedule, latest)
        assertEquals(187000L, repo.due("a", schedule).dueKm!!)
        assertEquals(185100L, repo.dashboard("a").currentKm!!)
        repo.removeCompletion("a", other, shared)
        assertEquals(185000L, repo.dashboard("a").currentKm!!)
        assertEquals(3, count("odometer_readings"))
        assertEquals(1, count("service_records"))
    }

    @Test fun quickCompleteRejectsInvalidOrComplexRecordsAndRollsBackAllWrites() {
        val schedule = repo.saveSchedule("a", plan)
        assertThrows(IllegalStateException::class.java) {
            repo.saveCompletion("b", schedule, "2024-12-30", 1000, null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-31", 185100, null)
        }
        // An earlier date cannot exceed a later observation. A lower same-day
        // completion is valid historical input (covered by HistoricalRecordTest).
        assertThrows(IllegalArgumentException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-29", 185001, null)
        }
        db.execSQL("CREATE TRIGGER fail_event BEFORE INSERT ON maintenance_events BEGIN SELECT RAISE(ABORT, 'test failure'); END")
        assertThrows(android.database.sqlite.SQLiteException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-30", 185100, null)
        }
        assertEquals(2, count("odometer_readings"))
        assertEquals(0, count("service_records"))
        db.execSQL("DROP TRIGGER fail_event")
        val id = repo.saveCompletion("a", schedule, "2024-12-30", 185100, null)
        // Failed correction must restore both links and the old reading.
        assertThrows(IllegalArgumentException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-30", 184000, null, id)
        }
        val history = repo.completionHistory("a", schedule).single()
        assertEquals(185100L, history.km!!)
        assertEquals(190100L, repo.due("a", schedule).dueKm!!)
        db.execSQL("INSERT INTO service_items(id,service_record_id,name,category,unit_price) VALUES ('item',?,'Oil','parts',10000)", arrayOf(history.serviceId))
        assertFalse(repo.completionHistory("a", schedule).single().correctable)
        assertThrows(IllegalStateException::class.java) { repo.removeCompletion("a", schedule, id) }
        repo.setScheduleEnabled("a", schedule, false)
        assertThrows(IllegalStateException::class.java) {
            repo.saveCompletion("a", schedule, "2024-12-30", 185100, null)
        }
        db.execSQL("UPDATE vehicles SET archived_at=1 WHERE id='a'")
        assertThrows(IllegalStateException::class.java) { repo.removeCompletion("a", schedule, id) }
        assertEquals(1, count("service_records"))
        assertEquals(1, count("maintenance_events"))
        assertEquals(1, count("service_items"))
    }

}

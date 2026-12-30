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

}

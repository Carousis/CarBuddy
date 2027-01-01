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
class FuelRepositoryTest {
    private lateinit var context: Context
    private lateinit var helper: NativeDatabase
    private lateinit var db: SQLiteDatabase
    private lateinit var repo: FuelRepository
    private var changes = 0

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        helper = NativeDatabase(context)
        db = helper.writableDatabase
        repo = FuelRepository(db, { "2024-12-31" }, { 100 }, { changes++ })
        db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','One',2004,1,1),('b','B','Two',2010,1,1)")
        db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('ra','a',100,'2024-12-01',1,1,1),('rb','b',100,'2024-12-01',1,1,1)")
    }

    @After fun tearDown() { helper.close(); context.deleteDatabase("carbuddy.sqlite") }

    @Test fun priceAndVolumeValidation() {
        assertEquals(20000L, parseQuantity("20"))
        assertEquals(125L, parseQuantity("0.125"))
        assertEquals(10000L, fuelPricePerLiter(20000, 200000))
        assertEquals(333L, fuelPricePerLiter(3000, 1000))
        assertEquals(0L, fuelPricePerLiter(1000, 0))
        assertThrows(IllegalArgumentException::class.java) { parseQuantity("0.0001") }
        assertThrows(IllegalArgumentException::class.java) { fuelPricePerLiter(0, 1000) }
        assertThrows(IllegalArgumentException::class.java) { fuelPricePerLiter(1000, -1) }
    }

    @Test fun crudReusesAndRecalculatesReadingsAndNotifiesAfterCommit() {
        val id = repo.save("a", "2024-12-03", 150, "Pertalite", 20000, 200000, "Test")
        assertEquals(1, changes)
        assertEquals("fuel", db.vehicleReadings("a").first().source)
        val older = repo.save("a", "2024-12-02", 120, "Pertalite", 5000, 50000, null)
        assertEquals(150L, db.vehicleReadings("a").first().km)
        assertEquals(listOf(id, older), repo.history("a").map { it.id })
        assertEquals(older, repo.history("a", 1, 1).single().id)
        assertTrue(repo.history("b").isEmpty())
        val first = repo.record("a", id)!!
        repo.save("a", "2024-12-03", 150, "Custom", 21000, 210000, null, id)
        assertEquals(first.readingId, repo.record("a", id)!!.readingId)
        repo.save("a", "2024-12-04", 160, "Custom", 21000, 210000, null, id)
        assertEquals(listOf(160L, 120L, 100L), db.vehicleReadings("a").map { it.km })
        repo.delete("a", id)
        assertEquals(120L, db.vehicleReadings("a").first().km)
        assertEquals(5, changes)
        assertEquals(0, db.rawQuery("PRAGMA foreign_key_check", null).use { it.count })
    }

    @Test fun statisticsUseSamePeriodAsHistoryAndSourceEdits() {
        repo.save("a", "2024-12-02", 200, "Gas", 20000, 180000, null, filledFull = true)
        val second = repo.save("a", "2024-12-03", 400, "Gas", 20000, 200000, null, filledFull = true)
        repo.save("b", "2024-12-03", 200, "Gas", 1000, 1000, null)
        val range = "2024-12-02" to "2024-12-03"
        assertEquals(2, repo.history("a", range = range).size)
        assertEquals("10.00", repo.statistics("a", range).estimatedKmPerLiter.toString())
        repo.save("a", "2024-12-03", 400, "Gas", 25000, 250000, null, second, filledFull = true)
        assertEquals("8.00", repo.statistics("a", range).estimatedKmPerLiter.toString())
        repo.delete("a", second)
        assertNull(repo.statistics("a", range).estimatedKmPerLiter)
        assertEquals("180000", repo.statistics("a", range).cost.toString())
        assertEquals(0, repo.statistics("a", "2024-11-01" to "2024-11-30").count)
    }

    @Test fun resetPersistsAndExcludesOldOrBackdatedRowsWithoutChangingHistory() {
        val prefs = context.getSharedPreferences("fuel_estimation", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        fun repository() = FuelRepository(db, { "2024-12-31" }, { 100 }, { changes++ }, prefs)
        val repo = repository()
        val old = repo.save("a", "2024-12-30", 200, "Gas", 20000, 200000, null, filledFull = true)
        repo.save("a", "2024-12-31", 400, "Gas", 20000, 200000, null, filledFull = true)
        repo.save("b", "2024-12-30", 200, "Gas", 20000, 200000, null, filledFull = true)
        repo.save("b", "2024-12-31", 400, "Gas", 20000, 200000, null, filledFull = true)
        val range = "2024-12-01" to "2024-12-31"
        val before = repo.history("a", range = range)
        repo.resetEstimation("a")
        val reopened = repository()
        assertNull(reopened.currentEstimate("a").kmPerLiter)
        assertEquals("10.00", reopened.currentEstimate("b").kmPerLiter.toString())
        assertEquals(before, reopened.history("a", range = range))
        assertEquals("400000", reopened.statistics("a", range).cost.toString())
        reopened.save("a", "2024-12-30", 200, "Gas", 20000, 200000, "Edited", old)
        reopened.save("a", "2024-12-30", 250, "Gas", 5000, 50000, null)
        reopened.save("a", "2024-12-31", 500, "Gas", 10000, 100000, null, filledFull = true)
        assertNull(reopened.currentEstimate("a").kmPerLiter)
        reopened.save("a", "2024-12-31", 700, "Gas", 20000, 200000, null, filledFull = true)
        assertEquals("10.00", reopened.currentEstimate("a").kmPerLiter.toString())
        assertEquals(reopened.currentEstimate("a"), reopened.statistics("a", range).estimate)
        assertEquals("750000", reopened.statistics("a", range).cost.toString())
        assertEquals(5, reopened.history("a", range = range).size)
        prefs.edit().clear().commit()
    }

    @Test fun failedCorrectionAndInsertRollbackWithoutCallback() {
        val id = repo.save("a", "2024-12-03", 150, "Gas", 10000, 100000, null)
        val before = repo.record("a", id)
        val readings = db.vehicleReadings("a")
        assertThrows(IllegalArgumentException::class.java) {
            repo.save("a", "2024-12-03", 90, "Gas", 10000, 100000, null, id)
        }
        db.execSQL("CREATE TRIGGER reject_fuel BEFORE INSERT ON fuel_records BEGIN SELECT RAISE(ABORT,'test failure'); END")
        assertThrows(Exception::class.java) {
            repo.save("a", "2024-12-04", 160, "Gas", 10000, 100000, null, id)
        }
        assertEquals(before, repo.record("a", id))
        assertEquals(readings, db.vehicleReadings("a"))
        assertEquals(1, changes)
        assertThrows(IllegalArgumentException::class.java) {
            repo.save("a", "2024-12-03", null, "Gas", 10000, 100000, null)
        }
        assertThrows(IllegalStateException::class.java) { repo.delete("b", id) }
    }

    @Test fun manualAndSharedServiceAndFuelReadingsArePreservedUntilUnused() {
        val manual = repo.save("a", "2024-12-01", 100, "Gas", 1000, 10000, null)
        assertEquals("ra", repo.record("a", manual)!!.readingId)
        repo.delete("a", manual)
        assertEquals("ra", db.vehicleReadings("a").single().id)
        val services = ServiceRepository(db, { "2024-12-31" }, { 100 })
        val service = services.save("a", "2024-12-02", 110, null, null, emptyList())
        val shared = repo.save("a", "2024-12-02", 110, "Gas", 1000, 10000, null)
        val another = repo.save("a", "2024-12-02", 110, "Gas", 1000, 10000, null)
        assertEquals(services.record("a", service)!!.readingId, repo.record("a", shared)!!.readingId)
        services.delete("a", service)
        repo.delete("a", shared)
        assertEquals(110L, db.vehicleReadings("a").first().km)
        repo.delete("a", another)
        assertEquals("ra", db.vehicleReadings("a").single().id)
        val fuelFirst = repo.save("a", "2024-12-03", 120, "Gas", 1000, 10000, null)
        val serviceLast = services.save("a", "2024-12-03", 120, null, null, emptyList())
        repo.delete("a", fuelFirst)
        assertEquals(120L, db.vehicleReadings("a").first().km)
        services.delete("a", serviceLast)
        assertEquals("ra", db.vehicleReadings("a").single().id)
    }

    @Test fun fuelMileageChangesReminderEligibilityAfterCommit() {
        helper.close()
        Store(context).use { store ->
            val schedule = store.maintenance.saveSchedule("a", MaintenancePlan("Oil", intervalKm = 100, initialKm = 100))
            val settings = ReminderSettings(enabled = true, upcoming = false, odometer = false)
            assertTrue(store.reminderCandidates("2024-12-31", settings, false).isEmpty())
            val id = store.fuel.save("a", "2024-12-02", 200, "Gas", 20000, 200000, null, filledFull = true)
            assertEquals(schedule, store.reminderCandidates("2024-12-31", settings, false).single().scheduleId)
            store.fuel.delete("a", id)
            assertTrue(store.reminderCandidates("2024-12-31", settings, false).isEmpty())
        }
    }

    @Test fun archivedCarReadOnlyAndManualReadingLinkGuard() {
        helper.close()
        Store(context).use { store ->
            val id = store.fuel.save("a", "2024-12-01", 100, "Gas", 1000, 10000, null)
            assertThrows(IllegalArgumentException::class.java) { store.editReading("a", "ra", 101, "2024-12-01", null) }
            store.addReading("a", 110, "2024-12-02", null)
            assertThrows(IllegalArgumentException::class.java) { store.deleteReading("a", "ra") }
            store.archiveCar("a")
            assertEquals(id, store.fuel.history("a").single().id)
            assertThrows(IllegalStateException::class.java) { store.fuel.delete("a", id) }
        }
    }
}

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

/** Test-only specification. Historical dates and clocks are fixed; each case starts fresh. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class HistoricalRecordTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val prefs get() = context.getSharedPreferences("fuel_estimation", Context.MODE_PRIVATE)
    private lateinit var helper: NativeDatabase
    private lateinit var db: SQLiteDatabase
    private lateinit var service: ServiceRepository
    private lateinit var fuel: FuelRepository
    private lateinit var maintenance: MaintenanceRepository
    private lateinit var expenses: ExpenseReport
    private lateinit var car: String
    private lateinit var oil: String
    private lateinit var filter: String
    private lateinit var firstService: String
    private lateinit var partial: String
    private var asOf = "2024-12-31"
    private var clock = 100L
    private val month = "2024-12-01" to "2024-12-31"
    private fun day(n: Int) = "2024-12-" + n.toString().padStart(2, '0')
    private fun open() {
        helper = NativeDatabase(context)
        db = helper.writableDatabase
        service = ServiceRepository(db, { asOf }, { ++clock })
        fuel = FuelRepository(db, { asOf }, { ++clock }, resetPreferences = prefs)
        maintenance = MaintenanceRepository(db, { asOf }, { ++clock })
        expenses = ExpenseReport(db)
    }
    @Before fun setup() {
        context.deleteDatabase("carbuddy.sqlite")
        prefs.edit().clear().commit()
        Store(context).use {
            it.addCar(VehicleDetails("Suzuki", "Aerio", 2004, fuelTankCapacityMl = 45000), 179000, "2024-11-25")
            car = it.activeId()!!
        }
        open()
        oil = maintenance.saveSchedule(car, MaintenancePlan("Oil", 5000, 6, "month"))
        filter = maintenance.saveSchedule(car, MaintenancePlan("Filter", 10000))
        firstService = svc(day(1), 180000, setOf(oil))
        fill(day(10), 184000, 20, true)
        partial = fill(day(15), 184150, 10)
        fill(day(25), 185200, 35, true)
        manual(day(31), 185500)
    }
    @After fun cleanup() {
        if (::helper.isInitialized) helper.close()
        context.deleteDatabase("carbuddy.sqlite")
        prefs.edit().clear().commit()
    }
    private fun manual(date: String, km: Long) = Store(context).use { it.addReading(car, km, date, null) }
    private fun svc(date: String, km: Long, tasks: Set<String> = emptySet(), cost: Long = 100000, id: String? = null) =
        service.save(car, date, km, null, null, listOf(ServiceItem("Labor", ItemCategory.LABOR, 1000, cost)), id, tasks)
    private fun fill(date: String, km: Long, liters: Long, full: Boolean = false, id: String? = null) =
        fuel.save(car, date, km, "Gas", liters * 1000, liters * 10000, null, id, filledFull = full)
    private fun complete(date: String, km: Long, task: String = oil, id: String? = null) =
        maintenance.saveCompletion(car, task, date, km, null, id)
    private fun current(km: Long = 185500) = assertEquals(km, db.vehicleReadings(car).first().km)
    private fun due(km: Long, task: String = oil) = assertEquals(km, maintenance.due(car, task).dueKm!!)
    private fun amount(date: String, source: ExpenseSource) =
        expenseSummary(expenses.entries(ExpenseFilter(car, date to date, source))).known.toLong()
    private fun newestService(id: String) = assertEquals(id, service.records(car).first().id)
    private fun estimates(expected: String) {
        val values = fuel.currentEstimates(car)
        assertEquals(expected, values.longTerm.kmPerLiter.toString())
        assertEquals(expected, values.recent.kmPerLiter.toString())
        assertEquals(FuelMethod.FULL_TO_FULL, values.longTerm.method)
    }
    private fun rejected(action: () -> Unit) {
        val readings = db.vehicleReadings(car)
        val services = service.records(car)
        val fuels = fuel.history(car)
        val completions = maintenance.completionHistory(car, oil)
        val expenditure = expenses.entries(ExpenseFilter(car, month))
        assertThrows(IllegalArgumentException::class.java) { action() }
        assertEquals(readings, db.vehicleReadings(car))
        assertEquals(services, service.records(car))
        assertEquals(fuels, fuel.history(car))
        assertEquals(completions, maintenance.completionHistory(car, oil))
        assertEquals(expenditure, expenses.entries(ExpenseFilter(car, month)))
    }

    @Test fun rs01_currentMileage() { newestService(svc(day(31), 185500)); current() }
    @Test fun rs02_higherMileage() { svc(day(31), 185600); current(185600) }
    @Test fun rs03_forgottenService() {
        val id = svc(day(20), 185000, setOf(oil))
        newestService(id); current(); due(190000); assertEquals(100000L, amount(day(20), ExpenseSource.SERVICE))
    }
    @Test fun rs04_earlierService() { svc(day(5), 182000, setOf(oil)); current(); due(187000) }
    @Test fun rs05_beforeLatestService() {
        svc(day(20), 185000, setOf(oil))
        svc(day(12), 184100, setOf(oil))
        due(190000); current()
        assertEquals(day(20), maintenance.completionHistory(car, oil).first().date)
    }
    // Safety characterization; soft-warning override is a separate product decision.
    @Test fun rs06_impossibleHistoryRejectedAtomically() { rejected { svc(day(18), 185600, setOf(oil)) } }
    @Test fun rs07_negativeMileage() { rejected { svc(day(20), -1) } }
    @Test fun rs08_futureDate() { rejected { svc("2025-01-01", 185600) } }
    @Test fun rs09_editHistoricalService() {
        val id = svc(day(20), 185000, setOf(oil))
        svc(day(21), 185100, setOf(oil), 175000, id)
        current(); due(190100)
        assertEquals(0L, amount(day(20), ExpenseSource.SERVICE))
        assertEquals(175000L, amount(day(21), ExpenseSource.SERVICE))
    }
    @Test fun rs10_deleteHistoricalService() {
        val id = svc(day(20), 185000, setOf(oil))
        service.delete(car, id); current(); due(185000)
        assertEquals(0L, amount(day(20), ExpenseSource.SERVICE))
    }
    @Test fun rs11_multipleTasks() {
        svc(day(20), 185000, setOf(oil, filter))
        due(190000); due(195000, filter); current()
        assertEquals(100000L, amount(day(20), ExpenseSource.SERVICE))
    }
    @Test fun rs12_standaloneHistory() {
        val id = svc(day(20), 185000)
        newestService(id); due(185000); current()
        assertEquals(100000L, amount(day(20), ExpenseSource.SERVICE))
    }

    @Test fun rf01_currentMileage() { fill(day(31), 185500, 5); current() }
    @Test fun rf02_higherMileage() { fill(day(31), 185600, 5); current(185600) }
    @Test fun rf03_missingPartialRefill() {
        estimates("26.67")
        fill(day(20), 184700, 15)
        estimates("20.00"); current()
        assertEquals(80000L, fuel.statistics(car, month).volumeMl.toLong())
    }
    @Test fun rf04_missingFullAnchor() {
        fill(day(20), 184700, 15, true)
        estimates("20.00"); current()
        assertEquals(3, fuel.history(car).count { it.filledFull })
    }
    // The repository supports multiple purchases at one observation; UI warning not covered here.
    @Test fun rf05_twoPurchasesShareReading() {
        val second = fill(day(15), 184150, 5)
        assertEquals(fuel.record(car, partial)!!.readingId, fuel.record(car, second)!!.readingId)
        assertEquals(4, fuel.history(car).size)
        assertEquals(150000L, amount(day(15), ExpenseSource.FUEL))
    }
    @Test fun rf06_beforeFirstFuel() {
        val id = fill(day(5), 182000, 20, true)
        assertEquals(id, fuel.history(car).last().id)
        estimates("49.23"); current()
    }
    @Test fun rf07_beforeCalibrationReset() {
        asOf = day(21); fuel.resetEstimation(car); asOf = day(31)
        fill(day(26), 185300, 10, true); fill(day(29), 185450, 10, true)
        val before = fuel.currentEstimates(car)
        fill(day(20), 184700, 15)
        assertEquals(before, fuel.currentEstimates(car))
        assertEquals(150000L, amount(day(20), ExpenseSource.FUEL)); current()
    }
    @Test fun rf08_editHistoricalLiters() {
        fill(day(15), 184150, 25, id = partial)
        estimates("20.00"); current(); assertEquals(250000L, amount(day(15), ExpenseSource.FUEL))
    }
    @Test fun rf09_deleteHistoricalFuel() {
        fuel.delete(car, partial); estimates("34.29"); current()
        assertEquals(0L, amount(day(15), ExpenseSource.FUEL))
    }
    @Test fun rf10_inconsistentOdoRejectedAndEstimateUnchanged() {
        val before = fuel.currentEstimates(car)
        rejected { fill(day(18), 185400, 10) }
        assertEquals(before, fuel.currentEstimates(car))
    }
    @Test fun rf11_invalidVolume() {
        rejected { fill(day(20), 185000, 0) }; rejected { fill(day(20), 185000, -1) }
    }
    @Test fun rf12_futureDate() { rejected { fill("2025-01-01", 185600, 5) } }
    @Test fun rf13_historicalAfterManualUpdate() {
        fill(day(29), 185400, 5); current()
        assertEquals(day(29), fuel.history(car).first().date)
    }

    @Test fun mc01_completeAtCurrentMileage() { complete(day(31), 185500); current(); due(190500) }
    @Test fun mc02_completeHigherMileage() { complete(day(31), 185600); current(185600); due(190600) }
    @Test fun mc03_forgottenCompletion() { complete(day(24), 185100); current(); due(190100) }
    @Test fun mc04_beforeLatestCompletion() {
        val latest = complete(day(20), 185000)
        complete(day(12), 184100)
        assertEquals(latest, maintenance.completionHistory(car, oil).first().id); due(190000); current()
    }
    @Test fun mc05_overdueCompletionUsesActualBasis() {
        assertEquals(MaintenanceStatus.OVERDUE, maintenance.due(car, oil).status)
        complete(day(20), 185000); due(190000)
        assertEquals("2025-06-20", maintenance.due(car, oil).dueDate)
    }
    @Test fun mc06_oldCompletionStillOverdue() {
        val task = maintenance.saveSchedule(car, MaintenancePlan("Other oil", 5000))
        complete(day(1), 180000, task)
        due(185000, task)
        assertEquals(MaintenanceStatus.OVERDUE, maintenance.due(car, task).status); current()
    }
    // Quick Complete records no cost. Enrich its linked service via Record Service.
    @Test fun mc07_costViaLinkedService() {
        val event = complete(day(20), 185000)
        val linked = maintenance.completionHistory(car, oil).single { it.id == event }.serviceId!!
        assertEquals(0L, amount(day(20), ExpenseSource.SERVICE))
        svc(day(20), 185000, setOf(oil), 135000, linked)
        assertEquals(135000L, amount(day(20), ExpenseSource.SERVICE)); due(190000)
        assertEquals(event, maintenance.completionHistory(car, oil).first().id)
    }
    @Test fun mc08_correctHistoricalCompletion() {
        val event = complete(day(20), 185000)
        complete(day(21), 185100, id = event); due(190100); current()
    }
    @Test fun mc09_removeLatestCompletion() {
        val earlier = complete(day(12), 184100)
        val latest = complete(day(20), 185000)
        maintenance.removeCompletion(car, oil, latest); due(189100); current()
        assertEquals(earlier, maintenance.completionHistory(car, oil).first().id)
    }
    @Test fun mc10_futureCompletion() { rejected { complete("2025-01-01", 185600) } }
    @Test fun mc11_timeOnlyInterval() {
        val task = maintenance.saveSchedule(car, MaintenancePlan("Time", intervalValue = 6, intervalUnit = "month"))
        complete(day(20), 185000, task)
        val result = maintenance.due(car, task)
        assertEquals("2025-06-20", result.dueDate); assertNull(result.dueKm)
    }
    @Test fun mc12_combinedIntervals() {
        complete(day(20), 185000)
        due(190000); assertEquals("2025-06-20", maintenance.due(car, oil).dueDate)
    }

    @Test fun it01_manualThenService() {
        manual(day(31), 185700); svc(day(20), 185000); current(185700)
    }
    @Test fun it02_fuelThenService() {
        val recent = fill(day(31), 185700, 5, true)
        val before = fuel.history(car); val estimate = fuel.currentEstimates(car)
        svc(day(30), 185450); current(185700)
        assertEquals(before, fuel.history(car)); assertEquals(estimate, fuel.currentEstimates(car))
        assertNotNull(fuel.record(car, recent))
    }
    @Test fun it03_serviceThenFuel() {
        svc(day(20), 185000, setOf(oil)); val before = maintenance.due(car, oil)
        fill(day(18), 184600, 10); assertEquals(before, maintenance.due(car, oil))
    }
    @Test fun it04_manualThenCompletion() {
        manual(day(31), 185800); complete(day(20), 185000); current(185800); due(190000)
    }
    @Test fun it05_calibrationAndHistory() {
        fuel.resetEstimation(car)
        val before = fuel.currentEstimates(car)
        fill(day(20), 184700, 15)
        assertEquals(before, fuel.currentEstimates(car))
        assertEquals(4, fuel.statistics(car, month).count)
    }
    @Test fun it06_preventDuplicateCompletion() {
        complete(day(20), 185000)
        rejected { svc(day(20), 185000, setOf(oil)) }
        assertEquals(0L, amount(day(20), ExpenseSource.SERVICE))
    }
    @Test fun it07_reverseChronologicalDifferentDates() {
        complete(day(29), 185400)
        fill(day(20), 184700, 15)
        svc(day(12), 184100, setOf(oil))
        current(); due(190400); estimates("20.00")
        assertEquals(listOf(day(29), day(12), day(1)), maintenance.completionHistory(car, oil).map { it.date })
    }
    @Test fun it08_reopenDatabase() {
        svc(day(20), 185000, setOf(oil)); fill(day(18), 184700, 15)
        val before = fuel.currentEstimates(car)
        helper.close(); open()
        current(); due(190000); assertEquals(before, fuel.currentEstimates(car))
        assertEquals(100000L, amount(day(20), ExpenseSource.SERVICE))
    }
    // Same-schema reopen regression; actual APK upgrade requires Android installation.
    @Test fun it09_reopenExistingSchemaWithoutMigration() {
        val before = db.vehicleReadings(car)
        val serviceBefore = service.records(car)
        val fuelBefore = fuel.history(car)
        assertEquals(10, db.version)
        helper.close(); open()
        assertEquals(10, db.version)
        assertEquals(before, db.vehicleReadings(car))
        assertEquals(serviceBefore, service.records(car))
        assertEquals(fuelBefore, fuel.history(car))
        assertEquals(0, db.rawQuery("PRAGMA foreign_key_check", null).use { it.count })
    }
    @Test fun it10_editAndDeleteSharedHistory() {
        val id = svc(day(15), 184150, setOf(oil))
        assertEquals(fuel.record(car, partial)!!.readingId, service.record(car, id)!!.readingId)
        svc(day(16), 184200, setOf(oil), id = id)
        service.delete(car, id); current(); due(185000)
        assertNotNull(fuel.record(car, partial)); estimates("26.67")
        assertEquals(100000L, amount(day(15), ExpenseSource.FUEL))
    }

    // Additional reproductions: same-day input order differs from actual mileage order.
    // These reproduced .10's defect and are retained as mandatory regressions.
    @Test fun rs03b_sameDayEarlierServiceAfterManual() {
        svc(day(31), 185400, setOf(oil)); current(); due(190400)
    }
    @Test fun rf13b_sameDayEarlierFuelAfterManual() {
        fill(day(31), 185400, 5); current()
        assertEquals(185400L, fuel.history(car).first().km)
    }
    @Test fun mc03b_sameDayEarlierCompletionAfterFuel() {
        fill(day(31), 185700, 5)
        complete(day(31), 185600); current(185700); due(190600)
    }
    @Test fun it07b_sameDayReverseOrderAfterFuel() {
        fill(day(31), 185800, 10, true)
        svc(day(31), 185600, setOf(oil))
        fill(day(31), 185700, 5)
        current(185800); due(190600)
        assertEquals(listOf(185800L, 185700L), fuel.history(car).take(2).map { it.km })
        estimates("30.00")
    }

    @Test fun rs03c_sameDayBelowPreviousDateRejectedWithoutResequencing() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            svc(day(31), 185100, setOf(oil))
        }
        assertTrue(error.message.orEmpty().contains("185200"))
        rejected { svc(day(31), 185100, setOf(oil)) }
        current(); due(185000)
    }

    @Test fun mc03c_olderSameDayCompletionPreservesLatestCycleAndSnooze() {
        val later = complete(day(31), 185700)
        val cycle = reminderCycle(maintenance.scheduleDetail(car, oil))
        val until = 10000L
        maintenance.snooze(car, oil, cycle, until)
        val earlier = complete(day(31), 185600)
        assertEquals(listOf(later, earlier), maintenance.completionHistory(car, oil).take(2).map { it.id })
        assertEquals(later, maintenance.scheduleDetail(car, oil).completionId)
        assertEquals(until, maintenance.scheduleDetail(car, oil).snoozedUntil!!)
        due(190700); current(185700)
    }

    @Test fun it07c_lateFailureRollsBackSequenceChangesAndRecord() {
        val before = db.vehicleReadings(car)
        val records = service.records(car)
        db.execSQL("CREATE TRIGGER reject_service BEFORE INSERT ON service_records BEGIN SELECT RAISE(ABORT, 'forced'); END")
        try {
            assertThrows(android.database.sqlite.SQLiteException::class.java) {
                svc(day(31), 185400, setOf(oil))
            }
            assertEquals(before, db.vehicleReadings(car))
            assertEquals(records, service.records(car))
            due(185000); current()
        } finally { db.execSQL("DROP TRIGGER reject_service") }
    }

    @Test fun it07d_resequencePreservesSharedReadingAndOtherDatesAndCars() {
        val secondCar = Store(context).use {
            it.addCar(VehicleDetails("Other", "Car", 2005), 1000, day(31)); it.activeId()!!
        }
        val otherBefore = db.vehicleReadings(secondCar)
        val fuelId = fill(day(31), 185800, 10, true)
        val serviceId = svc(day(31), 185800)
        val readingId = fuel.record(car, fuelId)!!.readingId
        val before = db.vehicleReadings(car)
        svc(day(31), 185600, setOf(oil))
        val after = db.vehicleReadings(car)
        assertEquals(before.filter { it.date != day(31) }, after.filter { it.date != day(31) })
        assertEquals(before.first { it.km == 185500L }, after.first { it.km == 185500L })
        assertEquals(before.first { it.id == readingId }, after.first { it.id == readingId }.copy(
            sequence = before.first { it.id == readingId }.sequence))
        assertEquals(readingId, fuel.record(car, fuelId)!!.readingId)
        assertEquals(readingId, service.record(car, serviceId)!!.readingId)
        assertEquals(serviceId, service.records(car).first().id)
        assertEquals(otherBefore, db.vehicleReadings(secondCar))
        current(185800)
    }
}

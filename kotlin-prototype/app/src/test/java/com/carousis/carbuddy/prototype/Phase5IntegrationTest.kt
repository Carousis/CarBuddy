package com.carousis.carbuddy.prototype

import android.content.Context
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
class Phase5IntegrationTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val day = "2024-12-03"
    private val range = "2024-12-01" to "2024-12-31"

    @Before fun setup() { context.deleteDatabase("carbuddy.sqlite") }
    @After fun cleanup() { context.deleteDatabase("carbuddy.sqlite") }

    @Test fun twoCarsShareCalculationsAcrossFuelServiceExpensesRemindersAndBook() {
        Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004), 100, range.first)
            val a = store.activeId()!!
            store.addCar(VehicleDetails("B", "Two", 2010), 500, range.first)
            val b = store.activeId()!!
            val oil = store.maintenance.saveSchedule(a, MaintenancePlan("Oil", intervalKm = 100, initialKm = 100))
            val filter = store.maintenance.saveSchedule(a, MaintenancePlan("Filter", intervalKm = 300, initialKm = 100))
            val purchase = store.expenses.save(a, "2024-12-02", "Spare Parts", "Part", 320000, null)
            val firstFuel = store.fuel.save(a, day, 200, "Gas", 20000, 180000, null)
            val items = listOf(ServiceItem("Part", ItemCategory.PART, 1000, 320000, purchase),
                ServiceItem("Labor", ItemCategory.LABOR, 1500, 33333),
                ServiceItem("Unknown", ItemCategory.PART, 1000, null),
                ServiceItem("Free", ItemCategory.LABOR, 1000, 0))
            val service = store.services.save(a, day, 200, null, null, items, scheduleIds = setOf(oil, filter))
            val serviceRow = store.services.record(a, service)!!
            assertEquals(store.fuel.record(a, firstFuel)!!.readingId, serviceRow.readingId)
            assertEquals(ServiceTotal(370000, true, 320000), serviceTotal(serviceRow.items))
            val secondFuel = store.fuel.save(a, "2024-12-04", 300, "Gas", 10000, 100000, null)
            store.fuel.save(b, day, 550, "Gas", 5000, 50000, null)
            assertEquals(300L, store.cars().single { it.id == a }.km!!)
            assertEquals(550L, store.cars().single { it.id == b }.km!!)
            assertEquals(300L, store.maintenance.due(a, oil).dueKm!!)
            assertEquals(500L, store.maintenance.due(a, filter).dueKm!!)
            val settings = ReminderSettings(enabled = true, upcoming = false, odometer = false, upcomingKm = 0)
            assertEquals(oil, store.reminderCandidates("2024-12-04", settings, false).single().scheduleId)
            val stats = store.fuel.statistics(a, range)
            assertEquals("30000", stats.volumeMl.toString())
            assertEquals("280000", stats.cost.toString())
            assertEquals("9333", stats.averagePrice.toString())
            assertEquals("10.0", stats.estimatedKmPerLiter.toString())
            assertEquals("1000", stats.estimatedCostPerKm.toString())
            fun report(carId: String?) = expenseSummary(store.expenseReport.entries(ExpenseFilter(carId, range)))
            assertEquals("650000", report(a).known.toString())
            assertEquals(1, report(a).incomplete)
            assertEquals("50000", report(b).known.toString())
            assertEquals("700000", report(null).known.toString())
            assertEquals("230000", expenseSummary(store.expenseReport.entries(ExpenseFilter(a, day to day))).known.toString())
            val book = store.serviceBook(ServiceBookOptions(a, range))
            assertEquals(report(a), expenseSummary(book.expenses))
            assertEquals(listOf(service), book.services.map { it.id })
            assertEquals(listOf(300L, 200L, 100L), book.readings.map { it.km })
            assertEquals(b, store.activeId())
            assertThrows(IllegalArgumentException::class.java) { store.expenses.delete(a, purchase) }
            // Removing the latest fuel restores the service mileage and reminder eligibility.
            store.fuel.delete(a, secondFuel)
            assertTrue(store.reminderCandidates("2024-12-04", settings, false).isEmpty())
            assertEquals("550000", report(a).known.toString())
            store.archiveCar(b)
            assertEquals("600000", report(null).known.toString())
            assertEquals(a, store.activeId())
        }
    }

    @Test fun sameDayCorrectionsRetainChronologyWithoutChangingOtherRecords() {
        Store(context).use { store ->
            store.addCar(VehicleDetails("A", "One", 2004), 100, range.first)
            val a = store.activeId()!!
            val task = store.maintenance.saveSchedule(a, MaintenancePlan("Oil", intervalKm = 100))
            val fuel = store.fuel.save(a, day, 200, "Gas", 10000, 100000, null)
            val service = store.services.save(a, day, 300, null, null, emptyList())
            val quick = store.maintenance.saveCompletion(a, task, day, 400, null)
            store.addReading(a, 500, day, null)
            store.fuel.save(a, day, 210, "Gas", 10000, 100000, null, fuel)
            store.services.save(a, day, 310, null, null, emptyList(), service)
            store.maintenance.saveCompletion(a, task, day, 410, null, quick)
            assertEquals(listOf(500L, 410L, 310L, 210L, 100L), store.readings(a).map { it.km })
            assertEquals(510L, store.maintenance.due(a, task).dueKm!!)
            val before = store.fuel.record(a, fuel)
            assertThrows(IllegalArgumentException::class.java) {
                store.fuel.save(a, day, 320, "Gas", 10000, 100000, null, fuel)
            }
            assertEquals(before, store.fuel.record(a, fuel))
            assertEquals(listOf(500L, 410L, 310L, 210L, 100L), store.readings(a).map { it.km })
        }
    }

    @Test fun olderSameDayCompletionDoesNotReplaceLatestCycleOrClearSnooze() {
        val helper = NativeDatabase(context)
        try {
            val db = helper.writableDatabase
            db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','One',2004,1,1)")
            db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('early','a',100,'2024-12-03',1,1,1),('late','a',200,'2024-12-03',2,1,1)")
            var clock = 100L
            val repo = MaintenanceRepository(db, { "2024-12-31" }, { clock })
            val task = repo.saveSchedule("a", MaintenancePlan("Oil", intervalKm = 100))
            val later = repo.saveCompletion("a", task, day, 200, null)
            repo.snooze("a", task, reminderCycle(repo.scheduleDetail("a", task)), 1000L)
            clock++
            val earlier = repo.saveCompletion("a", task, day, 100, null)
            assertEquals(listOf(later, earlier), repo.completionHistory("a", task).map { it.id })
            assertEquals(later, repo.scheduleDetail("a", task).completionId)
            assertEquals(300L, repo.due("a", task).dueKm!!)
            assertEquals(1000L, repo.scheduleDetail("a", task).snoozedUntil!!)
            repo.removeCompletion("a", task, later)
            assertEquals(200L, repo.due("a", task).dueKm!!)
            assertNull(repo.scheduleDetail("a", task).snoozedUntil)
        } finally { helper.close() }
    }
}

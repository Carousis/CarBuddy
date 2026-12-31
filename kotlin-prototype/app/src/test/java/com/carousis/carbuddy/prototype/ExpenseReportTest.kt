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
class ExpenseReportTest {
    private lateinit var context: Context
    private lateinit var helper: NativeDatabase
    private lateinit var db: SQLiteDatabase
    private lateinit var services: ServiceRepository
    private lateinit var expenses: ExpenseRepository
    private lateinit var fuel: FuelRepository
    private lateinit var report: ExpenseReport
    private val range = "2024-12-01" to "2024-12-31"

    @Before fun setup() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        helper = NativeDatabase(context)
        db = helper.writableDatabase
        db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','One',2004,1,1),('b','B','Two',2010,1,1)")
        db.execSQL("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('ra','a',100,'2024-12-01',1,1,1),('rb','b',100,'2024-12-01',1,1,1)")
        services = ServiceRepository(db, { "2024-12-31" }, { 100 })
        expenses = ExpenseRepository(db, { "2024-12-31" }, { 100 })
        fuel = FuelRepository(db, { "2024-12-31" }, { 100 })
        report = ExpenseReport(db)
    }

    @After fun teardown() { helper.close(); context.deleteDatabase("carbuddy.sqlite") }

    @Test fun priorPurchaseCountsOnceAndOnlyAtActualPaymentDate() {
        val purchase = expenses.save("a", "2024-12-02", "Spare Parts", "Part", 320000, null)
        val items = listOf(ServiceItem("Part", ItemCategory.PART, 1000, 320000, purchase),
            ServiceItem("Labor", ItemCategory.LABOR, 1000, 50000))
        val id = services.save("a", "2024-12-03", 120, null, null, items)
        assertEquals(ServiceTotal(370000, false, 320000), serviceTotal(services.record("a", id)!!.items))
        assertEquals("370000", expenseSummary(report.entries(ExpenseFilter("a", range))).known.toString())
        val serviceDay = report.entries(ExpenseFilter("a", "2024-12-03" to "2024-12-03")).single()
        assertEquals("50000", serviceDay.amount.toString())
        assertEquals(id, serviceDay.id)
        assertEquals("320000", report.entries(ExpenseFilter("a", "2024-12-02" to "2024-12-02")).single().amount.toString())
        assertThrows(IllegalArgumentException::class.java) { expenses.delete("a", purchase) }
        assertThrows(IllegalArgumentException::class.java) {
            expenses.save("a", "2024-12-02", "Spare Parts", "Part", 319999, null, purchase)
        }
        assertThrows(IllegalArgumentException::class.java) {
            expenses.save("a", "2024-12-04", "Spare Parts", "Part", 320000, null, purchase)
        }
        services.delete("a", id)
        assertEquals("320000", expenseSummary(report.entries(ExpenseFilter("a", range))).known.toString())
        expenses.delete("a", purchase)
        assertTrue(report.entries(ExpenseFilter("a", range)).isEmpty())
    }

    @Test fun allocationsEnforceOwnershipDateAndRemainingAmountAtomically() {
        val purchase = expenses.save("a", "2024-12-02", "Spare Parts", "Part", 100000, null)
        val first = services.save("a", "2024-12-03", 110, null, null,
            listOf(ServiceItem("Part A", ItemCategory.PART, 1000, 60000, purchase)))
        assertThrows(IllegalArgumentException::class.java) {
            services.save("a", "2024-12-04", 120, null, null, listOf(ServiceItem("Part B", ItemCategory.PART, 1000, 40001, purchase)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            services.save("b", "2024-12-04", 120, null, null, listOf(ServiceItem("Part B", ItemCategory.PART, 1000, 10000, purchase)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            services.save("a", "2024-12-01", 100, null, null, listOf(ServiceItem("Part B", ItemCategory.PART, 1000, 10000, purchase)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            services.save("a", "2024-12-04", 120, null, null, listOf(ServiceItem("Labor", ItemCategory.LABOR, 1000, 10000, purchase)))
        }
        assertEquals(1, services.records("a").size)
        assertEquals(110L, db.vehicleReadings("a").first().km)
        services.save("a", "2024-12-03", 110, null, null,
            listOf(ServiceItem("Part A", ItemCategory.PART, 1000, 100000, purchase)), first)
        assertEquals("100000", db.allocatedPurchase(purchase).toString())
    }

    @Test fun filtersUnknownCostsAndSourceChanges() {
        fuel.save("a", "2024-12-02", 110, "Gas", 20000, 200000, null)
        val manual = expenses.save("b", "2024-12-02", "Parking", "Mall", 5000, null)
        val service = services.save("a", "2024-12-03", 120, null, null,
            listOf(ServiceItem("Part", ItemCategory.PART, 1500, 10001), ServiceItem("Labor", ItemCategory.LABOR, 1000, null)))
        val maintenance = MaintenanceRepository(db, { "2024-12-31" }, { 100 })
        val task = maintenance.saveSchedule("a", MaintenancePlan("Oil", intervalKm = 1000))
        maintenance.saveCompletion("a", task, "2024-12-04", 130, null)
        val result = report.entries(ExpenseFilter(null, range))
        assertEquals(3, result.size)
        assertEquals("220002", expenseSummary(result).known.toString())
        assertEquals(1, expenseSummary(result).incomplete)
        assertEquals("200000", report.entries(ExpenseFilter("a", range, ExpenseSource.FUEL)).single().amount.toString())
        assertEquals(manual, report.entries(ExpenseFilter(null, range, ExpenseSource.MANUAL, "parking")).single().id)
        services.save("a", "2024-12-03", 120, null, null, listOf(ServiceItem("Known", ItemCategory.LABOR, 1000, 50000)), service)
        assertEquals("255000", expenseSummary(report.entries(ExpenseFilter(null, range))).known.toString())
        assertEquals(0, expenseSummary(report.entries(ExpenseFilter(null, range))).incomplete)
        db.execSQL("UPDATE vehicles SET archived_at=1 WHERE id='b'")
        assertEquals(3, report.entries(ExpenseFilter(null, range)).size)
    }
}

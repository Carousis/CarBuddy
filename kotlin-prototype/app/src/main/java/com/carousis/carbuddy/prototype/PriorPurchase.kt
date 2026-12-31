package com.carousis.carbuddy.prototype

import android.database.sqlite.SQLiteDatabase
import java.math.BigInteger

internal data class PriorPurchase(val id: String, val date: String, val description: String, val amount: Long)

/** Derive allocations from saved priced part lines; no independently mutable allocation total. */
internal fun SQLiteDatabase.allocatedPurchase(expenseId: String, excludingService: String? = null): BigInteger {
    var total = BigInteger.ZERO
    rawQuery("""
        SELECT quantity_milli,unit_price FROM service_items
        WHERE prior_expense_id=? AND (?='' OR service_record_id<>?)
    """.trimIndent(), arrayOf(expenseId, excludingService.orEmpty(), excludingService.orEmpty())).use { c ->
        while (c.moveToNext()) {
            val line = ServiceItem("Part", ItemCategory.PART, c.getLong(0),
                if (c.isNull(1)) null else c.getLong(1), expenseId)
            total += BigInteger.valueOf(requireNotNull(line.subtotal()))
        }
    }
    return total
}

internal fun SQLiteDatabase.validatePriorPurchases(carId: String, serviceDate: String, serviceId: String?, items: List<ServiceItem>) {
    for ((expenseId, lines) in items.filter { it.priorExpenseId != null }.groupBy { it.priorExpenseId!! }) {
        val expense = rawQuery("SELECT date,amount_idr FROM manual_expenses WHERE id=? AND vehicle_id=?",
            arrayOf(expenseId, carId)).use { c ->
            require(c.moveToFirst()) { "Prior purchase must belong to this vehicle." }
            c.getString(0) to c.getLong(1)
        }
        require(expense.first <= serviceDate) { "Prior purchase date must not be after the service date." }
        val requested = lines.fold(BigInteger.ZERO) { total, line ->
            total + BigInteger.valueOf(requireNotNull(line.subtotal()))
        }
        require(allocatedPurchase(expenseId, serviceId) + requested <= BigInteger.valueOf(expense.second)) {
            "Linked part costs exceed the prior purchase amount."
        }
    }
}

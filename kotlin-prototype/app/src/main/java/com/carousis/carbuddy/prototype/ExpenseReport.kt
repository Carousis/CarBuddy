package com.carousis.carbuddy.prototype

import android.database.sqlite.SQLiteDatabase
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

internal enum class ExpenseSource(val label: String) { FUEL("Fuel"), SERVICE("Service"), MANUAL("Manual") }

internal data class ExpenseEntry(
    val source: ExpenseSource, val id: String, val carId: String, val date: String,
    val category: String, val description: String, val amount: BigInteger, val incomplete: Boolean = false
)

internal data class ExpenseFilter(val carId: String?, val range: Pair<String, String>,
                                  val source: ExpenseSource? = null, val manualCategory: String? = null)

internal data class ExpenseSummary(val known: BigInteger, val incomplete: Int)

internal fun expenseSummary(entries: List<ExpenseEntry>) = ExpenseSummary(
    entries.fold(BigInteger.ZERO) { sum, entry -> sum + entry.amount }, entries.count { it.incomplete })

internal fun expenseMoney(amount: BigInteger): String = String.format(java.util.Locale.US, "Rp%,d", amount)

/** Read model only. Source records retain ownership of monetary values. */
internal class ExpenseReport(private val db: SQLiteDatabase) {
    fun entries(filter: ExpenseFilter): List<ExpenseEntry> {
        require(validDate(filter.range.first) && validDate(filter.range.second) && filter.range.first <= filter.range.second)
        val car = filter.carId.orEmpty()
        val args = arrayOf(filter.range.first, filter.range.second, car, car)
        val result = mutableListOf<ExpenseEntry>()
        if (filter.source == null || filter.source == ExpenseSource.FUEL) {
            db.rawQuery("""
                SELECT id,vehicle_id,date,fuel_type,total_price_idr FROM fuel_records
                WHERE date BETWEEN ? AND ? AND (?='' OR vehicle_id=?)
            """.trimIndent(), args).use { c ->
                while (c.moveToNext()) result.add(ExpenseEntry(ExpenseSource.FUEL, c.getString(0), c.getString(1),
                    c.getString(2), "Fuel", c.getString(3), BigInteger.valueOf(c.getLong(4))))
            }
        }
        if (filter.source == null || filter.source == ExpenseSource.MANUAL) {
            db.rawQuery("""
                SELECT e.id,e.vehicle_id,e.date,c.name,e.description,e.amount_idr
                FROM manual_expenses e JOIN expense_categories c ON c.id=e.category_id
                WHERE e.date BETWEEN ? AND ? AND (?='' OR e.vehicle_id=?)
                    AND (?='' OR c.name=? COLLATE NOCASE)
            """.trimIndent(), args + arrayOf(filter.manualCategory.orEmpty(), filter.manualCategory.orEmpty())).use { c ->
                while (c.moveToNext()) result.add(ExpenseEntry(ExpenseSource.MANUAL, c.getString(0), c.getString(1),
                    c.getString(2), c.getString(3), c.getString(4), BigInteger.valueOf(c.getLong(5))))
            }
        }
        if (filter.source == null || filter.source == ExpenseSource.SERVICE) {
            // Zero-item maintenance shortcuts are not payments. Standalone records without prices
            // remain visible as incomplete. Linked purchases count only on the manual expense date.
            val services = linkedMapOf<String, ExpenseEntry>()
            db.rawQuery("""
                SELECT s.id,s.vehicle_id,s.service_date,s.workshop_name,i.id,i.quantity_milli,i.unit_price,i.prior_expense_id,
                    EXISTS(SELECT 1 FROM maintenance_events e WHERE e.service_record_id=s.id)
                FROM service_records s LEFT JOIN service_items i ON i.service_record_id=s.id
                WHERE s.service_date BETWEEN ? AND ? AND (?='' OR s.vehicle_id=?)
            """.trimIndent(), args).use { c ->
                while (c.moveToNext()) {
                    if (c.isNull(4) && c.getInt(8) == 1) continue
                    val id = c.getString(0)
                    val base = services[id] ?: ExpenseEntry(ExpenseSource.SERVICE, id, c.getString(1), c.getString(2),
                        "Service", c.getString(3) ?: "Service record", BigInteger.ZERO)
                    val missing = c.isNull(6)
                    val paid = !c.isNull(7)
                    // Same half-up per-line rounding as ServiceItem; BigInteger prevents aggregate overflow.
                    val amount = if (missing || paid) BigInteger.ZERO else BigDecimal.valueOf(c.getLong(6))
                        .multiply(BigDecimal.valueOf(c.getLong(5), 3)).setScale(0, RoundingMode.HALF_UP).toBigIntegerExact()
                    services[id] = base.copy(amount = base.amount + amount, incomplete = base.incomplete || missing)
                }
            }
            result.addAll(services.values)
        }
        return result.sortedWith(compareByDescending<ExpenseEntry> { it.date }.thenBy { it.source.name }.thenBy { it.id })
    }
}

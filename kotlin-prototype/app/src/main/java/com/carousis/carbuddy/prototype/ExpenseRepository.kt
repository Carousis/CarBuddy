package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal data class ManualExpense(
    val id: String, val date: String, val category: String, val description: String,
    val amount: Long, val notes: String?
)

internal class ExpenseRepository(
    private val db: SQLiteDatabase,
    private val currentDate: () -> String = ::today,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 }
) {
    fun categories(): List<String> = db.rawQuery("SELECT name FROM expense_categories ORDER BY builtin DESC,name", null).use { c ->
        buildList { while (c.moveToNext()) add(c.getString(0)) }
    }

    fun history(carId: String, offset: Int = 0, limit: Int = 20): List<ManualExpense> {
        require(offset >= 0 && limit in 1..100)
        return db.rawQuery("""
            SELECT e.id,e.date,c.name,e.description,e.amount_idr,e.notes
            FROM manual_expenses e JOIN expense_categories c ON c.id=e.category_id
            WHERE e.vehicle_id=? ORDER BY e.date DESC,e.created_at DESC,e.id DESC LIMIT ? OFFSET ?
        """.trimIndent(), arrayOf(carId, limit.toString(), offset.toString())).use { c ->
            buildList { while (c.moveToNext()) add(ManualExpense(c.getString(0), c.getString(1),
                c.getString(2), c.getString(3), c.getLong(4), c.getString(5))) }
        }
    }

    fun record(carId: String, id: String): ManualExpense? = db.rawQuery("""
        SELECT e.id,e.date,c.name,e.description,e.amount_idr,e.notes
        FROM manual_expenses e JOIN expense_categories c ON c.id=e.category_id
        WHERE e.vehicle_id=? AND e.id=?
    """.trimIndent(), arrayOf(carId, id)).use { c ->
        if (c.moveToFirst()) ManualExpense(c.getString(0), c.getString(1), c.getString(2),
            c.getString(3), c.getLong(4), c.getString(5)) else null
    }

    fun save(carId: String, date: String, category: String, description: String, amount: Long,
             notes: String?, id: String? = null): String = db.inTransaction {
        requireActiveCar(carId)
        validateHistoryDate(date, currentDate())
        require(category.isNotBlank()) { "Enter or choose a category." }
        require(description.isNotBlank()) { "Enter a description." }
        require(amount >= 0) { "Amount cannot be negative." }
        if (id != null) {
            require(db.allocatedPurchase(id) <= java.math.BigInteger.valueOf(amount)) {
                "Amount cannot be below linked service costs. Unlink or correct those part items first."
            }
            db.rawQuery("""
                SELECT 1 FROM service_items i JOIN service_records s ON s.id=i.service_record_id
                WHERE i.prior_expense_id=? AND s.service_date<? LIMIT 1
            """.trimIndent(), arrayOf(id, date)).use {
                require(!it.moveToFirst()) { "Purchase date cannot be after a linked service." }
            }
        }
        val name = category.trim()
        val categoryId = db.rawQuery("SELECT id FROM expense_categories WHERE name=? COLLATE NOCASE",
            arrayOf(name)).use { if (it.moveToFirst()) it.getString(0) else null } ?: UUID.randomUUID().toString().also {
            db.insertOrThrow("expense_categories", null, ContentValues().apply {
                put("id", it); put("name", name); put("builtin", 0)
            })
        }
        val timestamp = now()
        val expenseId = id ?: UUID.randomUUID().toString()
        val values = ContentValues().apply {
            put("date", date); put("category_id", categoryId); put("description", description.trim())
            put("amount_idr", amount); put("notes", notes?.trim()?.ifEmpty { null }); put("updated_at", timestamp)
        }
        if (id == null) {
            values.put("id", expenseId); values.put("vehicle_id", carId); values.put("created_at", timestamp)
            db.insertOrThrow("manual_expenses", null, values)
        } else check(db.update("manual_expenses", values, "id=? AND vehicle_id=?", arrayOf(id, carId)) == 1) {
            "Expense unavailable."
        }
        expenseId
    }

    fun delete(carId: String, id: String) = db.inTransaction {
        requireActiveCar(carId)
        db.rawQuery("SELECT 1 FROM service_items WHERE prior_expense_id=? LIMIT 1", arrayOf(id)).use {
            require(!it.moveToFirst()) { "This purchase is linked to service items. Unlink them before deleting." }
        }
        check(db.delete("manual_expenses", "id=? AND vehicle_id=?", arrayOf(id, carId)) == 1) { "Expense unavailable." }
    }

    private fun requireActiveCar(carId: String) {
        check(db.rawQuery("SELECT archived_at FROM vehicles WHERE id=?", arrayOf(carId)).use {
            it.moveToFirst() && it.isNull(0)
        }) { "Car is missing or archived." }
    }
}

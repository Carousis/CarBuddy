package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.io.File

internal data class Car(val id: String, val name: String, val km: Long?)
internal data class Schedule(
    val id: String, val name: String, val initialDate: String?, val initialKm: Long?,
    val basisDate: String?, val basisKm: Long?, val interval: Int?, val unit: String?,
    val distance: Long?, val warningDays: Int, val warningKm: Long, val enabled: Boolean
)

internal class Store(context: Context) : AutoCloseable {
    // Only a synthetic copy in the prototype's private sandbox. Never touches the real app.
    private val path = File(context.filesDir, "carbuddy.sqlite")
    private val db: SQLiteDatabase

    init {
        if (!path.exists()) {
            val temporary = File(context.filesDir, "fixture.tmp")
            context.assets.open("fixture.sqlite").use { input ->
                temporary.outputStream().use { input.copyTo(it) }
            }
            check(temporary.renameTo(path)) { "Cannot install fixture" }
        }
        db = SQLiteDatabase.openDatabase(path.path, null, SQLiteDatabase.OPEN_READWRITE)
        try {
            check(db.version == 4) { "Unsupported schema version" }
            db.setForeignKeyConstraintsEnabled(true)
            db.rawQuery("PRAGMA quick_check", null).use {
                check(it.moveToFirst() && it.getString(0) == "ok")
            }
            db.rawQuery("PRAGMA foreign_key_check", null).use { check(!it.moveToFirst()) }
        } catch (e: Exception) {
            db.close()
            throw e
        }
    }

    fun cars(): List<Car> = db.rawQuery("""
        SELECT v.id, v.brand || ' ' || v.model,
            (SELECT reading_km FROM odometer_readings o WHERE o.vehicle_id=v.id
             ORDER BY reading_date DESC, sequence DESC, id DESC LIMIT 1)
        FROM vehicles v WHERE archived_at IS NULL ORDER BY brand, model, id
    """.trimIndent(), null).use { c ->
        buildList {
            while (c.moveToNext()) add(Car(c.getString(0), c.getString(1), c.longOrNull(2)))
        }
    }

    fun schedules(carId: String): List<Schedule> = db.rawQuery("""
        SELECT s.id, s.name, s.initial_date, s.initial_km,
          CASE WHEN e.id IS NULL THEN s.initial_date ELSE e.completed_date END,
          CASE WHEN e.id IS NULL THEN s.initial_km ELSE o.reading_km END,
          s.interval_value, s.interval_unit, s.interval_km,
          s.warning_days, s.warning_km, s.enabled
        FROM maintenance_schedules s
        LEFT JOIN maintenance_events e ON e.id = (
            SELECT id FROM maintenance_events WHERE schedule_id=s.id
            ORDER BY completed_date DESC, created_at DESC, id DESC LIMIT 1
        )
        LEFT JOIN odometer_readings o ON o.id=e.odometer_reading_id
        WHERE s.vehicle_id=? ORDER BY s.name, s.id
    """.trimIndent(), arrayOf(carId)).use { c ->
        buildList {
            while (c.moveToNext()) add(Schedule(
                c.getString(0), c.getString(1), c.getString(2), c.longOrNull(3),
                c.getString(4), c.longOrNull(5), c.longOrNull(6)?.toInt(), c.getString(7),
                c.longOrNull(8), c.getInt(9), c.getLong(10), c.getInt(11) != 0
            ))
        }
    }

    fun saveBaseline(carId: String, id: String, date: String?, km: Long?, enabled: Boolean) {
        require(date == null || validDate(date))
        require(km == null || km >= 0)
        db.beginTransaction()
        try {
            val old = schedules(carId).single { it.id == id }
            val values = ContentValues().apply {
                put("initial_date", date)
                put("initial_km", km)
                put("enabled", if (enabled) 1 else 0)
                put("updated_at", System.currentTimeMillis() / 1000)
            }
            check(db.update("maintenance_schedules", values,
                "id=? AND vehicle_id=? AND EXISTS (SELECT 1 FROM vehicles WHERE id=? AND archived_at IS NULL)",
                arrayOf(id, carId, carId)) == 1)
            if (old.initialDate != date || old.initialKm != km) {
                db.delete("maintenance_adjustments", "schedule_id=?", arrayOf(id))
                db.delete("maintenance_snoozes", "schedule_id=?", arrayOf(id))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun close() = db.close()

    private fun Cursor.longOrNull(index: Int) = if (isNull(index)) null else getLong(index)
}

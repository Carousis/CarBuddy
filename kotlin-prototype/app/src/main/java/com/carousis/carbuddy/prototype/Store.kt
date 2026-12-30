package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal data class Car(val id: String, val details: VehicleDetails, val km: Long?, val archived: Boolean)
internal data class Schedule(
    val id: String, val name: String, val initialDate: String?, val initialKm: Long?,
    val basisDate: String?, val basisKm: Long?, val interval: Int?, val unit: String?,
    val distance: Long?, val warningDays: Int, val warningKm: Long, val enabled: Boolean
)

internal class Store(context: Context) : AutoCloseable {
    private val helper = NativeDatabase(context)
    private val db = helper.writableDatabase
    private val settingsId = "00000000-0000-4000-8000-000000000001"

    fun cars(): List<Car> = db.rawQuery("""
        SELECT v.id, v.brand, v.model, v.year, v.nickname, v.plate, v.transmission,
            v.engine_capacity, v.fuel_type, v.purchase_date, v.purchase_price, v.archived_at,
            (SELECT reading_km FROM odometer_readings o WHERE o.vehicle_id=v.id
             ORDER BY reading_date DESC, sequence DESC, id DESC LIMIT 1)
        FROM vehicles v ORDER BY brand, model, id
    """.trimIndent(), null).use { c ->
        buildList {
            while (c.moveToNext()) add(Car(c.getString(0), VehicleDetails(
                c.getString(1), c.getString(2), c.getInt(3), c.getString(4), c.getString(5),
                c.getString(6), c.longOrNull(7), c.getString(8), c.getString(9), c.longOrNull(10)
            ), c.longOrNull(12), !c.isNull(11)))
        }
    }

    fun activeId(): String? = db.rawQuery("SELECT active_vehicle_id FROM app_settings WHERE id=?",
        arrayOf(settingsId)).use { if (it.moveToFirst()) it.getString(0) else null }

    private fun now() = System.currentTimeMillis() / 1000

    private fun setActive(id: String?) {
        db.execSQL("INSERT OR IGNORE INTO app_settings (id, updated_at) VALUES (?, ?)",
            arrayOf<Any>(settingsId, now()))
        val values = ContentValues().apply { put("active_vehicle_id", id); put("updated_at", now()) }
        check(db.update("app_settings", values, "id=?", arrayOf(settingsId)) == 1)
    }

    private fun requireCar(id: String) {
        require(cars().any { it.id == id && !it.archived }) { "This car is unavailable or archived." }
    }

    private fun <T> transaction(action: () -> T): T {
        db.beginTransaction()
        try {
            val result = action()
            db.setTransactionSuccessful()
            return result
        } finally { db.endTransaction() }
    }

    private fun vehicleValues(details: VehicleDetails) = ContentValues().apply {
        put("brand", details.brand.trim()); put("model", details.model.trim()); put("year", details.year)
        put("nickname", details.nickname); put("plate", details.plate); put("transmission", details.transmission)
        put("engine_capacity", details.engineCapacity); put("fuel_type", details.fuelType)
        put("purchase_date", details.purchaseDate); put("purchase_price", details.purchasePrice)
        put("updated_at", now())
    }

    fun addCar(details: VehicleDetails, km: Long, date: String) = transaction {
        details.validate(today())
        val id = UUID.randomUUID().toString()
        db.insertOrThrow("vehicles", null, vehicleValues(details).apply {
            put("id", id); put("created_at", now())
        })
        insertReading(id, km, date, null)
        setActive(id)
    }

    fun editCar(id: String, details: VehicleDetails) = transaction {
        requireCar(id); details.validate(today())
        check(db.update("vehicles", vehicleValues(details), "id=?", arrayOf(id)) == 1)
    }

    fun selectCar(id: String) = transaction { requireCar(id); setActive(id) }

    fun archiveCar(id: String) = transaction {
        requireCar(id)
        db.update("vehicles", ContentValues().apply { put("archived_at", now()); put("updated_at", now()) },
            "id=?", arrayOf(id))
        if (activeId() == id) setActive(cars().firstOrNull { !it.archived }?.id)
    }

    fun readings(carId: String): List<Reading> = db.rawQuery("""
        SELECT id, reading_date, reading_km, sequence, source, notes FROM odometer_readings
        WHERE vehicle_id=? ORDER BY reading_date DESC, sequence DESC, id DESC
    """.trimIndent(), arrayOf(carId)).use { c ->
        buildList { while (c.moveToNext()) add(Reading(c.getString(0), c.getString(1), c.getLong(2),
            c.getLong(3), c.getString(4), c.getString(5))) }
    }

    private fun readingValues(reading: Reading) = ContentValues().apply {
        put("reading_date", reading.date); put("reading_km", reading.km); put("notes", reading.notes)
        put("updated_at", now())
    }

    private fun insertReading(carId: String, km: Long, date: String, notes: String?) {
        val existing = readings(carId)
        val candidate = Reading(UUID.randomUUID().toString(), date, km,
            (existing.maxOfOrNull { it.sequence } ?: 0) + 1, notes = notes)
        validateChronology(existing, candidate, today())
        db.insertOrThrow("odometer_readings", null, readingValues(candidate).apply {
            put("id", candidate.id); put("vehicle_id", carId); put("sequence", candidate.sequence)
            put("created_at", now())
        })
    }

    fun addReading(carId: String, km: Long, date: String, notes: String?) = transaction {
        requireCar(carId); insertReading(carId, km, date, notes)
    }

    fun editReading(carId: String, id: String, km: Long, date: String, notes: String?) = transaction {
        requireCar(carId)
        val existing = readings(carId)
        val original = existing.singleOrNull { it.id == id && it.source == "manual" }
            ?: error("This reading cannot be changed.")
        val candidate = original.copy(km = km, date = date, notes = notes)
        validateChronology(existing, candidate, today())
        // Linked readings must not be edited until service reconciliation is ported.
        requireUnlinkedReading(id)
        check(db.update("odometer_readings", readingValues(candidate), "id=? AND vehicle_id=?",
            arrayOf(id, carId)) == 1)
    }

    fun deleteReading(carId: String, id: String) = transaction {
        requireCar(carId)
        val existing = readings(carId)
        require(existing.size > 1) { "Keep at least one odometer reading." }
        require(existing.any { it.id == id && it.source == "manual" }) { "This reading cannot be changed." }
        requireUnlinkedReading(id)
        check(db.delete("odometer_readings", "id=? AND vehicle_id=?", arrayOf(id, carId)) == 1)
    }

    private fun requireUnlinkedReading(id: String) {
        db.rawQuery("""SELECT id FROM maintenance_events WHERE odometer_reading_id=?
            UNION ALL SELECT id FROM service_records WHERE odometer_reading_id=? LIMIT 1""",
            arrayOf(id, id)).use { require(!it.moveToFirst()) { "This reading is linked to service history." } }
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

    override fun close() = helper.close()

    private fun Cursor.longOrNull(index: Int) = if (isNull(index)) null else getLong(index)
}

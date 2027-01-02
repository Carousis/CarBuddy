package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal data class Car(val id: String, val details: VehicleDetails, val km: Long?, val archived: Boolean)
internal class Store(private val context: Context, private val onChanged: () -> Unit = {}) : AutoCloseable {
    private val regional = RegionalPreferences(context)
    private val helper = NativeDatabase(context.applicationContext)
    private val db = synchronized(BackupRestore.lock) {
        BackupRestore.recover(context.applicationContext)
        try {
            helper.writableDatabase.also { BackupRestore.storeOpened() }
        } catch (e: Exception) { helper.close(); throw e }
    }
    private var closed = false
    val maintenance = MaintenanceRepository(db, onChanged = onChanged)
    val fuel = FuelRepository(db, onChanged = onChanged,
        resetPreferences = context.applicationContext.getSharedPreferences("fuel_estimation", Context.MODE_PRIVATE))
    val expenses = ExpenseRepository(db)
    val expenseReport = ExpenseReport(db)
    val services = ServiceRepository(db, onChanged = onChanged)
    private val settingsId = "00000000-0000-4000-8000-000000000001"

    fun cars(): List<Car> = db.rawQuery("""
        SELECT v.id, v.brand, v.model, v.year, v.nickname, v.plate, v.transmission,
            v.engine_capacity, v.fuel_type, v.purchase_date, v.purchase_price, v.archived_at, v.photo_path, v.fuel_tank_capacity_ml,
            (SELECT reading_km FROM odometer_readings o WHERE o.vehicle_id=v.id
             ORDER BY reading_date DESC, sequence DESC, id DESC LIMIT 1)
        FROM vehicles v ORDER BY brand, model, id
    """.trimIndent(), null).use { c ->
        buildList {
            while (c.moveToNext()) add(Car(c.getString(0), VehicleDetails(
                c.getString(1), c.getString(2), c.getInt(3), c.getString(4), c.getString(5),
                c.getString(6), c.longOrNull(7), c.getString(8), c.getString(9), c.longOrNull(10), c.getString(12), c.longOrNull(13)
            ), c.longOrNull(14), !c.isNull(11)))
        }
    }

    fun activeId(): String? = db.rawQuery("SELECT active_vehicle_id FROM app_settings WHERE id=?",
        arrayOf(settingsId)).use { if (it.moveToFirst()) it.getString(0) else null }

    // Counts only: do not include vehicle names, dates, amounts or IDs in diagnostics.
    fun diagnosticCounts(): String {
        val id = activeId() ?: return "Current profile: none (Fuel Log benchmark skipped)"
        return listOf("odometer_readings", "maintenance_schedules", "service_records", "fuel_records", "manual_expenses")
            .joinToString(", ", prefix = "Current profile row counts: ") { table ->
                val count = db.rawQuery("SELECT COUNT(*) FROM $table WHERE vehicle_id=?", arrayOf(id)).use { cursor ->
                    cursor.moveToFirst()
                    cursor.getLong(0)
                }
                "$table=$count"
            }
    }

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

    private fun <T> transaction(action: () -> T): T = db.inTransaction(action).also { onChanged() }

    fun theme(): String = db.rawQuery("SELECT theme FROM app_settings WHERE id=?", arrayOf(settingsId)).use {
        if (it.moveToFirst()) it.getString(0) else "system"
    }

    fun setTheme(theme: String) = transaction {
        require(theme in listOf("system", "light", "dark"))
        db.execSQL("INSERT OR IGNORE INTO app_settings (id, updated_at) VALUES (?, ?)",
            arrayOf<Any>(settingsId, now()))
        val values = ContentValues().apply { put("theme", theme); put("updated_at", now()) }
        check(db.update("app_settings", values, "id=?", arrayOf(settingsId)) == 1)
    }

    fun dateDisplayFormat(): DateDisplayFormat =
        db.rawQuery("SELECT date_format FROM app_settings WHERE id=?", arrayOf(settingsId)).use {
            DateDisplayFormat.fromPattern(if (it.moveToFirst()) it.getString(0) else null)
        }

    fun setDateDisplayFormat(format: DateDisplayFormat) = transaction {
        db.execSQL("INSERT OR IGNORE INTO app_settings (id, updated_at) VALUES (?, ?)",
            arrayOf<Any>(settingsId, now()))
        val values = ContentValues().apply { put("date_format", format.pattern); put("updated_at", now()) }
        check(db.update("app_settings", values, "id=?", arrayOf(settingsId)) == 1)
    }

    private fun vehicleValues(details: VehicleDetails) = ContentValues().apply {
        put("brand", details.brand.trim()); put("model", details.model.trim()); put("year", details.year)
        put("nickname", details.nickname); put("plate", details.plate); put("transmission", details.transmission)
        put("engine_capacity", details.engineCapacity); put("fuel_type", details.fuelType)
        put("purchase_date", details.purchaseDate); put("purchase_price", details.purchasePrice)
        put("photo_path", details.photoPath); put("fuel_tank_capacity_ml", details.fuelTankCapacityMl)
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

    fun reminderCandidates(date: String, settings: ReminderSettings, timeReached: Boolean): List<ReminderCandidate> =
        db.inTransaction {
            val format = dateDisplayFormat()
            val strings = ResourceText(regional.localizedContext(context))
            buildList {
                for (car in cars().filterNot { it.archived }) {
                    for (detail in maintenance.reminderDetails(car.id, date)) {
                        maintenanceReminder(car, detail, date, settings, timeReached, format, regional.units(), strings)?.let { add(it) }
                    }
                    odometerReminder(car, latestReadingDate(car.id), date, settings, timeReached, format, regional.units(), strings)?.let { add(it) }
                }
            }
        }

    fun serviceBook(options: ServiceBookOptions): ServiceBookSnapshot = db.inTransaction {
        options.validate()
        val car = cars().singleOrNull { it.id == options.carId } ?: error("Vehicle unavailable.")
        val range = options.range ?: ("1886-01-01" to "9999-12-31")
        ServiceBookSnapshot(car, options, today(),
            if (options.odometer) readings(car.id).filter { options.includes(it.date) } else emptyList(),
            if (options.services) services.records(car.id).filter { options.includes(it.date) } else emptyList(),
            if (options.services) services.scheduleNames(car.id, ResourceText(regional.localizedContext(context))) else emptyMap(),
            if (options.expenses) expenseReport.entries(ExpenseFilter(car.id, range)) else emptyList(),
            if (options.maintenance) maintenance.dashboard(car.id).filtered(DashboardFilter.ALL) else emptyList())
    }

    fun latestReadingDate(carId: String): String? = db.rawQuery("""
        SELECT reading_date FROM odometer_readings WHERE vehicle_id=?
        ORDER BY reading_date DESC, sequence DESC, id DESC LIMIT 1
    """.trimIndent(), arrayOf(carId)).use { if (it.moveToFirst()) it.getString(0) else null }

    fun readings(carId: String): List<Reading> = db.vehicleReadings(carId)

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
        // Linked readings must be corrected through their owning service or fuel record.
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
            UNION ALL SELECT id FROM service_records WHERE odometer_reading_id=?
            UNION ALL SELECT id FROM fuel_records WHERE odometer_reading_id=? LIMIT 1""",
            arrayOf(id, id, id)).use { require(!it.moveToFirst()) { "This reading is linked to service or fuel history." } }
    }

    override fun close() {
        synchronized(BackupRestore.lock) {
            if (!closed) {
                helper.close()
                closed = true
                BackupRestore.storeClosed()
            }
        }
    }

    private fun Cursor.longOrNull(index: Int) = if (isNull(index)) null else getLong(index)
}

internal fun SQLiteDatabase.vehicleReadings(carId: String): List<Reading> = rawQuery("""
    SELECT id, reading_date, reading_km, sequence, source, notes FROM odometer_readings
    WHERE vehicle_id=? ORDER BY reading_date DESC, sequence DESC, id DESC
""".trimIndent(), arrayOf(carId)).use { c ->
    buildList { while (c.moveToNext()) add(Reading(c.getString(0), c.getString(1), c.getLong(2),
        c.getLong(3), c.getString(4), c.getString(5))) }
}

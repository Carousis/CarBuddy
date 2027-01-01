package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal class FuelRepository(
    private val db: SQLiteDatabase,
    private val currentDate: () -> String = ::today,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 },
    private val onChanged: () -> Unit = {},
    private val resetPreferences: SharedPreferences? = null
) {
    private fun query(carId: String, id: String?, offset: Int, limit: Int, range: Pair<String, String> = "1886-01-01" to "9999-12-31"): List<FuelRecord> =
        db.rawQuery("""
            SELECT f.id,f.date,r.reading_km,r.id,f.fuel_type,f.volume_ml,f.total_price_idr,f.notes,f.created_at,f.fuel_level_before_percent,f.filled_full
            FROM fuel_records f JOIN odometer_readings r ON r.id=f.odometer_reading_id
                AND r.vehicle_id=f.vehicle_id AND r.reading_date=f.date
            WHERE f.vehicle_id=? AND f.date BETWEEN ? AND ? ${if (id == null) "" else "AND f.id=?"}
            ORDER BY f.date DESC,r.sequence DESC,f.created_at DESC,f.id DESC LIMIT ? OFFSET ?
        """.trimIndent(), (listOfNotNull(carId, range.first, range.second, id) + listOf(limit.toString(), offset.toString())).toTypedArray()).use { c ->
            buildList {
                while (c.moveToNext()) add(FuelRecord(c.getString(0), c.getString(1), c.getLong(2),
                    c.getString(3), c.getString(4), c.getLong(5), c.getLong(6), c.getString(7), c.getLong(8), if (c.isNull(9)) null else c.getInt(9), c.getInt(10) != 0))
            }
        }

    fun history(carId: String, offset: Int = 0, limit: Int = 20, range: Pair<String, String> = "1886-01-01" to "9999-12-31"): List<FuelRecord> {
        require(offset >= 0 && limit in 1..100)
        return query(carId, null, offset, limit, range)
    }

    fun record(carId: String, id: String): FuelRecord? = query(carId, id, 0, 1).singleOrNull()

    private fun resetTime(carId: String) = resetPreferences?.getLong("$carId.time", -1L) ?: -1L
    private fun resetDate(carId: String) = resetPreferences?.getString("$carId.date", "") ?: ""

    fun resetEstimation(carId: String) {
        requireActiveCar(carId)
        val preferences = checkNotNull(resetPreferences) { "Fuel estimate settings unavailable." }
        val latest = db.rawQuery("SELECT MAX(created_at) FROM fuel_records WHERE vehicle_id=?", arrayOf(carId)).use {
            it.moveToFirst()
            if (it.isNull(0)) 0L else it.getLong(0)
        }
        // Existing entries (including same-second entries) stay outside the new estimate.
        check(preferences.edit().putLong("$carId.time", maxOf(now(), latest, resetTime(carId)))
            .putString("$carId.date", currentDate()).commit()) { "Could not reset fuel estimate." }
    }

    private fun tankCapacity(carId: String): Long? = db.rawQuery(
        "SELECT fuel_tank_capacity_ml FROM vehicles WHERE id=?", arrayOf(carId)).use {
        if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else null
    }

    fun statistics(carId: String, range: Pair<String, String>): FuelStats {
        val stats = FuelStatsAccumulator(tankCapacity(carId))
        val cutoff = resetTime(carId)
        val start = resetDate(carId)
        db.rawQuery("""
            SELECT r.reading_km,f.volume_ml,f.total_price_idr,f.date,f.created_at,f.fuel_level_before_percent,f.filled_full
            FROM fuel_records f JOIN odometer_readings r ON r.id=f.odometer_reading_id
                AND r.vehicle_id=f.vehicle_id AND r.reading_date=f.date
            WHERE f.vehicle_id=? AND f.date BETWEEN ? AND ?
            ORDER BY f.date,r.sequence,f.created_at,f.id
        """.trimIndent(), arrayOf(carId, range.first, range.second)).use { c ->
            while (c.moveToNext()) stats.add(c.getLong(0), c.getLong(1), c.getLong(2), c.getString(3),
                c.getLong(4) > cutoff && c.getString(3) >= start,
                if (c.isNull(5)) null else c.getInt(5), c.getInt(6) != 0)
        }
        return stats.result()
    }

    fun currentEstimate(carId: String, asOf: String = currentDate()): FuelEstimate =
        currentEstimates(carId, asOf).longTerm

    fun currentEstimates(carId: String, asOf: String = currentDate()): FuelEstimates {
        val samples = db.rawQuery("""
            SELECT r.reading_km,f.volume_ml,f.total_price_idr,f.fuel_level_before_percent,f.filled_full
            FROM fuel_records f JOIN odometer_readings r ON r.id=f.odometer_reading_id
                AND r.vehicle_id=f.vehicle_id AND r.reading_date=f.date
            WHERE f.vehicle_id=? AND f.date>=? AND f.date<=? AND f.created_at>?
            ORDER BY f.date DESC,r.sequence DESC,f.created_at DESC,f.id DESC LIMIT ?
        """.trimIndent(), arrayOf(carId, resetDate(carId), asOf, resetTime(carId).toString(),
            FUEL_ESTIMATION_HISTORY.toString())).use { c ->
            buildList { while (c.moveToNext()) add(FuelSample(c.getLong(0), c.getLong(1), c.getLong(2),
                levelBefore = if (c.isNull(3)) null else c.getInt(3), filledFull = c.getInt(4) != 0)) }
        }
        return fuelEstimates(samples.asReversed(), tankCapacity(carId))
    }

    fun save(carId: String, date: String, km: Long?, type: String, volumeMl: Long,
             totalPrice: Long, notes: String?, id: String? = null, levelBefore: Int? = null, filledFull: Boolean = false): String = db.inTransaction {
        requireActiveCar(carId)
        validateHistoryDate(date, currentDate())
        val actualKm = requireNotNull(km) { "Enter the actual odometer reading." }
        require(actualKm in 0..999999999) { "Enter a valid odometer reading." }
        require(type.isNotBlank()) { "Enter the fuel type." }
        fuelPricePerLiter(volumeMl, totalPrice)
        require(levelBefore == null || levelBefore in listOf(0, 25, 50, 75, 100)) { "Invalid fuel level." }
        val previous = id?.let { record(carId, it) ?: error("Fuel record unavailable.") }
        val unchanged = previous != null && previous.date == date && previous.km == actualKm
        val timestamp = if (previous == null) maxOf(now(), resetTime(carId) + 1) else maxOf(now(), previous.createdAt)
        val fuelId = id ?: UUID.randomUUID().toString()
        // A changed observation must be unlinked before validating its replacement.
        // The original row/reading are restored if any part of this transaction fails.
        if (previous != null && !unchanged) {
            check(db.delete("fuel_records", "id=? AND vehicle_id=?", arrayOf(fuelId, carId)) == 1)
        }
        val readingId = if (unchanged) previous!!.readingId
            else db.linkedReading(carId, date, actualKm, timestamp, currentDate(),
                source = "fuel", replacingReadingId = previous?.readingId)
        val values = ContentValues().apply {
            put("date", date); put("odometer_reading_id", readingId)
            put("fuel_type", type.trim()); put("volume_ml", volumeMl); put("total_price_idr", totalPrice)
            put("fuel_level_before_percent", levelBefore); put("filled_full", if (filledFull) 1 else 0)
            put("notes", notes?.trim()?.ifEmpty { null }); put("updated_at", timestamp)
        }
        if (unchanged) {
            check(db.update("fuel_records", values, "id=? AND vehicle_id=?", arrayOf(fuelId, carId)) == 1)
        } else {
            values.put("id", fuelId); values.put("vehicle_id", carId)
            values.put("created_at", previous?.createdAt ?: timestamp)
            db.insertOrThrow("fuel_records", null, values)
        }
        fuelId
    }.also { onChanged() }

    fun delete(carId: String, id: String) = db.inTransaction {
        requireActiveCar(carId)
        val previous = record(carId, id) ?: error("Fuel record unavailable.")
        check(db.delete("fuel_records", "id=? AND vehicle_id=?", arrayOf(id, carId)) == 1)
        db.removeUnusedLinkedReading(carId, previous.readingId)
    }.also { onChanged() }

    private fun requireActiveCar(carId: String) {
        check(db.rawQuery("SELECT archived_at FROM vehicles WHERE id=?", arrayOf(carId)).use {
            it.moveToFirst() && it.isNull(0)
        }) { "Car is missing or archived." }
    }
}

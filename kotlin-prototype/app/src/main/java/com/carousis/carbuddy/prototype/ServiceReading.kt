package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal fun SQLiteDatabase.linkedReading(
    carId: String, date: String, km: Long, timestamp: Long, currentDate: String,
    source: String = "service", replacingReadingId: String? = null
): String {
    // When replacing an exclusively owned reading on the same day, keep its chronological
    // position. Manual/shared readings remain intact and exact observations are still reused.
    val previous = replacingReadingId?.let { id -> vehicleReadings(carId).firstOrNull { it.id == id } }
    removeUnusedLinkedReading(carId, replacingReadingId)
    val readings = vehicleReadings(carId)
    readings.firstOrNull { it.date == date && it.km == km }?.let { return it.id }
    val originalSequence = previous?.takeIf { old -> old.date == date && readings.none { it.id == old.id } }?.sequence
    val sequence = originalSequence ?: ((readings.maxOfOrNull { it.sequence } ?: 0) + 1)
    val reading = Reading(UUID.randomUUID().toString(), date, km, sequence, source)
    if (originalSequence != null) {
        // Correcting an exclusively owned same-day reading retains its known position.
        validateChronology(readings, reading, currentDate)
    } else {
        // A forgotten event can occur earlier than a later reading on the same date.
        // Update only sequence metadata, never the existing reading IDs/km/timestamps.
        for (shifted in planNewLinkedReading(readings, reading, currentDate)) {
            check(update("odometer_readings", ContentValues().apply { put("sequence", shifted.sequence) },
                "id=? AND vehicle_id=?", arrayOf(shifted.id, carId)) == 1)
        }
    }
    insertOrThrow("odometer_readings", null, ContentValues().apply {
        put("id", reading.id); put("vehicle_id", carId); put("reading_date", date)
        put("reading_km", km); put("sequence", reading.sequence); put("source", reading.source)
        put("created_at", timestamp); put("updated_at", timestamp)
    })
    return reading.id
}

internal fun SQLiteDatabase.removeUnusedLinkedReading(carId: String, readingId: String?) {
    if (readingId == null) return
    delete("odometer_readings", """
        id=? AND vehicle_id=? AND source IN ('service','fuel')
        AND NOT EXISTS (SELECT 1 FROM service_records WHERE odometer_reading_id=odometer_readings.id)
        AND NOT EXISTS (SELECT 1 FROM maintenance_events WHERE odometer_reading_id=odometer_readings.id)
        AND NOT EXISTS (SELECT 1 FROM fuel_records WHERE odometer_reading_id=odometer_readings.id)
        AND (SELECT count(*) FROM odometer_readings WHERE vehicle_id=?) > 1
    """.trimIndent(), arrayOf(readingId, carId, carId))
}

package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal fun SQLiteDatabase.linkedReading(carId: String, date: String, km: Long, timestamp: Long, currentDate: String, source: String = "service"): String {
    val readings = vehicleReadings(carId)
    readings.firstOrNull { it.date == date && it.km == km }?.let { return it.id }
    val reading = Reading(UUID.randomUUID().toString(), date, km,
        (readings.maxOfOrNull { it.sequence } ?: 0) + 1, source)
    validateChronology(readings, reading, currentDate)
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

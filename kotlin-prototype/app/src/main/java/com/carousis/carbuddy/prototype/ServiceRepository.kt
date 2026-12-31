package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal class ServiceRepository(
    private val db: SQLiteDatabase,
    private val currentDate: () -> String = ::today,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 }
) {
    private val maintenance = MaintenanceRepository(db, currentDate, now)

    fun maintenanceOptions(carId: String): List<ServiceMaintenanceOption> {
        val schedules = maintenance.schedules(carId).associateBy { it.id }
        return maintenance.dashboard(carId).filtered(DashboardFilter.ALL).map {
            ServiceMaintenanceOption(schedules.getValue(it.id), it.status)
        }
    }

    fun records(carId: String): List<ServiceRecord> = db.rawQuery("""
        SELECT s.id, s.service_date, r.reading_km, s.workshop_name, s.notes, s.odometer_reading_id,
            CASE WHEN s.complaint IS NULL
                AND (s.odometer_reading_id IS NULL OR r.id IS NOT NULL)
                AND NOT EXISTS (
                    SELECT 1 FROM maintenance_events e JOIN maintenance_schedules m ON m.id=e.schedule_id
                    WHERE e.service_record_id=s.id AND (m.vehicle_id<>s.vehicle_id
                        OR e.completed_date<>s.service_date OR e.odometer_reading_id IS NOT s.odometer_reading_id
                        OR e.notes IS NOT s.notes))
                AND NOT EXISTS (SELECT 1 FROM service_attachments WHERE service_record_id=s.id)
                AND NOT EXISTS (SELECT 1 FROM repair_issues WHERE service_record_id=s.id)
                AND NOT EXISTS (SELECT 1 FROM service_items WHERE service_record_id=s.id
                    AND (category='other' OR brand IS NOT NULL OR part_number IS NOT NULL
                        OR supplier IS NOT NULL OR spare_part_id IS NOT NULL OR notes IS NOT NULL))
                THEN 1 ELSE 0 END
        FROM service_records s
        LEFT JOIN odometer_readings r ON r.id=s.odometer_reading_id AND r.vehicle_id=s.vehicle_id
            AND r.reading_date=s.service_date
        WHERE s.vehicle_id=? ORDER BY s.service_date DESC, s.created_at DESC, s.id DESC
    """.trimIndent(), arrayOf(carId)).use { c ->
        buildList {
            while (c.moveToNext()) {
                val editable = c.getInt(6) == 1
                add(ServiceRecord(c.getString(0), c.getString(1), if (c.isNull(2)) null else c.getLong(2),
                    c.getString(3), c.getString(4), c.getString(5), editable,
                    if (editable) items(c.getString(0)) else emptyList(), linkedSchedules(c.getString(0))))
            }
        }
    }

    private fun linkedSchedules(id: String): Set<String> = db.rawQuery(
        "SELECT schedule_id FROM maintenance_events WHERE service_record_id=?", arrayOf(id)
    ).use { c -> buildSet { while (c.moveToNext()) add(c.getString(0)) } }

    private fun items(id: String): List<ServiceItem> = db.rawQuery(
        "SELECT name,category,quantity_milli,unit_price FROM service_items WHERE service_record_id=? ORDER BY rowid",
        arrayOf(id)
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(ServiceItem(c.getString(0),
                ItemCategory.entries.first { it.key == c.getString(1) }, c.getLong(2),
                if (c.isNull(3)) null else c.getLong(3)))
        }
    }

    fun save(carId: String, date: String, km: Long?, workshop: String?, notes: String?,
             items: List<ServiceItem>, id: String? = null, scheduleIds: Set<String>? = null): String = db.inTransaction {
        check(db.rawQuery("SELECT archived_at FROM vehicles WHERE id=?", arrayOf(carId)).use {
            it.moveToFirst() && it.isNull(0)
        }) { "Car is missing or archived." }
        validateHistoryDate(date, currentDate())
        val actualKm = requireNotNull(km) { "Enter the actual odometer reading." }
        require(actualKm in 0..999999999) { "Enter a valid nonnegative odometer reading." }
        serviceTotal(items)
        val previous = id?.let { records(carId).singleOrNull { record -> record.id == it && record.editable }
            ?: error("This service cannot be changed here.") }
        // A missing selection on edit retains existing links; explicit empty means remove all.
        val oldSchedules = previous?.scheduleIds.orEmpty()
        val selected = scheduleIds ?: oldSchedules
        val schedules = maintenance.schedules(carId).associateBy { it.id }
        for (scheduleId in selected) {
            val schedule = schedules[scheduleId] ?: error("Schedule not found for this car.")
            check(schedule.plan.enabled || scheduleId in oldSchedules) { "This schedule is disabled." }
        }
        val histories = (oldSchedules + selected).associateWith { maintenance.completionHistory(carId, it) }
        for (scheduleId in selected) {
            require(histories.getValue(scheduleId).none {
                (id == null || it.serviceId != id) && it.date == date && it.km == actualKm
            }) { "This completion is already recorded: ${schedules.getValue(scheduleId).plan.name}." }
        }
        val serviceId = id ?: UUID.randomUUID().toString()
        val timestamp = now()
        val unchanged = previous != null && previous.date == date && previous.km == actualKm
        if (previous != null && !unchanged) {
            val detach = ContentValues().apply { putNull("odometer_reading_id") }
            db.update("maintenance_events", detach, "service_record_id=?", arrayOf(serviceId))
            check(db.update("service_records", detach, "id=? AND vehicle_id=?", arrayOf(serviceId, carId)) == 1)
            db.removeUnusedServiceReading(carId, previous.readingId)
        }
        val readingId = if (unchanged) previous!!.readingId!! else db.serviceReading(carId, date, actualKm, timestamp, currentDate())
        val values = ContentValues().apply {
            put("service_date", date); put("odometer_reading_id", readingId)
            put("workshop_name", workshop?.trim()?.ifEmpty { null })
            put("notes", notes?.trim()?.ifEmpty { null }); put("updated_at", timestamp)
        }
        if (previous == null) {
            values.put("id", serviceId); values.put("vehicle_id", carId); values.put("created_at", timestamp)
            db.insertOrThrow("service_records", null, values)
        } else {
            check(db.update("service_records", values, "id=? AND vehicle_id=?", arrayOf(serviceId, carId)) == 1)
            db.delete("service_items", "service_record_id=?", arrayOf(serviceId))
        }
        for (item in items) db.insertOrThrow("service_items", null, ContentValues().apply {
            put("id", UUID.randomUUID().toString()); put("service_record_id", serviceId)
            put("name", item.name.trim()); put("category", item.category.key)
            put("quantity_milli", item.quantityMilli); put("unit_price", item.unitPrice)
        })
        // Retain event IDs for unchanged selections; remove only unchecked events.
        for (scheduleId in oldSchedules - selected) {
            check(db.delete("maintenance_events", "service_record_id=? AND schedule_id=?",
                arrayOf(serviceId, scheduleId)) == 1)
        }
        for (scheduleId in selected) {
            val event = ContentValues().apply {
                put("completed_date", date); put("odometer_reading_id", readingId)
                put("notes", notes?.trim()?.ifEmpty { null }); put("updated_at", timestamp)
            }
            if (scheduleId in oldSchedules) {
                check(db.update("maintenance_events", event, "service_record_id=? AND schedule_id=?",
                    arrayOf(serviceId, scheduleId)) == 1)
            } else {
                event.put("id", UUID.randomUUID().toString())
                event.put("service_record_id", serviceId); event.put("schedule_id", scheduleId)
                event.put("created_at", timestamp)
                db.insertOrThrow("maintenance_events", null, event)
            }
        }
        for ((scheduleId, history) in histories) {
            maintenance.clearCycleIfChanged(carId, scheduleId, history.firstOrNull()?.basis)
        }
        serviceId
    }
}

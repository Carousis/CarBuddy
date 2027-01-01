package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal data class Completion(
    val id: String, val date: String, val km: Long?, val notes: String?,
    val serviceId: String?, val readingId: String?, val correctable: Boolean
) {
    val basis get() = Triple(id, date, km)
}

internal class MaintenanceRepository(
    private val db: SQLiteDatabase,
    private val currentDate: () -> String = ::today,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 },
    private val onChanged: () -> Unit = {}
) {
    private fun <T> write(action: () -> T): T = db.inTransaction(action).also { onChanged() }

    fun templates(): List<ScheduleTemplate> = db.rawQuery(
        "SELECT * FROM maintenance_templates ORDER BY name, id", null
    ).use { c -> buildList { while (c.moveToNext()) add(ScheduleTemplate(c.string("id")!!, c.plan(false))) } }

    fun scheduleTemplates(carId: String): List<ScheduleTemplate> {
        val used = schedules(carId).mapNotNull { it.templateId }.toSet()
        return templates().map { it.copy(added = it.id in used) }
    }

    fun saveTemplate(plan: MaintenancePlan, id: String? = null): String {
        plan.validate(currentDate())
        val key = id ?: UUID.randomUUID().toString()
        val values = plan.values().apply { put("id", key) }
        if (id == null) db.insertOrThrow("maintenance_templates", null, values)
        else check(db.update("maintenance_templates", values, "id=?", arrayOf(key)) == 1) { "Template not found." }
        return key
    }

    fun schedules(carId: String): List<Schedule> = db.rawQuery(
        "SELECT * FROM maintenance_schedules WHERE vehicle_id=? ORDER BY name, id", arrayOf(carId)
    ).use { c -> buildList { while (c.moveToNext()) add(c.schedule()) } }

    fun saveSchedule(carId: String, plan: MaintenancePlan, id: String? = null, templateId: String? = null): String =
        write {
            plan.validate(currentDate())
            check(!archived(carId)) { "This car is archived." }
            val previous = id?.let { schedule(carId, it) }
            if (previous == null && templateId != null) {
                check(templates().any { it.id == templateId }) { "Template not found." }
                check(schedules(carId).none { it.templateId == templateId }) { "This template has already been added to this car." }
            }
            val key = id ?: UUID.randomUUID().toString()
            val values = plan.values().apply {
                put("initial_date", plan.initialDate); put("initial_km", plan.initialKm)
                put("enabled", if (plan.enabled) 1 else 0); put("updated_at", now())
            }
            if (previous == null) {
                values.put("id", key); values.put("vehicle_id", carId)
                values.put("template_id", templateId); values.put("created_at", now())
                db.insertOrThrow("maintenance_schedules", null, values)
            } else {
                check(db.update("maintenance_schedules", values, "id=? AND vehicle_id=?", arrayOf(key, carId)) == 1)
                if (previous.plan.cycleChanged(plan)) clearCycle(key)
            }
            key
        }

    fun setScheduleEnabled(carId: String, scheduleId: String, enabled: Boolean) = write {
        check(!archived(carId)) { "This car is archived." }
        val previous = schedule(carId, scheduleId)
        if (previous.plan.enabled != enabled) {
            val values = ContentValues().apply { put("enabled", if (enabled) 1 else 0); put("updated_at", now()) }
            check(db.update("maintenance_schedules", values, "id=? AND vehicle_id=?", arrayOf(scheduleId, carId)) == 1)
            clearCycle(scheduleId)
        }
    }

    fun completionHistory(carId: String, scheduleId: String): List<Completion> {
        schedule(carId, scheduleId)
        return db.rawQuery("""
            SELECT e.id, e.completed_date, r.reading_km, e.notes, e.service_record_id, e.odometer_reading_id,
                CASE WHEN s.id IS NOT NULL AND s.vehicle_id=? AND s.service_date=e.completed_date
                    AND s.odometer_reading_id IS e.odometer_reading_id AND s.notes IS e.notes
                    AND (e.odometer_reading_id IS NULL OR r.id IS NOT NULL)
                    AND s.workshop_name IS NULL AND s.complaint IS NULL
                    AND NOT EXISTS (SELECT 1 FROM maintenance_events other WHERE other.service_record_id=s.id AND other.id<>e.id)
                    AND NOT EXISTS (SELECT 1 FROM service_items WHERE service_record_id=s.id)
                    AND NOT EXISTS (SELECT 1 FROM service_attachments WHERE service_record_id=s.id)
                    AND NOT EXISTS (SELECT 1 FROM repair_issues WHERE service_record_id=s.id)
                THEN 1 ELSE 0 END AS correctable
            FROM maintenance_events e
            LEFT JOIN service_records s ON s.id=e.service_record_id
            LEFT JOIN odometer_readings r ON r.id=e.odometer_reading_id AND r.vehicle_id=?
                AND r.reading_date=e.completed_date
            WHERE e.schedule_id=?
            ORDER BY e.completed_date DESC, r.sequence DESC, e.created_at DESC, e.id DESC
        """.trimIndent(), arrayOf(carId, carId, scheduleId)).use { c ->
            buildList {
                while (c.moveToNext()) add(Completion(
                    c.string("id")!!, c.string("completed_date")!!, c.long("reading_km"),
                    c.string("notes"), c.string("service_record_id"), c.string("odometer_reading_id"),
                    c.long("correctable") == 1L
                ))
            }
        }
    }

    // Quick Complete requires an actual reading; older nullable history remains readable.
    fun saveCompletion(carId: String, scheduleId: String, date: String, km: Long?,
                       notes: String?, completionId: String? = null): String = write {
        check(!archived(carId)) { "This car is archived." }
        val plan = schedule(carId, scheduleId).plan
        check(completionId != null || plan.enabled) { "This schedule is disabled." }
        validateHistoryDate(date, currentDate())
        val actualKm = requireNotNull(km) { "Enter the actual odometer reading." }
        require(actualKm in 0..999999999) { "Enter a valid nonnegative odometer reading." }
        val history = completionHistory(carId, scheduleId)
        val previous = completionId?.let { id ->
            history.singleOrNull { it.id == id && it.correctable } ?: error("This completion cannot be changed.")
        }
        require(history.none { it.id != completionId && it.date == date && it.km == km }) {
            "This completion is already recorded."
        }
        val timestamp = now()
        val id = previous?.id ?: UUID.randomUUID().toString()
        val serviceId = previous?.serviceId ?: UUID.randomUUID().toString()
        val unchangedReading = previous != null && previous.date == date && previous.km == km
        if (previous != null && !unchangedReading) {
            val detach = ContentValues().apply { putNull("odometer_reading_id") }
            check(db.update("maintenance_events", detach, "id=?", arrayOf(id)) == 1)
            check(db.update("service_records", detach, "id=?", arrayOf(serviceId)) == 1)
        }
        val readingId = if (unchangedReading) previous!!.readingId
            else db.linkedReading(carId, date, actualKm, timestamp, currentDate(), replacingReadingId = previous?.readingId)
        val service = ContentValues().apply {
            put("service_date", date); put("odometer_reading_id", readingId)
            put("notes", notes?.trim()?.ifEmpty { null }); put("updated_at", timestamp)
        }
        val event = ContentValues().apply {
            put("completed_date", date); put("odometer_reading_id", readingId)
            put("notes", notes?.trim()?.ifEmpty { null }); put("updated_at", timestamp)
        }
        if (previous == null) {
            service.put("id", serviceId); service.put("vehicle_id", carId); service.put("created_at", timestamp)
            db.insertOrThrow("service_records", null, service)
            event.put("id", id); event.put("schedule_id", scheduleId)
            event.put("service_record_id", serviceId); event.put("created_at", timestamp)
            db.insertOrThrow("maintenance_events", null, event)
        } else {
            check(db.update("service_records", service, "id=? AND vehicle_id=?", arrayOf(serviceId, carId)) == 1)
            check(db.update("maintenance_events", event, "id=? AND schedule_id=?", arrayOf(id, scheduleId)) == 1)
        }
        clearCycleIfChanged(carId, scheduleId, history.firstOrNull()?.basis)
        id
    }

    fun removeCompletion(carId: String, scheduleId: String, completionId: String) = write {
        check(!archived(carId)) { "This car is archived." }
        val history = completionHistory(carId, scheduleId)
        val previous = history.singleOrNull { it.id == completionId && it.correctable }
            ?: error("This completion cannot be removed.")
        // Foreign key cascade removes only the one linked maintenance event.
        check(db.delete("service_records", "id=? AND vehicle_id=?", arrayOf(previous.serviceId!!, carId)) == 1)
        db.removeUnusedLinkedReading(carId, previous.readingId)
        clearCycleIfChanged(carId, scheduleId, history.firstOrNull()?.basis)
    }

    fun due(carId: String, scheduleId: String) = scheduleDetail(carId, scheduleId).entry.due

    fun scheduleDetail(carId: String, scheduleId: String): ScheduleDetail = db.inTransaction {
        detail(carId, archived(carId), schedule(carId, scheduleId), currentKm(carId), currentDate())
    }

    // K3 refreshes this snapshot at navigation, app resume, and successful writes.
    fun dashboard(carId: String): MaintenanceDashboard = db.inTransaction {
        val isArchived = archived(carId)
        val km = currentKm(carId)
        val date = currentDate()
        MaintenanceDashboard(km, schedules(carId).map {
            val snapshot = detail(carId, isArchived, it, km, date)
            snapshot.entry.copy(progress = maintenanceProgress(snapshot, date))
        })
    }

    fun reminderDetails(carId: String, date: String): List<ScheduleDetail> = db.inTransaction {
        val isArchived = archived(carId)
        val km = currentKm(carId)
        schedules(carId).map { detail(carId, isArchived, it, km, date) }
    }

    private fun detail(carId: String, archived: Boolean, schedule: Schedule, km: Long?, date: String): ScheduleDetail {
        val completion = db.rawQuery("""
            SELECT e.id, e.completed_date, e.odometer_reading_id FROM maintenance_events e
            LEFT JOIN odometer_readings r ON r.id=e.odometer_reading_id AND r.vehicle_id=?
                AND r.reading_date=e.completed_date
            WHERE e.schedule_id=?
            ORDER BY e.completed_date DESC, r.sequence DESC, e.created_at DESC, e.id DESC LIMIT 1
        """.trimIndent(), arrayOf(carId, schedule.id)).use { c ->
            if (c.moveToFirst()) Triple(c.getString(0)!!, c.getString(1)!!, c.getString(2)) else null
        }
        val completedKm = if (completion != null && completion.third != null) {
            val id = completion.third!!
            db.rawQuery("SELECT reading_km FROM odometer_readings WHERE id=? AND vehicle_id=? AND reading_date=?",
                arrayOf(id, carId, completion.second)).use { c ->
                check(c.moveToFirst()) { "Invalid completion mileage reference." }
                c.getLong(0)
            }
        } else null
        val plan = schedule.plan.copy(enabled = schedule.plan.enabled && !archived)
        val original = calculateMaintenanceDue(plan, date, km, completion?.second, completedKm)
        val result = db.rawQuery("SELECT * FROM maintenance_adjustments WHERE schedule_id=?",
            arrayOf(schedule.id)).use { c ->
            if (c.moveToFirst() && c.string("baseline_event_id") == completion?.first &&
                c.string("original_due_date") == original.originalDate && c.long("original_due_km") == original.originalKm) {
                calculateMaintenanceDue(plan, date, km, completion?.second, completedKm,
                    c.string("adjusted_due_date"), c.long("adjusted_due_km"))
            } else original
        }
        return ScheduleDetail(plan, MaintenanceEntry(schedule.id, plan.name, plan.enabled, result,
            snoozedUntil(schedule.id, completion?.first), templateId = schedule.templateId), km, archived, completion?.second, completedKm, completion?.first)
    }

    fun snooze(carId: String, scheduleId: String, expectedCycle: String, until: Long) = write {
        val detail = detail(carId, archived(carId), schedule(carId, scheduleId), currentKm(carId), currentDate())
        check(detail.plan.enabled && !detail.archived) { "This schedule is unavailable or disabled." }
        check(reminderCycle(detail) == expectedCycle) { "This maintenance cycle changed. Open it again." }
        require(until > now()) { "Choose a future reminder date." }
        val values = ContentValues().apply {
            put("schedule_id", scheduleId)
            put("baseline_event_id", detail.completionId)
            put("snoozed_until", until)
        }
        check(db.insertWithOnConflict("maintenance_snoozes", null, values, SQLiteDatabase.CONFLICT_REPLACE) != -1L)
    }

    fun cancelSnooze(carId: String, scheduleId: String, expectedCycle: String) = write {
        val detail = detail(carId, archived(carId), schedule(carId, scheduleId), currentKm(carId), currentDate())
        check(detail.plan.enabled && !detail.archived) { "This schedule is unavailable or disabled." }
        check(reminderCycle(detail) == expectedCycle) { "This maintenance cycle changed. Open it again." }
        db.delete("maintenance_snoozes", "schedule_id=?", arrayOf(scheduleId))
    }

    private fun snoozedUntil(scheduleId: String, completionId: String?): Long? = db.rawQuery(
        "SELECT baseline_event_id, snoozed_until FROM maintenance_snoozes WHERE schedule_id=?", arrayOf(scheduleId)
    ).use { c ->
        if (c.moveToFirst() && c.getString(0) == completionId && c.getLong(1) > now()) c.getLong(1) else null
    }

    private fun archived(carId: String): Boolean = db.rawQuery("SELECT archived_at FROM vehicles WHERE id=?",
        arrayOf(carId)).use { c -> check(c.moveToFirst()) { "Car not found." }; !c.isNull(0) }

    private fun schedule(carId: String, id: String): Schedule = db.rawQuery(
        "SELECT * FROM maintenance_schedules WHERE vehicle_id=? AND id=?", arrayOf(carId, id)
    ).use { c -> check(c.moveToFirst()) { "Schedule not found for this car." }; c.schedule() }

    private fun currentKm(carId: String): Long? = db.rawQuery("""
        SELECT reading_km FROM odometer_readings WHERE vehicle_id=?
        ORDER BY reading_date DESC, sequence DESC, id DESC LIMIT 1
    """.trimIndent(), arrayOf(carId)).use { c -> if (c.moveToFirst()) c.getLong(0) else null }

    fun clearCycleIfChanged(carId: String, scheduleId: String, previous: Triple<String, String, Long?>?) {
        if (previous != completionHistory(carId, scheduleId).firstOrNull()?.basis) clearCycle(scheduleId)
    }

    private fun clearCycle(id: String) {
        db.delete("maintenance_adjustments", "schedule_id=?", arrayOf(id))
        db.delete("maintenance_snoozes", "schedule_id=?", arrayOf(id))
    }

    private fun MaintenancePlan.values() = ContentValues().apply {
        put("name", name.trim()); put("interval_km", intervalKm); put("interval_value", intervalValue)
        put("interval_unit", intervalUnit); put("warning_km", warningKm); put("warning_days", warningDays)
    }

    private fun Cursor.string(name: String): String? = getString(getColumnIndexOrThrow(name))
    private fun Cursor.long(name: String): Long? = getColumnIndexOrThrow(name).let { if (isNull(it)) null else getLong(it) }
    private fun Cursor.plan(isSchedule: Boolean) = MaintenancePlan(
        name = string("name")!!, intervalKm = long("interval_km"), intervalValue = long("interval_value")?.toInt(),
        intervalUnit = string("interval_unit"), warningKm = long("warning_km")!!, warningDays = long("warning_days")!!.toInt(),
        initialDate = if (isSchedule) string("initial_date") else null,
        initialKm = if (isSchedule) long("initial_km") else null,
        enabled = !isSchedule || long("enabled") == 1L)
    private fun Cursor.schedule() = Schedule(string("id")!!, string("template_id"), plan(true))
}

package com.carousis.carbuddy.prototype

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal class MaintenanceRepository(
    private val db: SQLiteDatabase,
    private val currentDate: () -> String = ::today,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 }
) {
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
        db.inTransaction {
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

    fun setScheduleEnabled(carId: String, scheduleId: String, enabled: Boolean) = db.inTransaction {
        check(!archived(carId)) { "This car is archived." }
        val previous = schedule(carId, scheduleId)
        if (previous.plan.enabled != enabled) {
            val values = ContentValues().apply { put("enabled", if (enabled) 1 else 0); put("updated_at", now()) }
            check(db.update("maintenance_schedules", values, "id=? AND vehicle_id=?", arrayOf(scheduleId, carId)) == 1)
            clearCycle(scheduleId)
        }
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
        MaintenanceDashboard(km, schedules(carId).map { detail(carId, isArchived, it, km, date).entry })
    }

    private fun detail(carId: String, archived: Boolean, schedule: Schedule, km: Long?, date: String): ScheduleDetail {
        val completion = db.rawQuery("""
            SELECT id, completed_date, odometer_reading_id FROM maintenance_events WHERE schedule_id=?
            ORDER BY completed_date DESC, created_at DESC, id DESC LIMIT 1
        """.trimIndent(), arrayOf(schedule.id)).use { c ->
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
        return ScheduleDetail(plan, MaintenanceEntry(schedule.id, plan.name, plan.enabled, result), km,
            archived, completion?.second, completedKm)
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

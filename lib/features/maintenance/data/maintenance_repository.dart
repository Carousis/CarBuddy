import 'package:drift/drift.dart';
import 'package:uuid/uuid.dart';

import '../../../core/database/app_database.dart';
import '../domain/maintenance_plan.dart';

class MaintenanceRepository {
  MaintenanceRepository(this.db, {DateTime Function()? now})
    : _now = now ?? DateTime.now;

  final AppDatabase db;
  final DateTime Function() _now;
  final _uuid = const Uuid();

  Future<List<MaintenanceTemplate>> templates() => (db.select(
    db.maintenanceTemplates,
  )..orderBy([(row) => OrderingTerm.asc(row.name)])).get();

  Future<String> saveTemplate(MaintenancePlan plan, {String? id}) async {
    plan.validate(_now());
    final template = MaintenanceTemplatesCompanion.insert(
      id: id ?? _uuid.v4(),
      name: plan.name.trim(),
      intervalKm: Value(plan.intervalKm),
      intervalValue: Value(plan.intervalValue),
      intervalUnit: Value(plan.intervalUnit),
      warningKm: Value(plan.warningKm),
      warningDays: Value(plan.warningDays),
    );
    if (id == null) {
      await db.into(db.maintenanceTemplates).insert(template);
    } else {
      final count = await (db.update(
        db.maintenanceTemplates,
      )..where((row) => row.id.equals(id))).write(template);
      if (count != 1) throw StateError('Template not found.');
    }
    return template.id.value;
  }

  Future<List<MaintenanceSchedule>> schedules(String vehicleId) =>
      (db.select(db.maintenanceSchedules)
            ..where((row) => row.vehicleId.equals(vehicleId))
            ..orderBy([(row) => OrderingTerm.asc(row.name)]))
          .get();

  Future<String> saveSchedule(
    String vehicleId,
    MaintenancePlan plan, {
    String? id,
  }) => db.transaction(() async {
    final now = _now();
    plan.validate(now);
    final car = await _vehicle(vehicleId);
    if (car.archivedAt != null) throw StateError('This car is archived.');
    final previous = id == null ? null : await _schedule(vehicleId, id);
    final row = MaintenanceSchedulesCompanion.insert(
      id: id ?? _uuid.v4(),
      vehicleId: vehicleId,
      name: plan.name.trim(),
      intervalKm: Value(plan.intervalKm),
      intervalValue: Value(plan.intervalValue),
      intervalUnit: Value(plan.intervalUnit),
      initialDate: Value(plan.initialDate),
      initialKm: Value(plan.initialKm),
      warningKm: Value(plan.warningKm),
      warningDays: Value(plan.warningDays),
      enabled: Value(plan.enabled),
      createdAt: previous?.createdAt ?? now.toUtc(),
      updatedAt: now.toUtc(),
    );
    if (previous == null) {
      await db.into(db.maintenanceSchedules).insert(row);
    } else {
      await (db.update(
        db.maintenanceSchedules,
      )..where((s) => s.id.equals(previous.id))).write(row);
      if (previous.intervalKm != plan.intervalKm ||
          previous.intervalValue != plan.intervalValue ||
          previous.intervalUnit != plan.intervalUnit ||
          previous.initialDate != plan.initialDate ||
          previous.initialKm != plan.initialKm ||
          previous.enabled != plan.enabled) {
        await (db.delete(
          db.maintenanceAdjustments,
        )..where((a) => a.scheduleId.equals(previous.id))).go();
        await (db.delete(
          db.maintenanceSnoozes,
        )..where((s) => s.scheduleId.equals(previous.id))).go();
      }
    }
    return row.id.value;
  });

  Future<MaintenanceDue> due(String vehicleId, String scheduleId) =>
      db.transaction(() async {
        final car = await _vehicle(vehicleId);
        final schedule = await _schedule(vehicleId, scheduleId);
        final current =
            await (db.select(db.odometerReadings)
                  ..where((row) => row.vehicleId.equals(vehicleId))
                  ..orderBy([
                    (row) => OrderingTerm.desc(row.readingDate),
                    (row) => OrderingTerm.desc(row.sequence),
                    (row) => OrderingTerm.desc(row.id),
                  ])
                  ..limit(1))
                .getSingleOrNull();
        final latest =
            await (db.select(db.maintenanceEvents)
                  ..where((row) => row.scheduleId.equals(scheduleId))
                  ..orderBy([
                    (row) => OrderingTerm.desc(row.completedDate),
                    (row) => OrderingTerm.desc(row.createdAt),
                    (row) => OrderingTerm.desc(row.id),
                  ])
                  ..limit(1))
                .getSingleOrNull();
        int? completedKm;
        if (latest != null && latest.odometerReadingId != null) {
          final reading =
              await (db.select(db.odometerReadings)..where(
                    (row) =>
                        row.id.equals(latest.odometerReadingId!) &
                        row.vehicleId.equals(vehicleId),
                  ))
                  .getSingleOrNull();
          if (reading == null || reading.readingDate != latest.completedDate) {
            throw StateError('Invalid completion mileage reference.');
          }
          completedKm = reading.readingKm;
        }
        final plan = MaintenancePlan(
          name: schedule.name,
          intervalKm: schedule.intervalKm,
          intervalValue: schedule.intervalValue,
          intervalUnit: schedule.intervalUnit,
          initialDate: schedule.initialDate,
          initialKm: schedule.initialKm,
          warningKm: schedule.warningKm,
          warningDays: schedule.warningDays,
          enabled: schedule.enabled && car.archivedAt == null,
        );
        final today = _now();
        final original = calculateMaintenanceDue(
          plan,
          today: today,
          currentKm: current?.readingKm,
          completedDate: latest?.completedDate,
          completedKm: completedKm,
        );
        final adjustment = await (db.select(
          db.maintenanceAdjustments,
        )..where((row) => row.scheduleId.equals(scheduleId))).getSingleOrNull();
        // A stale override must not affect a newly completed or edited cycle.
        if (adjustment == null ||
            adjustment.baselineEventId != latest?.id ||
            adjustment.originalDueDate != original.originalDate ||
            adjustment.originalDueKm != original.originalKm) {
          return original;
        }
        return calculateMaintenanceDue(
          plan,
          today: today,
          currentKm: current?.readingKm,
          completedDate: latest?.completedDate,
          completedKm: completedKm,
          adjustedDate: adjustment.adjustedDueDate,
          adjustedKm: adjustment.adjustedDueKm,
        );
      });

  Future<Vehicle> _vehicle(String id) async {
    final row = await (db.select(
      db.vehicles,
    )..where((row) => row.id.equals(id))).getSingleOrNull();
    if (row == null) throw StateError('Car not found.');
    return row;
  }

  Future<MaintenanceSchedule> _schedule(String vehicleId, String id) async {
    final row =
        await (db.select(db.maintenanceSchedules)..where(
              (row) => row.id.equals(id) & row.vehicleId.equals(vehicleId),
            ))
            .getSingleOrNull();
    if (row == null) throw StateError('Schedule not found for this car.');
    return row;
  }
}

import 'package:drift/drift.dart';
import 'package:uuid/uuid.dart';

import '../../../core/database/app_database.dart';
import '../domain/maintenance_dashboard.dart';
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

  Future<List<ScheduleTemplate>> scheduleTemplates(String vehicleId) async {
    final used = (await schedules(vehicleId))
        .map((row) => row.templateId)
        .toSet();
    return [
      for (final template in await templates())
        ScheduleTemplate(
          template.id,
          MaintenancePlan(
            name: template.name,
            intervalKm: template.intervalKm,
            intervalValue: template.intervalValue,
            intervalUnit: template.intervalUnit,
            warningKm: template.warningKm,
            warningDays: template.warningDays,
          ),
          added: used.contains(template.id),
        ),
    ];
  }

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
    String? templateId,
  }) => db.transaction(() async {
    final now = _now();
    plan.validate(now);
    final car = await _vehicle(vehicleId);
    if (car.archivedAt != null) throw StateError('This car is archived.');
    final previous = id == null ? null : await _schedule(vehicleId, id);
    if (previous == null && templateId != null) {
      final template = await (db.select(
        db.maintenanceTemplates,
      )..where((row) => row.id.equals(templateId))).getSingleOrNull();
      if (template == null) throw StateError('Template not found.');
      if ((await schedules(vehicleId))
          .any((row) => row.templateId == templateId)) {
        throw StateError('This template has already been added to this car.');
      }
    }
    final row = MaintenanceSchedulesCompanion.insert(
      templateId: Value(previous == null ? templateId : previous.templateId),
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
        await _clearCycle(previous.id);
      }
    }
    return row.id.value;
  });

  Future<MaintenanceDue> due(String vehicleId, String scheduleId) async =>
      (await scheduleDetail(vehicleId, scheduleId)).entry.due;

  Future<ScheduleDetail> scheduleDetail(String vehicleId, String scheduleId) =>
      db.transaction(() async {
        final car = await _vehicle(vehicleId);
        final schedule = await _schedule(vehicleId, scheduleId);
        return _detail(car, schedule, await _currentKm(vehicleId), _now());
      });

  Future<void> setScheduleEnabled(
    String vehicleId,
    String scheduleId,
    bool enabled,
  ) => db.transaction(() async {
    final car = await _vehicle(vehicleId);
    if (car.archivedAt != null) throw StateError('This car is archived.');
    final schedule = await _schedule(vehicleId, scheduleId);
    if (schedule.enabled == enabled) return;
    await (db.update(
      db.maintenanceSchedules,
    )..where((row) => row.id.equals(scheduleId))).write(
      MaintenanceSchedulesCompanion(
        enabled: Value(enabled),
        updatedAt: Value(_now().toUtc()),
      ),
    );
    await _clearCycle(scheduleId);
  });

  Future<void> _clearCycle(String scheduleId) async {
    await (db.delete(
      db.maintenanceAdjustments,
    )..where((row) => row.scheduleId.equals(scheduleId))).go();
    await (db.delete(
      db.maintenanceSnoozes,
    )..where((row) => row.scheduleId.equals(scheduleId))).go();
  }

  Stream<MaintenanceDashboard> watchDashboard(String vehicleId) => db
      .customSelect(
        'SELECT 1',
        readsFrom: {
          db.vehicles,
          db.odometerReadings,
          db.maintenanceSchedules,
          db.maintenanceEvents,
          db.maintenanceAdjustments,
        },
      )
      .watch()
      .asyncMap((_) => dashboard(vehicleId));

  Future<MaintenanceDashboard> dashboard(String vehicleId) =>
      db.transaction(() async {
        final car = await _vehicle(vehicleId);
        final currentKm = await _currentKm(vehicleId);
        final today = _now();
        final entries = <MaintenanceDashboardEntry>[];
        for (final schedule in await schedules(vehicleId)) {
          entries.add((await _detail(car, schedule, currentKm, today)).entry);
        }
        return MaintenanceDashboard(currentKm, entries);
      });

  Future<int?> _currentKm(String vehicleId) async {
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
    return current?.readingKm;
  }

  Future<ScheduleDetail> _detail(
    Vehicle car,
    MaintenanceSchedule schedule,
    int? currentKm,
    DateTime today,
  ) async {
    final latest =
        await (db.select(db.maintenanceEvents)
              ..where((row) => row.scheduleId.equals(schedule.id))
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
                    row.vehicleId.equals(car.id),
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
    final original = calculateMaintenanceDue(
      plan,
      today: today,
      currentKm: currentKm,
      completedDate: latest?.completedDate,
      completedKm: completedKm,
    );
    final adjustment = await (db.select(
      db.maintenanceAdjustments,
    )..where((row) => row.scheduleId.equals(schedule.id))).getSingleOrNull();
    // A stale override must not affect a newly completed or edited cycle.
    final due =
        adjustment != null &&
            adjustment.baselineEventId == latest?.id &&
            adjustment.originalDueDate == original.originalDate &&
            adjustment.originalDueKm == original.originalKm
        ? calculateMaintenanceDue(
            plan,
            today: today,
            currentKm: currentKm,
            completedDate: latest?.completedDate,
            completedKm: completedKm,
            adjustedDate: adjustment.adjustedDueDate,
            adjustedKm: adjustment.adjustedDueKm,
          )
        : original;
    return ScheduleDetail(
      plan: plan,
      entry: MaintenanceDashboardEntry(
        schedule.id,
        schedule.name,
        schedule.enabled && car.archivedAt == null,
        due,
      ),
      currentKm: currentKm,
      archived: car.archivedAt != null,
      completedDate: latest?.completedDate,
      completedKm: completedKm,
    );
  }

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

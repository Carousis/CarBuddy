import 'dart:io';

import 'package:carbuddy/core/database/app_database.dart';
import 'package:carbuddy/features/garage/data/garage_repository.dart';
import 'package:carbuddy/features/garage/domain/garage_models.dart';
import 'package:carbuddy/features/maintenance/data/maintenance_repository.dart';
import 'package:carbuddy/features/maintenance/domain/maintenance_plan.dart';
import 'package:drift/drift.dart' show Value;
import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  final now = DateTime(2026, 12, 30);
  const plan = MaintenancePlan(
    name: 'Test oil',
    intervalKm: 5000,
    intervalValue: 6,
    intervalUnit: 'month',
    initialKm: 180000,
    initialDate: '2026-10-01',
    warningKm: 500,
  );

  test('templates are seeded once and user edits survive reopening', () async {
    final dir = await Directory.systemTemp.createTemp('carbuddy_templates_');
    addTearDown(() => dir.delete(recursive: true));
    final file = File('${dir.path}/carbuddy.sqlite');
    final db = AppDatabase(NativeDatabase(file));
    final repo = MaintenanceRepository(db, now: () => now);
    try {
      final examples = await repo.templates();
      expect(examples, hasLength(10));
      final oil = examples.singleWhere((row) => row.name == 'Engine oil');
      await repo.saveTemplate(
        const MaintenancePlan(name: 'My oil', intervalKm: 4000),
        id: oil.id,
      );
    } finally {
      await db.close();
    }
    final reopened = AppDatabase(NativeDatabase(file));
    addTearDown(reopened.close);
    final examples = await MaintenanceRepository(reopened).templates();
    expect(examples, hasLength(10));
    expect(
      examples.singleWhere((row) => row.name == 'My oil').intervalKm,
      4000,
    );
  });

  group('maintenance repository', () {
    late AppDatabase db;
    late GarageRepository garage;
    late MaintenanceRepository repo;
    late String a, b;

    setUp(() async {
      db = AppDatabase(NativeDatabase.memory());
      garage = GarageRepository(db, now: () => now);
      repo = MaintenanceRepository(db, now: () => now);
      await garage.addVehicle(
        const VehicleDetails(brand: 'A', model: 'One', year: 2004),
        185000,
        '2026-12-30',
      );
      await garage.addVehicle(
        const VehicleDetails(brand: 'B', model: 'Two', year: 2010),
        1000,
        '2026-12-30',
      );
      final vehicles = await db.select(db.vehicles).get();
      a = vehicles.singleWhere((row) => row.brand == 'A').id;
      b = vehicles.singleWhere((row) => row.brand == 'B').id;
    });
    tearDown(() => db.close());

    test('template identity is per car and copies values independently', () async {
      final template = (await repo.scheduleTemplates(a)).first;
      const copied = MaintenancePlan(name: 'My task', intervalKm: 4000);
      final id = await repo.saveSchedule(a, copied, templateId: template.id);
      final due = await repo.due(a, id);
      expect(due.status, MaintenanceStatus.notScheduled);
      expect(due.dueKm, isNull);
      expect((await repo.schedules(a)).single.templateId, template.id);
      expect((await repo.scheduleTemplates(a)).first.added, isTrue);
      expect((await repo.scheduleTemplates(b)).first.added, isFalse);
      await expectLater(
        repo.saveSchedule(a, copied, templateId: template.id),
        throwsStateError,
      );
      await repo.saveSchedule(
        a,
        const MaintenancePlan(
          name: 'Disabled',
          intervalKm: 4000,
          enabled: false,
        ),
        id: id,
      );
      await expectLater(
        repo.saveSchedule(a, copied, templateId: template.id),
        throwsStateError,
      );
      await repo.saveSchedule(b, copied, templateId: template.id);
      await repo.saveSchedule(a, copied);
      await repo.saveSchedule(a, copied);
      expect(
        (await repo.schedules(a)).where((row) => row.templateId == null),
        hasLength(2),
      );
      await repo.saveTemplate(
        const MaintenancePlan(name: 'Changed template', intervalKm: 9000),
        id: template.id,
      );
      expect((await repo.schedules(b)).single.intervalKm, 4000);
      await expectLater(
        repo.saveSchedule(a, copied, templateId: 'missing'),
        throwsStateError,
      );
      await expectLater(
        db.customStatement(
          "INSERT INTO maintenance_schedules (id, vehicle_id, template_id, name, interval_km, created_at, updated_at) VALUES ('duplicate', '$a', '${template.id}', 'Duplicate', 4000, 100, 100)",
        ),
        throwsException,
      );
    });

    test(
      'edit and toggle retain template, baseline and completion history',
      () async {
        final template = (await repo.scheduleTemplates(a)).first;
        final id = await repo.saveSchedule(a, plan, templateId: template.id);
        await db
            .into(db.maintenanceEvents)
            .insert(
              MaintenanceEventsCompanion.insert(
                id: 'completion',
                scheduleId: id,
                completedDate: '2026-12-20',
                createdAt: now,
                updatedAt: now,
              ),
            );
        final detail = await repo.scheduleDetail(a, id);
        expect(detail.baselineDate, '2026-12-20');
        expect(detail.baselineKm, isNull);
        expect(detail.entry.due.dueDate, '2027-06-20');
        expect(detail.entry.due.dueKm, isNull);
        await expectLater(
          repo.setScheduleEnabled(b, id, false),
          throwsStateError,
        );
        await repo.setScheduleEnabled(a, id, false);
        expect(
          (await repo.scheduleDetail(a, id)).entry.status.label,
          'Disabled',
        );
        await repo.saveSchedule(
          a,
          MaintenancePlan(
            name: 'Edited oil',
            intervalValue: 3,
            intervalUnit: 'month',
            initialKm: detail.plan.initialKm,
            initialDate: detail.plan.initialDate,
            enabled: false,
          ),
          id: id,
        );
        final stored = (await repo.schedules(a)).single;
        expect(stored.id, id);
        expect(stored.templateId, template.id);
        expect(stored.initialKm, 180000);
        expect(stored.initialDate, '2026-10-01');
        expect(stored.enabled, isFalse);
        expect((await repo.scheduleTemplates(a)).first.added, isTrue);
        expect(await db.select(db.maintenanceEvents).get(), hasLength(1));
        await repo.setScheduleEnabled(a, id, true);
        final enabled = await repo.scheduleDetail(a, id);
        expect(enabled.plan.name, 'Edited oil');
        expect(enabled.entry.due.dueDate, '2027-03-20');
        expect(enabled.entry.enabled, isTrue);
        await garage.archiveVehicle(a);
        await expectLater(
          repo.setScheduleEnabled(a, id, false),
          throwsStateError,
        );
      },
    );

    test(
      'explicit car ownership, current mileage and archived protection',
      () async {
        final id = await repo.saveSchedule(a, plan);
        expect(await repo.schedules(b), isEmpty);
        expect((await repo.due(a, id)).status, MaintenanceStatus.due);
        await expectLater(repo.saveSchedule(b, plan, id: id), throwsStateError);
        await expectLater(repo.due(b, id), throwsStateError);
        await garage.archiveVehicle(a);
        expect((await repo.due(a, id)).status, MaintenanceStatus.notScheduled);
        await expectLater(repo.saveSchedule(a, plan), throwsStateError);
      },
    );

    test('latest chronological completion with missing mileage invalidates old override', () async {
      final id = await repo.saveSchedule(a, plan);
      await db
          .into(db.maintenanceAdjustments)
          .insert(
            MaintenanceAdjustmentsCompanion.insert(
              scheduleId: id,
              originalDueDate: const Value('2027-04-01'),
              originalDueKm: const Value(185000),
              adjustedDueKm: const Value(186000),
              createdAt: now,
            ),
          );
      expect((await repo.due(a, id)).dueKm, 186000);
      await db
          .into(db.maintenanceEvents)
          .insert(
            MaintenanceEventsCompanion.insert(
              id: 'latest',
              scheduleId: id,
              completedDate: '2026-12-20',
              createdAt: now,
              updatedAt: now,
            ),
          );
      await db
          .into(db.maintenanceEvents)
          .insert(
            MaintenanceEventsCompanion.insert(
              id: 'older',
              scheduleId: id,
              completedDate: '2026-11-20',
              createdAt: now.add(const Duration(days: 1)),
              updatedAt: now,
            ),
          );
      final result = await repo.due(a, id);
      expect(result.dueDate, '2027-06-20');
      expect(result.dueKm, isNull);
      expect(result.missingKm, isTrue);
    });

    test(
      'permanent interval edit clears adjustment and snooze atomically',
      () async {
        final id = await repo.saveSchedule(a, plan);
        await db
            .into(db.maintenanceAdjustments)
            .insert(
              MaintenanceAdjustmentsCompanion.insert(
                scheduleId: id,
                originalDueKm: const Value(185000),
                adjustedDueKm: const Value(186000),
                createdAt: now,
              ),
            );
        await db
            .into(db.maintenanceSnoozes)
            .insert(
              MaintenanceSnoozesCompanion.insert(
                scheduleId: id,
                snoozedUntil: now.add(const Duration(days: 1)),
              ),
            );
        await repo.saveSchedule(
          a,
          const MaintenancePlan(
            name: 'Test oil',
            intervalKm: 10000,
            initialKm: 180000,
          ),
          id: id,
        );
        expect(await db.select(db.maintenanceAdjustments).get(), isEmpty);
        expect(await db.select(db.maintenanceSnoozes).get(), isEmpty);
        expect((await repo.due(a, id)).dueKm, 190000);
      },
    );
  });
}

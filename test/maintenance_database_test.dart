import 'dart:io';

import 'package:carbuddy/core/database/app_database.dart';
import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test(
    'v2 file migration preserves garage, readings and active settings',
    () async {
      final dir = await Directory.systemTemp.createTemp('carbuddy_v2_');
      addTearDown(() => dir.delete(recursive: true));
      final file = File('${dir.path}/garage.sqlite');
      // Real on-disk v2 schema (before the v3 tables existed).
      final db = AppDatabase(
        NativeDatabase(
          file,
          setup: (raw) {
            raw.execute('''
        CREATE TABLE vehicles (
          id TEXT NOT NULL PRIMARY KEY, brand TEXT NOT NULL, model TEXT NOT NULL,
          year INTEGER NOT NULL, nickname TEXT, plate TEXT, transmission TEXT,
          engine_capacity INTEGER, fuel_type TEXT, photo_path TEXT,
          purchase_date TEXT, purchase_price INTEGER, archived_at INTEGER,
          created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL
        );
        CREATE TABLE odometer_readings (
          id TEXT NOT NULL PRIMARY KEY,
          vehicle_id TEXT NOT NULL REFERENCES vehicles(id),
          reading_km INTEGER NOT NULL CHECK (reading_km >= 0),
          reading_date TEXT NOT NULL, sequence INTEGER NOT NULL,
          source TEXT NOT NULL DEFAULT 'manual', notes TEXT,
          created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL,
          UNIQUE(vehicle_id, reading_date, reading_km)
        );
        CREATE INDEX odometer_vehicle_date
          ON odometer_readings(vehicle_id, reading_date);
        CREATE TABLE app_settings (
          id TEXT NOT NULL PRIMARY KEY, theme TEXT NOT NULL DEFAULT 'system',
          updated_at INTEGER NOT NULL, active_vehicle_id TEXT REFERENCES vehicles(id)
        );
        INSERT INTO vehicles (id, brand, model, year, photo_path, created_at, updated_at)
          VALUES ('car-a', 'Suzuki', 'Aerio', 2004, 'aerio.jpg', 100, 100),
                 ('car-b', 'Toyota', 'Avanza', 2015, NULL, 100, 100);
        INSERT INTO odometer_readings
          VALUES ('reading-a', 'car-a', 185000, '2026-12-30', 0, 'manual', 'test', 100, 100),
                 ('reading-b', 'car-b', 90000, '2026-12-30', 0, 'manual', NULL, 100, 100);
        INSERT INTO app_settings VALUES ('$settingsId', 'dark', 100, 'car-b');
        PRAGMA user_version = 2;
      ''');
          },
        ),
      );
      try {
        expect(await db.select(db.vehicles).get(), hasLength(2));
        final settings = await db.select(db.appSettings).getSingle();
        expect(settings.theme, 'dark');
        expect(settings.activeVehicleId, 'car-b');
        expect(
          (await db.select(db.odometerReadings).get()).map((r) => r.readingKm),
          unorderedEquals([185000, 90000]),
        );
        expect(
          (await db.select(db.vehicles).get())
              .firstWhere((v) => v.id == 'car-a')
              .photoPath,
          'aerio.jpg',
        );
        expect(await db.select(db.maintenanceSchedules).get(), isEmpty);
        expect(await db.select(db.maintenanceTemplates).get(), hasLength(10));
        expect(await db.select(db.serviceRecords).get(), isEmpty);
        expect(await db.select(db.spareParts).get(), isEmpty);
        expect(
          await db.customSelect('PRAGMA foreign_key_check').get(),
          isEmpty,
        );
        expect(
          (await db.customSelect('PRAGMA user_version').getSingle()).read<int>(
            'user_version',
          ),
          4,
        );
      } finally {
        await db.close();
      }
      final reopened = AppDatabase(NativeDatabase(file));
      addTearDown(reopened.close);
      expect(await reopened.select(reopened.vehicles).get(), hasLength(2));
      expect(await reopened.select(reopened.repairIssues).get(), isEmpty);
      expect(
        (await reopened.select(reopened.appSettings).getSingle())
            .activeVehicleId,
        'car-b',
      );
    },
  );

  test('v3 migration retains schedule and linked completion', () async {
    final dir = await Directory.systemTemp.createTemp('carbuddy_v3_');
    addTearDown(() => dir.delete(recursive: true));
    final file = File('${dir.path}/garage.sqlite');
    final original = AppDatabase(NativeDatabase(file));
    try {
      await original.customStatement('''
        INSERT INTO vehicles (id, brand, model, year, created_at, updated_at)
        VALUES ('car-a', 'Suzuki', 'Aerio', 2004, 100, 100)
      ''');
      await original.customStatement('''
        INSERT INTO maintenance_schedules (id, vehicle_id, name, interval_km, initial_km, created_at, updated_at)
        VALUES ('oil', 'car-a', 'Oil', 5000, 10000, 100, 100)
      ''');
      await original.customStatement('''
        INSERT INTO maintenance_events (id, schedule_id, completed_date, created_at, updated_at)
        VALUES ('event-a', 'oil', '2026-12-29', 100, 100)
      ''');
      // Restore the exact v3 table shape by removing the only v4 additions.
      await original.customStatement('DROP INDEX maintenance_vehicle_template');
      await original.customStatement(
        'ALTER TABLE maintenance_schedules DROP COLUMN template_id',
      );
      await original.customStatement('PRAGMA user_version = 3');
    } finally {
      await original.close();
    }
    final db = AppDatabase(NativeDatabase(file));
    addTearDown(db.close);
    final schedule = await db.select(db.maintenanceSchedules).getSingle();
    expect(schedule.id, 'oil');
    expect(schedule.initialKm, 10000);
    expect(schedule.templateId, isNull);
    expect(
      (await db.select(db.maintenanceEvents).getSingle()).scheduleId,
      'oil',
    );
    expect(await db.select(db.maintenanceTemplates).get(), hasLength(10));
    expect(await db.customSelect('PRAGMA foreign_key_check').get(), isEmpty);
    expect(
      (await db.customSelect('PRAGMA user_version').getSingle()).read<int>(
        'user_version',
      ),
      4,
    );
  });

  group('v4 schema', () {
    late AppDatabase db;

    setUp(() async {
      db = AppDatabase(NativeDatabase.memory());
      await db.customStatement('''
        INSERT INTO vehicles (id, brand, model, year, created_at, updated_at)
        VALUES ('car-a', 'Suzuki', 'Aerio', 2004, 100, 100)
      ''');
      await db.customStatement('''
        INSERT INTO maintenance_schedules
          (id, vehicle_id, name, interval_km, created_at, updated_at)
        VALUES ('oil', 'car-a', 'Engine oil', 5000, 100, 100)
      ''');
    });
    tearDown(() => db.close());

    Future<void> service() => db.customStatement('''
      INSERT INTO service_records (id, vehicle_id, service_date, created_at, updated_at)
      VALUES ('service-a', 'car-a', '2026-12-30', 100, 100)
    ''');

    test(
      'unknown historical mileage and independent free completion',
      () async {
        await service();
        await db.customStatement('''
        INSERT INTO maintenance_events (id, schedule_id, completed_date, created_at, updated_at)
        VALUES ('free-check', 'oil', '2026-12-29', 100, 100)
      ''');
        expect(
          (await db.select(db.serviceRecords).getSingle()).odometerReadingId,
          isNull,
        );
        final event = await db.select(db.maintenanceEvents).getSingle();
        expect(event.serviceRecordId, isNull);
        expect(event.odometerReadingId, isNull);
        expect(await db.select(db.serviceItems).get(), isEmpty);
        expect(await db.select(db.odometerReadings).get(), isEmpty);
      },
    );

    test(
      'invalid interval, broken foreign key and duplicate completion rejected',
      () async {
        await expectLater(
          db.customStatement('''
        INSERT INTO maintenance_schedules
          (id, vehicle_id, name, interval_km, created_at, updated_at)
        VALUES ('invalid', 'car-a', 'Oil', -1, 100, 100)
      '''),
          throwsException,
        );
        await expectLater(
          db.customStatement('''
        INSERT INTO maintenance_schedules
          (id, vehicle_id, name, interval_value, created_at, updated_at)
        VALUES ('invalid', 'car-a', 'Oil', 6, 100, 100)
      '''),
          throwsException,
        );
        await expectLater(
          db.customStatement('''
        INSERT INTO service_records (id, vehicle_id, service_date, created_at, updated_at)
        VALUES ('orphan', 'missing', '2026-12-30', 100, 100)
      '''),
          throwsException,
        );
        await service();
        await db.customStatement('''
        INSERT INTO maintenance_events
          (id, schedule_id, service_record_id, completed_date, created_at, updated_at)
        VALUES ('event-a', 'oil', 'service-a', '2026-12-30', 100, 100)
      ''');
        await expectLater(
          db.customStatement('''
        INSERT INTO maintenance_events
          (id, schedule_id, service_record_id, completed_date, created_at, updated_at)
        VALUES ('event-b', 'oil', 'service-a', '2026-12-30', 100, 100)
      '''),
          throwsException,
        );
        expect(await db.select(db.maintenanceEvents).get(), hasLength(1));
      },
    );

    test('catalog deletion preserves invoice snapshot; service deletion removes owned rows', () async {
      await service();
      await db.customStatement('''
        INSERT INTO spare_parts (id, name, last_price, created_at, updated_at)
        VALUES ('part-a', 'Oil filter', 50000, 100, 100)
      ''');
      await db.customStatement('''
        INSERT INTO part_compatibilities (spare_part_id, vehicle_id)
        VALUES ('part-a', 'car-a')
      ''');
      await db.customStatement('''
        INSERT INTO service_items (id, service_record_id, name, category, unit_price, spare_part_id)
        VALUES ('line-a', 'service-a', 'Oil filter snapshot', 'parts', 50000, 'part-a')
      ''');
      await db.customStatement('''
        INSERT INTO service_attachments (id, service_record_id, relative_path, created_at)
        VALUES ('receipt-a', 'service-a', 'receipts/a.jpg', 100)
      ''');
      await db.customStatement('''
        INSERT INTO maintenance_events
          (id, schedule_id, service_record_id, completed_date, created_at, updated_at)
        VALUES ('event-a', 'oil', 'service-a', '2026-12-30', 100, 100)
      ''');
      await db.customStatement('''
        INSERT INTO maintenance_adjustments
          (schedule_id, baseline_event_id, original_due_km, adjusted_due_km, created_at)
        VALUES ('oil', 'event-a', 190000, 191000, 100)
      ''');
      await db.customStatement('''
        INSERT INTO maintenance_snoozes (schedule_id, baseline_event_id, snoozed_until)
        VALUES ('oil', 'event-a', 200)
      ''');
      await db.customStatement('''
        INSERT INTO repair_issues
          (id, vehicle_id, title, identified_date, priority, status, resolved_date, service_record_id, created_at, updated_at)
        VALUES ('repair-a', 'car-a', 'Oil leak', '2026-12-29', 'high', 'resolved', '2026-12-30', 'service-a', 100, 100)
      ''');
      await db.customStatement("DELETE FROM spare_parts WHERE id = 'part-a'");
      final line = await db.select(db.serviceItems).getSingle();
      expect(line.sparePartId, isNull);
      expect(line.name, 'Oil filter snapshot');
      expect(line.unitPrice, 50000);
      expect(await db.select(db.partCompatibilities).get(), isEmpty);
      await db.customStatement(
        "DELETE FROM service_records WHERE id = 'service-a'",
      );
      expect(await db.select(db.serviceItems).get(), isEmpty);
      expect(await db.select(db.serviceAttachments).get(), isEmpty);
      expect(await db.select(db.maintenanceEvents).get(), isEmpty);
      expect(await db.select(db.maintenanceAdjustments).get(), isEmpty);
      expect(await db.select(db.maintenanceSnoozes).get(), isEmpty);
      expect(await db.select(db.maintenanceSchedules).get(), hasLength(1));
      expect(
        (await db.select(db.repairIssues).getSingle()).serviceRecordId,
        isNull,
      );
      expect(await db.customSelect('PRAGMA foreign_key_check').get(), isEmpty);
    });

    test('invalid invoice line rolls back compound transaction', () async {
      await expectLater(
        db.transaction(() async {
          await service();
          await db.customStatement('''
          INSERT INTO service_items (id, service_record_id, name, category, unit_price)
          VALUES ('line-a', 'service-a', 'Labor', 'labor', -1)
        ''');
        }),
        throwsException,
      );
      expect(await db.select(db.serviceRecords).get(), isEmpty);
      expect(await db.select(db.serviceItems).get(), isEmpty);
    });
  });
}

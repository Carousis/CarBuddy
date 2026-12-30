import 'dart:io';

import 'package:carbuddy/core/database/app_database.dart';
import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('export real Drift schema v4 with synthetic records', () async {
    final file = File(Platform.environment['CARBUDDY_FIXTURE_PATH']!);
    if (file.existsSync()) file.deleteSync();
    final db = AppDatabase(NativeDatabase(file));
    try {
      await db.customStatement("""
        INSERT INTO vehicles (id, brand, model, year, created_at, updated_at)
        VALUES ('lab-a', 'Suzuki', 'Aerio', 2004, 1700000000, 1700000000),
               ('lab-b', 'Toyota', 'Avanza', 2010, 1700000000, 1700000000)
      """);
      await db.customStatement("""
        INSERT INTO odometer_readings
          (id, vehicle_id, reading_km, reading_date, sequence, created_at, updated_at)
        VALUES ('lab-older', 'lab-a', 100000, '2024-01-01', 1, 1700000000, 1700000000),
               ('lab-newer', 'lab-a', 104500, '2024-02-01', 1, 1700000000, 1700000000),
               ('lab-other', 'lab-b', 80000, '2024-02-01', 1, 1700000000, 1700000000)
      """);
      await db.customStatement("""
        INSERT INTO maintenance_schedules
          (id, vehicle_id, name, interval_km, interval_value, interval_unit,
           initial_date, initial_km, warning_km, warning_days, created_at, updated_at)
        VALUES ('lab-oil', 'lab-a', 'Engine oil', 5000, 6, 'month',
                '2024-01-01', 100000, 500, 14, 1700000000, 1700000000),
               ('lab-filter', 'lab-b', 'Air filter', 10000, 12, 'month',
                '2024-01-01', 80000, 500, 14, 1700000000, 1700000000)
      """);
      await db.customStatement("""
        INSERT INTO maintenance_events
          (id, schedule_id, completed_date, odometer_reading_id, created_at, updated_at)
        VALUES ('lab-event', 'lab-oil', '2024-02-01', 'lab-newer', 1700000000, 1700000000)
      """);
      expect(db.schemaVersion, 4);
    } finally {
      await db.close();
    }
    expect(file.existsSync(), isTrue);
  });
}

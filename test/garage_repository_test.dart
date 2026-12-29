import 'dart:io';

import 'package:carbuddy/core/database/app_database.dart';
import 'package:carbuddy/features/garage/data/garage_repository.dart';
import 'package:carbuddy/features/garage/domain/garage_models.dart';
import 'package:carbuddy/features/settings/data/settings_repository.dart';
import 'package:carbuddy/features/settings/domain/theme_preference.dart';
import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  final today = DateTime(2026, 12, 30);
  const aerio = VehicleDetails(brand: 'Suzuki', model: 'Aerio', year: 2004);
  const avanza = VehicleDetails(brand: 'Toyota', model: 'Avanza', year: 2015);
  late AppDatabase db;
  late GarageRepository repo;

  group('in-memory garage', () {
    setUp(() {
      db = AppDatabase(NativeDatabase.memory());
      repo = GarageRepository(db, now: () => today);
    });
    tearDown(() => db.close());

    test(
      'add, switch, edit, archive cars; preserve theme and history',
      () async {
        final settings = DriftSettingsRepository(db);
        await settings.setTheme(ThemePreference.dark);
        await repo.addVehicle(aerio, 185000, '2026-12-30');
        final a = (await repo.watchGarage().first).active!.id;
        await repo.addVehicle(avanza, 90000, '2026-12-30');
        final b = (await repo.watchGarage().first).active!.id;
        expect(a, isNot(b));
        await repo.selectVehicle(a);
        expect((await repo.watchGarage().first).activeId, a);
        expect(await settings.watchTheme().first, ThemePreference.dark);
        await settings.setTheme(ThemePreference.light);
        expect((await repo.watchGarage().first).activeId, a);
        await repo.editVehicle(
          a,
          const VehicleDetails(
            brand: 'Suzuki',
            model: 'Aerio',
            year: 2004,
            nickname: 'Daily',
          ),
        );
        expect((await repo.watchGarage().first).active!.label, 'Daily');
        expect((await repo.watchReadings(b).first).single.km, 90000);
        await repo.archiveVehicle(a);
        final garage = await repo.watchGarage().first;
        expect(garage.activeId, b);
        expect(garage.vehicles.firstWhere((v) => v.id == a).archived, true);
        expect((await repo.watchReadings(a).first).single.km, 185000);
        await expectLater(
          repo.selectVehicle(a),
          throwsA(isA<GarageException>()),
        );
        await repo.archiveVehicle(b);
        expect((await repo.watchGarage().first).active, isNull);
      },
    );

    test(
      'historical insert, same-day chronology and edit/delete recompute',
      () async {
        await repo.addVehicle(aerio, 185000, '2026-12-25');
        final id = (await repo.watchGarage().first).activeId!;
        await repo.addReading(id, 170000, '2026-11-01', 'historical');
        expect((await repo.watchReadings(id).first).first.km, 185000);
        await repo.addReading(id, 185500, '2026-12-25', null);
        final entries = await repo.watchReadings(id).first;
        expect(entries.map((r) => r.km), [185500, 185000, 170000]);
        expect(entries.first.sequence, greaterThan(entries[1].sequence));
        await expectLater(
          repo.addReading(id, 185500, '2026-12-25', null),
          throwsA(isA<GarageException>()),
        );
        await expectLater(
          repo.addReading(id, 190000, '2026-11-15', null),
          throwsA(isA<GarageException>()),
        );
        await expectLater(
          repo.addReading(id, -1, '2026-12-30', null),
          throwsA(isA<GarageException>()),
        );
        await expectLater(
          repo.addReading(id, 190000, '2027-01-01', null),
          throwsA(isA<GarageException>()),
        );
        await expectLater(
          repo.editReading(id, entries.first.id, 160000, '2026-12-25', null),
          throwsA(isA<GarageException>()),
        );
        await repo.editReading(
          id,
          entries.first.id,
          186000,
          '2026-12-30',
          'corrected',
        );
        expect((await repo.watchReadings(id).first).first.km, 186000);
        await repo.deleteReading(id, entries.first.id);
        expect((await repo.watchReadings(id).first).first.km, 185000);
        await repo.deleteReading(id, entries.last.id);
        await expectLater(
          repo.deleteReading(id, entries[1].id),
          throwsA(isA<GarageException>()),
        );
        expect((await repo.watchReadings(id).first).length, 1);
      },
    );

    test('invalid vehicle and stale or cross-car writes are blocked', () async {
      await expectLater(
        repo.addVehicle(
          const VehicleDetails(brand: '', model: 'X', year: 2020),
          5,
          '2026-12-30',
        ),
        throwsA(isA<GarageException>()),
      );
      await expectLater(
        repo.addVehicle(aerio, -1, '2026-12-30'),
        throwsA(isA<GarageException>()),
      );
      expect((await repo.watchGarage().first).vehicles, isEmpty);
      await repo.addVehicle(aerio, 185000, '2026-12-30');
      final a = (await repo.watchGarage().first).activeId!;
      final readingA = (await repo.watchReadings(a).first).single;
      await repo.addVehicle(avanza, 90000, '2026-12-30');
      final b = (await repo.watchGarage().first).activeId!;
      // A form captured A even though B is now selected.
      await repo.addReading(a, 185100, '2026-12-30', null);
      expect((await repo.watchGarage().first).activeId, b);
      expect((await repo.watchReadings(b).first).single.km, 90000);
      await expectLater(
        repo.editReading(b, readingA.id, 91000, '2026-12-30', null),
        throwsA(isA<GarageException>()),
      );
      await repo.archiveVehicle(a);
      await expectLater(
        repo.addReading(a, 185200, '2026-12-30', null),
        throwsA(isA<GarageException>()),
      );
    });
  });

  test('upgrade actual v1 settings file and reopen v2 garage', () async {
    final dir = await Directory.systemTemp.createTemp('carbuddy_migration_');
    addTearDown(() => dir.delete(recursive: true));
    final file = File('${dir.path}/v1.sqlite');
    final upgraded = AppDatabase(
      NativeDatabase(
        file,
        setup: (raw) {
          raw.execute(
            "CREATE TABLE app_settings (id TEXT NOT NULL PRIMARY KEY, theme TEXT NOT NULL DEFAULT 'system', updated_at INTEGER NOT NULL)",
          );
          raw.execute(
            "INSERT INTO app_settings VALUES ('00000000-0000-4000-8000-000000000001', 'dark', 1760000000)",
          );
          raw.execute('PRAGMA user_version = 1');
        },
      ),
    );
    final upgradedRepo = GarageRepository(upgraded, now: () => today);
    try {
      expect(
        await DriftSettingsRepository(upgraded).watchTheme().first,
        ThemePreference.dark,
      );
      expect((await upgradedRepo.watchGarage().first).vehicles, isEmpty);
      await upgradedRepo.addVehicle(aerio, 185000, '2026-12-30');
    } finally {
      await upgraded.close();
    }
    final reopened = AppDatabase(NativeDatabase(file));
    addTearDown(reopened.close);
    final again = GarageRepository(reopened, now: () => today);
    final garage = await again.watchGarage().first;
    expect(garage.active!.details.model, 'Aerio');
    expect(
      (await again.watchReadings(garage.activeId!).first).single.km,
      185000,
    );
    expect(
      await DriftSettingsRepository(reopened).watchTheme().first,
      ThemePreference.dark,
    );
    expect(
      (await reopened.customSelect('PRAGMA user_version').getSingle())
          .read<int>('user_version'),
      2,
    );
    expect(
      await reopened.customSelect('PRAGMA foreign_key_check').get(),
      isEmpty,
    );
  });
}

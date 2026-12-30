import 'dart:io';

import 'package:carbuddy/core/database/app_database.dart';
import 'package:carbuddy/features/settings/data/settings_repository.dart';
import 'package:carbuddy/features/settings/domain/theme_preference.dart';
import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('defaults to system and upserts a single setting', () async {
    final db = AppDatabase(NativeDatabase.memory());
    addTearDown(db.close);
    final repo = DriftSettingsRepository(db);
    expect(await repo.watchTheme().first, ThemePreference.system);
    await repo.setTheme(ThemePreference.dark);
    await repo.setTheme(ThemePreference.light);
    expect(await repo.watchTheme().first, ThemePreference.light);
    expect(await db.select(db.appSettings).get(), hasLength(1));
    final pragma = await db.customSelect('PRAGMA foreign_keys').getSingle();
    expect(pragma.read<int>('foreign_keys'), 1);
  });

  test('schema v3 survives closing and reopening a file database', () async {
    final dir = await Directory.systemTemp.createTemp('carbuddy_test_');
    addTearDown(() async => dir.delete(recursive: true));
    final file = File('${dir.path}/settings.sqlite');
    final original = AppDatabase(NativeDatabase(file));
    try {
      await DriftSettingsRepository(original).setTheme(ThemePreference.dark);
    } finally {
      await original.close();
    }
    final reopened = AppDatabase(NativeDatabase(file));
    addTearDown(reopened.close);
    expect(
      await DriftSettingsRepository(reopened).watchTheme().first,
      ThemePreference.dark,
    );
    final version = await reopened
        .customSelect('PRAGMA user_version')
        .getSingle();
    expect(version.read<int>('user_version'), 4);
  });

  test(
    'unknown forward schema fails closed instead of deleting data',
    () async {
      final dir = await Directory.systemTemp.createTemp('carbuddy_future_');
      addTearDown(() async => dir.delete(recursive: true));
      final file = File('${dir.path}/settings.sqlite');
      final original = AppDatabase(NativeDatabase(file));
      await DriftSettingsRepository(original).setTheme(ThemePreference.dark);
      await original.customStatement('PRAGMA user_version = 99');
      await original.close();
      final reopened = AppDatabase(NativeDatabase(file));
      addTearDown(reopened.close);
      await expectLater(
        DriftSettingsRepository(reopened).watchTheme().first,
        throwsA(isA<StateError>()),
      );
      expect(await file.exists(), isTrue);
    },
  );
}

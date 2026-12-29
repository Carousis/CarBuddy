import 'package:drift/drift.dart';

import '../../../core/database/app_database.dart';
import '../domain/theme_preference.dart';

abstract interface class SettingsRepository {
  Stream<ThemePreference> watchTheme();
  Future<void> setTheme(ThemePreference theme);
}

class DriftSettingsRepository implements SettingsRepository {
  DriftSettingsRepository(this._database, {DateTime Function()? now})
    : _now = now ?? DateTime.now;

  final AppDatabase _database;
  final DateTime Function() _now;

  @override
  Stream<ThemePreference> watchTheme() {
    final query = _database.select(_database.appSettings)
      ..where((row) => row.id.equals(settingsId));
    return query.watchSingleOrNull().map(
      (row) => row == null
          ? ThemePreference.system
          : ThemePreference.parse(row.theme),
    );
  }

  @override
  Future<void> setTheme(ThemePreference theme) async {
    await _database.transaction(() async {
      await _database
          .into(_database.appSettings)
          .insert(
            AppSettingsCompanion.insert(
              id: settingsId,
              updatedAt: _now().toUtc(),
            ),
            mode: InsertMode.insertOrIgnore,
          );
      await (_database.update(
        _database.appSettings,
      )..where((row) => row.id.equals(settingsId))).write(
        AppSettingsCompanion(
          theme: Value(theme.name),
          updatedAt: Value(_now().toUtc()),
        ),
      );
    });
  }
}

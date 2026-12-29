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

  static const _settingsId = '00000000-0000-4000-8000-000000000001';
  final AppDatabase _database;
  final DateTime Function() _now;

  @override
  Stream<ThemePreference> watchTheme() {
    final query = _database.select(_database.appSettings)
      ..where((row) => row.id.equals(_settingsId));
    return query.watchSingleOrNull().map(
      (row) => row == null
          ? ThemePreference.system
          : ThemePreference.parse(row.theme),
    );
  }

  @override
  Future<void> setTheme(ThemePreference theme) async {
    await _database
        .into(_database.appSettings)
        .insertOnConflictUpdate(
          AppSettingsCompanion.insert(
            id: _settingsId,
            theme: Value(theme.name),
            updatedAt: _now().toUtc(),
          ),
        );
  }
}

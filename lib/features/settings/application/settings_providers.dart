import 'dart:async';

import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/database/app_database.dart';
import '../data/settings_repository.dart';
import '../domain/theme_preference.dart';

final databaseProvider = Provider<AppDatabase>((ref) {
  final database = AppDatabase();
  ref.onDispose(() => unawaited(database.close()));
  return database;
});

final settingsRepositoryProvider = Provider<SettingsRepository>((ref) {
  return DriftSettingsRepository(ref.watch(databaseProvider));
});

final themePreferenceProvider = StreamProvider<ThemePreference>((ref) {
  return ref.watch(settingsRepositoryProvider).watchTheme();
});

class SettingsController {
  const SettingsController(this._repository);
  final SettingsRepository _repository;

  Future<void> setTheme(ThemePreference value) => _repository.setTheme(value);
}

final settingsControllerProvider = Provider<SettingsController>((ref) {
  return SettingsController(ref.watch(settingsRepositoryProvider));
});

import 'dart:async';

import 'package:carbuddy/app/app.dart';
import 'package:carbuddy/features/garage/application/garage_providers.dart';
import 'package:carbuddy/features/garage/domain/garage_models.dart';
import 'package:carbuddy/features/settings/application/settings_providers.dart';
import 'package:carbuddy/features/settings/data/settings_repository.dart';
import 'package:carbuddy/features/settings/domain/theme_preference.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter/services.dart';

class FakeSettingsRepository implements SettingsRepository {
  ThemePreference _theme = ThemePreference.system;
  final _changes = StreamController<ThemePreference>.broadcast();
  bool fail = false;

  @override
  Stream<ThemePreference> watchTheme() async* {
    yield _theme;
    yield* _changes.stream;
  }

  @override
  Future<void> setTheme(ThemePreference theme) async {
    if (fail) throw StateError('test error');
    _theme = theme;
    _changes.add(theme);
  }

  Future<void> close() => _changes.close();
}

void main() {
  testWidgets('navigation and theme setting update the visible app', (
    tester,
  ) async {
    final repo = FakeSettingsRepository();
    addTearDown(repo.close);
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          garageProvider.overrideWith(
            (ref) => Stream.value(const GarageState([], null)),
          ),
          settingsRepositoryProvider.overrideWithValue(repo),
        ],
        child: const CarBuddyApp(),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('No vehicles yet'), findsOneWidget);
    expect(find.text('Database ready'), findsOneWidget);
    const channel = MethodChannel('carbuddy/diagnostics');
    final messenger =
        TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;
    MethodCall? diagnosticCall;
    messenger.setMockMethodCallHandler(channel, (call) async {
      diagnosticCall = call;
      return null;
    });
    addTearDown(() => messenger.setMockMethodCallHandler(channel, null));
    await tester.tap(find.byTooltip('Device diagnostics'));
    await tester.pumpAndSettle();
    expect(diagnosticCall?.method, 'show');
    await tester.tap(find.text('Settings'));
    await tester.pumpAndSettle();
    expect(find.text('Appearance'), findsOneWidget);
    await tester.tap(find.text('Dark'));
    await tester.pumpAndSettle();
    expect(
      tester.widget<MaterialApp>(find.byType(MaterialApp)).themeMode,
      ThemeMode.dark,
    );
    await tester.tap(find.text('Light'));
    await tester.pumpAndSettle();
    expect(
      tester.widget<MaterialApp>(find.byType(MaterialApp)).themeMode,
      ThemeMode.light,
    );
    await tester.tap(find.text('Home'));
    await tester.pumpAndSettle();
    expect(find.text('No vehicles yet'), findsOneWidget);
    await tester.pumpWidget(const SizedBox.shrink());
  });

  testWidgets('save failure is visible and retains previous theme', (
    tester,
  ) async {
    final repo = FakeSettingsRepository()..fail = true;
    addTearDown(repo.close);
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          garageProvider.overrideWith(
            (ref) => Stream.value(const GarageState([], null)),
          ),
          settingsRepositoryProvider.overrideWithValue(repo),
        ],
        child: const CarBuddyApp(),
      ),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Settings'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Dark'));
    await tester.pumpAndSettle();
    expect(find.text('Could not save theme. Try again.'), findsOneWidget);
    expect(
      tester.widget<MaterialApp>(find.byType(MaterialApp)).themeMode,
      ThemeMode.system,
    );
    await tester.pumpWidget(const SizedBox.shrink());
  });
}

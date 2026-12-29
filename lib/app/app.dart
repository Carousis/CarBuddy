import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../features/settings/application/settings_providers.dart';
import '../features/settings/domain/theme_preference.dart';
import 'router/app_router.dart';
import 'theme/app_theme.dart';

class CarBuddyApp extends ConsumerWidget {
  const CarBuddyApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final preference = ref.watch(themePreferenceProvider);
    final router = ref.watch(routerProvider);
    final theme = switch (preference.value) {
      ThemePreference.light => ThemeMode.light,
      ThemePreference.dark => ThemeMode.dark,
      _ => ThemeMode.system,
    };
    return MaterialApp.router(
      title: 'CarBuddy',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.build(Brightness.light),
      darkTheme: AppTheme.build(Brightness.dark),
      themeMode: theme,
      routerConfig: router,
    );
  }
}

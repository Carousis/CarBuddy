import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../application/settings_providers.dart';
import '../domain/theme_preference.dart';

class SettingsScreen extends ConsumerStatefulWidget {
  const SettingsScreen({super.key});

  @override
  ConsumerState<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends ConsumerState<SettingsScreen> {
  bool _saving = false;

  Future<void> _save(ThemePreference value) async {
    if (_saving) return;
    setState(() => _saving = true);
    try {
      await ref.read(settingsControllerProvider).setTheme(value);
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Could not save theme. Try again.')),
        );
      }
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final preference = ref.watch(themePreferenceProvider);
    final text = Theme.of(context).textTheme;
    return ListView(
      padding: const EdgeInsets.fromLTRB(20, 16, 20, 28),
      children: [
        Text(
          'Settings',
          style: text.headlineMedium?.copyWith(fontWeight: FontWeight.w700),
        ),
        const SizedBox(height: 24),
        Text('Appearance', style: text.titleMedium),
        const SizedBox(height: 12),
        preference.when(
          data: (selected) => Card(
            margin: EdgeInsets.zero,
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Text('Theme'),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      for (final value in ThemePreference.values)
                        ChoiceChip(
                          label: Text(value.label),
                          selected: selected == value,
                          onSelected: _saving || selected == value
                              ? null
                              : (_) => _save(value),
                        ),
                    ],
                  ),
                ],
              ),
            ),
          ),
          loading: () => const LinearProgressIndicator(),
          error: (_, _) => ListTile(
            title: const Text('Could not load settings'),
            trailing: TextButton(
              onPressed: () => ref.invalidate(themePreferenceProvider),
              child: const Text('Retry'),
            ),
          ),
        ),
        const SizedBox(height: 24),
        Text('About', style: text.titleMedium),
        const ListTile(
          contentPadding: EdgeInsets.zero,
          leading: Icon(Icons.info_outline),
          title: Text('CarBuddy 0.1.0'),
          subtitle: Text('Phase 1 · Garage & odometer prototype'),
        ),
        const ListTile(
          contentPadding: EdgeInsets.zero,
          leading: Icon(Icons.lock_outline),
          title: Text('Offline by design'),
          subtitle: Text(
            'No account or cloud sync. Use test data only until backup and signing are ready.',
          ),
        ),
      ],
    );
  }
}

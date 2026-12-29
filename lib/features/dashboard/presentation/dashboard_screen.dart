import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../settings/application/settings_providers.dart';

class DashboardScreen extends ConsumerWidget {
  const DashboardScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final colors = Theme.of(context).colorScheme;
    final text = Theme.of(context).textTheme;
    final settings = ref.watch(themePreferenceProvider);
    return ListView(
      padding: const EdgeInsets.fromLTRB(20, 16, 20, 28),
      children: [
        Text(
          'My garage',
          style: text.headlineMedium?.copyWith(fontWeight: FontWeight.w700),
        ),
        const SizedBox(height: 8),
        Text(
          'Your cars, kept organized.',
          style: text.bodyLarge?.copyWith(color: colors.onSurfaceVariant),
        ),
        const SizedBox(height: 24),
        Card(
          margin: EdgeInsets.zero,
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Icon(
                  Icons.directions_car_filled_outlined,
                  size: 44,
                  color: colors.primary,
                ),
                const SizedBox(height: 16),
                Text('No vehicles yet', style: text.titleLarge),
                const SizedBox(height: 8),
                const Text(
                  'Vehicle management will be available in the next development phase. This prototype is for foundation testing only.',
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 24),
        Text('Local storage', style: text.titleMedium),
        const SizedBox(height: 8),
        settings.when(
          data: (_) => const ListTile(
            contentPadding: EdgeInsets.zero,
            leading: Icon(Icons.check_circle_outline),
            title: Text('Database ready'),
            subtitle: Text('Settings are stored on this device.'),
          ),
          loading: () => const ListTile(
            contentPadding: EdgeInsets.zero,
            leading: SizedBox(
              width: 24,
              height: 24,
              child: CircularProgressIndicator(strokeWidth: 2),
            ),
            title: Text('Opening database…'),
          ),
          error: (_, _) => ListTile(
            contentPadding: EdgeInsets.zero,
            leading: Icon(Icons.error_outline, color: colors.error),
            title: const Text('Could not open local storage'),
            subtitle: const Text('Your data has not been reset.'),
            trailing: TextButton(
              onPressed: () => ref.invalidate(themePreferenceProvider),
              child: const Text('Retry'),
            ),
          ),
        ),
      ],
    );
  }
}

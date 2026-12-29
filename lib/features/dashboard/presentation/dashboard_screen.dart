import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../garage/application/garage_providers.dart';
import '../../garage/domain/garage_models.dart';
import '../../garage/presentation/garage_widgets.dart';
import '../../garage/presentation/vehicle_form.dart';
import '../../odometer/presentation/odometer_form.dart';
import '../../odometer/presentation/odometer_history.dart';
import '../../settings/application/settings_providers.dart';

class DashboardScreen extends ConsumerWidget {
  const DashboardScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final garage = ref.watch(garageProvider);
    final settings = ref.watch(themePreferenceProvider);
    return ListView(
      padding: const EdgeInsets.fromLTRB(20, 16, 20, 28),
      children: [
        Text(
          'Dashboard',
          style: Theme.of(context).textTheme.headlineMedium
              ?.copyWith(fontWeight: FontWeight.w700),
        ),
        const SizedBox(height: 16),
        garage.when(
          loading: () => const Center(child: CircularProgressIndicator()),
          error: (_, _) =>
              GarageLoadError(retry: () => ref.invalidate(garageProvider)),
          data: (state) => state.active == null
              ? Card(
                  child: Padding(
                    padding: const EdgeInsets.all(20),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Icon(Icons.directions_car_outlined, size: 42),
                        const SizedBox(height: 12),
                        Text(
                          'No vehicles yet',
                          style: Theme.of(context).textTheme.titleLarge,
                        ),
                        const SizedBox(height: 12),
                        if (state.vehicles.any((v) => !v.archived))
                          FilledButton(
                            onPressed: () => context.go('/garage'),
                            child: const Text('Select car'),
                          )
                        else
                          FilledButton.icon(
                            onPressed: () => Navigator.push(
                              context,
                              MaterialPageRoute(
                                builder: (_) => const VehicleForm(),
                              ),
                            ),
                            icon: const Icon(Icons.add),
                            label: const Text('Add car'),
                          ),
                        TextButton(
                          onPressed: () => context.go('/garage'),
                          child: const Text('My garage'),
                        ),
                      ],
                    ),
                  ),
                )
              : _ActiveCar(vehicle: state.active!),
        ),
        const SizedBox(height: 24),
        settings.when(
          data: (_) => const ListTile(
            contentPadding: EdgeInsets.zero,
            leading: Icon(Icons.check_circle_outline),
            title: Text('Database ready'),
            subtitle: Text('Stored on this device'),
          ),
          loading: () => const LinearProgressIndicator(),
          error: (_, _) => ListTile(
            title: const Text('Could not open local storage'),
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

class _ActiveCar extends ConsumerWidget {
  const _ActiveCar({required this.vehicle});
  final GarageVehicle vehicle;
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final readings = ref.watch(odometerProvider(vehicle.id));
    final details = vehicle.details;
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                VehiclePhoto(path: details.photoPath, size: 72),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        vehicle.label,
                        style: Theme.of(context).textTheme.titleLarge,
                      ),
                      Text(
                        '${details.brand} ${details.model} · ${details.year}',
                      ),
                      if (details.plate != null) Text(details.plate!),
                    ],
                  ),
                ),
                IconButton(
                  onPressed: () => context.go('/garage'),
                  tooltip: 'Switch car',
                  icon: const Icon(Icons.swap_horiz),
                ),
              ],
            ),
            const SizedBox(height: 24),
            const Text('Current odometer'),
            readings.when(
              loading: () => const LinearProgressIndicator(),
              error: (_, _) => GarageLoadError(
                retry: () => ref.invalidate(odometerProvider(vehicle.id)),
              ),
              data: (entries) => Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    entries.isEmpty ? 'Not recorded' : '${entries.first.km} km',
                    style: Theme.of(context).textTheme.headlineMedium,
                  ),
                  if (entries.isNotEmpty)
                    Text('Recorded ${entries.first.date}'),
                  const SizedBox(height: 16),
                  FilledButton.icon(
                    onPressed: () => Navigator.push(
                      context,
                      MaterialPageRoute(
                        builder: (_) => OdometerForm(
                          vehicle: vehicle,
                          current: entries.firstOrNull,
                        ),
                      ),
                    ),
                    icon: const Icon(Icons.add),
                    label: const Text('Quick add odometer'),
                  ),
                  TextButton(
                    onPressed: () => Navigator.push(
                      context,
                      MaterialPageRoute(
                        builder: (_) => OdometerHistory(vehicle: vehicle),
                      ),
                    ),
                    child: const Text('View odometer history'),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

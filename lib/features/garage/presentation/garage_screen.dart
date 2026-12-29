import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../odometer/presentation/odometer_history.dart';
import '../application/garage_providers.dart';
import '../domain/garage_models.dart';
import 'garage_widgets.dart';
import 'vehicle_form.dart';

class GarageScreen extends ConsumerStatefulWidget {
  const GarageScreen({super.key});
  @override
  ConsumerState<GarageScreen> createState() => _GarageScreenState();
}

class _GarageScreenState extends ConsumerState<GarageScreen> {
  bool _busy = false;
  Future<void> _action(Future<void> Function() action) async {
    if (_busy) return;
    setState(() => _busy = true);
    try {
      await action();
    } catch (error) {
      if (mounted) showGarageError(context, error);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(garageProvider);
    return state.when(
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (_, _) =>
          GarageLoadError(retry: () => ref.invalidate(garageProvider)),
      data: (garage) {
        final active = garage.vehicles.where((v) => !v.archived).toList();
        final archived = garage.vehicles.where((v) => v.archived).toList();
        return ListView(
          padding: const EdgeInsets.all(20),
          children: [
            Row(
              children: [
                Expanded(
                  child: Text(
                    'My garage',
                    style: Theme.of(context).textTheme.headlineSmall,
                  ),
                ),
                FilledButton.icon(
                  onPressed: _busy
                      ? null
                      : () => Navigator.push(
                          context,
                          MaterialPageRoute(
                            builder: (_) => const VehicleForm(),
                          ),
                        ),
                  icon: const Icon(Icons.add),
                  label: const Text('Add car'),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (active.isEmpty)
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 24),
                child: Text('No active cars. Add a car to get started.'),
              ),
            for (final vehicle in active) _tile(vehicle, garage.activeId),
            if (archived.isNotEmpty) ...[
              const SizedBox(height: 24),
              Text(
                'Archived cars',
                style: Theme.of(context).textTheme.titleMedium,
              ),
              for (final vehicle in archived) _tile(vehicle, garage.activeId),
            ],
          ],
        );
      },
    );
  }

  Widget _tile(GarageVehicle vehicle, String? activeId) {
    final readings = ref.watch(odometerProvider(vehicle.id));
    final current = readings.value?.firstOrNull;
    final selected = activeId == vehicle.id && !vehicle.archived;
    final details = vehicle.details;
    return Card(
      child: ListTile(
        leading: VehiclePhoto(path: details.photoPath),
        title: Text(vehicle.label),
        subtitle: Text(
          '${details.brand} ${details.model} · ${details.year}\n${current == null ? 'Mileage unavailable' : '${current.km} km'}${selected ? ' · Active' : ''}',
        ),
        onTap: _busy
            ? null
            : () async {
                if (!vehicle.archived) {
                  await _action(
                    () => ref
                        .read(garageRepositoryProvider)
                        .selectVehicle(vehicle.id),
                  );
                }
                if (vehicle.archived && mounted) {
                  await Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (_) => OdometerHistory(vehicle: vehicle),
                    ),
                  );
                }
              },
        trailing: PopupMenuButton<String>(
          enabled: !_busy,
          onSelected: (action) async {
            if (action == 'history') {
              await Navigator.push(
                context,
                MaterialPageRoute(
                  builder: (_) => OdometerHistory(vehicle: vehicle),
                ),
              );
            } else if (action == 'edit') {
              await Navigator.push(
                context,
                MaterialPageRoute(
                  builder: (_) => VehicleForm(vehicle: vehicle),
                ),
              );
            } else if (await confirmAction(
                  context,
                  'Archive ${vehicle.label}?',
                  'The car and all readings will be retained, but it can no longer be selected.',
                  'Archive',
                ) &&
                mounted) {
              await _action(
                () => ref
                    .read(garageRepositoryProvider)
                    .archiveVehicle(vehicle.id),
              );
            }
          },
          itemBuilder: (_) => [
            const PopupMenuItem(
              value: 'history',
              child: Text('Odometer history'),
            ),
            if (!vehicle.archived) ...const [
              PopupMenuItem(value: 'edit', child: Text('Edit car')),
              PopupMenuItem(value: 'archive', child: Text('Archive car')),
            ],
          ],
        ),
      ),
    );
  }
}

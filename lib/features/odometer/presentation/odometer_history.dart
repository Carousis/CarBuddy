import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../garage/application/garage_providers.dart';
import '../../garage/domain/garage_models.dart';
import '../../garage/presentation/garage_widgets.dart';
import 'odometer_form.dart';

class OdometerHistory extends ConsumerWidget {
  const OdometerHistory({super.key, required this.vehicle});
  final GarageVehicle vehicle;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final readings = ref.watch(odometerProvider(vehicle.id));
    return Scaffold(
      appBar: AppBar(title: const Text('Odometer history')),
      body: SafeArea(
        child: readings.when(
          loading: () => const Center(child: CircularProgressIndicator()),
          error: (_, _) => GarageLoadError(
            retry: () => ref.invalidate(odometerProvider(vehicle.id)),
          ),
          data: (entries) => ListView(
            padding: const EdgeInsets.all(20),
            children: [
              Text(
                vehicle.label,
                style: Theme.of(context).textTheme.headlineSmall,
              ),
              if (vehicle.archived) const Text('Archived · read only'),
              const SizedBox(height: 12),
              if (!vehicle.archived)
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
                  label: const Text('Add reading'),
                ),
              if (entries.isEmpty)
                const Padding(
                  padding: EdgeInsets.all(16),
                  child: Text('No readings yet'),
                ),
              for (final entry in entries)
                Card(
                  child: ListTile(
                    title: Text('${entry.km} km'),
                    subtitle: Text(
                      '${entry.date} · ${entry.source}${entry.notes == null ? '' : '\n${entry.notes}'}',
                    ),
                    leading: entry == entries.first
                        ? const Icon(Icons.speed)
                        : const Icon(Icons.history),
                    trailing: vehicle.archived || entry.source != 'manual'
                        ? null
                        : PopupMenuButton<String>(
                            onSelected: (action) async {
                              if (action == 'edit') {
                                await Navigator.push(
                                  context,
                                  MaterialPageRoute(
                                    builder: (_) => OdometerForm(
                                      vehicle: vehicle,
                                      current: entries.first,
                                      entry: entry,
                                    ),
                                  ),
                                );
                              } else if (await confirmAction(
                                    context,
                                    'Delete reading?',
                                    'This changes the odometer history.',
                                    'Delete',
                                  ) &&
                                  context.mounted) {
                                try {
                                  await ref
                                      .read(garageRepositoryProvider)
                                      .deleteReading(vehicle.id, entry.id);
                                } catch (error) {
                                  if (context.mounted) {
                                    showGarageError(context, error);
                                  }
                                }
                              }
                            },
                            itemBuilder: (_) => const [
                              PopupMenuItem(value: 'edit', child: Text('Edit')),
                              PopupMenuItem(
                                value: 'delete',
                                child: Text('Delete'),
                              ),
                            ],
                          ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

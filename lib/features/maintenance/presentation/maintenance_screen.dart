import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import '../../garage/application/garage_providers.dart';
import '../../garage/domain/garage_models.dart';
import '../../garage/presentation/garage_widgets.dart';
import '../application/maintenance_providers.dart';
import '../domain/maintenance_dashboard.dart';
import 'add_schedule_screen.dart';
import 'schedule_detail_screen.dart';

class MaintenanceScreen extends ConsumerStatefulWidget {
  const MaintenanceScreen({super.key});

  @override
  ConsumerState<MaintenanceScreen> createState() => _MaintenanceScreenState();
}

class _MaintenanceScreenState extends ConsumerState<MaintenanceScreen>
    with WidgetsBindingObserver {
  DashboardFilter _filter = DashboardFilter.all;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      ref.invalidate(maintenanceDashboardProvider);
      ref.invalidate(scheduleDetailProvider);
    }
  }

  @override
  Widget build(BuildContext context) {
    return ref
        .watch(garageProvider)
        .when(
          loading: () => const Center(child: CircularProgressIndicator()),
          error: (_, _) =>
              GarageLoadError(retry: () => ref.invalidate(garageProvider)),
          data: (garage) {
            final car = garage.active;
            if (car == null) {
              return Center(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    const Text('No active car.'),
                    TextButton(
                      onPressed: () => context.go('/garage'),
                      child: const Text('Open Garage'),
                    ),
                  ],
                ),
              );
            }
            final provider = maintenanceDashboardProvider(car.id);
            return ref
                .watch(provider)
                .when(
                  loading: () =>
                      const Center(child: CircularProgressIndicator()),
                  error: (_, _) =>
                      GarageLoadError(retry: () => ref.invalidate(provider)),
                  data: (dashboard) => _dashboard(context, car, dashboard),
                );
          },
        );
  }

  Widget _dashboard(
    BuildContext context,
    GarageVehicle car,
    MaintenanceDashboard dashboard,
  ) {
    final entries = dashboard.filtered(_filter);
    final theme = Theme.of(context);
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        Text('Maintenance dashboard', style: theme.textTheme.headlineSmall),
        const SizedBox(height: 12),
        Card(
          child: ListTile(
            title: Text(car.label),
            subtitle: Text(
              dashboard.currentKm == null
                  ? 'Current mileage unavailable'
                  : '${dashboard.currentKm} km',
            ),
          ),
        ),
        const SizedBox(height: 12),
        FilledButton.icon(
          onPressed: () async {
            final saved = await Navigator.push<bool>(
              context,
              MaterialPageRoute(
                builder: (_) =>
                    AddScheduleScreen(car: car, currentKm: dashboard.currentKm),
              ),
            );
            if (mounted && saved == true) {
              setState(() => _filter = DashboardFilter.all);
            }
          },
          icon: const Icon(Icons.add),
          label: const Text('Add schedule'),
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            _summary('Overdue', dashboard.count(DashboardStatus.overdue)),
            _summary(
              'Due / soon',
              dashboard.count(DashboardStatus.due) +
                  dashboard.count(DashboardStatus.dueSoon),
            ),
            _summary('Up to date', dashboard.count(DashboardStatus.upToDate)),
          ],
        ),
        const SizedBox(height: 12),
        Wrap(
          spacing: 8,
          runSpacing: 4,
          children: [
            for (final filter in DashboardFilter.values)
              ChoiceChip(
                label: Text(filter.label),
                selected: _filter == filter,
                onSelected: (_) => setState(() => _filter = filter),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (dashboard.entries.isEmpty)
          const Text('No maintenance schedules for this car yet.')
        else if (entries.isEmpty)
          const Text('No schedules match this filter.')
        else
          for (final entry in entries)
            _ScheduleCard(
              entry,
              onTap: () => Navigator.push<void>(
                context,
                MaterialPageRoute(
                  builder: (_) => ScheduleDetailScreen(
                    car: car,
                    scheduleId: entry.id,
                  ),
                ),
              ),
            ),
      ],
    );
  }

  Widget _summary(String label, int count) => Expanded(
    child: Card(
      child: Padding(
        padding: const EdgeInsets.all(8),
        child: Column(
          children: [
            Text('$count', style: Theme.of(context).textTheme.titleLarge),
            Text(label, textAlign: TextAlign.center),
          ],
        ),
      ),
    ),
  );
}

class _ScheduleCard extends StatelessWidget {
  const _ScheduleCard(this.entry, {required this.onTap});
  final MaintenanceDashboardEntry entry;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final due = entry.due;
    final colors = Theme.of(context).colorScheme;
    final color = switch (entry.status) {
      DashboardStatus.overdue => colors.error,
      DashboardStatus.due || DashboardStatus.dueSoon => colors.primary,
      DashboardStatus.upToDate => colors.tertiary,
      _ => colors.onSurfaceVariant,
    };
    return Card(
      child: InkWell(
        onTap: onTap,
        child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(entry.name, style: Theme.of(context).textTheme.titleMedium),
            Text(
              entry.status.label,
              style: TextStyle(color: color, fontWeight: FontWeight.bold),
            ),
            if (due.dueDate != null) Text('Due date: ${due.dueDate}'),
            if (due.dueKm != null) Text('Due at: ${due.dueKm} km'),
            if (due.missingDate) const Text('Date baseline unavailable'),
            if (due.missingKm) const Text('Mileage basis incomplete'),
          ],
        ),
      ),
      ),
    );
  }
}

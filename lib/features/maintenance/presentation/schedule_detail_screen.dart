import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../garage/domain/garage_models.dart';
import '../../garage/presentation/garage_widgets.dart';
import '../application/maintenance_providers.dart';
import '../domain/maintenance_dashboard.dart';
import 'add_schedule_screen.dart';

class ScheduleDetailScreen extends ConsumerStatefulWidget {
  const ScheduleDetailScreen({
    super.key,
    required this.car,
    required this.scheduleId,
  });

  final GarageVehicle car;
  final String scheduleId;

  @override
  ConsumerState<ScheduleDetailScreen> createState() =>
      _ScheduleDetailScreenState();
}

class _ScheduleDetailScreenState extends ConsumerState<ScheduleDetailScreen> {
  bool _busy = false;
  String? _error;

  (String, String) get _key => (widget.car.id, widget.scheduleId);

  Future<void> _edit(ScheduleDetail detail) async {
    final saved = await Navigator.push<bool>(
      context,
      MaterialPageRoute(
        builder: (_) => ScheduleForm(
          car: widget.car,
          currentKm: detail.currentKm,
          detail: detail,
        ),
      ),
    );
    if (mounted && saved == true) {
      ref.invalidate(scheduleDetailProvider(_key));
    }
  }

  Future<void> _toggle(ScheduleDetail detail) async {
    if (_busy) return;
    final enable = !detail.plan.enabled;
    final confirmed = await confirmAction(
      context,
      enable ? 'Enable schedule?' : 'Disable schedule?',
      enable
          ? 'Resume tracking from the existing maintenance history.'
          : 'Stop tracking this schedule. History and template are retained.',
      enable ? 'Enable' : 'Disable',
    );
    if (!mounted || !confirmed) return;
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      await ref
          .read(maintenanceRepositoryProvider)
          .setScheduleEnabled(widget.car.id, widget.scheduleId, enable);
      if (mounted) {
        ref.invalidate(scheduleDetailProvider(_key));
      }
    } catch (error) {
      if (mounted) {
        setState(
          () => _error = error is StateError
              ? error.message
              : 'Could not update schedule. Try again.',
        );
      }
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final provider = scheduleDetailProvider(_key);
    return PopScope(
      canPop: !_busy,
      child: Scaffold(
        appBar: AppBar(title: const Text('Schedule detail')),
        body: SafeArea(
          child: ref
              .watch(provider)
              .when(
                skipLoadingOnRefresh: false,
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (_, _) =>
                    GarageLoadError(retry: () => ref.invalidate(provider)),
                data: _content,
              ),
        ),
      ),
    );
  }

  Widget _content(ScheduleDetail detail) {
    final plan = detail.plan;
    final due = detail.entry.due;
    final theme = Theme.of(context);
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        Text(widget.car.label, style: theme.textTheme.titleMedium),
        Text(plan.name, style: theme.textTheme.headlineSmall),
        Text(detail.entry.status.label),
        const SizedBox(height: 16),
        Text('Interval: ${scheduleIntervalLabel(plan)}'),
        if (plan.intervalKm != null)
          Text('Mileage warning: ${plan.warningKm} km'),
        if (plan.intervalValue != null)
          Text('Time warning: ${plan.warningDays} days'),
        const SizedBox(height: 16),
        Text('Next service', style: theme.textTheme.titleMedium),
        if (plan.intervalKm != null)
          Text(
            due.dueKm == null
                ? 'Due mileage: Unknown'
                : 'Due at: ${due.dueKm} km',
          ),
        if (plan.intervalValue != null)
          Text('Due date: ${due.dueDate ?? 'Unknown'}'),
        if (due.originalKm != due.dueKm)
          Text('Regular due: ${due.originalKm} km'),
        if (due.originalDate != due.dueDate)
          Text('Regular due date: ${due.originalDate}'),
        if (due.missingKm) const Text('Mileage basis incomplete'),
        if (due.missingDate) const Text('Date baseline unavailable'),
        const SizedBox(height: 16),
        Text('Maintenance basis', style: theme.textTheme.titleMedium),
        Text('Date: ${detail.baselineDate ?? 'Unknown'}'),
        Text(
          detail.baselineKm == null
              ? 'Mileage: Unknown'
              : 'Mileage: ${detail.baselineKm} km',
        ),
        Text(
          detail.currentKm == null
              ? 'Current mileage: Unknown'
              : 'Current mileage: ${detail.currentKm} km',
        ),
        const SizedBox(height: 16),
        if (detail.archived)
          const Text('Archived car — read only.')
        else ...[
          FilledButton(
            onPressed: _busy ? null : () => _edit(detail),
            child: const Text('Edit schedule'),
          ),
          OutlinedButton(
            onPressed: _busy ? null : () => _toggle(detail),
            child: Text(plan.enabled ? 'Disable schedule' : 'Enable schedule'),
          ),
        ],
        if (_error != null)
          Text(_error!, style: TextStyle(color: theme.colorScheme.error)),
      ],
    );
  }
}

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../garage/domain/garage_models.dart';
import '../../garage/presentation/garage_widgets.dart';
import '../application/maintenance_providers.dart';
import '../domain/maintenance_dashboard.dart';
import '../domain/maintenance_plan.dart';

class AddScheduleScreen extends ConsumerWidget {
  const AddScheduleScreen({super.key, required this.car, this.currentKm});

  final GarageVehicle car;
  final int? currentKm;

  Future<void> _configure(
    BuildContext context,
    ScheduleTemplate? template,
  ) async {
    final saved = await Navigator.push<bool>(
      context,
      MaterialPageRoute(
        builder: (_) =>
            ScheduleForm(car: car, currentKm: currentKm, template: template),
      ),
    );
    if (context.mounted && saved == true) Navigator.pop(context, true);
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final provider = scheduleTemplatesProvider(car.id);
    return Scaffold(
      appBar: AppBar(title: const Text('Add schedule')),
      body: SafeArea(
        child: ref
            .watch(provider)
            .when(
              loading: () => const Center(child: CircularProgressIndicator()),
              error: (_, _) =>
                  GarageLoadError(retry: () => ref.invalidate(provider)),
              data: (templates) => ListView(
                padding: const EdgeInsets.all(16),
                children: [
                  Text(
                    car.label,
                    style: Theme.of(context).textTheme.titleLarge,
                  ),
                  const SizedBox(height: 8),
                  FilledButton(
                    onPressed: () => _configure(context, null),
                    child: const Text('Custom schedule'),
                  ),
                  const SizedBox(height: 16),
                  Text(
                    'Starter templates',
                    style: Theme.of(context).textTheme.titleMedium,
                  ),
                  const Text(
                    'Editable examples, not manufacturer recommendations.',
                  ),
                  if (templates.isEmpty) const Text('No templates available.'),
                  for (final template in templates)
                    ListTile(
                      title: Text(template.plan.name),
                      subtitle: Text(
                        template.added
                            ? 'Already added'
                            : scheduleIntervalLabel(template.plan),
                      ),
                      enabled: !template.added,
                      trailing: template.added
                          ? const Icon(Icons.check)
                          : const Icon(Icons.chevron_right),
                      onTap: template.added
                          ? null
                          : () => _configure(context, template),
                    ),
                ],
              ),
            ),
      ),
    );
  }
}

String scheduleIntervalLabel(MaintenancePlan plan) => [
  if (plan.intervalKm != null) '${plan.intervalKm} km',
  if (plan.intervalValue != null)
    '${plan.intervalValue} ${plan.intervalUnit}${plan.intervalValue == 1 ? '' : 's'}',
].join(' or ');

class ScheduleForm extends ConsumerStatefulWidget {
  const ScheduleForm({
    super.key,
    required this.car,
    this.currentKm,
    this.template,
    this.detail,
  });

  final GarageVehicle car;
  final int? currentKm;
  final ScheduleTemplate? template;
  final ScheduleDetail? detail;

  @override
  ConsumerState<ScheduleForm> createState() => _ScheduleFormState();
}

class _ScheduleFormState extends ConsumerState<ScheduleForm> {
  late final TextEditingController _name, _km, _time, _warningKm, _warningDays;
  late bool _byKm, _byTime;
  late String _unit;
  bool _saving = false, _dirty = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    final plan = widget.detail?.plan ?? widget.template?.plan;
    _name = TextEditingController(text: plan?.name);
    _km = TextEditingController(text: plan?.intervalKm?.toString());
    _time = TextEditingController(text: plan?.intervalValue?.toString());
    _warningKm = TextEditingController(text: (plan?.warningKm ?? 0).toString());
    _warningDays = TextEditingController(
      text: (plan?.warningDays ?? 0).toString(),
    );
    _byKm = plan == null || plan.intervalKm != null;
    _byTime = plan?.intervalValue != null;
    _unit = plan?.intervalUnit ?? 'month';
  }

  @override
  void dispose() {
    for (final controller in [_name, _km, _time, _warningKm, _warningDays]) {
      controller.dispose();
    }
    super.dispose();
  }

  int _number(TextEditingController controller, String label) {
    final value = int.tryParse(controller.text.trim());
    if (value == null) throw ArgumentError('Enter a valid number for $label.');
    return value;
  }

  MaintenancePlan _plan() {
    final plan = MaintenancePlan(
      name: _name.text.trim(),
      initialDate: widget.detail?.plan.initialDate,
      initialKm: widget.detail?.plan.initialKm,
      enabled: widget.detail?.plan.enabled ?? true,
      intervalKm: _byKm ? _number(_km, 'mileage interval') : null,
      intervalValue: _byTime ? _number(_time, 'time interval') : null,
      intervalUnit: _byTime ? _unit : null,
      warningKm: _byKm ? _number(_warningKm, 'mileage warning') : 0,
      warningDays: _byTime ? _number(_warningDays, 'time warning') : 0,
    );
    plan.validate(DateTime.now());
    return plan;
  }

  MaintenanceDue? _preview() {
    try {
      return calculateMaintenanceDue(
        _plan(),
        today: DateTime.now(),
        currentKm: widget.currentKm,
        completedDate: widget.detail?.completedDate,
        completedKm: widget.detail?.completedKm,
      );
    } on ArgumentError {
      return null;
    }
  }

  Future<void> _save() async {
    if (_saving) return;
    MaintenancePlan plan;
    try {
      plan = _plan();
    } on ArgumentError catch (error) {
      setState(() => _error = error.message.toString());
      return;
    }
    final previous = widget.detail;
    if (previous != null &&
        (previous.plan.intervalKm != plan.intervalKm ||
            previous.plan.intervalValue != plan.intervalValue ||
            previous.plan.intervalUnit != plan.intervalUnit) &&
        (previous.entry.due.originalKm != previous.entry.due.dueKm ||
            previous.entry.due.originalDate != previous.entry.due.dueDate)) {
      if (!await confirmAction(
        context,
        'Change regular interval?',
        'This resets the current one-time adjustment.',
        'Change interval',
      )) {
        return;
      }
      if (!mounted) return;
    }
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      await ref
          .read(maintenanceRepositoryProvider)
          .saveSchedule(
            widget.car.id,
            plan,
            id: widget.detail?.entry.id,
            templateId: widget.template?.id,
          );
      if (mounted) Navigator.pop(context, true);
    } catch (error) {
      if (mounted) {
        setState(() {
          _saving = false;
          _error = error is StateError
              ? error.message
              : 'Could not save schedule. Try again.';
        });
      }
    }
  }

  Widget _field(
    TextEditingController controller,
    String label, {
    bool numeric = false,
  }) => Padding(
    padding: const EdgeInsets.only(bottom: 12),
    child: TextField(
      controller: controller,
      enabled: !_saving,
      decoration: InputDecoration(
        labelText: label,
        border: const OutlineInputBorder(),
      ),
      keyboardType: numeric ? TextInputType.number : TextInputType.text,
      onChanged: (_) => setState(() {
        _dirty = true;
        _error = null;
      }),
    ),
  );

  @override
  Widget build(BuildContext context) {
    final preview = _preview();
    return PopScope(
      canPop: !_saving && !_dirty,
      onPopInvokedWithResult: (didPop, _) async {
        if (didPop || _saving) return;
        if (await confirmAction(
              context,
              'Discard changes?',
              'Unsaved changes will be lost.',
              'Discard',
            ) &&
            context.mounted) {
          Navigator.pop(context);
        }
      },
      child: Scaffold(
        appBar: AppBar(
          title: Text(
            widget.detail == null ? 'Configure schedule' : 'Edit schedule',
          ),
        ),
        body: SafeArea(
          child: ListView(
            padding: const EdgeInsets.all(16),
            children: [
              Text(
                widget.car.label,
                style: Theme.of(context).textTheme.titleLarge,
              ),
              const SizedBox(height: 12),
              _field(_name, 'Task name'),
              const Text('Repeat by'),
              Wrap(
                spacing: 8,
                children: [
                  for (final mode in ['Mileage', 'Time', 'Both'])
                    ChoiceChip(
                      label: Text(mode),
                      selected: mode == 'Both'
                          ? _byKm && _byTime
                          : mode == 'Mileage'
                          ? _byKm && !_byTime
                          : !_byKm && _byTime,
                      onSelected: _saving
                          ? null
                          : (_) => setState(() {
                              _byKm = mode != 'Time';
                              _byTime = mode != 'Mileage';
                              _dirty = true;
                              _error = null;
                            }),
                    ),
                ],
              ),
              const SizedBox(height: 12),
              if (_byKm) _field(_km, 'Mileage interval (km)', numeric: true),
              if (_byTime) ...[
                _field(_time, 'Time interval', numeric: true),
                DropdownButtonFormField<String>(
                  initialValue: _unit,
                  decoration: const InputDecoration(
                    labelText: 'Time unit',
                    border: OutlineInputBorder(),
                  ),
                  items: [
                    for (final unit in ['day', 'month', 'year'])
                      DropdownMenuItem(value: unit, child: Text('${unit}s')),
                  ],
                  onChanged: _saving
                      ? null
                      : (value) => setState(() {
                          _unit = value!;
                          _dirty = true;
                        }),
                ),
              ],
              ExpansionTile(
                title: const Text('Advanced: warning thresholds'),
                children: [
                  if (_byKm)
                    _field(_warningKm, 'Warn before (km)', numeric: true),
                  if (_byTime)
                    _field(_warningDays, 'Warn before (days)', numeric: true),
                ],
              ),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(12),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        widget.detail == null
                            ? 'Preview'
                            : 'Regular interval preview',
                      ),
                      if (preview == null)
                        const Text('Enter valid schedule details.')
                      else ...[
                        Text(scheduleIntervalLabel(_plan())),
                        if (preview.dueDate != null)
                          Text('Due date: ${preview.dueDate}'),
                        if (preview.dueKm != null)
                          Text('Due at: ${preview.dueKm} km'),
                        if (!_plan().enabled)
                          const Text('Disabled')
                        else if (preview.status ==
                            MaintenanceStatus.notScheduled)
                          Text(
                            widget.detail == null
                                ? 'Not scheduled — no recorded completion yet.'
                                : 'Not scheduled — maintenance basis incomplete.',
                          ),
                      ],
                    ],
                  ),
                ),
              ),
              if (_error != null)
                Text(
                  _error!,
                  style: TextStyle(color: Theme.of(context).colorScheme.error),
                ),
              const SizedBox(height: 12),
              FilledButton(
                onPressed: _saving ? null : _save,
                child: Text(_saving ? 'Saving…' : 'Save schedule'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../garage/application/garage_providers.dart';
import '../../garage/domain/garage_models.dart';
import '../../garage/presentation/garage_widgets.dart';

class OdometerForm extends ConsumerStatefulWidget {
  const OdometerForm({
    super.key,
    required this.vehicle,
    this.current,
    this.entry,
  });

  final GarageVehicle vehicle;
  final OdometerEntry? current, entry;

  @override
  ConsumerState<OdometerForm> createState() => _OdometerFormState();
}

class _OdometerFormState extends ConsumerState<OdometerForm> {
  final _form = GlobalKey<FormState>();
  late final TextEditingController _km, _notes;
  late String _date;
  bool _dirty = false, _saving = false;

  @override
  void initState() {
    super.initState();
    _km = TextEditingController(text: widget.entry?.km.toString());
    _notes = TextEditingController(text: widget.entry?.notes);
    _date = widget.entry?.date ?? localDate(DateTime.now());
  }

  @override
  void dispose() {
    _km.dispose();
    _notes.dispose();
    super.dispose();
  }

  void _changed(String _) {
    if (!_dirty) setState(() => _dirty = true);
  }

  Future<void> _save() async {
    if (_saving || !_form.currentState!.validate()) return;
    setState(() => _saving = true);
    try {
      final repo = ref.read(garageRepositoryProvider);
      final km = int.parse(_km.text.trim());
      if (widget.entry == null) {
        await repo.addReading(widget.vehicle.id, km, _date, _notes.text);
      } else {
        await repo.editReading(
          widget.vehicle.id,
          widget.entry!.id,
          km,
          _date,
          _notes.text,
        );
      }
      if (mounted) Navigator.pop(context);
    } catch (error) {
      if (mounted) showGarageError(context, error);
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) => PopScope(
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
        title: Text(widget.entry == null ? 'Add odometer' : 'Edit odometer'),
      ),
      body: SafeArea(
        child: Form(
          key: _form,
          child: ListView(
            padding: const EdgeInsets.all(20),
            children: [
              Text(
                widget.vehicle.label,
                style: Theme.of(context).textTheme.titleLarge,
              ),
              if (widget.current != null)
                Padding(
                  padding: const EdgeInsets.only(top: 8),
                  child: Text(
                    'Last recorded: ${widget.current!.km} km on ${widget.current!.date}',
                  ),
                ),
              const SizedBox(height: 22),
              TextFormField(
                controller: _km,
                enabled: !_saving,
                decoration: const InputDecoration(
                  labelText: 'Actual odometer (km)',
                  border: OutlineInputBorder(),
                ),
                keyboardType: TextInputType.number,
                onChanged: _changed,
                validator: (value) {
                  final km = int.tryParse(value?.trim() ?? '');
                  return km == null || km < 0 || km > 999999999
                      ? 'Enter a valid odometer reading'
                      : null;
                },
              ),
              const SizedBox(height: 10),
              ListTile(
                contentPadding: EdgeInsets.zero,
                title: const Text('Reading date'),
                subtitle: Text(_date),
                trailing: const Icon(Icons.calendar_today_outlined),
                onTap: _saving
                    ? null
                    : () async {
                        final value = await pickLocalDate(context, _date);
                        if (mounted && value != null) {
                          setState(() {
                            _date = value;
                            _dirty = true;
                          });
                        }
                      },
              ),
              const SizedBox(height: 10),
              TextFormField(
                controller: _notes,
                enabled: !_saving,
                maxLines: 3,
                onChanged: _changed,
                decoration: const InputDecoration(
                  labelText: 'Notes (optional)',
                  border: OutlineInputBorder(),
                ),
              ),
              const SizedBox(height: 20),
              FilledButton(
                onPressed: _saving ? null : _save,
                child: Text(_saving ? 'Saving…' : 'Save reading'),
              ),
            ],
          ),
        ),
      ),
    ),
  );
}

import 'dart:io';

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:image_picker/image_picker.dart';
import 'package:material_ui/material_ui.dart';

import '../application/garage_providers.dart';
import '../data/vehicle_photo_store.dart';
import '../domain/garage_models.dart';
import 'garage_widgets.dart';

class VehicleForm extends ConsumerStatefulWidget {
  const VehicleForm({super.key, this.vehicle});
  final GarageVehicle? vehicle;

  @override
  ConsumerState<VehicleForm> createState() => _VehicleFormState();
}

class _VehicleFormState extends ConsumerState<VehicleForm> {
  final _form = GlobalKey<FormState>();
  late final TextEditingController _brand,
      _model,
      _year,
      _nickname,
      _plate,
      _transmission,
      _capacity,
      _fuel,
      _price,
      _km;
  final _photos = VehiclePhotoStore();
  String _date = localDate(DateTime.now());
  String? _purchaseDate, _photoPath;
  XFile? _selectedPhoto;
  bool _dirty = false, _saving = false, _choosing = false;

  @override
  void initState() {
    super.initState();
    final d = widget.vehicle?.details;
    _brand = TextEditingController(text: d?.brand);
    _model = TextEditingController(text: d?.model);
    _year = TextEditingController(text: d?.year.toString());
    _nickname = TextEditingController(text: d?.nickname);
    _plate = TextEditingController(text: d?.plate);
    _transmission = TextEditingController(text: d?.transmission);
    _capacity = TextEditingController(text: d?.engineCapacity?.toString());
    _fuel = TextEditingController(text: d?.fuelType);
    _price = TextEditingController(text: d?.purchasePrice?.toString());
    _km = TextEditingController();
    _purchaseDate = d?.purchaseDate;
    _photoPath = d?.photoPath;
  }

  @override
  void dispose() {
    for (final controller in [
      _brand,
      _model,
      _year,
      _nickname,
      _plate,
      _transmission,
      _capacity,
      _fuel,
      _price,
      _km,
    ]) {
      controller.dispose();
    }
    super.dispose();
  }

  Future<void> _choosePhoto() async {
    if (_choosing || _saving) return;
    setState(() => _choosing = true);
    try {
      final chosen = await _photos.choose();
      if (mounted && chosen != null) {
        setState(() {
          _selectedPhoto = chosen;
          _dirty = true;
        });
      }
    } catch (_) {
      if (mounted) {
        showGarageError(
          context,
          const GarageException('Could not open photo picker.'),
        );
      }
    } finally {
      if (mounted) setState(() => _choosing = false);
    }
  }

  Future<void> _save() async {
    if (_saving || _choosing || !_form.currentState!.validate()) return;
    setState(() => _saving = true);
    String? staged;
    var committed = false;
    try {
      final repo = ref.read(garageRepositoryProvider);
      final previous = widget.vehicle?.details.photoPath;
      if (_selectedPhoto != null) staged = await _photos.save(_selectedPhoto!);
      final details = VehicleDetails(
        brand: _brand.text,
        model: _model.text,
        year: int.parse(_year.text.trim()),
        nickname: optionalText(_nickname.text),
        plate: optionalText(_plate.text),
        transmission: optionalText(_transmission.text),
        engineCapacity: int.tryParse(_capacity.text.trim()),
        fuelType: optionalText(_fuel.text),
        purchaseDate: _purchaseDate,
        purchasePrice: int.tryParse(_price.text.trim()),
        photoPath: staged ?? _photoPath,
      );
      if (widget.vehicle == null) {
        await repo.addVehicle(details, int.parse(_km.text.trim()), _date);
      } else {
        await repo.editVehicle(widget.vehicle!.id, details);
      }
      committed = true;
      if (previous != details.photoPath) await _photos.remove(previous);
      if (mounted) Navigator.pop(context);
    } catch (error) {
      if (!committed) await _photos.remove(staged);
      if (mounted) showGarageError(context, error);
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  String? _number(String? value, {bool required = false, int minimum = 0}) {
    final text = value?.trim() ?? '';
    if (text.isEmpty) return required ? 'Required' : null;
    final number = int.tryParse(text);
    return number == null || number < minimum ? 'Enter a valid number' : null;
  }

  Widget _field(
    TextEditingController controller,
    String label, {
    bool required = false,
    bool numeric = false,
    int minimum = 0,
  }) => Padding(
    padding: const EdgeInsets.only(bottom: 14),
    child: TextFormField(
      controller: controller,
      enabled: !_saving,
      decoration: InputDecoration(
        labelText: label,
        border: const OutlineInputBorder(),
      ),
      keyboardType: numeric ? TextInputType.number : TextInputType.text,
      validator: (value) => numeric
          ? _number(value, required: required, minimum: minimum)
          : required && (value?.trim().isEmpty ?? true)
          ? 'Required'
          : null,
      onChanged: (_) {
        if (!_dirty) setState(() => _dirty = true);
      },
    ),
  );

  @override
  Widget build(BuildContext context) => PopScope(
    canPop: !_saving && !_choosing && !_dirty,
    onPopInvokedWithResult: (didPop, _) async {
      if (didPop || _saving || _choosing) return;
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
        title: Text(widget.vehicle == null ? 'Add car' : 'Edit car'),
      ),
      body: SafeArea(
        child: Form(
          key: _form,
          child: ListView(
            padding: const EdgeInsets.all(20),
            children: [
              Row(
                children: [
                  if (_selectedPhoto != null)
                    ClipRRect(
                      borderRadius: BorderRadius.circular(12),
                      child: Image.file(
                        File(_selectedPhoto!.path),
                        width: 72,
                        height: 72,
                        fit: BoxFit.cover,
                        cacheWidth: 216,
                      ),
                    )
                  else
                    VehiclePhoto(path: _photoPath, size: 72),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Wrap(
                      spacing: 4,
                      children: [
                        TextButton(
                          onPressed: _saving || _choosing ? null : _choosePhoto,
                          child: const Text('Choose photo'),
                        ),
                        if (_selectedPhoto != null || _photoPath != null)
                          TextButton(
                            onPressed: _saving || _choosing
                                ? null
                                : () => setState(() {
                                    _selectedPhoto = null;
                                    _photoPath = null;
                                    _dirty = true;
                                  }),
                            child: const Text('Remove'),
                          ),
                      ],
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 20),
              _field(_brand, 'Brand', required: true),
              _field(_model, 'Model', required: true),
              _field(
                _year,
                'Model year',
                required: true,
                numeric: true,
                minimum: 1886,
              ),
              if (widget.vehicle == null) ...[
                _field(
                  _km,
                  'Initial odometer (km)',
                  required: true,
                  numeric: true,
                ),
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
              ],
              const SizedBox(height: 12),
              Text(
                'Optional details',
                style: Theme.of(context).textTheme.titleMedium,
              ),
              const SizedBox(height: 10),
              _field(_nickname, 'Nickname'),
              _field(_plate, 'Plate number'),
              _field(_transmission, 'Transmission'),
              _field(
                _capacity,
                'Engine capacity (cc)',
                numeric: true,
                minimum: 1,
              ),
              _field(_fuel, 'Fuel type'),
              ListTile(
                contentPadding: EdgeInsets.zero,
                title: const Text('Purchase date'),
                subtitle: Text(_purchaseDate ?? 'Not recorded'),
                trailing: _purchaseDate == null
                    ? const Icon(Icons.calendar_today_outlined)
                    : IconButton(
                        onPressed: _saving
                            ? null
                            : () => setState(() {
                                _purchaseDate = null;
                                _dirty = true;
                              }),
                        icon: const Icon(Icons.clear),
                      ),
                onTap: _saving
                    ? null
                    : () async {
                        final value = await pickLocalDate(
                          context,
                          _purchaseDate ?? localDate(DateTime.now()),
                        );
                        if (mounted && value != null) {
                          setState(() {
                            _purchaseDate = value;
                            _dirty = true;
                          });
                        }
                      },
              ),
              _field(_price, 'Purchase price (IDR)', numeric: true),
              const Text(
                'Photos and details are kept on this device. Use test data only.',
              ),
              const SizedBox(height: 16),
              FilledButton(
                onPressed: _saving || _choosing ? null : _save,
                child: Text(_saving ? 'Saving…' : 'Save car'),
              ),
            ],
          ),
        ),
      ),
    ),
  );
}

import 'dart:io';

import 'package:material_ui/material_ui.dart';

import '../data/vehicle_photo_store.dart';
import '../domain/garage_models.dart';

Future<bool> confirmAction(
  BuildContext context,
  String title,
  String message,
  String action,
) async =>
    await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(title),
        content: Text(message),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context, false),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(context, true),
            child: Text(action),
          ),
        ],
      ),
    ) ??
    false;

void showGarageError(BuildContext context, Object error) =>
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          error is GarageException
              ? error.message
              : 'Could not complete the action. Try again.',
        ),
      ),
    );

Future<String?> pickLocalDate(BuildContext context, String date) async {
  final today = DateTime.now();
  final selected = await showDatePicker(
    context: context,
    initialDate: DateTime.tryParse(date) ?? today,
    firstDate: DateTime(1886),
    lastDate: today,
  );
  return selected == null ? null : localDate(selected);
}

class VehiclePhoto extends StatelessWidget {
  const VehiclePhoto({super.key, required this.path, this.size = 56});
  final String? path;
  final double size;
  @override
  Widget build(BuildContext context) {
    final fallback = Icon(Icons.directions_car_outlined, size: size * 0.66);
    return SizedBox(
      width: size,
      height: size,
      child: ClipRRect(
        borderRadius: BorderRadius.circular(12),
        child: path == null
            ? fallback
            : FutureBuilder<File>(
                future: VehiclePhotoStore().file(path!),
                builder: (context, snapshot) => snapshot.hasData
                    ? Image.file(
                        snapshot.data!,
                        fit: BoxFit.cover,
                        cacheWidth: (size * 3).round(),
                        errorBuilder: (_, _, _) => fallback,
                      )
                    : fallback,
              ),
      ),
    );
  }
}

class GarageLoadError extends StatelessWidget {
  const GarageLoadError({super.key, required this.retry});
  final VoidCallback retry;
  @override
  Widget build(BuildContext context) => Center(
    child: Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        const Text('Could not load local data.'),
        TextButton(onPressed: retry, child: const Text('Retry')),
      ],
    ),
  );
}

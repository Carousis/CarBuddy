import 'dart:io';
import 'dart:ui' as ui;

import 'package:image_picker/image_picker.dart';
import 'package:path_provider/path_provider.dart';
import 'package:uuid/uuid.dart';

class VehiclePhotoStore {
  Future<XFile?> choose() => ImagePicker().pickImage(
    source: ImageSource.gallery,
    maxWidth: 1200,
    maxHeight: 1200,
    imageQuality: 85,
    requestFullMetadata: false,
  );

  Future<File> file(String path) async {
    if (!RegExp(r'^vehicle_photos/[a-f0-9-]+\.png$').hasMatch(path)) {
      throw ArgumentError('Invalid vehicle photo path');
    }
    final root = await getApplicationDocumentsDirectory();
    return File('${root.path}/$path');
  }

  // Re-encode the selected image to remove EXIF/location metadata.
  Future<String> save(XFile selected) async {
    if (await selected.length() > 20 * 1024 * 1024) {
      throw const FormatException('The image is too large.');
    }
    final codec = await ui.instantiateImageCodec(await selected.readAsBytes());
    try {
      final frame = await codec.getNextFrame();
      try {
        final bytes = await frame.image.toByteData(
          format: ui.ImageByteFormat.png,
        );
        if (bytes == null) {
          throw const FormatException('Could not decode image.');
        }
        final path = 'vehicle_photos/${const Uuid().v4()}.png';
        final target = await file(path);
        await target.parent.create(recursive: true);
        try {
          await target.writeAsBytes(bytes.buffer.asUint8List(), flush: true);
        } catch (_) {
          if (await target.exists()) await target.delete();
          rethrow;
        }
        return path;
      } finally {
        frame.image.dispose();
      }
    } finally {
      codec.dispose();
    }
  }

  Future<void> remove(String? path) async {
    if (path == null) return;
    try {
      final target = await file(path);
      if (await target.exists()) await target.delete();
    } catch (_) {
      // An orphaned photo is safer than failing an already committed save.
    }
  }
}

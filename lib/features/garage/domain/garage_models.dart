String localDate(DateTime date) =>
    '${date.year.toString().padLeft(4, '0')}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}';

String? optionalText(String? value) {
  final text = value?.trim();
  return text == null || text.isEmpty ? null : text;
}

class GarageException implements Exception {
  const GarageException(this.message);
  final String message;
  @override
  String toString() => message;
}

class VehicleDetails {
  const VehicleDetails({
    required this.brand,
    required this.model,
    required this.year,
    this.nickname,
    this.plate,
    this.transmission,
    this.engineCapacity,
    this.fuelType,
    this.photoPath,
    this.purchaseDate,
    this.purchasePrice,
  });

  final String brand;
  final String model;
  final int year;
  final String? nickname,
      plate,
      transmission,
      fuelType,
      photoPath,
      purchaseDate;
  final int? engineCapacity, purchasePrice;

  String get label => optionalText(nickname) ?? '$brand $model';

  void validate(DateTime today) {
    if (brand.trim().isEmpty || model.trim().isEmpty) {
      throw const GarageException('Brand and model are required.');
    }
    if (year < 1886 || year > today.year + 1) {
      throw const GarageException('Enter a valid model year.');
    }
    if (engineCapacity != null && engineCapacity! <= 0) {
      throw const GarageException('Engine capacity must be positive.');
    }
    if (purchasePrice != null && purchasePrice! < 0) {
      throw const GarageException('Purchase price cannot be negative.');
    }
    if (purchaseDate != null) validateDate(purchaseDate!, today);
  }
}

class GarageVehicle {
  const GarageVehicle(this.id, this.details, this.archived);
  final String id;
  final VehicleDetails details;
  final bool archived;
  String get label => details.label;
}

class GarageState {
  const GarageState(this.vehicles, this.activeId);
  final List<GarageVehicle> vehicles;
  final String? activeId;

  GarageVehicle? get active {
    for (final vehicle in vehicles) {
      if (vehicle.id == activeId && !vehicle.archived) return vehicle;
    }
    return null;
  }
}

class OdometerEntry {
  const OdometerEntry({
    required this.id,
    required this.vehicleId,
    required this.km,
    required this.date,
    required this.source,
    required this.sequence,
    required this.createdAt,
    this.notes,
  });
  final String id, vehicleId, date, source;
  final int km, sequence;
  final DateTime createdAt;
  final String? notes;
}

void validateDate(String date, DateTime today) {
  final parsed = DateTime.tryParse(date);
  if (parsed == null ||
      localDate(parsed) != date ||
      date.compareTo(localDate(today)) > 0 ||
      parsed.year < 1886) {
    throw const GarageException('Enter a valid date, not in the future.');
  }
}

void validateOdometer(int km, String date, DateTime today) {
  if (km < 0 || km > 999999999) {
    throw const GarageException('Enter a valid nonnegative odometer reading.');
  }
  validateDate(date, today);
}

// Chronology is date, then insertion sequence, then ID. Do not sort by mileage.
void validateChronology(List<OdometerEntry> existing, OdometerEntry candidate) {
  final readings =
      [...existing.where((entry) => entry.id != candidate.id), candidate]
        ..sort((a, b) {
          final byDate = a.date.compareTo(b.date);
          if (byDate != 0) return byDate;
          final bySequence = a.sequence.compareTo(b.sequence);
          return bySequence != 0 ? bySequence : a.id.compareTo(b.id);
        });
  if (existing.any(
    (entry) =>
        entry.id != candidate.id &&
        entry.date == candidate.date &&
        entry.km == candidate.km,
  )) {
    throw const GarageException(
      'This reading is already recorded for that date.',
    );
  }
  for (var index = 1; index < readings.length; index++) {
    if (readings[index].km < readings[index - 1].km) {
      throw const GarageException(
        'Reading conflicts with the mileage history. Correct the date or mileage.',
      );
    }
  }
}

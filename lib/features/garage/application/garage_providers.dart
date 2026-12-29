import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../settings/application/settings_providers.dart';
import '../data/garage_repository.dart';
import '../domain/garage_models.dart';

final garageRepositoryProvider = Provider<GarageRepository>(
  (ref) => GarageRepository(ref.watch(databaseProvider)),
);

final garageProvider = StreamProvider<GarageState>(
  (ref) => ref.watch(garageRepositoryProvider).watchGarage(),
);

final odometerProvider = StreamProvider.family<List<OdometerEntry>, String>(
  (ref, vehicleId) =>
      ref.watch(garageRepositoryProvider).watchReadings(vehicleId),
);

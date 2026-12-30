import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../settings/application/settings_providers.dart';
import '../data/maintenance_repository.dart';
import '../domain/maintenance_dashboard.dart';

final maintenanceRepositoryProvider = Provider<MaintenanceRepository>(
  (ref) => MaintenanceRepository(ref.watch(databaseProvider)),
);

final maintenanceDashboardProvider =
    StreamProvider.autoDispose.family<MaintenanceDashboard, String>(
      (ref, vehicleId) {
        final repo = ref.watch(maintenanceRepositoryProvider);
        return repo.watchDashboard(vehicleId);
      },
    );

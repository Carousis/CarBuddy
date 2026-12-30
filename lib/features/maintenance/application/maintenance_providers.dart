import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../settings/application/settings_providers.dart';
import '../data/maintenance_repository.dart';

final maintenanceRepositoryProvider = Provider<MaintenanceRepository>(
  (ref) => MaintenanceRepository(ref.watch(databaseProvider)),
);

final maintenanceDashboardProvider = StreamProvider.autoDispose.family((
  Ref ref,
  String vehicleId,
) {
  final repo = ref.watch(maintenanceRepositoryProvider);
  return repo.watchDashboard(vehicleId);
});

final scheduleTemplatesProvider = FutureProvider.autoDispose.family((
  Ref ref,
  String vehicleId,
) {
  return ref.watch(maintenanceRepositoryProvider).scheduleTemplates(vehicleId);
});

final scheduleDetailProvider = FutureProvider.autoDispose.family((
  Ref ref,
  (String, String) key,
) {
  return ref
      .watch(maintenanceRepositoryProvider)
      .scheduleDetail(key.$1, key.$2);
});

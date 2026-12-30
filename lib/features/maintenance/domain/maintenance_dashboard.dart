import 'maintenance_plan.dart';

enum DashboardStatus {
  overdue('Overdue'),
  due('Due'),
  dueSoon('Due soon'),
  upToDate('Up to date'),
  notScheduled('Not scheduled'),
  disabled('Disabled');

  const DashboardStatus(this.label);
  final String label;

  bool get needsAttention => index <= DashboardStatus.dueSoon.index;
}

enum DashboardFilter {
  all('All'),
  attention('Needs attention'),
  upToDate('Up to date'),
  notScheduled('Not scheduled'),
  disabled('Disabled');

  const DashboardFilter(this.label);
  final String label;

  bool matches(DashboardStatus status) => switch (this) {
    DashboardFilter.all => true,
    DashboardFilter.attention => status.needsAttention,
    DashboardFilter.upToDate => status == DashboardStatus.upToDate,
    DashboardFilter.notScheduled => status == DashboardStatus.notScheduled,
    DashboardFilter.disabled => status == DashboardStatus.disabled,
  };
}

class MaintenanceDashboardEntry {
  const MaintenanceDashboardEntry(this.id, this.name, this.enabled, this.due);
  final String id, name;
  final bool enabled;
  final MaintenanceDue due;

  DashboardStatus get status => !enabled
      ? DashboardStatus.disabled
      : switch (due.status) {
          MaintenanceStatus.overdue => DashboardStatus.overdue,
          MaintenanceStatus.due => DashboardStatus.due,
          MaintenanceStatus.dueSoon => DashboardStatus.dueSoon,
          MaintenanceStatus.upToDate => DashboardStatus.upToDate,
          MaintenanceStatus.notScheduled => DashboardStatus.notScheduled,
        };
}

class MaintenanceDashboard {
  const MaintenanceDashboard(this.currentKm, this.entries);
  final int? currentKm;
  final List<MaintenanceDashboardEntry> entries;

  int count(DashboardStatus status) =>
      entries.where((entry) => entry.status == status).length;

  List<MaintenanceDashboardEntry> filtered(DashboardFilter filter) {
    final result = entries
        .where((entry) => filter.matches(entry.status))
        .toList();
    result.sort((a, b) {
      final urgency = a.status.index.compareTo(b.status.index);
      if (urgency != 0) return urgency;
      final name = a.name.toLowerCase().compareTo(b.name.toLowerCase());
      return name != 0 ? name : a.id.compareTo(b.id);
    });
    return result;
  }
}

class ScheduleDetail {
  const ScheduleDetail({
    required this.plan,
    required this.entry,
    required this.currentKm,
    required this.archived,
    this.completedDate,
    this.completedKm,
  });

  final MaintenancePlan plan;
  final MaintenanceDashboardEntry entry;
  final int? currentKm, completedKm;
  final String? completedDate;
  final bool archived;

  String? get baselineDate => completedDate ?? plan.initialDate;
  int? get baselineKm => completedDate == null ? plan.initialKm : completedKm;
}

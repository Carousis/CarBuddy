import '../../garage/domain/garage_models.dart';

enum MaintenanceStatus { notScheduled, upToDate, dueSoon, due, overdue }

class MaintenancePlan {
  const MaintenancePlan({
    required this.name,
    this.intervalKm,
    this.intervalValue,
    this.intervalUnit,
    this.initialDate,
    this.initialKm,
    this.warningKm = 0,
    this.warningDays = 0,
    this.enabled = true,
  });

  final String name;
  final int? intervalKm, intervalValue, initialKm;
  final String? intervalUnit, initialDate;
  final int warningKm, warningDays;
  final bool enabled;

  void validate(DateTime today) {
    if (name.trim().isEmpty) throw ArgumentError('Enter a task name.');
    if (intervalKm == null && intervalValue == null) {
      throw ArgumentError('Enter at least one interval.');
    }
    if ((intervalKm != null && (intervalKm! <= 0 || intervalKm! > 999999999)) ||
        (intervalValue != null &&
            (intervalValue! <= 0 || intervalValue! > 9999)) ||
        (intervalValue == null) != (intervalUnit == null) ||
        (intervalUnit != null &&
            !['day', 'month', 'year'].contains(intervalUnit))) {
      throw ArgumentError('Enter a valid positive interval.');
    }
    if (warningKm < 0 ||
        warningDays < 0 ||
        (initialKm != null && (initialKm! < 0 || initialKm! > 999999999))) {
      throw ArgumentError(
        'Mileage and warning thresholds must be nonnegative.',
      );
    }
    if (initialDate != null) validateDate(initialDate!, today);
  }
}

class ScheduleTemplate {
  const ScheduleTemplate(this.id, this.plan, {required this.added});

  final String id;
  final MaintenancePlan plan;
  final bool added;
}

class MaintenanceDue {
  const MaintenanceDue({
    required this.status,
    this.originalDate,
    this.originalKm,
    this.dueDate,
    this.dueKm,
    required this.missingDate,
    required this.missingKm,
  });

  final MaintenanceStatus status;
  final String? originalDate, dueDate;
  final int? originalKm, dueKm;
  final bool missingDate, missingKm;
}

// Work with calendar dates in UTC for arithmetic, not elapsed local hours.
DateTime _calendarDate(String value) => DateTime.parse('${value}T00:00:00Z');

String addCalendarInterval(String date, int value, String unit) {
  final start = _calendarDate(date);
  if (unit == 'day') return localDate(start.add(Duration(days: value)));
  final month = DateTime.utc(
    start.year,
    start.month + (unit == 'year' ? value * 12 : value),
  );
  final lastDay = DateTime.utc(month.year, month.month + 1, 0).day;
  return localDate(
    DateTime.utc(
      month.year,
      month.month,
      start.day > lastDay ? lastDay : start.day,
    ),
  );
}

MaintenanceDue calculateMaintenanceDue(
  MaintenancePlan plan, {
  required DateTime today,
  required int? currentKm,
  String? completedDate,
  int? completedKm,
  String? adjustedDate,
  int? adjustedKm,
}) {
  // A completion with unknown mileage must not fall back to the initial mileage.
  final baselineDate = completedDate ?? plan.initialDate;
  final baselineKm = completedDate == null ? plan.initialKm : completedKm;
  final originalDate = plan.intervalValue == null || baselineDate == null
      ? null
      : addCalendarInterval(
          baselineDate,
          plan.intervalValue!,
          plan.intervalUnit!,
        );
  final originalKm = plan.intervalKm == null || baselineKm == null
      ? null
      : baselineKm + plan.intervalKm!;
  final dueDate = originalDate == null ? null : adjustedDate ?? originalDate;
  final dueKm = originalKm == null ? null : adjustedKm ?? originalKm;
  final missingDate = plan.intervalValue != null && dueDate == null;
  final missingKm =
      plan.intervalKm != null && (dueKm == null || currentKm == null);
  final remainingDays = dueDate == null
      ? null
      : _calendarDate(dueDate)
            .difference(_calendarDate(localDate(today)))
            .inDays;
  final remainingKm = dueKm == null || currentKm == null
      ? null
      : dueKm - currentKm;
  MaintenanceStatus statusFor(int? remaining, int warning) {
    if (remaining == null) return MaintenanceStatus.notScheduled;
    if (remaining < 0) return MaintenanceStatus.overdue;
    if (remaining == 0) return MaintenanceStatus.due;
    if (remaining <= warning) return MaintenanceStatus.dueSoon;
    return MaintenanceStatus.upToDate;
  }

  final byDate = statusFor(remainingDays, plan.warningDays);
  final byKm = statusFor(remainingKm, plan.warningKm);
  return MaintenanceDue(
    status: !plan.enabled
        ? MaintenanceStatus.notScheduled
        : (byDate.index >= byKm.index ? byDate : byKm),
    originalDate: originalDate,
    originalKm: originalKm,
    dueDate: dueDate,
    dueKm: dueKm,
    missingDate: missingDate,
    missingKm: missingKm,
  );
}

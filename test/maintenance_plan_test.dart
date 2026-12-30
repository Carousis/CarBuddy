import 'package:carbuddy/features/maintenance/domain/maintenance_plan.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  const plan = MaintenancePlan(
    name: 'Test',
    intervalKm: 5000,
    intervalValue: 1,
    intervalUnit: 'month',
    initialDate: '2024-01-31',
    initialKm: 180000,
    warningKm: 500,
    warningDays: 3,
  );

  test('clamps month and leap year boundaries, including December', () {
    expect(addCalendarInterval('2024-01-31', 1, 'month'), '2024-02-29');
    expect(addCalendarInterval('2024-02-29', 1, 'year'), '2025-02-28');
    expect(addCalendarInterval('2024-12-31', 1, 'month'), '2025-01-31');
    expect(addCalendarInterval('2024-02-28', 1, 'day'), '2024-02-29');
  });

  test('combined schedule takes the most urgent known dimension', () {
    MaintenanceDue due(int day, int km) => calculateMaintenanceDue(
      plan,
      today: DateTime(2024, 2, day),
      currentKm: km,
    );
    expect(due(20, 184000).status, MaintenanceStatus.upToDate);
    expect(due(20, 184500).status, MaintenanceStatus.dueSoon);
    expect(due(20, 185000).status, MaintenanceStatus.due);
    expect(due(20, 185001).status, MaintenanceStatus.overdue);
    expect(due(26, 181000).status, MaintenanceStatus.dueSoon);
    expect(due(29, 181000).status, MaintenanceStatus.due);
    expect(
      calculateMaintenanceDue(
        plan,
        today: DateTime(2024, 3, 1),
        currentKm: 181000,
      ).status,
      MaintenanceStatus.overdue,
    );
  });

  test('unknown baseline is not invented or carried across completion', () {
    final result = calculateMaintenanceDue(
      plan,
      today: DateTime(2024, 2, 20),
      currentKm: 185000,
      completedDate: '2024-02-15',
    );
    expect(result.originalKm, isNull);
    expect(result.missingKm, isTrue);
    expect(result.dueDate, '2024-03-15');
    expect(result.status, MaintenanceStatus.upToDate);
    final unplanned = calculateMaintenanceDue(
      const MaintenancePlan(name: 'Test', intervalKm: 1000),
      today: DateTime(2024, 2, 20),
      currentKm: 1000,
    );
    expect(unplanned.status, MaintenanceStatus.notScheduled);
    expect(unplanned.missingKm, isTrue);
  });

  test(
    'overrides preserve regular due values and disabled plan is not scheduled',
    () {
      final result = calculateMaintenanceDue(
        plan,
        today: DateTime(2024, 2, 20),
        currentKm: 185000,
        adjustedKm: 186000,
      );
      expect(result.originalKm, 185000);
      expect(result.dueKm, 186000);
      expect(result.status, MaintenanceStatus.upToDate);
      final disabled = calculateMaintenanceDue(
        const MaintenancePlan(
          name: 'Test',
          intervalKm: 1000,
          initialKm: 1000,
          enabled: false,
        ),
        today: DateTime(2024, 2, 20),
        currentKm: 3000,
      );
      expect(disabled.status, MaintenanceStatus.notScheduled);
    },
  );

  test('validation rejects invalid intervals, dates and thresholds', () {
    final now = DateTime(2024, 2, 20);
    for (final invalid in [
      const MaintenancePlan(name: 'Test'),
      const MaintenancePlan(name: 'Test', intervalKm: -1),
      const MaintenancePlan(name: 'Test', intervalValue: 1),
      const MaintenancePlan(
        name: 'Test',
        intervalValue: 1,
        intervalUnit: 'week',
      ),
      const MaintenancePlan(name: 'Test', intervalKm: 1000, warningKm: -1),
      const MaintenancePlan(
        name: 'Test',
        intervalKm: 1000,
        initialDate: '2024-02-30',
      ),
    ]) {
      expect(() => invalid.validate(now), throwsA(anything));
    }
  });
}

import 'dart:async';

import 'package:carbuddy/app/app.dart';
import 'package:carbuddy/core/database/app_database.dart';
import 'package:carbuddy/features/garage/data/garage_repository.dart';
import 'package:carbuddy/features/garage/domain/garage_models.dart';
import 'package:carbuddy/features/maintenance/data/maintenance_repository.dart';
import 'package:carbuddy/features/maintenance/domain/maintenance_dashboard.dart';
import 'package:carbuddy/features/maintenance/domain/maintenance_plan.dart';
import 'package:carbuddy/features/maintenance/presentation/add_schedule_screen.dart';
import 'package:carbuddy/features/settings/application/settings_providers.dart';
import 'package:drift/native.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

void main() {
  test('status precedence, stable names, counts and filters', () {
    MaintenanceDashboardEntry entry(
      String id,
      String name,
      MaintenanceStatus status, {
      bool enabled = true,
    }) {
      return MaintenanceDashboardEntry(
        id,
        name,
        enabled,
        MaintenanceDue(status: status, missingDate: false, missingKm: false),
      );
    }

    final dashboard = MaintenanceDashboard(1000, [
      entry('6', 'Disabled', MaintenanceStatus.overdue, enabled: false),
      entry('5', 'Unknown', MaintenanceStatus.notScheduled),
      entry('4', 'Good', MaintenanceStatus.upToDate),
      entry('3', 'Soon', MaintenanceStatus.dueSoon),
      entry('2', 'Due', MaintenanceStatus.due),
      entry('z', 'oil', MaintenanceStatus.overdue),
      entry('b', 'Oil', MaintenanceStatus.overdue),
      entry('a', 'Brake', MaintenanceStatus.overdue),
    ]);
    List<String> ids(DashboardFilter filter) =>
        dashboard.filtered(filter).map((entry) => entry.id).toList();
    expect(ids(DashboardFilter.all), ['a', 'b', 'z', '2', '3', '4', '5', '6']);
    expect(ids(DashboardFilter.attention), ['a', 'b', 'z', '2', '3']);
    expect(ids(DashboardFilter.upToDate), ['4']);
    expect(ids(DashboardFilter.notScheduled), ['5']);
    expect(ids(DashboardFilter.disabled), ['6']);
    expect(dashboard.count(DashboardStatus.overdue), 3);
    expect(dashboard.count(DashboardStatus.disabled), 1);
  });

  test('dashboard watches mileage and isolates cars', () async {
    final db = AppDatabase(NativeDatabase.memory());
    addTearDown(db.close);
    final now = DateTime(2026, 12, 30);
    final garage = GarageRepository(db, now: () => now);
    final repo = MaintenanceRepository(db, now: () => now);
    await garage.addVehicle(
      const VehicleDetails(brand: 'A', model: 'One', year: 2004),
      1000,
      '2026-12-30',
    );
    await garage.addVehicle(
      const VehicleDetails(brand: 'B', model: 'Two', year: 2015),
      5000,
      '2026-12-30',
    );
    final cars = await db.select(db.vehicles).get();
    final a = cars.singleWhere((car) => car.brand == 'A').id;
    final b = cars.singleWhere((car) => car.brand == 'B').id;
    final stream = StreamIterator(repo.watchDashboard(a));
    addTearDown(stream.cancel);
    expect(await stream.moveNext(), isTrue);
    expect(stream.current.entries, isEmpty);
    expect(stream.current.currentKm, 1000);
    final id = await repo.saveSchedule(
      a,
      const MaintenancePlan(
        name: 'Oil',
        intervalKm: 1100,
        initialKm: 0,
        warningKm: 100,
        intervalValue: 6,
        intervalUnit: 'month',
      ),
    );
    expect(await stream.moveNext(), isTrue);
    expect(stream.current.entries.single.status, DashboardStatus.dueSoon);
    expect(stream.current.entries.single.due.missingDate, isTrue);
    final readings = await db.select(db.odometerReadings).get();
    final reading = readings.singleWhere((row) => row.vehicleId == a);
    await db
        .update(db.odometerReadings)
        .replace(reading.copyWith(readingKm: 1200));
    expect(await stream.moveNext(), isTrue);
    expect(stream.current.currentKm, 1200);
    expect(stream.current.entries.single.status, DashboardStatus.overdue);
    expect((await repo.due(a, id)).status, MaintenanceStatus.overdue);
    expect((await repo.dashboard(b)).entries, isEmpty);
    expect((await repo.dashboard(b)).currentKm, 5000);
    await db
        .update(db.maintenanceSchedules)
        .replace((await repo.schedules(a)).single.copyWith(enabled: false));
    expect(await stream.moveNext(), isTrue);
    expect(stream.current.entries.single.status, DashboardStatus.disabled);
  });

  testWidgets('add schedule manual basis and blank mileage fallback', (
    tester,
  ) async {
    tester.view.physicalSize = const Size(800, 1000);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    await tester.pumpWidget(
      const ProviderScope(
        child: MaterialApp(
          home: ScheduleForm(
            car: GarageVehicle(
              'car-a',
              VehicleDetails(brand: 'Toyota', model: 'Avanza', year: 2015),
              false,
            ),
            currentKm: 2000,
            template: ScheduleTemplate(
              'oil',
              MaintenancePlan(
                name: 'Oil',
                intervalKm: 500,
                intervalValue: 1,
                intervalUnit: 'month',
              ),
              added: false,
            ),
          ),
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Due at: 2500 km'), findsOneWidget);
    final today = DateTime.now();
    final defaultDue = addCalendarInterval(localDate(today), 1, 'month');
    expect(find.text('Due date: $defaultDue'), findsOneWidget);
    await tester.tap(find.byType(CheckboxListTile));
    await tester.pumpAndSettle();
    expect(find.text('Last maintenance date'), findsOneWidget);
    await tester.tap(find.text('Last maintenance date'));
    await tester.pumpAndSettle();
    final firstDay = find.descendant(
      of: find.byType(DatePickerDialog),
      matching: find.text('1'),
    );
    await tester.tap(firstDay);
    await tester.pumpAndSettle();
    await tester.tap(find.text('OK'));
    await tester.pumpAndSettle();
    final manualDate = localDate(DateTime(today.year, today.month));
    final manualDue = addCalendarInterval(manualDate, 1, 'month');
    expect(find.text('Due date: $manualDue'), findsOneWidget);
    final mileage = find.byType(TextField).last;
    await tester.enterText(mileage, '1800');
    await tester.pumpAndSettle();
    expect(find.text('Due at: 2300 km'), findsOneWidget);
    await tester.enterText(mileage, '');
    await tester.pumpAndSettle();
    expect(find.text('Due at: 2500 km'), findsOneWidget);
  });

  testWidgets('dashboard navigation, active car and filter', (tester) async {
    final db = AppDatabase(NativeDatabase.memory());
    final garage = GarageRepository(db);
    final repo = MaintenanceRepository(db);
    final date = localDate(DateTime.now());
    await tester.runAsync(() async {
      await garage.addVehicle(
        const VehicleDetails(brand: 'Suzuki', model: 'Aerio', year: 2004),
        1000,
        date,
      );
      await garage.addVehicle(
        const VehicleDetails(brand: 'Toyota', model: 'Avanza', year: 2015),
        2000,
        date,
      );
      final cars = await db.select(db.vehicles).get();
      final a = cars.singleWhere((car) => car.brand == 'Suzuki').id;
      await repo.saveSchedule(
        a,
        const MaintenancePlan(
          name: 'Oil change',
          intervalKm: 500,
          initialKm: 0,
        ),
      );
      await repo.saveSchedule(
        a,
        const MaintenancePlan(
          name: 'Air filter',
          intervalKm: 5000,
          initialKm: 0,
        ),
      );
    });
    await tester.pumpWidget(
      ProviderScope(
        overrides: [databaseProvider.overrideWithValue(db)],
        child: const CarBuddyApp(),
      ),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Maintenance'));
    await tester.pumpAndSettle();
    expect(find.text('Toyota Avanza'), findsOneWidget);
    expect(find.text('2000 km'), findsOneWidget);
    expect(
      find.text('No maintenance schedules for this car yet.'),
      findsOneWidget,
    );
    await tester.tap(find.text('Add schedule'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Custom schedule'));
    await tester.pumpAndSettle();
    expect(find.text('Configure schedule'), findsOneWidget);
    expect(find.text('Last maintenance date'), findsNothing);
    expect(find.byType(CheckboxListTile), findsOneWidget);
    expect(
      tester.widget<CheckboxListTile>(find.byType(CheckboxListTile)).value,
      isTrue,
    );
    await tester.enterText(find.byType(TextField).at(0), 'Custom check');
    await tester.enterText(find.byType(TextField).at(1), '500');
    await tester.pumpAndSettle();
    await tester.scrollUntilVisible(
      find.text('Due at: 2500 km'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    await tester.scrollUntilVisible(
      find.text('Save schedule'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Save schedule'));
    await tester.pumpAndSettle();
    expect(find.text('Custom check'), findsOneWidget);
    await tester.tap(find.text('Custom check'));
    await tester.pumpAndSettle();
    expect(find.text('Schedule detail'), findsOneWidget);
    expect(find.text('Interval: 500 km'), findsOneWidget);
    expect(find.text('Date: $date'), findsOneWidget);
    expect(find.text('Mileage: 2000 km'), findsOneWidget);
    expect(find.text('Due at: 2500 km'), findsOneWidget);
    await tester.scrollUntilVisible(
      find.text('Edit schedule'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Edit schedule'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(TextField).at(0), 'Edited check');
    await tester.enterText(find.byType(TextField).at(1), '750');
    await tester.pumpAndSettle();
    await tester.scrollUntilVisible(
      find.text('Last maintenance date'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    final baseline = find.byWidgetPredicate(
      (widget) =>
          widget is TextField &&
          widget.decoration?.labelText == 'Last maintenance mileage (km)',
    );
    await tester.scrollUntilVisible(
      baseline,
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    await tester.enterText(baseline, '1800');
    await tester.pumpAndSettle();
    await tester.scrollUntilVisible(
      find.text('Save schedule'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Save schedule'));
    await tester.pumpAndSettle();
    expect(find.text('Edited check'), findsOneWidget);
    expect(find.text('Interval: 750 km'), findsOneWidget);
    expect(find.text('Due at: 2550 km'), findsOneWidget);
    expect(find.text('Mileage: 1800 km'), findsOneWidget);
    await tester.scrollUntilVisible(
      find.text('Disable schedule'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Disable schedule').hitTestable());
    await tester.pumpAndSettle();
    await tester.tap(find.text('Disable'));
    await tester.pumpAndSettle();
    expect(find.text('Disabled'), findsOneWidget);
    await tester.scrollUntilVisible(
      find.text('Enable schedule'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.pumpAndSettle();
    expect(find.text('Enable schedule').hitTestable(), findsOneWidget);
    await tester.pageBack();
    await tester.pumpAndSettle();
    await tester.tap(find.text('Garage'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Suzuki Aerio'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Maintenance'));
    await tester.pumpAndSettle();
    expect(find.text('Suzuki Aerio'), findsOneWidget);
    expect(find.text('1000 km'), findsOneWidget);
    expect(find.text('Oil change'), findsOneWidget);
    await tester.tap(find.text('Needs attention'));
    await tester.pumpAndSettle();
    expect(find.text('Oil change'), findsOneWidget);
    expect(find.text('Air filter'), findsNothing);
    await tester.pumpWidget(const SizedBox.shrink());
    await tester.pumpAndSettle();
    final closing = db.close();
    await tester.pump(const Duration(seconds: 1));
    await closing;
  });
}

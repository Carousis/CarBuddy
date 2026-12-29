import 'package:carbuddy/app/app.dart';
import 'package:carbuddy/core/database/app_database.dart';
import 'package:carbuddy/features/garage/data/garage_repository.dart';
import 'package:carbuddy/features/garage/domain/garage_models.dart';
import 'package:carbuddy/features/settings/application/settings_providers.dart';
import 'package:drift/native.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

void main() {
  testWidgets('switch cars and quick add to the displayed car', (tester) async {
    final db = AppDatabase(NativeDatabase.memory());

    final repo = GarageRepository(db);
    final date = localDate(DateTime.now());
    await tester.runAsync(() async {
      await repo.addVehicle(
        const VehicleDetails(brand: 'Suzuki', model: 'Aerio', year: 2004),
        1000,
        date,
      );
      await repo.addVehicle(
        const VehicleDetails(brand: 'Toyota', model: 'Avanza', year: 2015),
        2000,
        date,
      );
    });
    await tester.pumpWidget(
      ProviderScope(
        overrides: [databaseProvider.overrideWithValue(db)],
        child: const CarBuddyApp(),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('2000 km'), findsOneWidget);
    await tester.tap(find.text('Garage'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Suzuki Aerio'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Home'));
    await tester.pumpAndSettle();
    expect(find.text('1000 km'), findsOneWidget);
    await tester.tap(find.text('Quick add odometer'));
    await tester.pumpAndSettle();
    expect(find.text('Suzuki Aerio'), findsOneWidget);
    expect(find.text(date), findsOneWidget);
    await tester.enterText(find.byType(TextFormField).first, '1100');
    await tester.tap(find.text('Save reading'));
    await tester.pumpAndSettle();
    expect(find.text('1100 km'), findsOneWidget);
    await tester.pumpWidget(const SizedBox.shrink());
    await tester.pumpAndSettle();
    final closing = db.close();
    await tester.pump(const Duration(seconds: 1));
    await closing;
  });
}

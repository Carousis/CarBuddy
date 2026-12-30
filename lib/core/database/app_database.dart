import 'package:drift/drift.dart';
import 'package:drift_flutter/drift_flutter.dart';

part 'app_database.g.dart';
part 'maintenance_tables.dart';

class Vehicles extends Table {
  TextColumn get id => text()();
  TextColumn get brand => text()();
  TextColumn get model => text()();
  IntColumn get year => integer()();
  TextColumn get nickname => text().nullable()();
  TextColumn get plate => text().nullable()();
  TextColumn get transmission => text().nullable()();
  IntColumn get engineCapacity => integer().nullable()();
  TextColumn get fuelType => text().nullable()();
  TextColumn get photoPath => text().nullable()();
  TextColumn get purchaseDate => text().nullable()();
  IntColumn get purchasePrice => integer().nullable()();
  DateTimeColumn get archivedAt => dateTime().nullable()();
  DateTimeColumn get createdAt => dateTime()();
  DateTimeColumn get updatedAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};
}

@TableIndex(name: 'odometer_vehicle_date', columns: {#vehicleId, #readingDate})
class OdometerReadings extends Table {
  TextColumn get id => text()();
  TextColumn get vehicleId => text().references(Vehicles, #id)();
  // Drift converts this expression into a SQL CHECK constraint.
  IntColumn get readingKm => integer().check(
    // ignore: recursive_getters
    readingKm.isBiggerOrEqualValue(0),
  )();
  TextColumn get readingDate => text()();
  IntColumn get sequence => integer()();
  TextColumn get source => text().withDefault(const Constant('manual'))();
  TextColumn get notes => text().nullable()();
  DateTimeColumn get createdAt => dateTime()();
  DateTimeColumn get updatedAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};

  @override
  List<Set<Column<Object>>> get uniqueKeys => [
    {vehicleId, readingDate, readingKm},
  ];
}

class AppSettings extends Table {
  TextColumn get id => text()();
  TextColumn get theme => text().withDefault(const Constant('system'))();
  DateTimeColumn get updatedAt => dateTime()();
  TextColumn get activeVehicleId =>
      text().nullable().references(Vehicles, #id)();

  @override
  Set<Column<Object>> get primaryKey => {id};
}

const settingsId = '00000000-0000-4000-8000-000000000001';

@DriftDatabase(
  tables: [
    Vehicles,
    OdometerReadings,
    AppSettings,
    MaintenanceTemplates,
    MaintenanceSchedules,
    ServiceRecords,
    MaintenanceEvents,
    MaintenanceAdjustments,
    MaintenanceSnoozes,
    SpareParts,
    PartCompatibilities,
    ServiceItems,
    ServiceAttachments,
    RepairIssues,
  ],
)
class AppDatabase extends _$AppDatabase {
  AppDatabase([QueryExecutor? executor])
    : super(executor ?? driftDatabase(name: 'carbuddy'));

  @override
  int get schemaVersion => 4;

  @override
  MigrationStrategy get migration => MigrationStrategy(
    onCreate: (migrator) => migrator.createAll(),
    onUpgrade: (migrator, from, to) async {
      if (from < 1 || from >= to || to != 4) {
        throw StateError('Unsupported database migration: $from to $to');
      }
      await transaction(() async {
        if (from == 1) {
          await migrator.createTable(vehicles);
          await migrator.createTable(odometerReadings);
          await migrator.createIndex(odometerVehicleDate);
          await migrator.addColumn(appSettings, appSettings.activeVehicleId);
        }
        if (from < 3) {
          await migrator.createTable(maintenanceTemplates);
          await migrator.createTable(maintenanceSchedules);
          await migrator.createTable(serviceRecords);
          await migrator.createTable(maintenanceEvents);
          await migrator.createTable(maintenanceAdjustments);
          await migrator.createTable(maintenanceSnoozes);
          await migrator.createTable(spareParts);
          await migrator.createTable(partCompatibilities);
          await migrator.createTable(serviceItems);
          await migrator.createTable(serviceAttachments);
          await migrator.createTable(repairIssues);
          for (final index in [
            maintenanceVehicle,
            serviceVehicleDate,
            maintenanceEventScheduleDate,
            maintenanceEventService,
            partCompatibilityVehicle,
            serviceItemRecord,
            serviceAttachmentRecord,
            repairVehicleDate,
            repairService,
          ]) {
            await migrator.createIndex(index);
          }
        } else {
          await migrator.addColumn(
            maintenanceSchedules,
            maintenanceSchedules.templateId,
          );
        }
        await migrator.createIndex(maintenanceVehicleTemplate);
      });
    },
    beforeOpen: (details) async {
      await customStatement('PRAGMA foreign_keys = ON');
      // Stable IDs keep the editable examples from overwriting user changes.
      await customStatement('''
        INSERT OR IGNORE INTO maintenance_templates
          (id, name, interval_km, interval_value, interval_unit, warning_km, warning_days)
        VALUES
          ('00000000-0000-4000-8000-000000000101', 'Engine oil', 5000, 6, 'month', 500, 14),
          ('00000000-0000-4000-8000-000000000102', 'Oil filter', 10000, 12, 'month', 500, 14),
          ('00000000-0000-4000-8000-000000000103', 'Air filter', 10000, 12, 'month', 500, 14),
          ('00000000-0000-4000-8000-000000000104', 'Tire pressure check', NULL, 30, 'day', 0, 3),
          ('00000000-0000-4000-8000-000000000105', 'Transmission oil', 40000, 24, 'month', 1000, 30),
          ('00000000-0000-4000-8000-000000000106', 'Coolant', NULL, 24, 'month', 0, 30),
          ('00000000-0000-4000-8000-000000000107', 'Brake fluid', NULL, 24, 'month', 0, 30),
          ('00000000-0000-4000-8000-000000000108', 'Belt inspection', 10000, 12, 'month', 500, 14),
          ('00000000-0000-4000-8000-000000000109', 'Battery check', NULL, 6, 'month', 0, 14),
          ('00000000-0000-4000-8000-000000000110', 'Tire rotation', 10000, NULL, NULL, 500, 0)
      ''');
    },
  );
}

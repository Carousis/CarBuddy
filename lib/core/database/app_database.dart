import 'package:drift/drift.dart';
import 'package:drift_flutter/drift_flutter.dart';

part 'app_database.g.dart';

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

@DriftDatabase(tables: [Vehicles, OdometerReadings, AppSettings])
class AppDatabase extends _$AppDatabase {
  AppDatabase([QueryExecutor? executor])
    : super(executor ?? driftDatabase(name: 'carbuddy'));

  @override
  int get schemaVersion => 2;

  @override
  MigrationStrategy get migration => MigrationStrategy(
    onCreate: (migrator) => migrator.createAll(),
    onUpgrade: (migrator, from, to) async {
      if (from != 1 || to != 2) {
        throw StateError('Unsupported database migration: $from to $to');
      }
      await transaction(() async {
        await migrator.createTable(vehicles);
        await migrator.createTable(odometerReadings);
        await migrator.createIndex(odometerVehicleDate);
        await migrator.addColumn(appSettings, appSettings.activeVehicleId);
      });
    },
    beforeOpen: (details) async {
      await customStatement('PRAGMA foreign_keys = ON');
    },
  );
}

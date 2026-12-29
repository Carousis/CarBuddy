import 'package:drift/drift.dart';
import 'package:uuid/uuid.dart';

import '../../../core/database/app_database.dart';
import '../domain/garage_models.dart';

class GarageRepository {
  GarageRepository(this.db, {DateTime Function()? now})
    : _now = now ?? DateTime.now;
  final AppDatabase db;
  final DateTime Function() _now;
  final _uuid = const Uuid();

  Stream<GarageState> watchGarage() {
    final query =
        db.select(db.vehicles).join([
          leftOuterJoin(db.appSettings, db.appSettings.id.equals(settingsId)),
        ])..orderBy([
          OrderingTerm(expression: db.vehicles.brand),
          OrderingTerm(expression: db.vehicles.model),
          OrderingTerm(expression: db.vehicles.id),
        ]);
    return query.watch().map(
      (rows) => GarageState(
        rows.map((row) => _vehicle(row.readTable(db.vehicles))).toList(),
        rows.isEmpty
            ? null
            : rows.first.readTableOrNull(db.appSettings)?.activeVehicleId,
      ),
    );
  }

  Stream<List<OdometerEntry>> watchReadings(String vehicleId) =>
      _readings(vehicleId).watch().map((rows) => rows.map(_reading).toList());

  Future<void> addVehicle(VehicleDetails details, int km, String date) async {
    final now = _now();
    details.validate(now);
    validateOdometer(km, date, now);
    final id = _uuid.v4();
    await db.transaction(() async {
      await db
          .into(db.vehicles)
          .insert(
            VehiclesCompanion.insert(
              id: id,
              brand: details.brand.trim(),
              model: details.model.trim(),
              year: details.year,
              createdAt: now.toUtc(),
              updatedAt: now.toUtc(),
              nickname: Value(optionalText(details.nickname)),
              plate: Value(optionalText(details.plate)),
              transmission: Value(optionalText(details.transmission)),
              engineCapacity: Value(details.engineCapacity),
              fuelType: Value(optionalText(details.fuelType)),
              photoPath: Value(details.photoPath),
              purchaseDate: Value(details.purchaseDate),
              purchasePrice: Value(details.purchasePrice),
            ),
          );
      await _insertReading(id, km, date, null, now);
      await _setActive(id, now);
    });
  }

  Future<void> editVehicle(String id, VehicleDetails details) async {
    details.validate(_now());
    await db.transaction(() async {
      await _requireUnarchivedVehicle(id);
      await (db.update(db.vehicles)..where((row) => row.id.equals(id))).write(
        VehiclesCompanion(
          brand: Value(details.brand.trim()),
          model: Value(details.model.trim()),
          year: Value(details.year),
          nickname: Value(optionalText(details.nickname)),
          plate: Value(optionalText(details.plate)),
          transmission: Value(optionalText(details.transmission)),
          engineCapacity: Value(details.engineCapacity),
          fuelType: Value(optionalText(details.fuelType)),
          photoPath: Value(details.photoPath),
          purchaseDate: Value(details.purchaseDate),
          purchasePrice: Value(details.purchasePrice),
          updatedAt: Value(_now().toUtc()),
        ),
      );
    });
  }

  Future<void> selectVehicle(String id) => db.transaction(() async {
    await _requireUnarchivedVehicle(id);
    await _setActive(id, _now());
  });

  Future<void> archiveVehicle(String id) => db.transaction(() async {
    await _requireUnarchivedVehicle(id);
    final now = _now();
    await (db.update(db.vehicles)..where((row) => row.id.equals(id))).write(
      VehiclesCompanion(
        archivedAt: Value(now.toUtc()),
        updatedAt: Value(now.toUtc()),
      ),
    );
    final settings = await (db.select(
      db.appSettings,
    )..where((row) => row.id.equals(settingsId))).getSingleOrNull();
    if (settings?.activeVehicleId == id) {
      final next =
          await (db.select(db.vehicles)
                ..where((row) => row.archivedAt.isNull())
                ..orderBy([
                  (row) => OrderingTerm.asc(row.brand),
                  (row) => OrderingTerm.asc(row.model),
                  (row) => OrderingTerm.asc(row.id),
                ])
                ..limit(1))
              .getSingleOrNull();
      await _setActive(next?.id, now);
    }
  });

  Future<void> addReading(
    String vehicleId,
    int km,
    String date,
    String? notes,
  ) => db.transaction(() async {
    await _requireUnarchivedVehicle(vehicleId);
    await _insertReading(vehicleId, km, date, notes, _now());
  });

  Future<void> editReading(
    String vehicleId,
    String id,
    int km,
    String date,
    String? notes,
  ) => db.transaction(() async {
    await _requireUnarchivedVehicle(vehicleId);
    final original = await _requireReading(vehicleId, id);
    validateOdometer(km, date, _now());
    final candidate = OdometerEntry(
      id: id,
      vehicleId: vehicleId,
      km: km,
      date: date,
      source: original.source,
      notes: optionalText(notes),
      sequence: original.sequence,
      createdAt: original.createdAt,
    );
    validateChronology(
      (await _readings(vehicleId).get()).map(_reading).toList(),
      candidate,
    );
    await (db.update(db.odometerReadings)
          ..where((row) => row.id.equals(id) & row.vehicleId.equals(vehicleId)))
        .write(
          OdometerReadingsCompanion(
            readingKm: Value(km),
            readingDate: Value(date),
            notes: Value(optionalText(notes)),
            updatedAt: Value(_now().toUtc()),
          ),
        );
  });

  Future<void> deleteReading(String vehicleId, String id) =>
      db.transaction(() async {
        await _requireUnarchivedVehicle(vehicleId);
        await _requireReading(vehicleId, id);
        if ((await _readings(vehicleId).get()).length <= 1) {
          throw const GarageException('Keep at least one odometer reading.');
        }
        // No linked service/fuel records exist in Phase 1. Future phases add FK checks.
        await (db.delete(db.odometerReadings)..where(
              (row) => row.id.equals(id) & row.vehicleId.equals(vehicleId),
            ))
            .go();
      });

  Future<void> _insertReading(
    String vehicleId,
    int km,
    String date,
    String? notes,
    DateTime now,
  ) async {
    validateOdometer(km, date, now);
    final rows = await _readings(vehicleId).get();
    final sequence =
        rows.fold<int>(
          0,
          (max, row) => row.sequence > max ? row.sequence : max,
        ) +
        1;
    final id = _uuid.v4();
    final candidate = OdometerEntry(
      id: id,
      vehicleId: vehicleId,
      km: km,
      date: date,
      source: 'manual',
      notes: optionalText(notes),
      sequence: sequence,
      createdAt: now.toUtc(),
    );
    validateChronology(rows.map(_reading).toList(), candidate);
    await db
        .into(db.odometerReadings)
        .insert(
          OdometerReadingsCompanion.insert(
            id: id,
            vehicleId: vehicleId,
            readingKm: km,
            readingDate: date,
            sequence: sequence,
            notes: Value(optionalText(notes)),
            createdAt: now.toUtc(),
            updatedAt: now.toUtc(),
          ),
        );
  }

  SimpleSelectStatement<$OdometerReadingsTable, OdometerReading> _readings(
    String id,
  ) => db.select(db.odometerReadings)
    ..where((row) => row.vehicleId.equals(id))
    ..orderBy([
      (row) => OrderingTerm.desc(row.readingDate),
      (row) => OrderingTerm.desc(row.sequence),
      (row) => OrderingTerm.desc(row.id),
    ]);

  Future<void> _requireUnarchivedVehicle(String id) async {
    final row = await (db.select(
      db.vehicles,
    )..where((row) => row.id.equals(id))).getSingleOrNull();
    if (row == null || row.archivedAt != null) {
      throw const GarageException('This car is unavailable or archived.');
    }
  }

  Future<OdometerReading> _requireReading(String vehicleId, String id) async {
    final row =
        await (db.select(db.odometerReadings)..where(
              (row) => row.id.equals(id) & row.vehicleId.equals(vehicleId),
            ))
            .getSingleOrNull();
    if (row == null || row.source != 'manual') {
      throw const GarageException('This reading cannot be changed.');
    }
    return row;
  }

  Future<void> _setActive(String? id, DateTime now) async {
    // Update only active ID; a theme change must never reset this selection.
    await db
        .into(db.appSettings)
        .insert(
          AppSettingsCompanion.insert(id: settingsId, updatedAt: now.toUtc()),
          mode: InsertMode.insertOrIgnore,
        );
    await (db.update(
      db.appSettings,
    )..where((row) => row.id.equals(settingsId))).write(
      AppSettingsCompanion(
        activeVehicleId: Value(id),
        updatedAt: Value(now.toUtc()),
      ),
    );
  }

  GarageVehicle _vehicle(Vehicle row) => GarageVehicle(
    row.id,
    VehicleDetails(
      brand: row.brand,
      model: row.model,
      year: row.year,
      nickname: row.nickname,
      plate: row.plate,
      transmission: row.transmission,
      engineCapacity: row.engineCapacity,
      fuelType: row.fuelType,
      photoPath: row.photoPath,
      purchaseDate: row.purchaseDate,
      purchasePrice: row.purchasePrice,
    ),
    row.archivedAt != null,
  );

  OdometerEntry _reading(OdometerReading row) => OdometerEntry(
    id: row.id,
    vehicleId: row.vehicleId,
    km: row.readingKm,
    date: row.readingDate,
    source: row.source,
    notes: row.notes,
    sequence: row.sequence,
    createdAt: row.createdAt,
  );
}

part of 'app_database.dart';

// Templates are examples only. A schedule owns its editable interval.
class MaintenanceTemplates extends Table {
  TextColumn get id => text()();
  TextColumn get name => text()();
  IntColumn get intervalKm => integer().nullable()();
  IntColumn get intervalValue => integer().nullable()();
  TextColumn get intervalUnit => text().nullable()();
  IntColumn get warningKm => integer().withDefault(const Constant(0))();
  IntColumn get warningDays => integer().withDefault(const Constant(0))();

  @override
  Set<Column<Object>> get primaryKey => {id};

  @override
  List<String> get customConstraints => [
    'CHECK (length(trim(name)) > 0)',
    'CHECK (interval_km > 0)',
    'CHECK (interval_value > 0)',
    "CHECK (interval_unit IN ('day', 'month', 'year'))",
    'CHECK ((interval_value IS NULL) = (interval_unit IS NULL))',
    'CHECK (interval_km IS NOT NULL OR interval_value IS NOT NULL)',
    'CHECK (warning_km >= 0 AND warning_days >= 0)',
  ];
}

@TableIndex(name: 'maintenance_vehicle', columns: {#vehicleId})
@TableIndex(
  name: 'maintenance_vehicle_template',
  columns: {#vehicleId, #templateId},
  unique: true,
)
class MaintenanceSchedules extends Table {
  TextColumn get id => text()();
  TextColumn get vehicleId => text().references(Vehicles, #id)();
  TextColumn get name => text()();
  IntColumn get intervalKm => integer().nullable()();
  IntColumn get intervalValue => integer().nullable()();
  TextColumn get intervalUnit => text().nullable()();
  TextColumn get initialDate => text().nullable()();
  IntColumn get initialKm => integer().nullable()();
  IntColumn get warningKm => integer().withDefault(const Constant(0))();
  IntColumn get warningDays => integer().withDefault(const Constant(0))();
  BoolColumn get enabled => boolean().withDefault(const Constant(true))();
  DateTimeColumn get createdAt => dateTime()();
  DateTimeColumn get updatedAt => dateTime()();
  TextColumn get templateId =>
      text().nullable().references(MaintenanceTemplates, #id)();

  @override
  Set<Column<Object>> get primaryKey => {id};

  @override
  List<String> get customConstraints => [
    'CHECK (length(trim(name)) > 0)',
    'CHECK (interval_km > 0)',
    'CHECK (interval_value > 0)',
    "CHECK (interval_unit IN ('day', 'month', 'year'))",
    'CHECK ((interval_value IS NULL) = (interval_unit IS NULL))',
    'CHECK (interval_km IS NOT NULL OR interval_value IS NOT NULL)',
    'CHECK (warning_km >= 0 AND warning_days >= 0)',
    'CHECK (initial_km >= 0)',
  ];
}

@TableIndex(name: 'service_vehicle_date', columns: {#vehicleId, #serviceDate})
class ServiceRecords extends Table {
  TextColumn get id => text()();
  TextColumn get vehicleId => text().references(Vehicles, #id)();
  TextColumn get serviceDate => text()();
  TextColumn get odometerReadingId =>
      text().nullable().references(OdometerReadings, #id)();
  // Directory linkage is added in Phase 4; keep the entered name as history.
  TextColumn get workshopName => text().nullable()();
  TextColumn get complaint => text().nullable()();
  TextColumn get notes => text().nullable()();
  DateTimeColumn get createdAt => dateTime()();
  DateTimeColumn get updatedAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};
}

@TableIndex(
  name: 'maintenance_event_schedule_date',
  columns: {#scheduleId, #completedDate},
)
@TableIndex(name: 'maintenance_event_service', columns: {#serviceRecordId})
class MaintenanceEvents extends Table {
  TextColumn get id => text()();
  TextColumn get scheduleId => text().references(MaintenanceSchedules, #id)();
  TextColumn get serviceRecordId => text().nullable().references(
    ServiceRecords,
    #id,
    onDelete: KeyAction.cascade,
  )();
  TextColumn get completedDate => text()();
  TextColumn get odometerReadingId =>
      text().nullable().references(OdometerReadings, #id)();
  TextColumn get notes => text().nullable()();
  DateTimeColumn get createdAt => dateTime()();
  DateTimeColumn get updatedAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};

  @override
  List<Set<Column<Object>>> get uniqueKeys => [
    {scheduleId, serviceRecordId},
  ];
}

// One override for the identified cycle, independent of snoozing.
// Null baselineEventId denotes the initial (no completion yet) cycle.
class MaintenanceAdjustments extends Table {
  TextColumn get scheduleId => text().references(
    MaintenanceSchedules,
    #id,
    onDelete: KeyAction.cascade,
  )();
  TextColumn get baselineEventId => text().nullable().references(
    MaintenanceEvents,
    #id,
    onDelete: KeyAction.cascade,
  )();
  TextColumn get originalDueDate => text().nullable()();
  IntColumn get originalDueKm => integer().nullable()();
  TextColumn get adjustedDueDate => text().nullable()();
  IntColumn get adjustedDueKm => integer().nullable()();
  TextColumn get reason => text().nullable()();
  DateTimeColumn get createdAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {scheduleId};

  @override
  List<String> get customConstraints => [
    'CHECK (original_due_km >= 0 AND adjusted_due_km >= 0)',
    'CHECK (adjusted_due_date IS NOT NULL OR adjusted_due_km IS NOT NULL)',
  ];
}

class MaintenanceSnoozes extends Table {
  TextColumn get scheduleId => text().references(
    MaintenanceSchedules,
    #id,
    onDelete: KeyAction.cascade,
  )();
  TextColumn get baselineEventId => text().nullable().references(
    MaintenanceEvents,
    #id,
    onDelete: KeyAction.cascade,
  )();
  DateTimeColumn get snoozedUntil => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {scheduleId};
}

class SpareParts extends Table {
  TextColumn get id => text()();
  TextColumn get name => text()();
  TextColumn get brand => text().nullable()();
  TextColumn get partNumber => text().nullable()();
  TextColumn get alternatives => text().nullable()();
  IntColumn get lastPrice => integer().nullable()();
  TextColumn get supplier => text().nullable()();
  TextColumn get notes => text().nullable()();
  DateTimeColumn get createdAt => dateTime()();
  DateTimeColumn get updatedAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};

  @override
  List<String> get customConstraints => [
    'CHECK (length(trim(name)) > 0)',
    'CHECK (last_price >= 0)',
  ];
}

@TableIndex(name: 'part_compatibility_vehicle', columns: {#vehicleId})
class PartCompatibilities extends Table {
  TextColumn get sparePartId =>
      text().references(SpareParts, #id, onDelete: KeyAction.cascade)();
  TextColumn get vehicleId => text().references(Vehicles, #id)();
  TextColumn get notes => text().nullable()();

  @override
  Set<Column<Object>> get primaryKey => {sparePartId, vehicleId};
}

@TableIndex(name: 'service_item_record', columns: {#serviceRecordId})
class ServiceItems extends Table {
  TextColumn get id => text()();
  TextColumn get serviceRecordId =>
      text().references(ServiceRecords, #id, onDelete: KeyAction.cascade)();
  // Snapshot fields are retained even if a catalog entry changes or is deleted.
  TextColumn get name => text()();
  TextColumn get category => text()();
  // Fixed precision: 1000 represents one unit. Prices are whole IDR.
  IntColumn get quantityMilli => integer().withDefault(const Constant(1000))();
  IntColumn get unitPrice => integer()();
  TextColumn get brand => text().nullable()();
  TextColumn get partNumber => text().nullable()();
  TextColumn get supplier => text().nullable()();
  TextColumn get sparePartId => text().nullable().references(
    SpareParts,
    #id,
    onDelete: KeyAction.setNull,
  )();
  TextColumn get notes => text().nullable()();

  @override
  Set<Column<Object>> get primaryKey => {id};

  @override
  List<String> get customConstraints => [
    'CHECK (length(trim(name)) > 0)',
    "CHECK (category IN ('parts', 'labor', 'package', 'other'))",
    'CHECK (quantity_milli > 0 AND unit_price >= 0)',
  ];
}

@TableIndex(name: 'service_attachment_record', columns: {#serviceRecordId})
class ServiceAttachments extends Table {
  TextColumn get id => text()();
  TextColumn get serviceRecordId =>
      text().references(ServiceRecords, #id, onDelete: KeyAction.cascade)();
  // Managed relative receipt image path, never a gallery URI or absolute path.
  TextColumn get relativePath => text()();
  DateTimeColumn get createdAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};
}

@TableIndex(name: 'repair_vehicle_date', columns: {#vehicleId, #identifiedDate})
@TableIndex(name: 'repair_service', columns: {#serviceRecordId})
class RepairIssues extends Table {
  TextColumn get id => text()();
  TextColumn get vehicleId => text().references(Vehicles, #id)();
  TextColumn get title => text()();
  TextColumn get description => text().nullable()();
  TextColumn get identifiedDate => text()();
  TextColumn get priority => text()();
  TextColumn get status => text().withDefault(const Constant('open'))();
  IntColumn get estimatedCost => integer().nullable()();
  TextColumn get targetDate => text().nullable()();
  TextColumn get resolvedDate => text().nullable()();
  TextColumn get serviceRecordId => text().nullable().references(
    ServiceRecords,
    #id,
    onDelete: KeyAction.setNull,
  )();
  DateTimeColumn get createdAt => dateTime()();
  DateTimeColumn get updatedAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};

  @override
  List<String> get customConstraints => [
    'CHECK (length(trim(title)) > 0)',
    "CHECK (priority IN ('low', 'normal', 'high'))",
    "CHECK (status IN ('open', 'monitoring', 'scheduled', 'resolved'))",
    'CHECK (estimated_cost >= 0)',
    "CHECK ((status = 'resolved') = (resolved_date IS NOT NULL))",
  ];
}

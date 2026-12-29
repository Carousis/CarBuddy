import 'package:drift/drift.dart';
import 'package:drift_sqflite/drift_sqflite.dart';
import 'package:path_provider/path_provider.dart';

part 'app_database.g.dart';

class AppSettings extends Table {
  TextColumn get id => text()();
  TextColumn get theme => text().withDefault(const Constant('system'))();
  DateTimeColumn get updatedAt => dateTime()();

  @override
  Set<Column<Object>> get primaryKey => {id};
}

@DriftDatabase(tables: [AppSettings])
class AppDatabase extends _$AppDatabase {
  AppDatabase([QueryExecutor? executor])
    : super(executor ?? _androidDatabase());

  static QueryExecutor _androidDatabase() => LazyDatabase(() async {
    final directory = await getApplicationDocumentsDirectory();
    // Preserve the previous Drift Flutter database file path.
    return SqfliteQueryExecutor(path: '${directory.path}/carbuddy.sqlite');
  });

  @override
  int get schemaVersion => 1;

  @override
  MigrationStrategy get migration => MigrationStrategy(
    onCreate: (migrator) => migrator.createAll(),
    // Explicit migrations must be added when the schema version changes.
    onUpgrade: (migrator, from, to) async {
      throw StateError('Unsupported database migration: $from to $to');
    },
    beforeOpen: (details) async {
      await customStatement('PRAGMA foreign_keys = ON');
    },
  );
}

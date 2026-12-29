import 'dart:convert';

import 'package:drift/drift.dart';
import 'package:material_ui/material_ui.dart';

import 'core/database/app_database.dart';

// Standalone, disposable benchmark entry point; not included in normal APK.
// Run only in a fresh emulator install. No real car records.
Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(
    const MaterialApp(
      home: Scaffold(body: Center(child: Text('SQLite benchmark running'))),
    ),
  );
  try {
    final results = <Map<String, Object?>>[];
    for (var i = 0; i < 6; i++) {
      final db = AppDatabase();
      final result = <String, Object?>{};
      try {
        final sw = Stopwatch()..start();
        await db.customSelect('SELECT 1').get();
        result['open_us'] = sw.elapsedMicroseconds;
        result['sqlite_version'] =
            (await db.customSelect('SELECT sqlite_version() AS v').getSingle())
                .read<String>('v');
        result['journal_mode'] =
            (await db.customSelect('PRAGMA journal_mode').getSingle())
                .data
                .values
                .first;
        result['synchronous'] =
            (await db.customSelect('PRAGMA synchronous').getSingle())
                .data
                .values
                .first;
        if ((await db.customSelect('PRAGMA foreign_keys').getSingle())
                .read<int>('foreign_keys') !=
            1) {
          throw StateError('Foreign keys disabled');
        }
        await db.customStatement(
          'CREATE TABLE IF NOT EXISTS bench_parent (id INTEGER PRIMARY KEY)',
        );
        await db.customStatement(
          'CREATE TABLE IF NOT EXISTS bench_item (id INTEGER PRIMARY KEY, parent INTEGER NOT NULL REFERENCES bench_parent(id), amount INTEGER NOT NULL)',
        );
        await db.customStatement('DELETE FROM bench_item');
        await db.customStatement('DELETE FROM bench_parent');
        await db.customStatement('INSERT INTO bench_parent VALUES (1)');
        sw.reset();
        await db.batch((batch) {
          for (var j = 0; j < 1000; j++) {
            batch.customStatement('INSERT INTO bench_item VALUES (?, 1, ?)', [
              j,
              j * 10,
            ]);
          }
        });
        result['batch_1000_us'] = sw.elapsedMicroseconds;
        sw.reset();
        for (var j = 0; j < 100; j++) {
          final row = await db
              .customSelect(
                'SELECT amount FROM bench_item WHERE id = ?',
                variables: [Variable<int>(j)],
              )
              .getSingle();
          if (row.read<int>('amount') != j * 10) {
            throw StateError('Read mismatch');
          }
        }
        result['reads_100_us'] = sw.elapsedMicroseconds;
        sw.reset();
        for (var j = 0; j < 50; j++) {
          await db.transaction(() async {
            await db.customStatement(
              'UPDATE bench_item SET amount = amount + 1 WHERE id = ?',
              [j],
            );
            await db.customStatement(
              'UPDATE bench_item SET amount = amount + 1 WHERE id = ?',
              [j + 100],
            );
          });
        }
        result['transactions_50_us'] = sw.elapsedMicroseconds;
        var rolledBack = false;
        try {
          await db.transaction(() async {
            await db.customStatement(
              'UPDATE bench_item SET amount = 999 WHERE id = 0',
            );
            throw StateError('Intentional rollback');
          });
        } on StateError catch (e) {
          if (e.message != 'Intentional rollback') {
            rethrow;
          }
          rolledBack = true;
        }
        final row = await db
            .customSelect('SELECT amount FROM bench_item WHERE id = 0')
            .getSingle();
        if (!rolledBack || row.read<int>('amount') != 1) {
          throw StateError('Rollback failed');
        }
        var fkRejected = false;
        try {
          await db.customStatement(
            'INSERT INTO bench_item VALUES (1001, 999, 0)',
          );
        } catch (_) {
          fkRejected = true;
        }
        if (!fkRejected) {
          throw StateError('FK constraint failed');
        }
        final total = (await db
            .customSelect(
              'SELECT SUM(amount) AS total, COUNT(*) AS n FROM bench_item',
            )
            .getSingle());
        if (total.read<int>('total') != 4995100 ||
            total.read<int>('n') != 1000) {
          throw StateError('Incorrect aggregate');
        }
      } finally {
        await db.close();
      }
      final reopened = AppDatabase();
      try {
        final row = await reopened
            .customSelect('SELECT amount FROM bench_item WHERE id = 0')
            .getSingle();
        if (row.read<int>('amount') != 1) {
          throw StateError('Persistence failed');
        }
      } finally {
        await reopened.close();
      }
      if (i > 0) results.add(result);
      debugPrint('CB_BENCH_TRIAL ${jsonEncode(result)}');
    }
    debugPrint('CB_BENCH_RESULT ${jsonEncode(results)}');
    runApp(
      const MaterialApp(
        home: Scaffold(body: Center(child: Text('SQLite benchmark PASS'))),
      ),
    );
  } catch (error, stack) {
    debugPrint('CB_BENCH_ERROR $error $stack');
    runApp(
      MaterialApp(
        home: Scaffold(body: Center(child: Text('Benchmark failed: $error'))),
      ),
    );
  }
}

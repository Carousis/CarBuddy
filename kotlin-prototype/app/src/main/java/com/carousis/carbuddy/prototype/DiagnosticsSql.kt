package com.carousis.carbuddy.prototype

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.SystemClock
import java.io.File
import java.math.BigInteger

internal data class SqlSample(val records: Int, val insertMs: Long, val reportMs: Long, val historyMs: Long)

// Isolated temporary database, real schema and read models. Never opens Store.
internal fun benchmarkSql(context: Context, sizes: List<Int> = listOf(100, 1000, 10000)): List<SqlSample> {
    require(sizes.isNotEmpty() && sizes.all { it in 1..10000 } && sizes == sizes.sorted())
    val file = File.createTempFile("carbuddy-benchmark-", ".sqlite", context.cacheDir)
    try {
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            db.setForeignKeyConstraintsEnabled(true)
            // SQLiteOpenHelper is not AutoCloseable on some supported Android versions.
            // Match BackupArchive's explicit close on the supplied, disposable database.
            val helper = NativeDatabase(context)
            try {
                db.inTransaction { helper.onCreate(db) }
            } finally {
                helper.close()
            }
            db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES('test','Benchmark','Car',2004,0,0)")
            var inserted = 0
            return sizes.map { size ->
                val start = SystemClock.elapsedRealtime()
                db.inTransaction {
                    val statement = db.compileStatement("""
                        INSERT INTO manual_expenses(id,vehicle_id,date,category_id,description,amount_idr,created_at,updated_at)
                        VALUES(?,'test','2020-01-01','parking','Synthetic expense',5000,?,?)
                    """.trimIndent())
                    try {
                        for (index in inserted until size) {
                            if (Thread.currentThread().isInterrupted) throw InterruptedException()
                            statement.bindString(1, "test-$index")
                            statement.bindLong(2, index.toLong())
                            statement.bindLong(3, index.toLong())
                            statement.executeInsert()
                        }
                    } finally {
                        statement.close()
                    }
                }
                val insertMs = SystemClock.elapsedRealtime() - start
                inserted = size
                val report = ExpenseReport(db)
                val filter = ExpenseFilter("test", "2020-01-01" to "2020-12-31")
                val reportTimes = List(3) {
                    if (Thread.currentThread().isInterrupted) throw InterruptedException()
                    val began = SystemClock.elapsedRealtime()
                    val rows = report.entries(filter)
                    val total = expenseSummary(rows)
                    val elapsed = SystemClock.elapsedRealtime() - began
                    check(rows.size == size && total.known == BigInteger.valueOf(size * 5000L) && total.incomplete == 0)
                    elapsed
                }
                val repo = ExpenseRepository(db)
                val historyTimes = List(3) {
                    if (Thread.currentThread().isInterrupted) throw InterruptedException()
                    val began = SystemClock.elapsedRealtime()
                    val history = repo.history("test")
                    val elapsed = SystemClock.elapsedRealtime() - began
                    check(history.size == minOf(size, 20))
                    elapsed
                }
                SqlSample(size, insertMs, reportTimes.sorted()[1], historyTimes.sorted()[1])
            }
        }
    } finally {
        SQLiteDatabase.deleteDatabase(file)
    }
}

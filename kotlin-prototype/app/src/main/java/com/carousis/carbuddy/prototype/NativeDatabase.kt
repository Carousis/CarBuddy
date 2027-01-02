package com.carousis.carbuddy.prototype

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal class NativeDatabase(private val context: Context) :
    SQLiteOpenHelper(context, "carbuddy.sqlite", null, 10) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) = createSchema(db, 10)

    internal fun createSchema(db: SQLiteDatabase, version: Int) {
        require(version in 8..10)
        runSql(db, "schema-v4.sql")
        runSql(db, "migration-v4-v5.sql")
        runSql(db, "migration-v5-v6.sql")
        runSql(db, "migration-v6-v7.sql")
        runSql(db, "migration-v7-v8.sql")
        if (version >= 9) runSql(db, "migration-v8-v9.sql")
        if (version >= 10) runSql(db, "migration-v9-v10.sql")
    }

    private fun runSql(db: SQLiteDatabase, asset: String) {
        context.assets.open(asset).bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() }.forEach { db.execSQL(it) }
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion in 4..9 && newVersion == 10) { "Unsupported database upgrade: $oldVersion to $newVersion" }
        if (oldVersion == 4) runSql(db, "migration-v4-v5.sql")
        if (oldVersion <= 5) runSql(db, "migration-v5-v6.sql")
        if (oldVersion <= 6) runSql(db, "migration-v6-v7.sql")
        if (oldVersion <= 7) runSql(db, "migration-v7-v8.sql")
        if (oldVersion <= 8) runSql(db, "migration-v8-v9.sql")
        runSql(db, "migration-v9-v10.sql")
    }
}

internal fun <T> SQLiteDatabase.inTransaction(action: () -> T): T {
    beginTransaction()
    try {
        val result = action()
        setTransactionSuccessful()
        return result
    } finally { endTransaction() }
}

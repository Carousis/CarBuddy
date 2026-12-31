package com.carousis.carbuddy.prototype

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal class NativeDatabase(private val context: Context) :
    SQLiteOpenHelper(context, "carbuddy.sqlite", null, 5) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        runSql(db, "schema-v4.sql")
        runSql(db, "migration-v4-v5.sql")
    }

    private fun runSql(db: SQLiteDatabase, asset: String) {
        context.assets.open(asset).bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() }.forEach { db.execSQL(it) }
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion == 4 && newVersion == 5) { "Unsupported database upgrade: $oldVersion to $newVersion" }
        runSql(db, "migration-v4-v5.sql")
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

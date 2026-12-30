package com.carousis.carbuddy.prototype

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal class NativeDatabase(private val context: Context) :
    SQLiteOpenHelper(context, "carbuddy.sqlite", null, 4) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        context.assets.open("schema-v4.sql").bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() }.forEach { db.execSQL(it) }
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        error("Unsupported database upgrade: $oldVersion to $newVersion")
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

package com.carousis.carbuddy.prototype

import android.content.Context
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ExpenseRepositoryTest {
    private lateinit var context: Context
    private lateinit var helper: NativeDatabase
    private lateinit var repo: ExpenseRepository

    @Before fun setup() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("carbuddy.sqlite")
        helper = NativeDatabase(context)
        val db = helper.writableDatabase
        repo = ExpenseRepository(db, { "2024-12-31" }, { 100 })
        db.execSQL("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','One',2004,1,1),('b','B','Two',2010,1,1)")
    }

    @After fun teardown() { helper.close(); context.deleteDatabase("carbuddy.sqlite") }

    @Test fun defaultsCustomCategoryCrudAndIsolation() {
        assertEquals(7, repo.categories().size)
        val id = repo.save("a", "2024-12-03", " Parking ", "Mall", 5000, null)
        assertEquals("Parking", repo.history("a").single().category)
        val older = repo.save("a", "2024-12-01", "Ferry", "Crossing", 200000, "Note")
        repo.save("b", "2024-12-04", "ferry", "Trip", 150000, null)
        assertEquals(8, repo.categories().size)
        assertEquals("Ferry", repo.history("b").single().category)
        assertEquals(listOf(id, older), repo.history("a").map { it.id })
        assertEquals(older, repo.history("a", 1, 1).single().id)
        repo.save("a", "2024-12-04", "Toll", "Edited", 0, null, id)
        assertEquals(0L, repo.history("a").first().amount)
        repo.delete("a", id)
        assertEquals(older, repo.history("a").single().id)
        assertEquals(1, repo.history("b").size)
        assertEquals(0, helper.writableDatabase.rawQuery("SELECT * FROM odometer_readings", null).use { it.count })
    }

    @Test fun invalidCrossCarAndArchivedWritesRollbackCustomCategory() {
        val id = repo.save("a", "2024-12-01", "Parking", "Test", 1000, null)
        assertThrows(IllegalArgumentException::class.java) {
            repo.save("a", "2024-12-01", "Invalid", "Test", -1, null)
        }
        assertThrows(IllegalStateException::class.java) {
            repo.save("b", "2024-12-01", "Rollback", "Test", 1000, null, id)
        }
        assertFalse("Invalid" in repo.categories())
        assertFalse("Rollback" in repo.categories())
        assertThrows(IllegalStateException::class.java) { repo.delete("b", id) }
        helper.writableDatabase.execSQL("UPDATE vehicles SET archived_at=1 WHERE id='a'")
        assertEquals(id, repo.history("a").single().id)
        assertThrows(IllegalStateException::class.java) { repo.delete("a", id) }
        assertEquals(1, repo.history("a").size)
    }
}

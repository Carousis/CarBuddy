"""Run the native read queries against synthetic v9 SQLite data (not Kotlin execution)."""
import re
import sqlite3
import unittest
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

from test_full_upgrade import fixture

SOURCE = Path(__file__).resolve().parents[2] / "kotlin-prototype/app/src/main/java/com/carousis/carbuddy/prototype"


def query(file, fragment):
    blocks = re.findall(r'rawQuery\("""(.*?)"""\.trimIndent\(\)', (SOURCE / file).read_text(), re.S)
    return next(sql for sql in blocks if fragment in sql)


class Phase5IntegrationTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        fixture(self.db, 9)

    def tearDown(self):
        self.db.close()

    def test_same_day_completion_uses_actual_reading_not_entry_time(self):
        db = self.db
        db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('early','a',185100,'2024-12-02',2,1,1),('late','a',185200,'2024-12-02',3,1,1)")
        # The earlier visit was recorded after the later visit.
        db.execute("INSERT INTO maintenance_events(id,schedule_id,completed_date,odometer_reading_id,created_at,updated_at) VALUES ('later','m','2024-12-02','late',10,10),('earlier','m','2024-12-02','early',20,20)")
        history = query("MaintenanceRepository.kt", "AS correctable")
        detail = query("MaintenanceRepository.kt", "SELECT e.id, e.completed_date, e.odometer_reading_id")
        # Extract the actual latest-completion query, not a copy of the ORDER BY.
        self.assertIn("maintenance_events", detail)
        self.assertEqual("later", db.execute(history, ("a", "a", "m")).fetchone()[0])
        self.assertEqual("later", db.execute(detail, ("a", "m")).fetchone()[0])
        self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())

    def test_native_report_and_fuel_query_scopes(self):
        db = self.db
        db.execute("INSERT INTO manual_expenses(id,vehicle_id,date,category_id,description,amount_idr,created_at,updated_at) VALUES ('part','a','2024-12-01','ferry','Part',320000,1,1)")
        db.execute("UPDATE service_items SET unit_price=320000,prior_expense_id='part' WHERE id='i'")
        db.execute("UPDATE service_items SET quantity_milli=1500,unit_price=33333 WHERE id='j'")
        args = ("2024-12-01", "2024-12-01", "a", "a")
        fuel = db.execute(query("ExpenseReport.kt", "FROM fuel_records"), args).fetchall()
        manual = db.execute(query("ExpenseReport.kt", "FROM manual_expenses"), args + ("", "")).fetchall()
        service = db.execute(query("ExpenseReport.kt", "FROM service_records"), args).fetchall()
        # Independent monetary oracle; Kotlin's arithmetic is tested separately in JUnit.
        payable = sum(int((Decimal(row[5]) * row[6] / 1000).quantize(Decimal("1"), rounding=ROUND_HALF_UP))
                      for row in service if row[6] is not None and row[7] is None)
        self.assertEqual(50000, payable)
        self.assertEqual(570000, sum(row[4] for row in fuel) + sum(row[5] for row in manual) + payable)
        self.assertEqual(["part"], [row[0] for row in manual])
        rows = db.execute(query("FuelRepository.kt", "SELECT r.reading_km"), ("a", *args[:2])).fetchall()
        self.assertEqual([(185000, 20000, 200000, "2024-12-01", 1, None, 0)], rows)
        self.assertEqual([], db.execute(query("FuelRepository.kt", "SELECT r.reading_km"), ("b", *args[:2])).fetchall())
        self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())

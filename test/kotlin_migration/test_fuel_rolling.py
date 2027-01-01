"""Exercise production estimate/period SELECTs and an independent arithmetic oracle.

This host suite does not compile or execute Kotlin or Android preferences.
"""
import sqlite3
import unittest
from decimal import Decimal, ROUND_HALF_UP

from test_full_upgrade import fixture
from test_phase5_integration import query


def estimate(rows):
    # Independent reference: chronological rows of (km, milliliters, IDR).
    rows = rows[-11:]
    if len(rows) < 2 or rows[-1][0] <= rows[0][0]:
        return None
    distance = rows[-1][0] - rows[0][0]
    volume = sum(row[1] for row in rows[1:])
    cost = sum(row[2] for row in rows[1:])
    intervals = len(rows) - 1
    confidence = ("High" if intervals >= 6 and volume >= 150000 else
                  "Medium" if intervals >= 3 and volume >= 50000 else "Low")
    return (str((Decimal(distance) * 1000 / volume).quantize(Decimal("0.1"), rounding=ROUND_HALF_UP)),
            str((Decimal(cost) / distance).quantize(Decimal("1"), rounding=ROUND_HALF_UP)),
            distance, volume, confidence)


class FuelRollingTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        fixture(self.db, 8)
        self.db.execute("DELETE FROM fuel_records")
        self.sequence = 0

    def tearDown(self):
        self.db.close()

    def add(self, km, liters, created, date="2024-12-03", car="a"):
        self.sequence += 1
        key = f"rolling-{self.sequence}"
        self.db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES (?,?,?,?,?,?,?)",
                        (key, car, km, date, self.sequence, created, created))
        self.db.execute("INSERT INTO fuel_records(id,vehicle_id,date,odometer_reading_id,fuel_type,volume_ml,total_price_idr,created_at,updated_at) VALUES (?,?,?,?,?,?,?,?,?)",
                        (key, car, date, key, "Gas", liters * 1000, liters * 10000, created, created))

    def latest(self, car="a", start="", cutoff=-1):
        sql = query("FuelRepository.kt", "f.created_at>?")
        return list(reversed(self.db.execute(sql, (car, start, "2024-12-31", cutoff, 11)).fetchall()))

    def test_missing_fill_leaves_bounded_window(self):
        km = 185000
        self.add(km, 20, 1)
        for i in range(10):
            km += 200
            self.add(km, 20, i + 2)
        self.assertEqual(("10.0", "1000", 2000, 200000, "High"), estimate(self.latest()))
        km += 400  # One missing purchase; distance includes the unrecorded journey.
        self.add(km, 20, 12)
        self.assertEqual("11.0", estimate(self.latest())[0])
        for i in range(9):
            km += 200
            self.add(km, 20, 13 + i)
        self.assertEqual("11.0", estimate(self.latest())[0])
        km += 200
        self.add(km, 20, 22)
        self.assertEqual(("10.0", "1000", 2000, 200000, "High"), estimate(self.latest()))
        self.assertEqual(11, len(self.latest()))
        sql = query("FuelRepository.kt", "f.date,f.created_at")
        rows = self.db.execute(sql, ("a", "2024-12-01", "2024-12-31")).fetchall()
        self.assertEqual(22, len(rows))
        self.assertEqual(440000, sum(row[1] for row in rows))
        self.assertEqual(4400000, sum(row[2] for row in rows))

    def test_reset_filter_period_and_car_scope(self):
        self.add(185000, 20, 100, date="2024-12-02")
        self.add(185200, 20, 100)
        self.add(500, 10, 100, car="b")
        self.add(600, 10, 100, car="b")
        self.assertIsNone(estimate(self.latest(start="2024-12-03", cutoff=100)))
        self.assertEqual("10.0", estimate(self.latest(car="b"))[0])
        self.add(185100, 5, 101, date="2024-12-02")  # backdated, excluded
        self.add(185300, 10, 101)
        self.assertIsNone(estimate(self.latest(start="2024-12-03", cutoff=100)))
        self.add(185400, 10, 101)
        self.add(185600, 30, 101)
        self.add(185800, 10, 101)
        self.assertEqual(("10.0", "1000", 500, 50000, "Medium"),
                         estimate(self.latest(start="2024-12-03", cutoff=100)))
        sql = query("FuelRepository.kt", "f.date,f.created_at")
        rows = self.db.execute(sql, ("a", "2024-12-01", "2024-12-31")).fetchall()
        self.assertEqual(7, len(rows))
        self.assertEqual(105000, sum(row[1] for row in rows))
        self.assertEqual([], self.db.execute("PRAGMA foreign_key_check").fetchall())


if __name__ == "__main__":
    unittest.main()

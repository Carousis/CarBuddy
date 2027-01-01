"""Exercise production estimate/period SELECTs and an independent arithmetic oracle.

This host suite does not compile or execute Kotlin or Android preferences.
"""
import sqlite3
import unittest

from test_full_upgrade import fixture
from test_phase5_integration import query


def estimate(rows, tank=None, anchor_intervals=20, purchase_intervals=30):
    # Independent oracle: use covariance / variance and actual fuel balance.
    from statistics import covariance, variance
    rows = rows[-(purchase_intervals+1):]
    recent = rows[-(anchor_intervals+1):]
    full = [i for i, r in enumerate(recent) if r[4]]
    if len(full) >= 2 and len(recent)-1-full[-1] <= 5:
        segment = recent[full[0]:full[-1]+1]
        distance = segment[-1][0]-segment[0][0]
        if distance >= 50:
            return distance/(sum(r[1] for r in segment[1:])/1000)
    if tank:
        anchors = []
        running = 0
        for km, ml, _, level, filled in recent:
            running += ml/1000
            if filled:
                anchors.append((km, running-tank))
            elif level is not None:
                anchors.append((km, running-ml/1000-tank*level/100))
        if len(anchors) >= 5 and anchors[-1][0]-anchors[0][0] >= 400:
            x, y = zip(*anchors)
            rate = covariance(x, y)/variance(x)
            if rate > 0:
                return 1/rate
    if len(rows) >= 6 and rows[-1][0]-rows[0][0] >= 500 and sum(r[1] for r in rows[1:]) >= 45000:
        from itertools import accumulate
        x = [r[0] for r in rows]
        y = list(accumulate(r[1]/1000 for r in rows))
        rate = covariance(x, y)/variance(x)
        if rate > 0:
            return 1/rate
    return None


class FuelRollingTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        fixture(self.db, 9)
        self.db.execute("DELETE FROM fuel_records")
        self.sequence = 0

    def tearDown(self):
        self.db.close()

    def add(self, km, liters, created, date="2024-12-03", car="a", level=None, full=False):
        self.sequence += 1
        key = f"rolling-{self.sequence}"
        self.db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES (?,?,?,?,?,?,?)",
                        (key, car, km, date, self.sequence, created, created))
        self.db.execute("INSERT INTO fuel_records(id,vehicle_id,date,odometer_reading_id,fuel_type,volume_ml,total_price_idr,created_at,updated_at,fuel_level_before_percent,filled_full) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                        (key, car, date, key, "Gas", liters * 1000, liters * 10000, created, created, level, int(full)))

    def latest(self, car="a", start="", cutoff=-1, limit=80):
        sql = query("FuelRepository.kt", "f.created_at>?")
        return list(reversed(self.db.execute(sql, (car, start, "2024-12-31", cutoff, limit)).fetchall()))

    def test_missing_fill_leaves_bounded_window(self):
        km = 185000
        self.add(km, 20, 1)
        for i in range(10):
            km += 235
            self.add(km, 20, i + 2)
        self.assertAlmostEqual(11.75, estimate(self.latest()))
        km += 470
        self.add(km, 20, 12)
        self.assertGreater(estimate(self.latest()), 11.75)
        for i in range(30):
            km += 235
            self.add(km, 20, 13 + i)
        self.assertAlmostEqual(11.75, estimate(self.latest()))
        self.assertEqual(31, len(self.latest(limit=31)))
        sql = query("FuelRepository.kt", "f.date,f.created_at")
        rows = self.db.execute(sql, ("a", "2024-12-01", "2024-12-31")).fetchall()
        self.assertEqual(42, len(rows))
        self.assertEqual(840000, sum(row[1] for row in rows))
        self.assertEqual(8400000, sum(row[2] for row in rows))

    def test_partial_fills_and_full_anchors(self):
        for i, (km, liters, level) in enumerate([(0,20,25),(235,10,25),(352,10,None),
                                                (470,20,25),(588,10,50),(705,10,50)]):
            self.add(185000+km, liters, i+1, level=level)
        self.assertAlmostEqual(11.75, estimate(self.latest(), 40), delta=.03)
        self.add(185940, 40, 10, full=True)
        self.add(186175, 8, 11)
        self.add(186410, 32, 12, full=True)
        self.assertAlmostEqual(11.75, estimate(self.latest(), 40))

    def test_dual_windows_on_actual_query(self):
        for i in range(21):
            self.add(185000+i*235, 20, i+1, full=True)
        for i in range(1, 9):
            self.add(189700+i*180, 20, 21+i, full=True)
        rows = self.latest()
        self.assertAlmostEqual(10.65, estimate(rows))
        self.assertAlmostEqual(9, estimate(rows, anchor_intervals=8, purchase_intervals=12))
        for i in range(80):
            self.add(191140+(i+1)*180, 20, 30+i, full=True)
        self.assertEqual(80, len(self.latest()))
        self.assertAlmostEqual(9, estimate(self.latest()))

    def test_seeded_random_partial_fills_two_windows(self):
        import random
        rng = random.Random(20270101)
        for _ in range(200):
            km, tank = 0.0, 40.0
            rows = [(0, 40000, 400000, None, True)]
            for i in range(50):
                used = rng.uniform(3, min(22, tank-1))
                tank -= used
                km += used*11.75
                filled = i % 4 == 3 or tank < 8
                liters = 40-tank if filled else rng.uniform(1, 40-tank)
                level = round(tank/10)*25
                tank += liters
                rows.append((round(km), round(liters*1000), round(liters*10000), level, filled))
            self.assertAlmostEqual(11.75, estimate(rows, 40), delta=.15)
            self.assertAlmostEqual(11.75, estimate(rows, 40, 8, 12), delta=.15)

    def test_reset_filter_period_and_car_scope(self):
        self.add(185000, 20, 100, date="2024-12-02")
        self.add(185200, 20, 100)
        self.add(500, 10, 100, car="b", full=True)
        self.add(600, 10, 100, car="b", full=True)
        self.assertIsNone(estimate(self.latest(start="2024-12-03", cutoff=100)))
        self.assertAlmostEqual(10, estimate(self.latest(car="b")))
        self.add(185100, 5, 101, date="2024-12-02")  # backdated, excluded
        self.add(185300, 10, 101, full=True)
        self.assertIsNone(estimate(self.latest(start="2024-12-03", cutoff=100)))
        self.add(185400, 10, 101)
        self.add(185600, 30, 101)
        self.add(185800, 10, 101, full=True)
        self.assertAlmostEqual(10, estimate(self.latest(start="2024-12-03", cutoff=100)))
        sql = query("FuelRepository.kt", "f.date,f.created_at")
        rows = self.db.execute(sql, ("a", "2024-12-01", "2024-12-31")).fetchall()
        self.assertEqual(7, len(rows))
        self.assertEqual(105000, sum(row[1] for row in rows))
        self.assertEqual([], self.db.execute("PRAGMA foreign_key_check").fetchall())


if __name__ == "__main__":
    unittest.main()

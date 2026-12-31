import sqlite3
import unittest
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[2] / "kotlin-prototype/app/src/main/assets"


class FuelMigrationTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.db.execute("PRAGMA foreign_keys=ON")
        for asset in ("schema-v4.sql", "migration-v4-v5.sql"):
            self.db.executescript((ASSETS / asset).read_text())
        self.db.execute("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','B',2004,1,1)")
        self.db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',100,'2024-12-01',1,1,1)")
        self.db.execute("INSERT INTO service_records(id,vehicle_id,service_date,odometer_reading_id,created_at,updated_at) VALUES ('s','a','2024-12-01','r',1,1)")
        self.db.execute("INSERT INTO service_items(id,service_record_id,name,category,unit_price) VALUES ('i','s','Oil','parts',NULL)")
        self.db.execute("PRAGMA user_version=5")
        self.db.commit()

    def tearDown(self):
        self.db.close()

    def migrate(self):
        with self.db:
            for line in (ASSETS / "migration-v5-v6.sql").read_text().splitlines():
                self.db.execute(line)
            self.db.execute("PRAGMA user_version=6")

    def test_v5_upgrade_preserves_every_existing_table(self):
        tables = [row[0] for row in self.db.execute("SELECT name FROM sqlite_master WHERE type='table'")]
        before = {t: self.db.execute(f'SELECT * FROM "{t}"').fetchall() for t in tables}
        self.migrate()
        self.assertEqual(before, {t: self.db.execute(f'SELECT * FROM "{t}"').fetchall() for t in tables})
        self.assertEqual((6,), self.db.execute("PRAGMA user_version").fetchone())
        self.assertEqual([], self.db.execute("PRAGMA foreign_key_check").fetchall())
        self.assertEqual(("ok",), self.db.execute("PRAGMA integrity_check").fetchone())

    def test_constraints_and_atomic_failure(self):
        self.migrate()
        insert = """INSERT INTO fuel_records(id,vehicle_id,date,odometer_reading_id,fuel_type,volume_ml,total_price_idr,created_at,updated_at)
                    VALUES ('f','a','2024-12-01',?,'Gas',?,?,1,1)"""
        for reading, volume, cost in (("missing", 20000, 200000), ("r", 0, 100), ("r", 1, -1)):
            with self.assertRaises(sqlite3.IntegrityError):
                with self.db:
                    self.db.execute(insert, (reading, volume, cost))
        with self.assertRaises(sqlite3.IntegrityError):
            with self.db:
                self.db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('new','a',120,'2024-12-02',2,1,1)")
                self.db.execute(insert, ("new", 0, 100))
        self.assertEqual((1,), self.db.execute("SELECT count(*) FROM odometer_readings").fetchone())
        self.db.execute(insert, ("r", 20000, 200000))
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("DELETE FROM odometer_readings WHERE id='r'")
        self.assertEqual([], self.db.execute("PRAGMA foreign_key_check").fetchall())


if __name__ == "__main__":
    unittest.main()

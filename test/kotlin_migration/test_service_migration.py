import sqlite3
import unittest
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[2] / "kotlin-prototype/app/src/main/assets"


class ServiceMigrationTest(unittest.TestCase):
    def test_v4_to_v5_preserves_history_and_distinguishes_unknown(self):
        with sqlite3.connect(":memory:") as db:
            db.execute("PRAGMA foreign_keys=ON")
            db.executescript((ASSETS / "schema-v4.sql").read_text())
            db.execute("PRAGMA user_version=4")
            db.execute("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','B',2004,1,1)")
            db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',100,'2024-12-01',1,1,1)")
            db.execute("INSERT INTO maintenance_schedules(id,vehicle_id,name,interval_km,created_at,updated_at) VALUES ('m','a','Oil',1000,1,1)")
            db.execute("INSERT INTO service_records(id,vehicle_id,service_date,odometer_reading_id,created_at,updated_at) VALUES ('s','a','2024-12-01','r',1,1)")
            db.execute("INSERT INTO maintenance_events(id,schedule_id,service_record_id,completed_date,odometer_reading_id,created_at,updated_at) VALUES ('e','m','s','2024-12-01','r',1,1)")
            db.execute("INSERT INTO service_items(id,service_record_id,name,category,unit_price,brand) VALUES ('i','s','Oil','parts',0,'Example')")
            tables = ("vehicles", "odometer_readings", "maintenance_schedules", "service_records", "maintenance_events", "service_items")
            before = {t: db.execute(f"SELECT * FROM {t}").fetchall() for t in tables}
            db.commit()
            with db:
                for line in (ASSETS / "migration-v4-v5.sql").read_text().splitlines():
                    db.execute(line)
                db.execute("PRAGMA user_version=5")
            self.assertEqual(before, {t: db.execute(f"SELECT * FROM {t}").fetchall() for t in tables})
            db.execute("INSERT INTO service_items(id,service_record_id,name,category,unit_price) VALUES ('j','s','Labor','labor',NULL)")
            self.assertEqual([(0,), (None,)], db.execute("SELECT unit_price FROM service_items ORDER BY id").fetchall())
            with self.assertRaises(sqlite3.IntegrityError):
                db.execute("UPDATE service_items SET unit_price=-1 WHERE id='j'")
            self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())
            self.assertEqual([("ok",)], db.execute("PRAGMA integrity_check").fetchall())
            self.assertTrue(any(row[1] == "service_item_record" for row in db.execute("PRAGMA index_list(service_items)")))


if __name__ == "__main__":
    unittest.main()

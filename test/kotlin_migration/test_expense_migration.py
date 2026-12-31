import sqlite3
import unittest
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[2] / "kotlin-prototype/app/src/main/assets"


class ExpenseMigrationTest(unittest.TestCase):
    def test_combined_upgrade_preserves_fuel_and_service_and_custom_constraints(self):
        with sqlite3.connect(":memory:") as db:
            db.execute("PRAGMA foreign_keys=ON")
            for asset in ("schema-v4.sql", "migration-v4-v5.sql", "migration-v5-v6.sql"):
                db.executescript((ASSETS / asset).read_text())
            db.execute("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','B',2004,1,1)")
            db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',100,'2024-12-01',1,1,1)")
            db.execute("INSERT INTO fuel_records(id,vehicle_id,date,odometer_reading_id,fuel_type,volume_ml,total_price_idr,created_at,updated_at) VALUES ('f','a','2024-12-01','r','Gas',20000,200000,1,1)")
            db.execute("INSERT INTO service_records(id,vehicle_id,service_date,odometer_reading_id,created_at,updated_at) VALUES ('s','a','2024-12-01','r',1,1)")
            tables = [row[0] for row in db.execute("SELECT name FROM sqlite_master WHERE type='table'")]
            before = {t: db.execute(f'SELECT * FROM "{t}"').fetchall() for t in tables}
            db.execute("PRAGMA user_version=6")
            db.commit()
            with db:
                for line in (ASSETS / "migration-v6-v7.sql").read_text().splitlines():
                    db.execute(line)
                db.execute("PRAGMA user_version=7")
            self.assertEqual(before, {t: db.execute(f'SELECT * FROM "{t}"').fetchall() for t in tables})
            self.assertEqual((7,), db.execute("SELECT count(*) FROM expense_categories").fetchone())
            for name in ("Parking", "parking", ""):
                with self.assertRaises(sqlite3.IntegrityError):
                    with db:
                        db.execute("INSERT INTO expense_categories(id,name) VALUES ('custom',?)", (name,))
            with self.assertRaises(sqlite3.IntegrityError):
                with db:
                    db.execute("INSERT INTO expense_categories(id,name) VALUES ('custom','Ferry')")
                    db.execute("INSERT INTO manual_expenses(id,vehicle_id,date,category_id,description,amount_idr,created_at,updated_at) VALUES ('e','a','2024-12-01','custom','Test',-1,1,1)")
            self.assertEqual((0,), db.execute("SELECT count(*) FROM expense_categories WHERE id='custom'").fetchone())
            db.execute("INSERT INTO manual_expenses(id,vehicle_id,date,category_id,description,amount_idr,created_at,updated_at) VALUES ('e','a','2024-12-01','parking','Test',5000,1,1)")
            self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())
            self.assertEqual(("ok",), db.execute("PRAGMA integrity_check").fetchone())
            self.assertEqual((7,), db.execute("PRAGMA user_version").fetchone())


if __name__ == "__main__":
    unittest.main()

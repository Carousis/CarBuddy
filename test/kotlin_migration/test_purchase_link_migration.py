import sqlite3
import unittest
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[2] / "kotlin-prototype/app/src/main/assets"


class PurchaseLinkMigrationTest(unittest.TestCase):
    def test_additive_link_preserves_prices_and_protects_existing_purchase(self):
        with sqlite3.connect(":memory:") as db:
            db.execute("PRAGMA foreign_keys=ON")
            for asset in ("schema-v4.sql", "migration-v4-v5.sql", "migration-v5-v6.sql", "migration-v6-v7.sql"):
                db.executescript((ASSETS / asset).read_text())
            db.execute("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES ('a','A','B',2004,1,1)")
            db.execute("INSERT INTO service_records(id,vehicle_id,service_date,created_at,updated_at) VALUES ('s','a','2024-12-02',1,1)")
            db.execute("INSERT INTO service_items(id,service_record_id,name,category,unit_price) VALUES ('i','s','Part','parts',320000),('j','s','Labor','labor',NULL)")
            db.execute("INSERT INTO manual_expenses(id,vehicle_id,date,category_id,description,amount_idr,created_at,updated_at) VALUES ('e','a','2024-12-01','parts','Part',320000,1,1)")
            before = db.execute("SELECT id,unit_price FROM service_items ORDER BY id").fetchall()
            db.commit()
            with db:
                for line in (ASSETS / "migration-v7-v8.sql").read_text().splitlines():
                    db.execute(line)
                db.execute("PRAGMA user_version=8")
            self.assertEqual(before, db.execute("SELECT id,unit_price FROM service_items ORDER BY id").fetchall())
            self.assertEqual([(None,), (None,)], db.execute("SELECT prior_expense_id FROM service_items").fetchall())
            with self.assertRaises(sqlite3.IntegrityError):
                db.execute("UPDATE service_items SET prior_expense_id='missing' WHERE id='i'")
            db.execute("UPDATE service_items SET prior_expense_id='e' WHERE id='i'")
            with self.assertRaises(sqlite3.IntegrityError):
                db.execute("DELETE FROM manual_expenses WHERE id='e'")
            self.assertEqual((320000,), db.execute("SELECT amount_idr FROM manual_expenses WHERE id='e'").fetchone())
            db.execute("DELETE FROM service_records WHERE id='s'")
            self.assertEqual((320000,), db.execute("SELECT amount_idr FROM manual_expenses WHERE id='e'").fetchone())
            self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())
            self.assertEqual(("ok",), db.execute("PRAGMA integrity_check").fetchone())


if __name__ == "__main__":
    unittest.main()

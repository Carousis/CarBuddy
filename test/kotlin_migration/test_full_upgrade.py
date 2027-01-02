import sqlite3
import unittest
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[2] / "kotlin-prototype/app/src/main/assets"


def apply_sql(db, asset):
    for line in (ASSETS / asset).read_text().splitlines():
        if line.strip():
            db.execute(line)


def upgrade(db, start, end=10):
    # Match SQLiteOpenHelper's single transaction for a complete upgrade.
    db.execute("BEGIN")
    try:
        for version in range(start, end):
            apply_sql(db, f"migration-v{version}-v{version + 1}.sql")
        db.execute(f"PRAGMA user_version={end}")
        db.commit()
    except Exception:
        db.rollback()
        raise


def fixture(db, version):
    db.execute("PRAGMA foreign_keys=ON")
    apply_sql(db, "schema-v4.sql")
    db.execute("PRAGMA user_version=4")
    db.execute("INSERT INTO vehicles(id,brand,model,year,photo_path,created_at,updated_at) VALUES ('a','A','B',2004,'vehicle_photos/a.png',1,1),('b','C','D',2015,NULL,1,1)")
    db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',185000,'2024-12-01',1,1,1)")
    db.execute("INSERT INTO app_settings(id,theme,updated_at,active_vehicle_id) VALUES ('settings','dark',1,'a')")
    db.execute("INSERT INTO maintenance_schedules(id,vehicle_id,name,interval_km,created_at,updated_at) VALUES ('m','a','Oil',5000,1,1)")
    db.execute("INSERT INTO service_records(id,vehicle_id,service_date,odometer_reading_id,created_at,updated_at) VALUES ('s','a','2024-12-01','r',1,1)")
    db.execute("INSERT INTO maintenance_events(id,schedule_id,service_record_id,completed_date,odometer_reading_id,created_at,updated_at) VALUES ('event','m','s','2024-12-01','r',1,1)")
    db.execute("INSERT INTO maintenance_snoozes(schedule_id,baseline_event_id,snoozed_until) VALUES ('m','event',2000000000)")
    db.execute("INSERT INTO service_items(id,service_record_id,name,category,unit_price) VALUES ('i','s','Oil','parts',0)")
    db.commit()
    if version > 4:
        upgrade(db, 4, version)
        db.execute("INSERT INTO service_items(id,service_record_id,name,category,unit_price) VALUES ('j','s','Labor','labor',NULL)")
    if version >= 6:
        db.execute("INSERT INTO fuel_records(id,vehicle_id,date,odometer_reading_id,fuel_type,volume_ml,total_price_idr,created_at,updated_at) VALUES ('f','a','2024-12-01','r','Gas',20000,200000,1,1)")
    if version >= 7:
        db.execute("INSERT INTO expense_categories(id,name) VALUES ('ferry','Ferry')")
        db.execute("INSERT INTO manual_expenses(id,vehicle_id,date,category_id,description,amount_idr,created_at,updated_at) VALUES ('e','b','2024-12-01','ferry','Crossing',50000,1,1)")
    db.commit()


def snapshot(db):
    result = {}
    for (table,) in db.execute("SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"):
        columns = [row[1] for row in db.execute(f'PRAGMA table_info("{table}")')]
        projection = ",".join(f'"{column}"' for column in columns)
        result[table] = (projection, db.execute(f'SELECT {projection} FROM "{table}" ORDER BY {projection}').fetchall())
    return result


class FullUpgradeTest(unittest.TestCase):
    def test_direct_upgrade_from_each_supported_version_preserves_records(self):
        for version in range(4, 10):
            with self.subTest(version=version), sqlite3.connect(":memory:") as db:
                fixture(db, version)
                before = snapshot(db)
                upgrade(db, version)
                for table, (projection, rows) in before.items():
                    self.assertEqual(rows, db.execute(f'SELECT {projection} FROM "{table}" ORDER BY {projection}').fetchall(), table)
                self.assertEqual((10,), db.execute("PRAGMA user_version").fetchone())
                self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())
                self.assertEqual(("ok",), db.execute("PRAGMA integrity_check").fetchone())
                self.assertEqual((0,), db.execute("SELECT count(*) FROM service_items WHERE prior_expense_id IS NOT NULL").fetchone())
                self.assertEqual((7,), db.execute("SELECT count(*) FROM expense_categories WHERE builtin=1").fetchone())

    def test_date_format_preference_preserves_iso_records(self):
        with sqlite3.connect(":memory:") as db:
            fixture(db, 9)
            before = snapshot(db)
            upgrade(db, 9)
            for table, (projection, rows) in before.items():
                self.assertEqual(rows, db.execute(f'SELECT {projection} FROM "{table}" ORDER BY {projection}').fetchall())
            self.assertEqual(("dd/MM/yyyy",), db.execute("SELECT date_format FROM app_settings").fetchone())
            for pattern in ("MM/dd/yyyy", "yyyy-MM-dd", "dd MMM yyyy", "dd/MM/yyyy"):
                db.execute("UPDATE app_settings SET date_format=?", (pattern,))
                self.assertEqual((pattern,), db.execute("SELECT date_format FROM app_settings").fetchone())
                self.assertEqual(("2024-12-01",), db.execute("SELECT reading_date FROM odometer_readings").fetchone())
            with self.assertRaises(sqlite3.IntegrityError):
                db.execute("UPDATE app_settings SET date_format='invalid'")
            self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())

    def test_adaptive_fuel_metadata_migration(self):
        with sqlite3.connect(":memory:") as db:
            fixture(db, 8)
            before = snapshot(db)
            upgrade(db, 8)
            for table, (projection, rows) in before.items():
                self.assertEqual(rows, db.execute(f'SELECT {projection} FROM "{table}" ORDER BY {projection}').fetchall())
            self.assertEqual((None, 0), db.execute("SELECT fuel_level_before_percent,filled_full FROM fuel_records").fetchone())
            self.assertEqual((None,), db.execute("SELECT fuel_tank_capacity_ml FROM vehicles WHERE id='a'").fetchone())
            for sql in ["UPDATE vehicles SET fuel_tank_capacity_ml=0",
                        "UPDATE fuel_records SET fuel_level_before_percent=12",
                        "UPDATE fuel_records SET filled_full=2"]:
                with self.assertRaises(sqlite3.IntegrityError):
                    db.execute(sql)
            db.execute("UPDATE vehicles SET fuel_tank_capacity_ml=40000 WHERE id='a'")
            db.execute("UPDATE fuel_records SET fuel_level_before_percent=25, filled_full=1")
            self.assertEqual((25, 1), db.execute("SELECT fuel_level_before_percent,filled_full FROM fuel_records").fetchone())

    def test_late_migration_failure_rolls_back_earlier_migrations(self):
        with sqlite3.connect(":memory:") as db:
            fixture(db, 5)
            # Synthetic conflicting index makes the final v7->v8 statement fail.
            db.execute("CREATE INDEX service_item_prior_expense ON service_items(unit_price)")
            db.commit()
            before = snapshot(db)
            schema = db.execute("SELECT name,sql FROM sqlite_master ORDER BY name").fetchall()
            with self.assertRaises(sqlite3.OperationalError):
                upgrade(db, 5)
            self.assertEqual(before, snapshot(db))
            self.assertEqual(schema, db.execute("SELECT name,sql FROM sqlite_master ORDER BY name").fetchall())
            self.assertEqual((5,), db.execute("PRAGMA user_version").fetchone())
            self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())


if __name__ == "__main__":
    unittest.main()

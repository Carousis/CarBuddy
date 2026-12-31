"""Synthetic SQLite/WAL experiments only; not a production backup or migration."""
import shutil
import sqlite3
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCHEMA = ROOT / "kotlin-prototype/app/src/main/assets/schema-v4.sql"


class SnapshotSafetyTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory(prefix="carbuddy-k4-")
        self.root = Path(self.tmp.name)
        self.source = self.root / "app_flutter" / "carbuddy.sqlite"
        self.source.parent.mkdir()
        self.db = sqlite3.connect(self.source)
        self.db.executescript(SCHEMA.read_text())
        self.db.execute("PRAGMA user_version = 4")
        self.db.execute("PRAGMA foreign_keys = ON")
        self.db.commit()
        self.assertEqual(self.db.execute("PRAGMA journal_mode=WAL").fetchone()[0], "wal")
        self.db.execute("PRAGMA wal_autocheckpoint=0")
        self.db.execute("INSERT INTO vehicles(id,brand,model,year,photo_path,created_at,updated_at) VALUES ('a','Suzuki','Aerio',2004,'vehicle_photos/abc.png',1,1)")
        self.db.execute("INSERT INTO odometer_readings(id,vehicle_id,reading_km,reading_date,sequence,created_at,updated_at) VALUES ('r','a',185000,'2024-12-30',0,1,1)")
        self.db.execute("INSERT INTO app_settings(id,theme,updated_at,active_vehicle_id) VALUES ('00000000-0000-4000-8000-000000000001','dark',1,'a')")
        self.db.execute("INSERT INTO maintenance_schedules(id,vehicle_id,name,interval_km,initial_km,created_at,updated_at) VALUES ('oil','a','Oil',5000,180000,1,1)")
        self.db.execute("INSERT INTO maintenance_events(id,schedule_id,completed_date,created_at,updated_at) VALUES ('event','oil','2024-12-29',1,1)")
        self.db.commit()

    def tearDown(self):
        self.db.close()
        self.tmp.cleanup()

    def test_online_backup_captures_committed_wal(self):
        wal = Path(str(self.source) + "-wal")
        self.assertTrue(wal.exists())
        self.assertGreater(wal.stat().st_size, 0)
        unsafe = self.root / "unsafe.sqlite"
        shutil.copyfile(self.source, unsafe)
        with sqlite3.connect(unsafe) as old:
            self.assertEqual(old.execute("SELECT count(*) FROM vehicles").fetchone()[0], 0)
        backup_path = self.root / "backup.sqlite"
        with sqlite3.connect(backup_path) as backup:
            self.db.backup(backup)
            self.assertEqual(backup.execute("PRAGMA user_version").fetchone()[0], 4)
            self.assertEqual(backup.execute("PRAGMA integrity_check").fetchone()[0], "ok")
            self.assertEqual(backup.execute("PRAGMA foreign_key_check").fetchall(), [])
            self.assertEqual(backup.execute("SELECT brand,photo_path FROM vehicles").fetchone(), ("Suzuki", "vehicle_photos/abc.png"))
            self.assertEqual(backup.execute("SELECT reading_km FROM odometer_readings").fetchone()[0], 185000)
            self.assertEqual(backup.execute("SELECT theme,active_vehicle_id FROM app_settings").fetchone(), ("dark", "a"))
            self.assertEqual(backup.execute("SELECT schedule_id FROM maintenance_events").fetchone()[0], "oil")
        self.assertEqual(self.db.execute("SELECT count(*) FROM vehicles").fetchone()[0], 1)

    def test_failed_transaction_rolls_back_without_losing_source(self):
        try:
            self.db.execute("BEGIN")
            self.db.execute("UPDATE vehicles SET brand='changed' WHERE id='a'")
            self.db.execute("INSERT INTO maintenance_schedules(id,vehicle_id,name,interval_km,created_at,updated_at) VALUES ('bad','a','Invalid',-1,1,1)")
            self.fail("invalid interval must be rejected")
        except sqlite3.IntegrityError:
            self.db.rollback()
        self.assertEqual(self.db.execute("SELECT brand FROM vehicles").fetchone()[0], "Suzuki")
        self.assertEqual(self.db.execute("SELECT count(*) FROM maintenance_schedules").fetchone()[0], 1)
        self.assertEqual(self.db.execute("PRAGMA integrity_check").fetchone()[0], "ok")
        self.assertEqual(self.db.execute("PRAGMA foreign_key_check").fetchall(), [])

    def test_snapshot_survives_later_source_changes(self):
        backup_path = self.root / "backup.sqlite"
        with sqlite3.connect(backup_path) as backup:
            self.db.backup(backup)
        self.db.execute("UPDATE vehicles SET brand='Toyota' WHERE id='a'")
        self.db.commit()
        with sqlite3.connect(backup_path) as backup:
            self.assertEqual(backup.execute("SELECT brand FROM vehicles").fetchone()[0], "Suzuki")
        self.assertEqual(self.db.execute("SELECT brand FROM vehicles").fetchone()[0], "Toyota")


if __name__ == "__main__":
    unittest.main(verbosity=2)

"""Validate the isolated benchmark insert and production report/history SQL on host SQLite."""
import re
import sqlite3
import tempfile
import unittest
from pathlib import Path

from test_full_upgrade import apply_sql, upgrade
from test_phase5_integration import SOURCE, query


class DiagnosticsFixtureTest(unittest.TestCase):
    def test_synthetic_sizes_and_totals(self):
        source = (SOURCE / "DiagnosticsSql.kt").read_text()
        insert = re.search(r'compileStatement\("""(.*?)"""\.trimIndent\(\)', source, re.S).group(1)
        manual = query("ExpenseReport.kt", "FROM manual_expenses")
        history = query("ExpenseRepository.kt", "FROM manual_expenses")
        with tempfile.TemporaryDirectory() as directory:
            db = sqlite3.connect(Path(directory) / "synthetic.sqlite")
            try:
                db.execute("PRAGMA foreign_keys=ON")
                apply_sql(db, "schema-v4.sql")
                db.commit()
                upgrade(db, 4, 8)
                db.execute("INSERT INTO vehicles(id,brand,model,year,created_at,updated_at) VALUES('test','Benchmark','Car',2004,0,0)")
                previous = 0
                for size in (100, 1000, 10000):
                    with db:
                        db.executemany(insert, ((f"test-{i}", i, i) for i in range(previous, size)))
                    rows = db.execute(manual, ("2020-01-01", "2020-12-31", "test", "test", "", "")).fetchall()
                    self.assertEqual(size, len(rows))
                    self.assertEqual(size * 5000, sum(row[5] for row in rows))
                    self.assertEqual(20, len(db.execute(history, ("test", "20", "0")).fetchall()))
                    previous = size
                self.assertEqual([], db.execute("PRAGMA foreign_key_check").fetchall())
                self.assertEqual(("ok",), db.execute("PRAGMA integrity_check").fetchone())
            finally:
                db.close()

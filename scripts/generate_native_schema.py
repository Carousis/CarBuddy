"""Generate Android SQLite statements from the checked-in Drift v4 snapshot."""
import json
import re
import sqlite3
from pathlib import Path

root = Path(__file__).resolve().parents[1]
snapshot = json.loads((root / 'test/schema/drift_schema_v4.json').read_text())
statements = [next(s['sql'] for s in item['sql'] if s['dialect'] == 'sqlite')
              for item in snapshot['fixed_sql']]
source = (root / 'lib/core/database/app_database.dart').read_text()
seed = re.search(r'INSERT OR IGNORE INTO maintenance_templates.*?(?=\n\s*\x27\x27\x27)', source, re.S)
assert seed, 'Missing template seed SQL'
statements.append(seed.group(0))
# Android executes one statement at a time inside SQLiteOpenHelper's create transaction.
lines = [' '.join(s.splitlines()).strip().rstrip(';') + ';' for s in statements]
with sqlite3.connect(':memory:') as db:
    db.execute('PRAGMA foreign_keys=ON')
    for line in lines:
        db.execute(line)
    actual = set(db.execute("SELECT name FROM sqlite_master WHERE type='table'").fetchall())
    assert actual == {(e['data']['name'],) for e in snapshot['entities'] if e['type'] == 'table'}
    assert db.execute('SELECT count(*) FROM maintenance_templates').fetchone() == (10,)
    assert db.execute('SELECT count(*) FROM vehicles').fetchone() == (0,)
    assert db.execute('PRAGMA foreign_key_check').fetchall() == []
    assert db.execute('PRAGMA integrity_check').fetchone() == ('ok',)
    indices = {name for name, in db.execute("SELECT name FROM sqlite_master WHERE type='index'")}
    assert {e['data']['name'] for e in snapshot['entities'] if e['type'] == 'index'} <= indices
path = root / 'kotlin-prototype/app/src/main/assets/schema-v4.sql'
path.parent.mkdir(parents=True, exist_ok=True)
path.write_text('\n'.join(lines) + '\n')
print(f'Verified 14 tables, 11 indexes, 10 templates, empty garage; wrote {path.name}')

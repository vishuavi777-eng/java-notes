"""Check the common relational query subset, NOT MySQL-specific semantics."""
from pathlib import Path
import json
import re
import sqlite3

ROOT = Path(__file__).resolve().parent
cases = re.findall(r"^-- (\d+) \| ([^\n]+)\n(.*?);", (ROOT / "queries.sql").read_text(), re.M | re.S)
expected = json.loads((ROOT / "expected.json").read_text())
assert len(cases) == len(expected) == 30
with sqlite3.connect(":memory:") as db:
    db.execute("PRAGMA foreign_keys=ON")
    db.executescript((ROOT / "schema.sql").read_text())
    for number, title, query in cases:
        result = [list(row) for row in db.execute(query)]
        assert result == expected[number], (number, title, result, expected[number])
    # Additional invariants: failed uniqueness and FK constraints; rollback.
    for statement in (
        "INSERT INTO employees VALUES (99,10,NULL,'Dup','asha@example.test',1,'2024-01-01',1)",
        "INSERT INTO tasks VALUES (99,999,'Bad FK','OPEN','2024-01-01')",
    ):
        try:
            db.execute(statement)
        except sqlite3.IntegrityError:
            db.rollback()
        else:
            raise AssertionError("Expected constraint failure")
    db.execute("BEGIN")
    db.execute("UPDATE employees SET salary=125000 WHERE employee_id=1")
    assert db.execute("SELECT salary FROM employees WHERE employee_id=1").fetchone()[0] == 125000
    db.rollback()
    assert db.execute("SELECT salary FROM employees WHERE employee_id=1").fetchone()[0] == 120000
print("30 query result checks + 3 constraint/rollback checks passed (SQLite only).")

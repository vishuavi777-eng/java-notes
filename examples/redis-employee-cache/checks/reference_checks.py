"""Independent model using real SQLite transactions and a deterministic cache clock.
Does not test Redis, Java, Spring annotations or H2.
"""
import sqlite3
from threading import Semaphore
import unittest

class Unavailable(Exception):
    pass

class Model:
    def __init__(self):
        self.db = sqlite3.connect(":memory:")
        self.db.execute("CREATE TABLE employees(id INTEGER PRIMARY KEY, department TEXT NOT NULL)")
        self.db.execute("INSERT INTO employees VALUES(1,'Engineering')")
        self.db.commit()
        self.cache = {}
        self.now = 0
        self.source_reads = 0
        self.get_errors = 0
        self.put_errors = 0
        self.eviction_errors = 0
        self.available = True
        self.fail_open = False
        self.permits = Semaphore(1)

    def load(self, key):
        if not self.permits.acquire(blocking=False):
            return 503, None
        try:
            self.source_reads += 1
            row = self.db.execute("SELECT department FROM employees WHERE id=?", (key,)).fetchone()
            return (200, row[0]) if row else (404, None)
        finally:
            self.permits.release()

    def get(self, key):
        if not self.available:
            self.get_errors += 1
            if not self.fail_open:
                return 503, None
        else:
            entry = self.cache.get(key)
            if entry and entry[1] > self.now:
                return 200, entry[0]
            self.cache.pop(key, None)
        status, value = self.load(key)
        if status != 200:
            return status, value
        if not self.available:
            self.put_errors += 1
            return (200, value) if self.fail_open else (503, None)
        self.cache[key] = (value, self.now + 30)
        return 200, value

    def update(self, key, value, rollback=False):
        self.db.execute("BEGIN")
        result = self.db.execute("UPDATE employees SET department=? WHERE id=?", (value,key))
        if not result.rowcount:
            self.db.rollback()
            return 404
        if rollback:
            self.db.rollback()
            return 409
        self.db.commit()
        if not self.available:
            self.eviction_errors += 1
            return 503
        self.cache.pop(key, None)
        return 200

class Lease:
    def __init__(self):
        self.now = 0
        self.owner = None
        self.expiry = 0
    def acquire(self, token, ttl):
        if self.owner is not None and self.expiry > self.now:
            return False
        self.owner, self.expiry = token, self.now + ttl
        return True
    def release(self, token):
        if self.owner != token or self.expiry <= self.now:
            return False
        self.owner = None
        return True

class ReferenceChecks(unittest.TestCase):
    def setUp(self):
        self.m = Model()
    def tearDown(self):
        self.m.db.close()

    def test_hit_skips_source(self):
        self.assertEqual(self.m.get(1), (200,"Engineering"))
        self.assertEqual(self.m.get(1), (200,"Engineering"))
        self.assertEqual(self.m.source_reads, 1)

    def test_ttl_not_refreshed_on_hit(self):
        self.m.get(1)
        self.m.now = 29
        self.m.get(1)
        self.assertEqual(self.m.cache[1][1], 30)
        self.m.now = 30
        self.m.get(1)
        self.assertEqual(self.m.source_reads, 2)

    def test_commit_invalidates(self):
        self.m.get(1)
        self.assertEqual(self.m.update(1,"Platform"), 200)
        self.assertNotIn(1,self.m.cache)
        self.assertEqual(self.m.get(1), (200,"Platform"))

    def test_rollback_preserves_source_and_cache(self):
        self.m.get(1)
        self.assertEqual(self.m.update(1,"Never committed",rollback=True), 409)
        self.assertEqual(self.m.get(1), (200,"Engineering"))
        self.assertEqual(self.m.load(1), (200,"Engineering"))
        self.assertIn(1,self.m.cache)

    def test_404_not_cached(self):
        self.assertEqual(self.m.get(9),(404,None))
        self.assertNotIn(9,self.m.cache)

    def test_strict_failure(self):
        self.m.available = False
        self.assertEqual(self.m.get(1),(503,None))
        self.assertEqual(self.m.source_reads,0)

    def test_optional_failure_bounded(self):
        self.m.available=False
        self.m.fail_open=True
        self.assertEqual(self.m.get(1),(200,"Engineering"))
        self.assertEqual((self.m.get_errors,self.m.put_errors),(1,1))
        self.m.permits.acquire()
        try:
            self.assertEqual(self.m.get(1),(503,None))
        finally:
            self.m.permits.release()

    def test_eviction_failure_commit_visible(self):
        self.m.get(1)
        self.m.available=False
        self.assertEqual(self.m.update(1,"Platform"),503)
        self.assertEqual(self.m.load(1),(200,"Platform"))
        self.assertEqual(self.m.eviction_errors,1)
        self.m.available=True
        self.assertEqual(self.m.get(1),(200,"Engineering")) # stale key survived
        self.m.now=30
        self.assertEqual(self.m.get(1),(200,"Platform"))

    def test_stale_refill_is_real_race(self):
        _, old = self.m.load(1)
        self.assertEqual(self.m.update(1,"Platform"),200)
        self.m.cache[1]=(old,self.m.now+30) # paused reader resumes after eviction
        self.assertEqual(self.m.get(1),(200,"Engineering"))
        self.m.now=30
        self.assertEqual(self.m.get(1),(200,"Platform"))

    def test_lease_wrong_owner_and_expiry(self):
        lease=Lease()
        self.assertTrue(lease.acquire("a",5))
        self.assertFalse(lease.acquire("b",5))
        self.assertFalse(lease.release("b"))
        lease.now=5
        self.assertTrue(lease.acquire("b",5))
        self.assertFalse(lease.release("a"))
        self.assertTrue(lease.release("b"))

    def test_fencing_stale_writer_rejected(self):
        last_token=0
        for token, accepted in [(11,True),(10,False),(12,True)]:
            result=token>last_token
            self.assertEqual(result,accepted)
            if result:
                last_token=token

if __name__ == "__main__":
    unittest.main(verbosity=2)

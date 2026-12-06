"""Independent HTTP/policy reference model, not a Spring or Resilience4j test."""
from collections import deque
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from threading import Thread
from urllib.error import HTTPError
from urllib.request import urlopen
import json
import unittest

class Stub(BaseHTTPRequestHandler):
    outcomes = deque()
    attempts = 0
    def do_GET(self):
        type(self).attempts += 1
        status = self.outcomes.popleft() if self.outcomes else 200
        body = json.dumps({"active": self.path.endswith("/1")}).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.end_headers()
        self.wfile.write(body)
    def log_message(self, *_):
        pass

class Model:
    def __init__(self, endpoint):
        self.endpoint = endpoint
        self.results = deque(maxlen=4)
        self.state = "CLOSED"
        self.tasks = {}
        self.probes = 0
    def eligibility(self, employee):
        for i in range(2):
            try:
                with urlopen(f"{self.endpoint}/{employee}", timeout=1) as response:
                    return "success" if json.load(response)["active"] else "business"
            except HTTPError as e:
                if e.code == 404:
                    return "business"
                if e.code not in (502, 503, 504):
                    return "contract"
                if i == 1:
                    return "failure"
        raise AssertionError("unreachable")
    def create(self, key, employee, title):
        payload = (employee, title)
        if key in self.tasks:
            return 201 if self.tasks[key] == payload else 409
        if self.state == "OPEN":
            return 503
        outcome = self.eligibility(employee)
        if outcome == "business":
            return 422
        failed = outcome != "success"
        if self.state == "HALF_OPEN":
            if failed:
                self.state = "OPEN"
            else:
                self.probes += 1
                if self.probes == 2:
                    self.state = "CLOSED"
                    self.results.clear()
        else:
            self.results.append(failed)
            if len(self.results) == 4 and sum(self.results) >= 2:
                self.state = "OPEN"
        if failed:
            return 502 if outcome == "contract" else 503
        self.tasks[key] = payload
        return 201

class Checks(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.server = ThreadingHTTPServer(("127.0.0.1", 0), Stub)
        cls.thread = Thread(target=cls.server.serve_forever, daemon=True)
        cls.thread.start()
    @classmethod
    def tearDownClass(cls):
        cls.server.shutdown()
        cls.server.server_close()
        cls.thread.join()
    def setUp(self):
        Stub.outcomes.clear()
        Stub.attempts = 0
        self.model = Model(f"http://127.0.0.1:{self.server.server_port}")
    def test_recovered_retry(self):
        Stub.outcomes.extend([503, 200])
        self.assertEqual(self.model.create("k", 1, "x"), 201)
        self.assertEqual(Stub.attempts, 2)
        self.assertEqual(list(self.model.results), [False])
    def test_business_not_retried_or_measured(self):
        Stub.outcomes.append(404)
        self.assertEqual(self.model.create("missing", 99, "x"), 422)
        self.assertEqual(self.model.create("inactive", 2, "x"), 422)
        self.assertEqual(Stub.attempts, 2)
        self.assertEqual(len(self.model.results), 0)
        self.assertFalse(self.model.tasks)
    def test_contract_error_not_retried(self):
        Stub.outcomes.append(401)
        self.assertEqual(self.model.create("k", 1, "x"), 502)
        self.assertEqual(Stub.attempts, 1)
    def test_replay_conflict(self):
        self.assertEqual(self.model.create("k", 1, "x"), 201)
        self.assertEqual(self.model.create("k", 1, "x"), 201)
        self.assertEqual(self.model.create("k", 1, "y"), 409)
        self.assertEqual(Stub.attempts, 1)
        self.assertEqual(len(self.model.tasks), 1)
    def test_outage_open_and_recovery(self):
        Stub.outcomes.extend([503] * 8)
        for i in range(4):
            self.assertEqual(self.model.create(str(i), 1, "x"), 503)
        self.assertEqual(self.model.state, "OPEN")
        self.assertEqual(self.model.create("blocked", 1, "x"), 503)
        self.assertEqual(Stub.attempts, 8)
        self.assertFalse(self.model.tasks)
        # Explicit clock transition: model does not test real breaker timing.
        self.model.state = "HALF_OPEN"
        self.assertEqual(self.model.create("p1", 1, "x"), 201)
        self.assertEqual(self.model.state, "HALF_OPEN")
        self.assertEqual(self.model.create("p2", 1, "x"), 201)
        self.assertEqual(self.model.state, "CLOSED")

if __name__ == "__main__":
    unittest.main(verbosity=2)

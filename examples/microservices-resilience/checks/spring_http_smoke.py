"""Run after mvn clean package; starts two local Java processes and cleans them up."""
from contextlib import contextmanager
import json
from pathlib import Path
import subprocess
import time
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[1]

def request(port, path, body=None, key=None):
    headers = {"Content-Type": "application/json", "Idempotency-Key": key} if body is not None else {}
    req = Request(f"http://127.0.0.1:{port}{path}",
                  data=json.dumps(body).encode() if body is not None else None, headers=headers)
    try:
        with urlopen(req, timeout=3) as r:
            return r.status, json.load(r)
    except HTTPError as e:
        return e.code, None

@contextmanager
def service(name, port, ready, *args):
    jar = ROOT / name / "target" / f"{name}-1.0.0-SNAPSHOT.jar"
    if not jar.exists():
        raise FileNotFoundError(f"Run mvn clean package first: {jar}")
    p = subprocess.Popen(["java", "-jar", str(jar), *args])
    try:
        for _ in range(120):
            if p.poll() is not None:
                raise RuntimeError(f"{name} exited: {p.returncode}")
            try:
                request(port, ready)
                break
            except (URLError, TimeoutError):
                time.sleep(.5)
        else:
            raise TimeoutError(f"{name} did not start")
        yield
    finally:
        p.terminate()
        try:
            p.wait(timeout=10)
        except subprocess.TimeoutExpired:
            p.kill()
            p.wait()

def task(key, employee=1, title="Review"):
    return request(8082, "/tasks", {"employeeId": employee, "title": title}, key)

def policy():
    return request(8082, "/lab/policy")[1]

def main():
    with service("task-service", 8082, "/tasks"):
        with service("employee-service", 8081, "/employees/1/eligibility"):
            status, first = task("one")
            assert status == 201
            count = policy()["physicalAttempts"]
            assert task("one") == (201, first)
            assert task("one", title="Changed")[0] == 409
            assert policy()["physicalAttempts"] == count
            assert task("inactive", 2)[0] == 422
            assert task("missing", 99)[0] == 422
            assert policy()["bufferedCalls"] == 1
            assert len(request(8082, "/tasks")[1]) == 1
        with service("employee-service", 8081, "/employees/1/eligibility", "--lab.mode=FAIL"):
            # One earlier success; three failing logical calls fill the four-call window.
            before = policy()["physicalAttempts"]
            for i in range(3):
                assert task(f"failure-{i}")[0] == 503
            assert policy()["state"] == "OPEN"
            assert policy()["physicalAttempts"] == before + 6
            before = policy()["physicalAttempts"]
            assert task("blocked")[0] == 503
            assert policy()["physicalAttempts"] == before
            assert len(request(8082, "/tasks")[1]) == 1
        with service("employee-service", 8081, "/employees/1/eligibility"):
            time.sleep(5.2)
            assert task("probe-one")[0] == 201
            assert task("probe-two")[0] == 201
            assert policy()["state"] == "CLOSED"
            assert len(request(8082, "/tasks")[1]) == 3
    print("Spring HTTP smoke: all assertions passed")

if __name__ == "__main__":
    main()

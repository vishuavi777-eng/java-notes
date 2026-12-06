"""Deterministic tests of the shell smoke orchestration, not a Docker integration test."""
import os
from pathlib import Path
import re
import subprocess
import tempfile
import unittest

LAB = Path(__file__).resolve().parents[1]

DOCKER = r'''#!/bin/sh
printf '%s|%s|%s\n' "$COMPOSE_PROJECT_NAME" "$APP_PORT" "$*" >> "$TRACE"
case "$*" in
  'compose config --quiet') [ "$SCENARIO" != config-fail ];;
  'compose up -d --no-build') [ "$SCENARIO" != up-fail ];;
  'compose port app 8080') if [ "$SCENARIO" = bad-port ]; then echo '0.0.0.0:9999'; else echo '127.0.0.1:9999'; fi;;
  'compose down --volumes') [ "$SCENARIO" != down-fail ];;
  'compose ps -a'|'compose logs --no-color') exit 0;;
  *) exit 90;;
esac
'''

CURL = r'''#!/bin/sh
case "$*" in
  *actuator/health)
    if [ "$SCENARIO" = unhealthy ]; then exit 22; fi
    if [ "$SCENARIO" = retry ] && [ ! -f "$STATE.health" ]; then touch "$STATE.health"; exit 22; fi
    printf '{"status":"UP"}';;
  *employees/42/views)
    if [ "$SCENARIO" = request-fail ]; then exit 22; fi
    if [ "$SCENARIO" = invalid-json ]; then echo invalid; exit 0; fi
    if [ "$SCENARIO" = wrong-count ]; then echo '{"employeeId":42,"views":9}'; exit 0; fi
    if [ ! -f "$STATE.views" ]; then
      touch "$STATE.views"; echo '{"employeeId":42,"views":1}'
    elif [ "$SCENARIO" = no-increment ]; then
      echo '{"employeeId":42,"views":1}'
    else echo '{"employeeId":42,"views":2}'; fi;;
  *) exit 91;;
esac
'''

class SmokeTest(unittest.TestCase):
    def execute(self, scenario, image=True):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for name, content in {"docker": DOCKER, "curl": CURL, "sleep": "#!/bin/sh\nexit 0\n"}.items():
                p = root / name
                p.write_text(content)
                p.chmod(0o755)
            trace = root / "trace"
            env = dict(os.environ, PATH=str(root)+os.pathsep+os.environ["PATH"],
                       TRACE=str(trace), STATE=str(root/"state"), SCENARIO=scenario,
                       COMPOSE_PROJECT_NAME="do-not-touch", APP_PORT="8085")
            env.pop("APP_IMAGE", None)
            if image: env["APP_IMAGE"] = "employee-delivery-lab:test"
            result = subprocess.run(["sh", "ci/smoke.sh"], cwd=LAB, env=env,
                                    capture_output=True, text=True, timeout=15)
            lines = trace.read_text().splitlines() if trace.exists() else []
            return result, lines

    def assert_scoped(self, lines):
        self.assertTrue(lines)
        project = lines[0].split("|")[0]
        self.assertRegex(project, r"^employee-smoke-[a-z0-9]+$")
        self.assertTrue(all(line.startswith(project+"|0|") for line in lines))
        self.assertTrue(lines[-1].endswith("|compose down --volumes"))

    def assert_failure(self, scenario, diagnostics=True):
        result, lines = self.execute(scenario)
        self.assertNotEqual(0, result.returncode, result.stdout)
        self.assert_scoped(lines)
        if diagnostics:
            self.assertTrue(any(x.endswith("compose logs --no-color") for x in lines))
        return result

    def test_success(self):
        result, lines = self.execute("ok")
        self.assertEqual(0, result.returncode, result.stderr)
        self.assertIn("Smoke test passed", result.stdout)
        self.assert_scoped(lines)
        self.assertFalse(any("logs" in x for x in lines))

    def test_retry(self):
        result, lines = self.execute("retry")
        self.assertEqual(0, result.returncode, result.stderr)
        self.assert_scoped(lines)

    def test_missing_image(self):
        result, lines = self.execute("ok", False)
        self.assertNotEqual(0, result.returncode)
        self.assertFalse(lines)

    def test_config_fail(self): self.assert_failure("config-fail")
    def test_up_fail(self): self.assert_failure("up-fail")
    def test_bad_port(self): self.assert_failure("bad-port")
    def test_health_timeout(self):
        result = self.assert_failure("unhealthy")
        self.assertIn("did not become healthy", result.stderr)
    def test_http_failure(self): self.assert_failure("request-fail")
    def test_invalid_json(self): self.assert_failure("invalid-json")
    def test_wrong_count(self): self.assert_failure("wrong-count")
    def test_no_increment(self): self.assert_failure("no-increment")
    def test_cleanup_failure(self): self.assert_failure("down-fail", diagnostics=False)
    def test_distinct_projects(self):
        _, a = self.execute("ok")
        _, b = self.execute("ok")
        self.assertNotEqual(a[0].split("|")[0], b[0].split("|")[0])

if __name__ == "__main__":
    unittest.main(verbosity=2)

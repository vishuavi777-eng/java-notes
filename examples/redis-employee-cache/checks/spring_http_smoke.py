"""Real Spring/H2/Redis HTTP smoke; run after Maven package and Redis 7.4+ installation."""
from contextlib import contextmanager, ExitStack
import json
from pathlib import Path
import subprocess
import time
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen
from redis_commands import free_port, redis_server, cli

ROOT = Path(__file__).resolve().parents[1]
KEY = "employee-lab:v2:employee-departments:1"
PATH = "/employees/1/department"

def request(port, path, body=None):
    req=Request(f"http://127.0.0.1:{port}{path}",
                data=json.dumps(body).encode() if body is not None else None,
                method="PUT" if body is not None else "GET",
                headers={"Content-Type":"application/json"})
    try:
        with urlopen(req,timeout=5) as response:
            return response.status,json.load(response)
    except HTTPError as ex:
        return ex.code,None

@contextmanager
def app(port, redis_port, fail_open):
    jar=ROOT/"target"/"redis-employee-cache-1.0.0-SNAPSHOT.jar"
    if not jar.exists():
        raise FileNotFoundError(f"Run mvn clean package first: {jar}")
    p=subprocess.Popen(["java","-jar",str(jar),f"--server.port={port}",
                        f"--spring.data.redis.port={redis_port}",
                        "--lab.cache.ttl-seconds=3",
                        f"--lab.cache.fail-open={str(fail_open).lower()}"])
    try:
        for _ in range(120):
            if p.poll() is not None:
                raise RuntimeError(f"Spring exited: {p.returncode}")
            try:
                if request(port,"/lab/stats")[0]==200: break
            except (URLError,TimeoutError):
                time.sleep(.5)
        else: raise TimeoutError("Spring did not start")
        yield
    finally:
        p.terminate()
        try: p.wait(timeout=10)
        except subprocess.TimeoutExpired: p.kill(); p.wait()

def main():
    http, redis=free_port(),free_port()
    while redis==http: redis=free_port()
    with ExitStack() as stack:
        redis_process = stack.enter_context(ExitStack())
        redis_process.enter_context(redis_server(redis))
        stack.enter_context(app(http,redis,True))
        assert request(http,PATH)[1]["department"]=="Engineering"
        assert cli(redis,"GET",KEY)=="Engineering"
        assert request(http,PATH)[0]==200
        assert request(http,"/lab/stats")[1]["sourceReads"]==1
        time.sleep(3.3)
        assert cli(redis,"TTL",KEY)=="-2"
        assert request(http,PATH)[0]==200
        assert request(http,"/lab/stats")[1]["sourceReads"]==2
        assert request(http,PATH,{"department":"Platform"})[0]==200
        assert cli(redis,"EXISTS",KEY)=="0"
        assert request(http,PATH)[1]["department"]=="Platform"
        assert request(http,PATH+"?simulateRollback=true",{"department":"Never committed"})[0]==409
        # Inspect the source after discarding the cached copy.
        assert cli(redis,"GET",KEY)=="Platform"
        cli(redis,"DEL",KEY)
        assert request(http,PATH)[1]["department"]=="Platform"
        assert request(http,PATH,{"department":""})[0]==400
        assert request(http,"/employees/999/department")[0]==404
        assert cli(redis,"EXISTS","employee-lab:v2:employee-departments:999")=="0"
        redis_process.close()
        # Cache process stopped; actual translated exception type matters.
        before=request(http,"/lab/stats")[1]
        assert request(http,PATH)[1]["department"]=="Platform"
        after=request(http,"/lab/stats")[1]
        assert after["getErrors"]>before["getErrors"] and after["putErrors"]>before["putErrors"]
        assert request(http,PATH,{"department":"Operations"})[0]==503
        assert request(http,PATH)[1]["department"]=="Operations"
        assert request(http,"/lab/stats")[1]["evictionErrors"]>0
        with redis_server(redis):
            for _ in range(20):
                assert request(http,PATH)[1]["department"]=="Operations"
                if cli(redis,"GET",KEY)=="Operations": break
                time.sleep(.2)
            else: raise AssertionError("Cache did not refill after recovery")
    with app(http,redis,False):
        assert request(http,PATH)[0]==503
        assert request(http,"/lab/stats")[1]["sourceReads"]==0
    print("Spring HTTP/Redis/H2 smoke passed")

if __name__=="__main__":
    main()

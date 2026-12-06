"""Real Redis 7.4+ command smoke test; creates a private loopback Redis process."""
from contextlib import contextmanager
import shutil
import socket
import subprocess
import tempfile
import time

def free_port():
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]

def cli(port, *args):
    return subprocess.check_output(["redis-cli", "-h", "127.0.0.1", "-p", str(port),
                                    "--raw", *map(str,args)], text=True,
                                   stderr=subprocess.STDOUT, timeout=4).strip()

@contextmanager
def redis_server(port):
    if not shutil.which("redis-server") or not shutil.which("redis-cli"):
        raise RuntimeError("Install redis-server and redis-cli (Redis 7.4+) first")
    with tempfile.TemporaryDirectory() as store:
        proc = subprocess.Popen(["redis-server", "--bind","127.0.0.1","--port",str(port),
                                 "--save","","--appendonly","no","--dir",store],
                                stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        try:
            for _ in range(100):
                if proc.poll() is not None:
                    raise RuntimeError("Redis exited on startup")
                try:
                    if cli(port,"PING") == "PONG":
                        break
                except subprocess.CalledProcessError:
                    time.sleep(.05)
            else:
                raise TimeoutError("Redis startup timeout")
            yield
        finally:
            proc.terminate()
            try: proc.wait(timeout=5)
            except subprocess.TimeoutExpired:
                proc.kill(); proc.wait()

def main():
    port=free_port()
    with redis_server(port):
        c=lambda *args: cli(port,*args)
        version=next(line.split(":",1)[1].strip() for line in c("INFO","server").splitlines()
                     if line.startswith("redis_version:"))
        assert tuple(map(int,version.split(".")[:2])) >= (7,4),version
        assert c("SET","lab:s","Engineering","EX",30)=="OK"
        assert c("GET","lab:s")=="Engineering"
        assert 0<=int(c("TTL","lab:s"))<=30
        assert c("SET","lab:s","Platform","KEEPTTL")=="OK"
        assert int(c("TTL","lab:s"))>=0
        assert c("SET","lab:s","Operations")=="OK"
        assert c("TTL","lab:s")=="-1"
        assert c("DEL","lab:s")=="1"
        assert c("TTL","lab:s")=="-2"
        assert c("INCR","lab:counter")=="1"
        assert c("INCRBY","lab:counter",4)=="5"
        assert c("HSET","lab:h","dept","Engineering","name","Asha")=="2"
        assert c("HEXPIRE","lab:h",60,"FIELDS",1,"dept")=="1"
        assert int(c("HTTL","lab:h","FIELDS",1,"dept"))>0
        assert c("HSET","lab:h","dept","Platform")=="0"
        assert c("HTTL","lab:h","FIELDS",1,"dept")=="-1"
        assert c("HGET","lab:h","dept")=="Platform"
        assert c("LPUSH","lab:q","task-1","task-2")=="2"
        assert c("RPOP","lab:q")=="task-1"
        assert c("RPOP","lab:q")=="task-2"
        assert c("SADD","lab:set",1,2,2)=="2"
        assert c("SCARD","lab:set")=="2"
        assert c("ZADD","lab:z",80,"a",95,"b")=="2"
        assert c("ZINCRBY","lab:z",20,"a")=="100"
        assert c("ZREVRANK","lab:z","a")=="0"
        assert c("SET","lab:lock","a","NX","PX",60000)=="OK"
        assert c("SET","lab:lock","b","NX","PX",60000)==""
        lua='if redis.call("GET",KEYS[1])==ARGV[1] then return redis.call("DEL",KEYS[1]) end return 0'
        assert c("EVAL",lua,1,"lab:lock","b")=="0"
        assert c("EVAL",lua,1,"lab:lock","a")=="1"
        assert c("XGROUP","CREATE","lab:events","workers","0","MKSTREAM")=="OK"
        event=c("XADD","lab:events","*","employeeId","1")
        records=c("XREADGROUP","GROUP","workers","worker-a","COUNT",1,"STREAMS","lab:events",">")
        assert event in records and "employeeId" in records
        assert c("XACK","lab:events","workers",event)=="1"
    print("Redis command smoke passed")

if __name__=="__main__":
    main()

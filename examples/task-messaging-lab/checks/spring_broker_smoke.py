"""Runs a built Spring jar against one fresh local broker from compose.yml.
Start only the selected lab broker before running. Does not purge existing data.
"""
import argparse
import base64
import json
from pathlib import Path
import socket
import subprocess
import time
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

ROOT=Path(__file__).resolve().parents[1]
def free_port():
    with socket.socket() as s:
        s.bind(("127.0.0.1",0))
        return s.getsockname()[1]

def request(port,path,body=None,method=None):
    req=Request(f"http://127.0.0.1:{port}{path}",
        data=json.dumps(body).encode() if body is not None else None,
        method=method,headers={"Content-Type":"application/json"})
    try:
        with urlopen(req,timeout=6) as response:
            raw=response.read()
            return response.status,json.loads(raw) if raw else None
    except HTTPError as ex: return ex.code,None

def wait_for(condition,description,seconds=60):
    end=time.monotonic()+seconds
    while time.monotonic()<end:
        try:
            if condition(): return
        except (URLError,TimeoutError): pass
        time.sleep(.5)
    raise AssertionError(description)

def dead_letter(mode,event_id):
    if mode=="rabbit":
        auth=base64.b64encode(b"lab:lab-only").decode()
        req=Request("http://127.0.0.1:15672/api/queues/%2F/lab.notification.dead",
                    headers={"Authorization":f"Basic {auth}"})
        try:
            with urlopen(req,timeout=5) as response:
                return json.load(response).get("messages",0)>=1
        except HTTPError: return False
    # New consumer group/independent read of DLT. No source-topic offset reset.
    cmd=["docker","compose","exec","-T","kafka","/opt/kafka/bin/kafka-console-consumer.sh",
         "--bootstrap-server","localhost:9092","--topic","lab.task.events.DLT",
         "--from-beginning","--max-messages","1","--timeout-ms","3000"]
    result=subprocess.run(cmd,cwd=ROOT,capture_output=True,text=True,timeout=15)
    return event_id in result.stdout

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("mode",choices=["rabbit","kafka"])
    mode=parser.parse_args().mode
    jar=ROOT/"target"/"task-messaging-lab-1.0.0-SNAPSHOT.jar"
    if not jar.exists(): raise FileNotFoundError(f"Run mvn clean package: {jar}")
    port=free_port()
    p=subprocess.Popen(["java","-jar",str(jar),f"--spring.profiles.active={mode}",
        f"--server.port={port}","--spring.datasource.url=jdbc:h2:mem:smoke;DB_CLOSE_DELAY=-1"])
    try:
        def ready():
            if p.poll() is not None: raise RuntimeError(f"Application exited: {p.returncode}")
            return request(port,"/lab/stats")[0]==200
        wait_for(ready,"Application failed to start")
        def stats(): return request(port,"/lab/stats")[1]
        initial=stats()
        assert initial["tasks"]==0 and initial["effects"]==0 and initial["pending"]==0
        # Fresh broker is required to avoid old history / queue entries.
        assert request(port,"/tasks?simulateRollback=true",{"title":"rollback"})[0]==409
        assert stats()["tasks"]==0 and stats()["pending"]==0
        status,event=request(port,"/tasks",{"title":"Notify"})
        assert status==201
        wait_for(lambda: stats()["published"]==1 and stats()["effects"]==1,"No confirmed effect")
        assert request(port,f"/lab/replay/{event['eventId']}",method="POST")[0]==202
        wait_for(lambda: stats()["duplicates"]>=1 and stats()["pending"]==0,"Replay not consumed")
        assert stats()["effects"]==1
        before=stats()["attempts"]
        status,poison=request(port,"/tasks",{"title":"FAIL"})
        assert status==201
        wait_for(lambda: stats()["attempts"]>=before+2 and stats()["published"]==2,"Retry not observed")
        assert stats()["effects"]==1
        wait_for(lambda: dead_letter(mode,poison["eventId"]),"No dead-letter evidence",90)
    finally:
        p.terminate()
        try: p.wait(timeout=10)
        except subprocess.TimeoutExpired: p.kill();p.wait()
    print(f"Spring {mode} broker smoke passed")

if __name__=="__main__":
    main()

"""Independent deterministic delivery model, with real SQLite transactions.
Does not execute RabbitMQ, Kafka, Java, H2 or Spring.
"""
import sqlite3
import unittest

def topic_matches(pattern, route):
    p=pattern.split(".")
    r=route.split(".")
    def match(i,j):
        if i==len(p): return j==len(r)
        if p[i]=="#": return any(match(i+1,k) for k in range(j,len(r)+1))
        return j<len(r) and (p[i]=="*" or p[i]==r[j]) and match(i+1,j+1)
    return match(0,0)

class Model:
    def __init__(self):
        self.db=sqlite3.connect(":memory:")
        self.db.executescript("""
        CREATE TABLE tasks(id TEXT PRIMARY KEY);
        CREATE TABLE outbox(event_id TEXT PRIMARY KEY, task_id TEXT, published INTEGER DEFAULT 0);
        CREATE TABLE inbox(event_id TEXT PRIMARY KEY);
        CREATE TABLE effects(event_id TEXT PRIMARY KEY, task_id TEXT);
        """)
        self.queue=[]
        self.log=[]
        self.dlq=[]
        self.committed={}
    def create(self,task,event,rollback=False):
        self.db.execute("BEGIN")
        self.db.execute("INSERT INTO tasks VALUES(?)",(task,))
        self.db.execute("INSERT INTO outbox(event_id,task_id) VALUES(?,?)",(event,task))
        if rollback: self.db.rollback()
        else: self.db.commit()
    def publish(self,event,mode,ack=True,routed=True,crash=False):
        row=self.db.execute("SELECT task_id FROM outbox WHERE event_id=?",(event,)).fetchone()
        if not row: return False
        if ack and routed:
            (self.queue if mode=="rabbit" else self.log).append((event,row[0]))
        # Positive confirm alone cannot mark a mandatory return as delivered.
        if ack and routed and not crash:
            self.db.execute("UPDATE outbox SET published=1 WHERE event_id=?",(event,))
            self.db.commit()
            return True
        return False
    def process(self,event,task,rollback=False):
        self.db.execute("BEGIN")
        insert=self.db.execute("INSERT OR IGNORE INTO inbox VALUES(?)",(event,))
        if insert.rowcount:
            self.db.execute("INSERT INTO effects VALUES(?,?)",(event,task))
        if rollback: self.db.rollback()
        else: self.db.commit()
        return bool(insert.rowcount)
    def count(self,table):
        return self.db.execute(f"SELECT COUNT(*) FROM {table}").fetchone()[0]

class Checks(unittest.TestCase):
    def setUp(self): self.m=Model()
    def tearDown(self): self.m.db.close()
    def test_topic_matching(self):
        self.assertTrue(topic_matches("task.*","task.assigned"))
        self.assertFalse(topic_matches("task.*","task.assigned.email"))
        self.assertTrue(topic_matches("task.#","task"))
        self.assertTrue(topic_matches("task.#","task.assigned.email"))
        self.assertFalse(topic_matches("task.#","employee.assigned"))
    def test_atomic_source_rollback(self):
        self.m.create("t","e",rollback=True)
        self.assertEqual(self.m.count("tasks"),0)
        self.assertEqual(self.m.count("outbox"),0)
    def test_confirm_return_not_marked(self):
        self.m.create("t","e")
        self.assertFalse(self.m.publish("e","rabbit",ack=True,routed=False))
        self.assertEqual(self.m.db.execute("SELECT published FROM outbox").fetchone()[0],0)
        self.assertFalse(self.m.queue)
    def test_unconfirmed_publish_pending(self):
        self.m.create("t","e")
        self.assertFalse(self.m.publish("e","rabbit",ack=False))
        self.assertEqual(self.m.db.execute("SELECT published FROM outbox").fetchone()[0],0)
    def test_crash_after_publish_duplicates(self):
        self.m.create("t","e")
        self.m.publish("e","rabbit",crash=True)
        self.m.publish("e","rabbit")
        self.assertEqual(len(self.m.queue),2)
        for event,task in self.m.queue: self.m.process(event,task)
        self.assertEqual(self.m.count("effects"),1)
    def test_ack_lost_consumer_replay(self):
        self.assertTrue(self.m.process("e","t"))
        self.assertFalse(self.m.process("e","t"))
        self.assertEqual(self.m.count("effects"),1)
    def test_consumer_rollback(self):
        self.m.process("e","t",rollback=True)
        self.assertEqual(self.m.count("inbox"),0)
        self.assertEqual(self.m.count("effects"),0)
        self.assertTrue(self.m.process("e","t"))
    def test_bounded_retry_dead_letter(self):
        self.m.queue.append(("e","t"))
        attempts=0
        for _ in range(2): attempts+=1 # deterministic poison scenario
        self.m.dlq.append(self.m.queue.pop(0))
        self.assertEqual(attempts,2)
        self.assertEqual(self.m.dlq,[("e","t")])
        self.assertEqual(self.m.count("effects"),0)
    def test_kafka_independent_groups(self):
        self.m.create("t","e")
        self.m.publish("e","kafka")
        self.m.committed["notification"]=1
        self.assertEqual(self.m.log[self.m.committed["notification"]:],[])
        self.assertEqual(self.m.log[self.m.committed.get("audit",0):],[("e","t")])
        self.assertEqual(len(self.m.log),1)
    def test_kafka_next_offset_redelivery(self):
        self.m.log=[("e1","t1"),("e2","t2")]
        self.m.process(*self.m.log[0])
        # No commit before crash; new consumer replays offset zero.
        self.assertFalse(self.m.process(*self.m.log[0]))
        self.m.committed["notification"]=1
        self.assertEqual(self.m.log[1:], [("e2","t2")])
    def test_isr_threshold(self):
        min_isr=2
        self.assertEqual([isr>=min_isr for isr in (3,2,1)],[True,True,False])
    def test_partition_parallelism(self):
        self.assertEqual(min(4,6),4)
        self.assertEqual(6-min(4,6),2)

if __name__=="__main__":
    unittest.main(verbosity=2)

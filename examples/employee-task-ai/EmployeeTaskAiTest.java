import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static java.lang.System.out;

public class EmployeeTaskAiTest {
    static int tests;
    static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    static final EmployeeTaskAi.Actor ALICE = new EmployeeTaskAi.Actor("alice","a",true);
    static final EmployeeTaskAi.Actor BOB = new EmployeeTaskAi.Actor("bob","b",true);
    static final EmployeeTaskAi.Actor READ_ONLY = new EmployeeTaskAi.Actor("alice","a",false);
    static EmployeeTaskAi.Service service() {
        return new EmployeeTaskAi.Service(new EmployeeTaskAi.Task(42,"a",1,0));
    }
    static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        tests++; out.println("PASS " + name);
    }
    static void rejects(String name, Class<? extends RuntimeException> type, Runnable action) {
        try { action.run(); }
        catch (RuntimeException e) { check(name, type.isInstance(e)); return; }
        throw new AssertionError(name + " accepted");
    }
    static EmployeeTaskAi.Approval proposal(EmployeeTaskAi.Service s, String run) {
        return s.propose(run, ALICE, 42, 7, NOW.plusSeconds(60));
    }
    public static void main(String[] args) throws Exception {
        var r = new EmployeeTaskAi.Retriever(List.of(
            new EmployeeTaskAi.Passage("P1","a","task assignment approval"),
            new EmployeeTaskAi.Passage("P3","a","task deadline"),
            new EmployeeTaskAi.Passage("SECRET","b","task assignment")));
        check("cosine identical", Math.abs(EmployeeTaskAi.Retriever.cosine(
            Map.of("a",2),Map.of("a",1))-1)<0.00001);
        check("cosine zero vector", EmployeeTaskAi.Retriever.cosine(Map.of(),Map.of("a",1))==0);
        check("retrieval ranking", r.search(ALICE,"task assignment",1).get(0).passage().id().equals("P1"));
        check("tenant filter", r.search(ALICE,"task assignment",10).stream().noneMatch(h->h.passage().id().equals("SECRET")));
        check("evidence ids", r.evidence(ALICE,"assignment").startsWith("[P1]"));
        check("no evidence abstention", r.evidence(ALICE,"vacation").equals("Insufficient evidence"));
        var s = service();
        var deniedRead = EmployeeTaskAi.run(EmployeeTaskAi.ASSIGN,s,BOB,"x",3,NOW);
        check("unauthorized read", deniedRead.status().equals("REJECTED"));
        check("read only cannot propose",EmployeeTaskAi.run(EmployeeTaskAi.ASSIGN,s,READ_ONLY,"y",3,NOW).status().equals("REJECTED"));
        var run = EmployeeTaskAi.run(EmployeeTaskAi.ASSIGN,s,ALICE,"run",3,NOW);
        check("loop pauses for approval",run.status().equals("WAITING_APPROVAL"));
        check("no write before approval",s.read(ALICE,42).assignee()==1);
        var a = run.approval();
        var tampered = new EmployeeTaskAi.Approval(a.runId(),ALICE,42,8,a.version(),a.expires());
        rejects("changed arguments rejected",SecurityException.class,()->s.approve(ALICE,tampered,NOW));
        rejects("cross-tenant approval",SecurityException.class,()->s.approve(BOB,a,NOW));
        rejects("revoked permission",SecurityException.class,()->s.approve(READ_ONLY,a,NOW));
        rejects("expired approval",SecurityException.class,()->s.approve(ALICE,a,NOW.plusSeconds(60)));
        var receipt=s.approve(ALICE,a,NOW);
        check("approved write",receipt.task().assignee()==7 && receipt.task().version()==1);
        check("idempotent replay",s.approve(ALICE,a,NOW).equals(receipt) && s.read(ALICE,42).version()==1);
        var s2=service(); var p1=proposal(s2,"one"); var p2=proposal(s2,"two");
        s2.approve(ALICE,p1,NOW);
        rejects("stale resource version",IllegalStateException.class,()->s2.approve(ALICE,p2,NOW));
        var s3=service(); var p3=proposal(s3,"three"); s3.deny(ALICE,"three");
        rejects("denied approval",SecurityException.class,()->s3.approve(ALICE,p3,NOW));
        check("denial leaves task unchanged",s3.read(ALICE,42).version()==0);
        EmployeeTaskAi.Model unknown = o->new EmployeeTaskAi.Decision(new EmployeeTaskAi.Call("deleteAll",42,0),null);
        check("unknown tool rejected",EmployeeTaskAi.run(unknown,s3,ALICE,"z",3,NOW).status().equals("REJECTED"));
        EmployeeTaskAi.Model repeated = o->new EmployeeTaskAi.Decision(new EmployeeTaskAi.Call("getTask",42,0),null);
        check("bounded loop",EmployeeTaskAi.run(repeated,s3,ALICE,"z",2,NOW).status().equals("LIMIT"));
        check("final answer", EmployeeTaskAi.run(o->new EmployeeTaskAi.Decision(null,"done"),s3,ALICE,"z",2,NOW).status().equals("FINAL"));
        var s4=service(); var p4=proposal(s4,"concurrent");
        var pool=Executors.newFixedThreadPool(2);
        try {
            var f1=pool.submit(()->s4.approve(ALICE,p4,NOW));
            var f2=pool.submit(()->s4.approve(ALICE,p4,NOW));
            check("concurrent approval executes once",f1.get().equals(f2.get()) && s4.read(ALICE,42).version()==1);
        } finally {pool.shutdownNow();}
        out.println(tests + " checks passed");
    }
}

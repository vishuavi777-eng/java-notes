import java.util.*;
import java.time.Instant;

public class EmployeeTaskAi {
    record Actor(String user, String tenant, boolean canAssign) {}
    record Passage(String id, String tenant, String text) {}
    record Hit(Passage passage, double score) {}
    record Task(long id, String tenant, long assignee, int version) {}
    record Approval(String runId, Actor actor, long taskId, long assignee,
                    int version, Instant expires) {}
    record Receipt(String key, Task task) {}
    record Call(String name, long taskId, long assignee) {}
    record Decision(Call call, String answer) {}
    interface Model { Decision next(List<String> observations); }

    static final class Retriever {
        private final List<Passage> passages;
        Retriever(List<Passage> passages) { this.passages = List.copyOf(passages); }
        // Lexical term-frequency vectors, NOT trained neural embeddings.
        static Map<String,Integer> vector(String s) {
            var result = new HashMap<String,Integer>();
            for (String term : s.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
                if (!term.isEmpty()) result.merge(term, 1, Integer::sum);
            return result;
        }
        static double cosine(Map<String,Integer> a, Map<String,Integer> b) {
            double dot = 0, aa = 0, bb = 0;
            for (var e : a.entrySet()) {
                dot += (double)e.getValue() * b.getOrDefault(e.getKey(), 0);
                aa += (double)e.getValue() * e.getValue();
            }
            for (int n : b.values()) bb += (double)n * n;
            return aa == 0 || bb == 0 ? 0 : dot / Math.sqrt(aa * bb);
        }
        List<Hit> search(Actor actor, String query, int k) {
            if (k <= 0) throw new IllegalArgumentException("k");
            var q = vector(query);
            return passages.stream().filter(p -> p.tenant().equals(actor.tenant()))
                .map(p -> new Hit(p, cosine(q, vector(p.text()))))
                .filter(h -> h.score() > 0)
                .sorted(Comparator.comparingDouble(Hit::score).reversed()
                    .thenComparing(h -> h.passage().id()))
                .limit(k).toList();
        }
        String evidence(Actor actor, String query) {
            var hits = search(actor, query, 2);
            if (hits.isEmpty()) return "Insufficient evidence";
            return hits.stream().map(h -> "[" + h.passage().id() + "] " + h.passage().text())
                .reduce((a,b) -> a + "\n" + b).orElseThrow();
        }
    }

    static final class Service {
        private final Map<Long,Task> tasks = new HashMap<>();
        private final Map<String,Approval> pending = new HashMap<>();
        private final Map<String,Receipt> receipts = new HashMap<>();
        private final Set<String> denied = new HashSet<>();
        Service(Task task) { tasks.put(task.id(), task); }
        synchronized Task read(Actor actor, long id) {
            Task t = tasks.get(id);
            if (t == null || !t.tenant().equals(actor.tenant()))
                throw new SecurityException("Task not accessible");
            return t;
        }
        synchronized Approval propose(String runId, Actor actor, long id,
                                      long employee, Instant expiry) {
            if (!actor.canAssign() || employee <= 0) throw new SecurityException("Assignment denied");
            if (pending.containsKey(runId) || denied.contains(runId))
                throw new IllegalStateException("Run already used");
            Task t = read(actor, id);
            var a = new Approval(runId, actor, id, employee, t.version(), expiry);
            pending.put(runId, a);
            return a;
        }
        synchronized void deny(Actor actor, String runId) {
            Approval a = pending.get(runId);
            if (a == null || !a.actor().equals(actor) || receipts.containsKey(runId))
                throw new SecurityException("Cannot deny");
            denied.add(runId);
        }
        // Called exclusively by authenticated approval endpoint, not by model.
        synchronized Receipt approve(Actor actor, Approval presented, Instant now) {
            Approval a = pending.get(presented.runId());
            if (a == null || !a.equals(presented) || !a.actor().user().equals(actor.user())
                || !a.actor().tenant().equals(actor.tenant()) || !actor.canAssign()
                || denied.contains(a.runId()) || !now.isBefore(a.expires()))
                throw new SecurityException("Invalid approval");
            Task t = read(actor, a.taskId());
            Receipt old = receipts.get(a.runId());
            if (old != null) return old;
            if (t.version() != a.version()) throw new IllegalStateException("Stale task version");
            var changed = new Task(t.id(), t.tenant(), a.assignee(), t.version() + 1);
            tasks.put(t.id(), changed);
            var receipt = new Receipt(a.runId(), changed);
            receipts.put(a.runId(), receipt);
            return receipt;
        }
    }

    record Run(String status, String message, Approval approval) {}
    static Run run(Model model, Service service, Actor actor, String id,
                   int maxCalls, Instant now) {
        if (maxCalls <= 0) throw new IllegalArgumentException("maxCalls");
        var observations = new ArrayList<String>();
        for (int i = 0; i < maxCalls; i++) {
            Decision d = model.next(List.copyOf(observations));
            if (d.call() == null) return new Run("FINAL", d.answer(), null);
            Call c = d.call();
            try {
                switch (c.name()) {
                    case "getTask" -> observations.add(service.read(actor, c.taskId()).toString());
                    case "proposeAssignment" -> {
                        var a = service.propose(id, actor, c.taskId(), c.assignee(), now.plusSeconds(60));
                        return new Run("WAITING_APPROVAL", "No assignment executed", a);
                    }
                    default -> { return new Run("REJECTED", "Unknown tool", null); }
                }
            } catch (SecurityException | IllegalStateException e) {
                return new Run("REJECTED", "Tool denied", null);
            }
        }
        return new Run("LIMIT", "Run incomplete", null);
    }
    // Scripted model substitute; demonstrates observed state affecting next decision.
    static final Model ASSIGN = observations -> observations.isEmpty()
        ? new Decision(new Call("getTask", 42, 0), null)
        : new Decision(new Call("proposeAssignment", 42, 7), null);

    public static void main(String[] args) {
        var actor = new Actor("alice", "org-a", true);
        var retriever = new Retriever(List.of(
            new Passage("P1", "org-a", "Task assignment requires approval."),
            new Passage("P2", "org-b", "Task assignment confidential.")));
        System.out.println(retriever.evidence(actor, "task assignment"));
        var service = new Service(new Task(42, "org-a", 1, 0));
        Instant now = Instant.now();
        var result = run(ASSIGN, service, actor, "run-1", 3, now);
        System.out.println(result.status() + ": " + result.message());
        // Simulated separate authenticated human approval.
        System.out.println(service.approve(actor, result.approval(), now));
    }
}

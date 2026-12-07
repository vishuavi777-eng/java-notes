import java.util.*;
import java.util.concurrent.*;
import com.vishwambhar.microservices.task_service.application.*;
import com.vishwambhar.microservices.task_service.application.Models.*;
import com.vishwambhar.microservices.task_service.adapter.InMemoryTaskStore;

public class SolidChecks {
    private static final List<AllocationPolicy> POLICIES =
        List.of(new Policies.LeastLoaded(), new Policies.HighestSkill());
    private static int count;

    static void check(boolean result) {
        if (!result) throw new AssertionError("Check failed");
        count++;
    }

    static void expect(Class<? extends RuntimeException> type, Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Expected " + type.getSimpleName());
        } catch (RuntimeException error) {
            check(type.isInstance(error));
        }
    }

    static InMemoryTaskStore store() {
        return new InMemoryTaskStore(
            List.of(new Task(101, "A", Status.OPEN, null),
                    new Task(102, "B", Status.OPEN, null),
                    new Task(103, "C", Status.OPEN, null),
                    new Task(104, "D", Status.OPEN, null)),
            List.of(new Employee(1, true, 1, 0, 4),
                    new Employee(2, true, 2, 0, 9),
                    new Employee(3, false, 5, 0, 10)));
    }

    static AllocationPolicy policy(String name, long id) {
        return new AllocationPolicy() {
            public String id() { return name; }
            public long choose(List<Employee> candidates) { return id; }
        };
    }

    public static void main(String[] args) throws Exception {
        List<Employee> candidates = List.of(new Employee(7, true, 5, 1, 8),
            new Employee(4, true, 5, 1, 8), new Employee(9, true, 5, 2, 10));
        for (AllocationPolicy policy : POLICIES) {
            long selected = policy.choose(candidates);
            check(candidates.stream().anyMatch(e -> e.id() == selected));
            check(policy.choose(List.of(candidates.get(0))) == 7);
        }
        check(POLICIES.get(0).choose(candidates) == 4);
        check(POLICIES.get(1).choose(candidates) == 9);
        check(POLICIES.get(1).choose(candidates.subList(0, 2)) == 4);

        InMemoryTaskStore store = store();
        AssignmentService service = new AssignmentService(store, POLICIES);
        TaskReader reader = store;
        check(reader.find(101).orElseThrow().status() == Status.OPEN);
        check(reader.find(999).isEmpty());
        expect(IllegalArgumentException.class, () -> service.assign(101, "unknown"));
        expect(IllegalArgumentException.class, () -> service.assign(0, "least-loaded"));
        expect(IllegalArgumentException.class, () -> service.assign(101, null));
        expect(NotFound.class, () -> service.assign(999, "least-loaded"));
        check(service.assign(101, "least-loaded").employeeId() == 1);
        expect(Conflict.class, () -> service.assign(101, "least-loaded"));
        check(service.assign(102, "highest-skill").employeeId() == 2);
        check(service.assign(103, "highest-skill").employeeId() == 2);
        expect(Conflict.class, () -> service.assign(104, "highest-skill"));
        check(reader.find(104).orElseThrow().status() == Status.OPEN);

        expect(IllegalArgumentException.class,
            () -> new AssignmentService(store, List.of(POLICIES.get(0), POLICIES.get(0))));
        InMemoryTaskStore fresh = store();
        AssignmentService broken = new AssignmentService(fresh, List.of(policy("broken", 3)));
        expect(IllegalStateException.class, () -> broken.assign(101, "broken"));
        check(fresh.find(101).orElseThrow().status() == Status.OPEN);
        check(new AssignmentService(fresh, POLICIES).assign(101, "least-loaded").employeeId() == 1);

        // Replace infrastructure with a focused fake. No Spring or maps required here.
        AssignmentStore fake = (taskId, selected) -> {
            if (!selected.id().equals("least-loaded")) throw new AssertionError("Wrong policy");
            return new Task(taskId, "Fake result", Status.ASSIGNED, 7L);
        };
        check(new AssignmentService(fake, POLICIES).assign(15, "least-loaded").employeeId() == 7);

        // A third policy is accepted without changing AssignmentService.
        check(new AssignmentService(store(), List.of(policy("custom", 2)))
            .assign(101, "custom").employeeId() == 2);

        // Competing tasks share one employee slot, not just one task lock.
        InMemoryTaskStore oneSlot = new InMemoryTaskStore(
            List.of(new Task(1, "A", Status.OPEN, null), new Task(2, "B", Status.OPEN, null)),
            List.of(new Employee(1, true, 1, 0, 1)));
        AssignmentService racing = new AssignmentService(oneSlot, POLICIES);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Callable<Boolean> first = () -> race(racing, start, 1);
            Callable<Boolean> second = () -> race(racing, start, 2);
            Future<Boolean> a = pool.submit(first);
            Future<Boolean> b = pool.submit(second);
            start.countDown();
            check(a.get(5, TimeUnit.SECONDS) ^ b.get(5, TimeUnit.SECONDS));
            check(oneSlot.find(1).orElseThrow().status() != oneSlot.find(2).orElseThrow().status());
        } finally {
            pool.shutdownNow();
        }
        System.out.println("SOLID checks passed: " + count);
    }

    static boolean race(AssignmentService service, CountDownLatch start, long id) throws Exception {
        start.await();
        try {
            service.assign(id, "least-loaded");
            return true;
        } catch (Conflict conflict) {
            return false;
        }
    }
}

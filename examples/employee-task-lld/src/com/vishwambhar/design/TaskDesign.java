package com.vishwambhar.design;

import java.util.*;
import java.util.function.LongSupplier;

// Plain Java 17 design model; process-local atomicity, no crash durability.
public final class TaskDesign {
    private TaskDesign() {}
    public enum Status { OPEN, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED }
    public record Task(long id, String title, Status status, Long employeeId, long version) {
        public Task {
            if (id <= 0 || title == null || title.isBlank() || status == null || version < 0)
                throw new IllegalArgumentException("Invalid task");
            if ((status == Status.ASSIGNED || status == Status.IN_PROGRESS || status == Status.COMPLETED)
                && employeeId == null) throw new IllegalArgumentException("Employee required");
            if (status == Status.OPEN && employeeId != null) throw new IllegalArgumentException("Open task assigned");
        }
        public static Task open(long id, String title) { return new Task(id,title,Status.OPEN,null,0); }
        Task assign(long employee) {
            if (status != Status.OPEN) throw new Conflict("Task is not open");
            return new Task(id,title,Status.ASSIGNED,employee,version+1);
        }
        Task transition(Status target) {
            boolean allowed = switch(status) {
                case OPEN -> target == Status.CANCELLED;
                case ASSIGNED -> target == Status.IN_PROGRESS || target == Status.CANCELLED;
                case IN_PROGRESS -> target == Status.COMPLETED || target == Status.CANCELLED;
                case COMPLETED,CANCELLED -> false;
            };
            if (!allowed) throw new Conflict("Illegal transition");
            return new Task(id,title,target,employeeId,version+1);
        }
    }
    public record Employee(long id, boolean active, int capacity, int openTasks, int skill) {
        public Employee {
            if(id <= 0 || capacity < 0 || openTasks < 0 || openTasks > capacity || skill < 0)
                throw new IllegalArgumentException("Invalid employee");
        }
        boolean eligible() { return active && openTasks < capacity; }
        Employee reserve() {
            if (!eligible()) throw new Conflict("No capacity");
            return new Employee(id,active,capacity,openTasks+1,skill);
        }
        Employee release() {
            if (openTasks == 0) throw new Conflict("No reservation");
            return new Employee(id,active,capacity,openTasks-1,skill);
        }
    }
    public interface AllocationPolicy { Employee choose(List<Employee> eligible); }
    public static final class LeastLoaded implements AllocationPolicy {
        public Employee choose(List<Employee> eligible) {
            return eligible.stream().min(Comparator.comparingInt(Employee::openTasks)
                .thenComparingLong(Employee::id)).orElseThrow(() -> new Conflict("No eligible employee"));
        }
    }
    public static final class HighestSkill implements AllocationPolicy {
        public Employee choose(List<Employee> eligible) {
            return eligible.stream().min(Comparator.comparingInt(Employee::skill).reversed()
                .thenComparingLong(Employee::id)).orElseThrow(() -> new Conflict("No eligible employee"));
        }
    }
    public record OperationKey(String caller, String id) {
        public OperationKey {
            if(caller==null || caller.isBlank() || id==null || id.isBlank())
                throw new IllegalArgumentException("Invalid operation key");
        }
    }
    record Fingerprint(String action,long taskId,long expectedVersion,String choice) {}
    record Replay(Fingerprint fingerprint,Task result) {}
    public record OutboxEvent(UUID eventId,long taskId,Status status,Long employeeId,long version) {}
    public static final class Conflict extends RuntimeException { Conflict(String message){super(message);} }
    public static final class NotFound extends RuntimeException { NotFound(String message){super(message);} }

    public interface TaskReader { Optional<Task> find(long id); }
    public interface AssignmentRepository extends TaskReader {
        Task assign(OperationKey key,long taskId,long expectedVersion,String policyId,AllocationPolicy policy);
        Task transition(OperationKey key,long taskId,long expectedVersion,Status target);
    }
    public static final class AssignmentService {
        private final AssignmentRepository tasks;
        private final Map<String,AllocationPolicy> policies;
        public AssignmentService(AssignmentRepository tasks,Map<String,AllocationPolicy> policies) {
            this.tasks=Objects.requireNonNull(tasks); this.policies=Map.copyOf(policies);
        }
        public Task assign(OperationKey key,long task,long expected,String policy) {
            AllocationPolicy selected=policies.get(policy);
            if(selected==null) throw new IllegalArgumentException("Unknown policy");
            return tasks.assign(key,task,expected,policy,selected);
        }
        public Task transition(OperationKey key,long task,long expected,Status target) {
            return tasks.transition(key,task,expected,Objects.requireNonNull(target));
        }
    }

    public static final class MemoryRepository implements AssignmentRepository {
        private final Map<Long,Task> tasks=new HashMap<>();
        private final Map<Long,Employee> employees=new HashMap<>();
        private final Map<OperationKey,Replay> replays=new HashMap<>();
        private final List<OutboxEvent> outbox=new ArrayList<>();

        public synchronized void addTask(Task task) {
            if(task.status()!=Status.OPEN || task.version()!=0)
                throw new IllegalArgumentException("Seed only new open tasks");
            if(tasks.putIfAbsent(task.id(),task)!=null) throw new Conflict("Duplicate task");
        }
        public synchronized void addEmployee(Employee employee) {
            if(employees.putIfAbsent(employee.id(),employee)!=null) throw new Conflict("Duplicate employee");
        }
        @Override public synchronized Optional<Task> find(long id) { return Optional.ofNullable(tasks.get(id)); }
        public synchronized Employee employee(long id) { return employees.get(id); }
        public synchronized List<OutboxEvent> events() { return List.copyOf(outbox); }
        private Task current(long id,long expected) {
            Task task=tasks.get(id);
            if(task==null) throw new NotFound("Task missing");
            if(task.version()!=expected) throw new Conflict("Version mismatch");
            return task;
        }
        private Task replay(OperationKey key,Fingerprint fingerprint) {
            Objects.requireNonNull(key);
            Replay old=replays.get(key);
            if(old==null) return null;
            if(!old.fingerprint().equals(fingerprint)) throw new Conflict("Idempotency key reused");
            return old.result();
        }
        private Task commit(OperationKey key,Fingerprint fingerprint,Task updated,Employee changed) {
            // All validations and pure calculations occurred before the mutation.
            OutboxEvent event=new OutboxEvent(UUID.randomUUID(),updated.id(),updated.status(),
                updated.employeeId(),updated.version());
            if(changed!=null) employees.put(changed.id(),changed);
            tasks.put(updated.id(),updated);
            outbox.add(event);
            replays.put(key,new Replay(fingerprint,updated));
            return updated;
        }
        @Override public synchronized Task assign(OperationKey key,long taskId,long expected,
                                                  String policyId,AllocationPolicy policy) {
            Fingerprint fingerprint=new Fingerprint("assign",taskId,expected,policyId);
            Task old=replay(key,fingerprint);
            if(old!=null) return old;
            Task task=current(taskId,expected);
            if(task.status()!=Status.OPEN) throw new Conflict("Task is not open");
            List<Employee> eligible=employees.values().stream().filter(Employee::eligible).toList();
            if(eligible.isEmpty()) throw new Conflict("No eligible employee");
            Employee selected=policy.choose(eligible);
            // Revalidate policy contract; never trust an arbitrary returned object.
            if(selected==null || !eligible.contains(selected)) throw new Conflict("Policy returned invalid candidate");
            Employee reserved=employees.get(selected.id()).reserve();
            return commit(key,fingerprint,task.assign(selected.id()),reserved);
        }
        @Override public synchronized Task transition(OperationKey key,long taskId,long expected,Status target) {
            Objects.requireNonNull(target);
            Fingerprint fingerprint=new Fingerprint("transition",taskId,expected,target.name());
            Task old=replay(key,fingerprint);
            if(old!=null) return old;
            Task task=current(taskId,expected);
            Task updated=task.transition(target);
            Employee changed=null;
            if((target==Status.COMPLETED || target==Status.CANCELLED) && task.employeeId()!=null)
                changed=employees.get(task.employeeId()).release();
            return commit(key,fingerprint,updated,changed);
        }
    }

    // Token-bucket LLD: independent process-local bucket; injected monotonic clock.
    public static final class TokenBucket {
        private final double capacity,rate;
        private final LongSupplier nanoClock;
        private double tokens;
        private long last;
        public TokenBucket(int capacity,double tokensPerSecond,LongSupplier nanoClock) {
            if(capacity<=0 || !Double.isFinite(tokensPerSecond) || tokensPerSecond<=0)
                throw new IllegalArgumentException("Invalid bucket");
            this.capacity=capacity; this.rate=tokensPerSecond; this.nanoClock=Objects.requireNonNull(nanoClock);
            tokens=capacity; last=nanoClock.getAsLong();
        }
        public synchronized boolean allow() {
            long now=nanoClock.getAsLong();
            long elapsed=now-last; // nanoTime subtraction valid for ordinary intervals
            if(elapsed>0) { tokens=Math.min(capacity,tokens+elapsed/1e9*rate); last=now; }
            if(tokens<1.0) return false;
            tokens-=1.0; return true;
        }
    }
}

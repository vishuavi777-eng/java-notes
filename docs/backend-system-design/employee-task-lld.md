# Employee Task — low-level design and atomic assignment

This extends [Employee Task HLD](employee-task-system-design.md) with a plain Java 17 lab at `examples/employee-task-lld`.

![Assignment LLD dependencies](../assets/diagrams/lld-task-dependencies.svg)

## Domain model and invariants

| Type | Responsibility |
| --- | --- |
| Task | Identity, title, assigned employee, status, optimistic version; legal transitions |
| Employee | Active flag, capacity, current open work and skill |
| AllocationPolicy | Select one eligible employee; least-loaded or highest-skill strategy |
| TaskReader / AssignmentRepository | Narrow read port and atomic mutation port |
| AssignmentService | Select policy and delegate to repository; no infrastructure detail |
| OutboxEvent | Immutable event in the same atomic unit as mutation |
| OperationKey / fingerprint | Caller-scoped idempotent mutation result |

![Task lifecycle states](../assets/diagrams/lld-task-state.svg)

OPEN → ASSIGNED → IN_PROGRESS → COMPLETED. OPEN/ASSIGNED/IN_PROGRESS may cancel; completed/cancelled are terminal. Assignment consumes exactly one capacity unit; completion/cancellation releases it at most once. A manager cannot assign a task already assigned. Retried operation ID with same fingerprint returns original result even after version changes; same key with a different payload conflicts.

## Atomicity

Two threads can both read the same employee with one free slot. Simply using Strategy or synchronized on task object is insufficient: competing tasks share employee capacity. The lab repository serializes mutations under one monitor, validates task version and employee capacity, updates both records, records event and idempotency result. Policy code under lock is pure local computation, no network.

For MySQL, use a consistent lock ordering or conditional updates in one DB transaction (with rollback if any write fails). Example capacity reservation:

~~~sql
UPDATE employees
SET open_tasks = open_tasks + 1
WHERE id = ? AND active = true AND open_tasks < capacity;
~~~

Check affected row count; update task only when status OPEN and version matches, insert outbox/idempotency result in the same transaction. Use unique keys for operation and event, enforce ownership and authorization, and retry deadlock/conflict only according to safe business semantics. If Employee and Task are independently owned services, use explicit reservation/confirmation/compensation instead of pretending the local transaction crosses services.

## Design choices

Strategy handles variable ranking; State idea expressed as a small enum transition table (no needless subclasses). ISP separates read and mutation capabilities; DIP keeps service independent of storage; SRP separates domain, service and repository; LSP contract requires policies return a permitted candidate; OCP allows alternate policy without workflow modification.

The lab includes 18 executable design checks and 13 additional executable priority-pattern checks. The lab is in-memory, single process; atomicity means its synchronized critical section, not crash durability. It has no network, auth subsystem or DB/broker. The HLD and prior JPA/messaging labs explain real persistence/outbox integration.

**Interview answer:** Task lifecycle and employee capacity are domain invariants. I atomically validate version and reserve capacity, record the assignment and outbox, and make repeated operation keys safe. Ranking strategy is separate from correctness.

[Run the Java lab](https://github.com/vishuavi777-eng/java-notes/tree/docs/technical-refactoring/examples/employee-task-lld).

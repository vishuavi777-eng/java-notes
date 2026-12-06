# Low-level design method

Start from use cases and invariants, not a class diagram full of patterns. Domain entities have identity and lifecycle; value objects capture validated values; application services coordinate use cases; ports express required capabilities; adapters implement DB/HTTP/broker details.

| Relationship | Meaning | Example |
| --- | --- | --- |
| Association | Knows/uses another object | Task references employee ID |
| Aggregation | Group contains independently existing elements | Report groups task summaries |
| Composition | Whole owns part lifecycle | Assignment owns immutable history entry data |
| Inheritance / realization | Is-a contract / implements interface | LeastLoadedPolicy implements AllocationPolicy |
| Dependency | Uses temporarily or via injected abstraction | AssignmentService uses TaskRepository |

A class diagram shows structure and dependencies; a sequence diagram shows calls and transaction boundaries; state diagram shows valid lifecycle transitions. Draw only what clarifies the design.

## LLD checklist

1. Model entity and value types, status enum and transitions; enforce invariants in methods.
2. Identify variation (allocation rules): Strategy, not giant conditionals when actual policies vary.
3. Keep orchestration separate from persistence and notification; constructor-injected business ports.
4. Design error semantics (not found, invalid transition, conflict, dependency outage).
5. Define thread safety, atomicity and idempotency; an in-memory lock only protects its own process.
6. Specify tests: normal, boundary, invalid, concurrent, duplicate and rollback.

Repository is a domain-oriented persistence abstraction (not a GoF pattern); DAO is data-access focused. Service layer is an application boundary. Dependency injection can wire either; domain logic need not depend on Spring. Use records/value objects for immutable snapshots, copy collections and avoid exposing mutable internals.

**Interview answer:** I identify responsibilities, invariants and stable contracts, apply patterns where useful, then enforce lifecycle and concurrency at the correct atomic boundary. I show tests, not just UML.

[Employee task LLD](employee-task-lld.md) · [Parking lot LLD](parking-lot-lld.md).

# HLD vs LLD — interview workflow

High-level design (HLD) describes system boundaries, major components, data stores, communications, scalability, availability and security. Low-level design (LLD) describes classes/modules, interfaces, object responsibilities, invariants, algorithms, state transitions and concrete persistence/transaction contracts.

| Question | HLD | LLD |
| --- | --- | --- |
| What is being designed? | Components/service ownership and traffic flow | Domain types, interfaces and code |
| Data | Stores, schema boundaries, partitioning | Fields, keys, relationships, invariants |
| Failure | Dependency outages, redundancy, availability | Exceptions, rollback, concurrency, retries |
| Example | Task API, MySQL, queue, worker | Task state, AllocationPolicy, TaskRepository, AssignmentService |

## How to answer an interview design

1. Clarify functional requirements, users, constraints and non-functional targets. State assumptions rather than inventing production data.
2. Estimate traffic/storage/bottlenecks; start with a simple architecture.
3. Design APIs, data ownership, primary queries and component communication; draw the main path.
4. Explain concurrency, consistency, failures, idempotency, security, scaling and monitoring.
5. For LLD, identify domain entities and invariants, map responsibilities to interfaces, specify state transitions and transaction boundaries, then demonstrate code and tests.

A diagram is not enough: explain why each component exists and what happens when it fails. HLD is not necessarily microservices; LLD is not necessarily 23 patterns. Prefer a modular monolith until independent deployment/scaling or ownership justifies extra complexity.

See [requirements and estimates](requirements-capacity.md), [LLD method](lld-method.md), [Employee Task HLD](employee-task-system-design.md), and [Employee Task LLD](employee-task-lld.md).

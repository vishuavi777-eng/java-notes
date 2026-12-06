# Service boundaries and data ownership

A monolith deploys one application; a modular monolith has explicit internal boundaries. A microservice is independently deployable and owns a cohesive business capability. More processes do not automatically mean better boundaries.

| Choice | Benefits | Costs |
| --- | --- | --- |
| Modular monolith | Local calls, simple transactions and deployment | Coordinated releases, shared runtime |
| Microservices | Independent deployment, scaling and ownership | Network failures, consistency, observability, operating cost |

Start with a modular monolith until independent scaling, ownership or release cadence justifies separation. Avoid splitting every entity into a service.

## Employee/Task example

Employee Service owns employee identity, status, department assignment and eligibility. Task Service owns task state, assignment history and the employee ID reference. A Department module can remain in Employee Service until its lifecycle requires independence. Each service owns its writes; separate schemas or databases with independent credentials enforce that boundary. No cross-service foreign key or direct writes into another service's tables.

![Employee and Task service boundaries](../assets/diagrams/microservices-boundaries.svg)

Task creation validates an employee through its public contract. A successful eligibility check is a point-in-time observation, not a guarantee that the employee stays active. If a later deactivation invalidates assignments, consume a domain event and apply the agreed business rule (unassign, flag for review, or retain history). Stronger guarantees require an explicit reservation protocol or different boundaries.

Keep employee IDs stable; represent deactivation as a status transition when history matters rather than deleting referenced identities blindly. Return a validation error for invalid input, distinguish missing resources from inactive employees, and enforce permissions at the service boundary.

**Interview answer:** I split by business capability, not table. Each service owns its writes and releases independently. I accept network and consistency costs only when the operational benefit warrants them.

**Check yourself:** Can Task Service safely join Employee Service's database in production? Why not? See [distributed consistency](distributed-consistency.md).

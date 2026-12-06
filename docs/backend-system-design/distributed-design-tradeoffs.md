# Distributed design trade-offs: consistency, availability and reliability

CAP describes the choice during a network partition: a distributed system cannot simultaneously guarantee linearizable consistency and availability (every non-failing node answers each request successfully) in that partition model. It does not mean simply choosing any two labels for all normal operations. A database transaction's ACID consistency (invariants) is distinct from CAP consistency.

| Choice | Example |
| --- | --- |
| Strong consistency / authoritative conditional write | Prevent assigning last employee capacity twice |
| Eventual consistency | Dashboard aggregates and notifications catch up |
| Read-your-writes | User should see an assignment just committed; read primary or use a suitable session guarantee |
| Availability with stale data | Explicitly permitted department label cache; never stale authorization by default |

Avoid dual database/broker writes; use transactional outbox and idempotent consumers. A replica may lag, failover can lose recent acknowledged writes depending on replication mode, and a cache can return old data. Use explicit consistency contracts per operation.

## Reliability design

Use timeouts and end-to-end budgets, bounded retries (idempotent operations only), circuit breakers, bulkheads, backpressure/quotas, health checks and monitoring. Protect the source from a cache outage. A load balancer is not a database consistency mechanism.

RPO/RTO, backups, restore tests and failover drills matter more than architecture diagrams. Avoid single points of failure when the SLO requires redundancy; test failure of an instance, dependency and whole zone according to environment.

**Interview answer:** I choose guarantees per operation. Critical assignment is a transactional conditional write; reporting can be eventual. I state the trade-off under partition, and design retries, idempotency and recovery explicitly.

See [microservices](../microservices/index.md), [Redis](../redis-caching/index.md), [messaging](../messaging/delivery-guarantees.md).

Reference: [Gilbert and Lynch, Brewer's conjecture and the feasibility of consistent, available, partition-tolerant web services](https://cs.nyu.edu/~apanda/classes/sp25/papers/gilbert02brewers.pdf).

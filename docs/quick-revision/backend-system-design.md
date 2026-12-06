# Backend System Design Quick Revision

## Answer Flow

```text
Requirements -> APIs -> Database -> Main flow -> Scaling -> Failure handling -> Monitoring
```

## Core Concepts

- Client-server architecture.
- Monolith vs microservices.
- Scalability.
- Load balancing.
- Caching.
- Database scaling.
- Async processing and queues.
- Rate limiting.
- Logging and monitoring.

## Practical Rules

- Start simple.
- Do not jump to microservices.
- Add cache only when needed.
- Use queues for slow background work.
- Add indexes before complex database scaling.
- Use logs, metrics, and health checks.

## Employee Task System

- Users: admin, manager, employee.
- Modules: employee, task, call allocation, notification, report.
- Database: employees, tasks, calls, task history, notifications.
- Queue: notification sending.
- Cache: dashboard summary if needed.
- Scale: load balancer + multiple Spring Boot instances.


See the dedicated [Microservices and Resilience4j lessons](../microservices/index.md) and [study tracker](../study-tracker/microservices-progress.md).

See [Redis and Caching](../redis-caching/index.md) and its [study tracker](../study-tracker/redis-caching-progress.md).

See [RabbitMQ and Kafka](../messaging/index.md) and its [study tracker](../study-tracker/messaging-progress.md).

## HLD and LLD review

| HLD | LLD |
| --- | --- |
| Requirements, scale, API, data, components, SLO and failures | Domain model, interfaces, state, algorithm, transaction, tests |
| Scale stateless services; source consistency, replicas, queues and cache | Versioned updates, idempotency, locks and explicit invariants |
| Capacity estimates: average and peak QPS, storage, backlog | Strategy, repository ports, state transitions, concurrency tests |

CAP: partition-time trade-off, not blindly choose any two. RPO is data-loss tolerance; RTO is recovery time. Read replicas can lag; cache and broker success are not business commit. Start simple, justify scale with evidence.

[HLD vs LLD](../backend-system-design/hld-vs-lld.md) · [Employee Task LLD](../backend-system-design/employee-task-lld.md) · [URL Shortener](../backend-system-design/url-shortener-design.md) · [Parking lot](../backend-system-design/parking-lot-lld.md) · [Token bucket](../backend-system-design/rate-limiter-lld.md).

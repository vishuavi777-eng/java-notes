# Microservices and Resilience4j Quick Revision

| Question | Spoken answer |
| --- | --- |
| When microservices? | Independent deployment, scale and ownership justify network and operational costs. Start modular. |
| Service discovery vs gateway? | Discovery finds instances; load balancing chooses one; gateway routes external traffic. |
| REST vs events? | REST for immediate decisions; events for decoupled workflows with duplicate handling. |
| Distributed transaction? | Local ACID, transactional outbox, idempotent consumers, saga compensation. |
| Timeout vs breaker? | Timeout bounds waiting; breaker rejects calls after observed failure/slow thresholds. |
| Retry? | Bounded transient retries, deadline, backoff + jitter, idempotency for writes. |
| Bulkhead vs rate limiter? | Concurrency vs admission over time. |
| OPEN vs HALF_OPEN? | Reject until wait elapses, then allow limited probes. |
| Minimum calls vs window? | Minimum amount of data before deciding; window is recent sample, not concurrency. |
| CircuitBreaker outside Retry? | One logical result measured after all attempts. |
| TimeLimiter? | Bounds async waiting; underlying work may continue. |
| Config Server? | Versioned environment configuration; secure secrets and controlled refresh. |
| Observability? | Logs, metrics and traces; measure latency, errors, saturation and retries. |

**Employee/Task answer:** Task Service owns tasks; Employee Service owns eligibility. If Employee is unavailable, return honest 503, do not invent eligibility or save an invalid assignment. Replay successful idempotency keys without calling Employee again. Use bounded Feign timeouts and one selective retry, circuit breaker, bulkhead and rate limiter.

[Detailed lessons](../microservices/index.md) · [Lab](../microservices/employee-task-lab.md) · [Tracker](../study-tracker/microservices-progress.md)

See [RabbitMQ and Kafka](../messaging/index.md) and its [study tracker](../study-tracker/messaging-progress.md).

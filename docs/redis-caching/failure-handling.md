# Redis failure handling and bounded fallback

A cache miss means Redis answered that the key was absent. A cache failure means the application could not determine the answer. Treat those as separate metrics and failure paths.

| Failure | Optional read cache policy |
| --- | --- |
| GET returns nil | Normal source load |
| GET connection failure/timeout | Fail open to source under concurrency and deadline budget |
| PUT fails after successful source read | Return authoritative result where safe; log/count failed fill |
| EVICT fails after source commit | Source write may already be durable; record failure, retry invalidation reliably; stale copy may be visible |
| Serialization, ACL, configuration error | Surface/alert; do not silently treat every bug as a miss |
| Database/source fails | Return honest error; never convert outage into confirmed not-found |

Spring's default SimpleCacheErrorHandler propagates the exception. A custom CacheErrorHandler can selectively suppress availability-related GET/PUT errors but should distinguish eviction and clear errors. A failed cache deletion must not be reported as a rolled-back source transaction. See implementation in [lab](employee-cache-lab.md).

Use short cache connect/read timeouts, bounded database concurrency, connection-pool limits, circuit breaker for repeated cache failures where appropriate, and an end-to-end deadline. Think about which component owns retries; retries across cache, HTTP, database and gateway multiply load. If the source is saturated, return 503 rather than queue unbounded work. For authentication, rate limiting or locking state, fail-open may be incorrect; set per-workload policy.

After Redis recovery, old entries can survive a partial outage. Monitor failed invalidations, reconcile durable outbox entries, and use a TTL that matches business freshness tolerance. Stale-if-error is valid only with known age and an explicit business rule; do not silently serve old authorization or critical data.

**Interview answer:** For disposable data, Redis can fail open, but only with bounded DB fallback. I count cache errors separately, keep invalidation failures visible and use durable recovery if stale data matters.

Reference: [Spring cache error handling](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/cache/interceptor/SimpleCacheErrorHandler.html), [Resilience policies](../microservices/policy-composition.md).

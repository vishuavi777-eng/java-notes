# Timeouts, deadlines and TimeLimiter

A timeout limits waiting on a particular operation; an end-to-end deadline limits the total request budget. A circuit breaker is not a timeout.

For a Task API with an illustrative 800 ms budget, reserve 150 ms for local work and response; limit an Employee call to 250 ms per attempt, permit at most two attempts and 50 ms backoff. This leaves a margin of 100 ms, but connect/read timeouts alone are not a hard total deadline: DNS, pool acquisition, body streaming and scheduling can consume more time.

| Timeout | Purpose |
| --- | --- |
| Connection | Limit establishing a connection |
| Read/response | Bound waiting for data/response according to HTTP client semantics |
| Pool acquisition | Bound waiting for connection or worker |
| Deadline | Bound total work including retry and backoff |

```yaml
spring:
  cloud:
    openfeign:
      client:
        config:
          employee-service:
            connectTimeout: 100
            readTimeout: 250
```

Propagate remaining budget across service calls. Before retrying check whether sufficient time remains; do not let independent per-hop budgets exceed the caller's SLA.

## Resilience4j TimeLimiter

TimeLimiter wraps asynchronous work (a Future or CompletionStage); it completes the waiting result with a timeout when the configured duration expires. For Future-based usage, cancellation can request interruption; for CompletionStage and blocking I/O it does not guarantee the underlying work stops. A remote server may still commit a write.

```java
TimeLimiter limiter = TimeLimiter.of(Duration.ofMillis(300));
CompletionStage<Eligibility> result = limiter.executeCompletionStage(
    scheduler, () -> CompletableFuture.supplyAsync(call, boundedExecutor));
```

Here scheduler and boundedExecutor are application-owned executors that should be shut down at application lifecycle end. Keep the HTTP client timeouts even when using TimeLimiter. Do not casually wrap blocking Feign calls in the common pool or assume a servlet thread disappears.

**Interview answer:** I set connect/read/pool timeouts, limit total deadlines, and retry only within budget. TimeLimiter controls asynchronous waiting; cancellation is not guaranteed to stop the actual remote work.

Reference: [Resilience4j TimeLimiter](https://resilience4j.readme.io/docs/timeout).

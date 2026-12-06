# Retry and backoff

Retry repeats a potentially transient failure. It is not a solution for invalid credentials, invalid data or a permanent dependency error.

```java
RetryConfig config = RetryConfig.custom()
    .maxAttempts(2)
    .waitDuration(Duration.ofMillis(50))
    .retryOnException(e -> e instanceof TemporaryDependencyException)
    .build();
```

maxAttempts includes the initial attempt. One retry means two total attempts. A 503 then success incurs two remote calls but may be one successful logical request.

| Outcome | Typical action |
| --- | --- |
| 502/503/504 or selected transient network error | Retry safe operation within deadline |
| 429 | Respect Retry-After if available and within budget; do not retry blindly |
| Invalid input, 401/403, business 404 | No retry |
| Breaker open, bulkhead full, local quota denied | Normally fail fast; do not retry locally |
| Write response lost | Retry only with a stable deduplication contract |

Exponential backoff increases delays; jitter spreads retry timing to avoid synchronized storms. Cap the delay and total attempts. Do not stack retries in gateway, Feign, service and database: three layers of three total attempts can produce up to 27 downstream attempts. Select one responsible layer and a retry budget.

Avoid sleeping inside a database transaction or retaining a connection while retrying a network request. A fallback outside the retry policy executes after exhaustion, not after every failed attempt. Log retry counts separately from logical request outcomes.

**Interview answer:** I retry selected transient failures, only when operations are safe and the deadline permits, with bounded attempts and jittered backoff. I avoid retries on rejections and prevent multiplication across layers.

Reference: [Resilience4j Retry](https://resilience4j.readme.io/docs/retry).

# Rate limiter: bound admission

A rate limiter limits how many operations may be admitted over a period. A bulkhead limits work in flight, so the two can be combined.

```java
RateLimiterConfig config = RateLimiterConfig.custom()
    .limitForPeriod(20)
    .limitRefreshPeriod(Duration.ofSeconds(1))
    .timeoutDuration(Duration.ZERO)
    .build();
```

This configuration gives a named limiter 20 permissions per refresh period and fails without waiting when no permission is available. It is not a guarantee of evenly spaced calls; requests near refresh boundaries can burst. Rejected calls throw RequestNotPermitted.

An in-process limiter is local to each application instance. Five identical replicas with 20 permissions per second can admit up to about 100 per second across refresh periods, not a shared 20. For a global customer quota, use a distributed limiter at the gateway backed by a shared store, defining atomic updates and behavior if that store fails.

Use 429 with meaningful retry guidance for caller quota violations; internal dependency admission failures can instead be mapped to 503. Avoid unbounded queues or high-cardinality limiter names (one per arbitrary ID). Choose policy placement depending on whether the quota counts logical operations or individual dependency attempts.

**Interview answer:** Rate limiting protects throughput; bulkheads protect concurrency. Local Resilience4j limits are per instance, whereas global quotas need shared coordination.

Reference: [Resilience4j RateLimiter](https://resilience4j.readme.io/docs/ratelimiter).

# Circuit breaker

A circuit breaker prevents repeated calls to an unhealthy dependency. It records outcomes over a sliding window and rejects new calls when a configured threshold is reached.

![Closed, open and half-open](../assets/diagrams/resilience4j-states.svg)

| State | Behavior |
| --- | --- |
| CLOSED | Permit calls and measure outcomes |
| OPEN | Reject new calls with CallNotPermittedException |
| HALF_OPEN | Permit limited probe calls; close on recovery or reopen on failure |

An OPEN breaker waits for its configured open period. By default a later call triggers the transition to HALF_OPEN; automatic transition is configurable. Existing in-flight calls are not canceled by opening the breaker.

## Configuration and worked example

```java
CircuitBreakerConfig config = CircuitBreakerConfig.custom()
    .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
    .slidingWindowSize(4)
    .minimumNumberOfCalls(4)
    .failureRateThreshold(50)
    .slowCallRateThreshold(75)
    .slowCallDurationThreshold(Duration.ofMillis(300))
    .waitDurationInOpenState(Duration.ofSeconds(5))
    .permittedNumberOfCallsInHalfOpenState(2)
    .ignoreExceptions(BusinessRejected.class)
    .build();
```

Four completed logical calls: success, failure, success, failure. Failure rate is 2/4 = 50%, so the breaker opens (threshold is inclusive). The minimum call count prevents decisions from too little data. Slow successful calls also count toward the slow-call rate. Count-based windows use recent call outcomes; time-based windows aggregate outcomes in recent time buckets. The window is not a concurrency limit.

Classify expected business errors separately; ignoring an exception excludes it from both success and failure counts. Retry placement determines whether the breaker sees individual attempts or the final logical outcome. See [policy composition](policy-composition.md).

Breakers are normally in-process per named dependency/operation and application instance. Separate unrelated operations so one failing endpoint does not open every route; avoid names derived from user IDs. Special states include METRICS_ONLY, DISABLED and FORCED_OPEN. A fallback must preserve correctness, e.g. explicitly stale read or an honest 503, never fake successful task creation.

**Interview answer:** The breaker stops sending new requests when recent failures or slow calls reach threshold; limited half-open probes test recovery. It protects downstream and callers but doesn't limit concurrency or call duration.

Reference: [Resilience4j circuit breaker](https://resilience4j.readme.io/docs/circuitbreaker).

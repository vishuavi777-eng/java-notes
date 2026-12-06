# Resilience policy composition

Order changes semantics. The Employee/Task lab makes the order explicit using core decorators.

![Resilience policy execution](../assets/diagrams/resilience4j-execution-order.svg)

```java
Supplier<Eligibility> call = () -> client.eligibility(employeeId);
Supplier<Eligibility> retried = Retry.decorateSupplier(retry, call);
Supplier<Eligibility> measured = CircuitBreaker.decorateSupplier(breaker, retried);
Supplier<Eligibility> isolated = Bulkhead.decorateSupplier(bulkhead, measured);
Supplier<Eligibility> limited = RateLimiter.decorateSupplier(rateLimiter, isolated);
return limited.get();
```

Outer to inner: RateLimiter → Bulkhead → CircuitBreaker → Retry → HTTP client. Rate and bulkhead count a logical call; the breaker records the final outcome after retries; the bulkhead permit remains held during retry backoff.

| Alternate order (outer → inner) | Effect |
| --- | --- |
| Retry → CircuitBreaker | Each attempt is measured; later attempts may encounter OPEN |
| Retry → RateLimiter | Every attempt needs permission |
| Retry → Bulkhead | Permit is released between attempts; re-entry can be rejected |
| CircuitBreaker → Retry | A transient failure recovered by retry counts as one success |

If a rate limiter must protect physical downstream request volume, move it inside retry and classify admission errors appropriately. Consider whether the circuit should count local policy rejections as dependency failures; usually it should not. A blocked probe does not demonstrate downstream health.

Spring AOP starter annotation ordering is not equivalent to annotation text order. The documented default aspect nesting is Retry(CircuitBreaker(RateLimiter(TimeLimiter(Bulkhead(function))))), subject to starter/version and configurable aspect priorities. Check compatibility for the actual Boot version; the lab uses core decorators so order is unambiguous. Self-invocation can bypass proxy-based annotations.

Place error translation and fallbacks outside the policy chain; no fallback should convert a dependency outage into a successful assignment. Log both physical attempts and logical outcomes.

**Interview answer:** I choose composition based on what should consume permits and count as failure. I make it explicit, test it and avoid accidental nested retries.

Reference: [Resilience4j Spring integration and aspect order](https://resilience4j.readme.io/docs/getting-started-3).

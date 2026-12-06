# Resilience4j for Spring Boot Microservices

[Canonical lessons](../../microservices/index.md) · [Quick revision](../../quick-revision/microservices.md) · [Employee/Task resilience lab](../../microservices/employee-task-lab.md)

[Compact interview notes](compact.md) · [Two revision diagrams](diagrams.md)

## The problem in the Employee Task project

Task Service calls Employee Service over blocking OpenFeign before assigning a task. If Employee Service slows down, callers hold Task Service threads and HTTP connections while they wait. Enough concurrent requests can make Task Service slow even for operations that do not depend on Employee Service.

The implementation transcript records the Feign dependency and completion of the core resilience work with Retry, CircuitBreaker, Bulkhead, and RateLimiter. The examples and verification scenarios below use that design. Their thresholds and outcomes are illustrative.

| Pattern | Decision it makes |
| --- | --- |
| HTTP client timeouts | How long the client will wait for particular connection or read operations |
| TimeLimiter | How long the caller will wait for an asynchronous result |
| Retry | Whether to attempt the same operation again after a qualifying outcome |
| CircuitBreaker | Whether recent dependency outcomes justify allowing another call |
| Bulkhead | Whether there is capacity for more concurrent work |
| RateLimiter | Whether the caller can acquire a permit under the rate policy |

## 1. Timeouts and the request budget

For blocking Feign, start with connect and read timeouts for the named client. They bound particular stages of an attempt. The total request also includes work such as connection-pool wait, DNS lookup, retry backoff, and the service's own processing. Check the behavior of the underlying HTTP transport and keep downstream work within the time the upstream caller can wait. [Spring Cloud OpenFeign timeout handling](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html#timeout-handling)

In the asynchronous case, apply TimeLimiter to a Future or CompletionStage. A timeout can end the caller's wait while the operation is still running. Cancellation depends on the future, executor, and transport. Keep transport timeouts and account for work that can continue after timeout. A timed-out write may already have taken effect downstream. [Resilience4j TimeLimiter](https://resilience4j.readme.io/docs/timeout)

**Worked budget.** If the downstream portion of the request has 800 ms, two attempts with a 300 ms total budget each and 100 ms of backoff consume up to 700 ms. The remaining 100 ms covers the rest of that portion of the request. This calculation assumes each attempt has a total bound. A Feign read timeout by itself does not provide that bound.

## 2. Retry

Retry an operation when the failure is plausibly transient and repeating the operation is safe. A lookup by employee ID is a reasonable candidate for a bounded retry on a connection error or a recoverable upstream failure. An invalid employee ID, a validation error, or a circuit-open rejection should end immediately in this flow. For a write that can be repeated, use a design such as a server-enforced idempotency key to prevent duplicate effects.

In Resilience4j, `maxAttempts` includes the first attempt. Three attempts with exponential backoff starting at 100 ms and doubling allow two waits of 100 ms and 200 ms before any jitter. Jitter spreads retries from callers that failed at the same time. Classify exceptions or results at the boundary and check for other retry layers in the gateway, client, or load balancer. Three attempts at two nested layers can produce up to nine downstream attempts. Spring Cloud OpenFeign disables Feign's retryer by default and allows overriding it. [Resilience4j Retry](https://resilience4j.readme.io/docs/retry) · [Spring Cloud OpenFeign client configuration](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html)

## 3. Circuit breaker

- **CLOSED** admits calls and records their outcomes. Once there are enough recorded calls, the breaker opens when the failure rate or the slow-call rate meets its threshold.
- **OPEN** rejects new calls with `CallNotPermittedException`. Calls already in flight can finish. After the configured wait, a caller normally triggers the next state, or automatic transition can move the breaker without a caller.
- **HALF_OPEN** admits a limited set of probes. When the probe outcomes are evaluated, the breaker closes if both rates are below threshold. It reopens if either rate meets threshold. A configured half-open maximum wait can reopen the breaker while probes are still incomplete. [Resilience4j CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker)

### Sliding windows and failure classification

A **count-based** window tracks the last N recorded outcomes. A **time-based** window aggregates outcomes into buckets for recent seconds. Both maintain running totals. When an entry or bucket falls out of the window, Resilience4j subtracts it from the total. Reading a pre-aggregated snapshot takes constant time. The window measures outcomes, so concurrency needs its own bulkhead. [Resilience4j CircuitBreaker internals](https://resilience4j.readme.io/docs/circuitbreaker)

Suppose the count window holds 10 calls, the minimum sample is 5, and the failure threshold is 50%. Four failures in the first four calls leave the breaker closed because the sample is too small. If the fifth call succeeds, the failure rate becomes 4 ÷ 5 = 80% and the breaker opens. This example assumes each outcome is recorded and the slow-call threshold has not already been reached. A successful call can also count as slow if its duration exceeds the slow-call duration threshold.

Classify outcomes according to what they say about the dependency. A missing employee is a valid business outcome. If the client translates it into an exception, configure how the breaker handles that exception. With an explicit `recordExceptions` list, other exceptions count as successful calls unless explicitly ignored. Ignored exceptions are excluded from both the failure and success counts. This distinction can change the denominator and delay or accelerate opening. [Resilience4j CircuitBreaker configuration](https://resilience4j.readme.io/docs/circuitbreaker)

## 4. Bulkhead

A **semaphore bulkhead** limits concurrent executions on the calling threads. With three permits and zero wait, the fourth concurrent request fails fast with `BulkheadFullException`. A **thread-pool bulkhead** uses dedicated workers and a bounded queue, which isolates work from other pools but adds queue delay and requires checking context propagation and executor capacity.

Size the limit against the dependency's capacity, the HTTP connection pool, and the Task Service thread budget. With a semaphore bulkhead outside Retry, a request holds its permit across attempts and sleeps during backoff. With the bulkhead inside Retry, it admits attempts individually and releases the permit between attempts. A local permit rejection signals saturation of the local policy and should usually end the attempt without a retry. [Resilience4j Bulkhead](https://resilience4j.readme.io/docs/bulkhead)

## 5. Rate limiter

The Resilience4j rate limiter assigns permissions per refresh period. With five permissions per ten seconds and zero permit wait, the first five requests in an available cycle can proceed and excess requests fail immediately with `RequestNotPermitted`. Requests at the end of one cycle and the start of the next can arrive close together, so a cycle-based policy can allow bursts.

The in-process limiter applies to its instance. With three replicas and five permits on each, the fleet can admit up to 15 requests across their respective cycles. For a shared quota per tenant, use a shared policy such as gateway rate limiting backed by a shared store. Choose HTTP status based on the boundary: 429 can express a client quota violation, while a local dependency protection limit may be represented as service unavailability. [Resilience4j RateLimiter](https://resilience4j.readme.io/docs/ratelimiter) · [Gateway rate-limiting concepts](../../backend-system-design/rate-limiting.md)

## 6. Execution order changes what gets counted

The implementation transcript shows this configured order for the blocking Employee lookup, with the outer wrapper listed first.

```text
RateLimiter → Bulkhead → CircuitBreaker → Retry → OpenFeign
```

This composition gets a rate permit and a concurrent slot for the **logical request**. Retry can make several **physical Feign attempts** inside those guards. The breaker observes one final result and its measured duration includes retry waits. If the first attempt times out and the second succeeds, the breaker records a success. The logical request can still count as slow.

With Retry outside CircuitBreaker, the breaker observes each attempt that reaches it. An initial failure followed by a success yields one failed outcome and one successful outcome if both calls are permitted. Once the breaker opens, an inner call can be rejected before it reaches Feign. Configure Retry to give up on that rejection. The [execution order diagram](diagrams.md#execution-order) shows both cases.

The documented Spring AOP wrapping order for the starter is `Retry(CircuitBreaker(RateLimiter(TimeLimiter(Bulkhead(call)))))`. Configuration or programmatic wrapping can change it, and a fallback inside another wrapper can convert an exception to a value before the outer wrapper sees it. Verify the effective chain with integration tests that count downstream invocations and check breaker events. [Resilience4j Spring integration and aspect order](https://resilience4j.readme.io/docs/getting-started-3)

## 7. Failure handling, metrics, and tuning

**Fail the assignment when validation is unavailable.** For the Task Service write, the Employee Service lookup is required to validate the assignee. On dependency unavailability, return an explicit error, such as HTTP 503 for this API, before persisting the assignment. For an optional display field on a read endpoint, a clearly identified cached result or partial response can be appropriate.

| Scenario to verify | What to check |
| --- | --- |
| First lookup attempt fails, second succeeds | Two downstream attempts, one successful HTTP request and one successful breaker outcome with the project's documented order |
| Breaker is already open | Zero downstream attempts, a breaker rejection, and the selected API error |
| Concurrent slots are exhausted | A bulkhead rejection and zero downstream attempts for the rejected request |
| Employee lookup returns a business rejection | No retry and no recorded dependency failure if the exception is explicitly ignored |
| All allowed lookup attempts fail | The assignment remains unpersisted and the caller receives the mapped dependency error |

Watch incoming request volume, errors, and p95 or p99 latency alongside **downstream attempts**, retry exhaustion, breaker state and rejected calls, bulkhead availability and rejections, and rate-limit rejections. Separate incoming requests from attempts to spot amplification. Compare symptoms before changing thresholds. Rising downstream latency with falling permit availability suggests saturation. Rising breaker rejections after dependency errors suggests the breaker is already protecting the call path. Use Actuator/Micrometer to inspect the metrics and Prometheus when configured. Keep breaker health indicators separate from liveness decisions for the hosting service. [Resilience4j metrics, events, and health](https://resilience4j.readme.io/docs/getting-started-3) · [Spring Boot Actuator notes](../../spring/production/actuator.md)

### Explain it aloud

> In Task Service, assigning a task depends on an Employee Service lookup over Feign. We used client timeouts and resilience policies around the lookup. Retry handles transient failures of the read, the circuit breaker limits calls during an outage, and a bulkhead limits concurrent work. If the lookup remains unavailable, I'd fail the assignment before saving it. I'd verify the policy by counting downstream attempts and comparing those counts with breaker events and final HTTP responses.

Follow-up to practice: **How would you change the design if Employee Service failed after applying a write but before acknowledging it?** Explain why repeating the write requires a durable way for Employee Service to recognize the same operation.

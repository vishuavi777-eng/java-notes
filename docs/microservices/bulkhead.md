# Bulkhead: isolate resource exhaustion

A bulkhead limits concurrent work against a dependency so one slow service cannot consume all resources used by unrelated requests.

| Type | Mechanism | Typical use |
| --- | --- | --- |
| SemaphoreBulkhead | Permit for concurrent calls; caller thread executes work | Synchronous blocking call with bounded wait |
| ThreadPoolBulkhead | Separate bounded pool and queue; asynchronous result | Dedicated execution isolation |

```java
BulkheadConfig config = BulkheadConfig.custom()
    .maxConcurrentCalls(4)
    .maxWaitDuration(Duration.ZERO)
    .build();
```

If four calls are running and a fifth arrives, zero wait means a fail-fast BulkheadFullException. The permit is released when the guarded call completes, including exceptions. Waiting can consume servlet threads; queues can add latency and retain memory. Bound queues and wait times.

For thread pool isolation, explicitly set core/max pool sizes and queue capacity. Account for thread context propagation, shutdown and rejected work. A timeout that completes a future does not automatically free the worker if underlying I/O ignores cancellation.

Size limits from measured dependency latency, traffic and resource budgets; concurrency is not requests per second. A semaphore alone does not protect the process-wide thread pool from all unrelated work.

**Interview answer:** A bulkhead reserves or limits concurrent resources per dependency. A circuit breaker stops calling a failing dependency and a rate limiter controls admission over time; they solve different problems.

Reference: [Resilience4j Bulkhead](https://resilience4j.readme.io/docs/bulkhead).

# Communication and API contracts

Synchronous calls block or await a result; asynchronous messaging decouples the producer from the consumer's execution time. Either can fail. A message broker does not magically mean exactly-once business effects.

| Style | Use | Risks |
| --- | --- | --- |
| REST / HTTP | Immediate eligibility decision, read APIs | Latency chain, timeout, coupling |
| gRPC | Typed service-to-service RPC, streaming | Schema compatibility, operational complexity |
| Events | EmployeeDeactivated, notifications, projections | Duplicate/late/out-of-order events, eventual consistency |

For task creation, use a synchronous eligibility read if the API must reject inactive employees immediately. For notification, publish an event after storing the task. See [distributed consistency](distributed-consistency.md).

## RestClient vs OpenFeign

RestClient provides explicit synchronous request construction; OpenFeign generates an HTTP client from a Java interface. Both still require timeouts, error mapping and a clear contract.

```java
@FeignClient(name = "employee-service")
interface EmployeeClient {
    @GetMapping("/employees/{id}/eligibility")
    Eligibility eligibility(@PathVariable("id") long id);
}
record Eligibility(long employeeId, boolean active) {}
```

Use an explicit URL for local direct calls; without a URL, a load-balanced client can resolve the service name through discovery. Spring Cloud OpenFeign supplies a default no-retry policy; make any application retry explicit to avoid duplicate retry layers.

## Contract and failure semantics

| Case | Task API decision |
| --- | --- |
| Valid active employee | Create task, 201 |
| Missing/inactive employee | Reject assignment, 422 |
| Downstream temporarily unavailable | 503; do not fabricate eligibility |
| Downstream unauthorized/malformed response | Dependency contract error, 502; alert |
| Same idempotency key with different payload | 409 |

Design DTOs rather than sharing JPA entities. Add optional fields compatibly; do not silently change existing field semantics. Propagate trace context and an authenticated identity when necessary; do not trust arbitrary caller-provided identity headers. Use contract tests for response shape and error mapping.

A timeout is ambiguous: downstream might have completed work even though the response was lost. Retry a write only with a stable idempotency key or an equivalent deduplication contract.

**Interview answer:** HTTP works for immediate answers, events for decoupled workflows. I choose based on business latency and consistency, then engineer failures, compatibility and observability.

Reference: [Spring Cloud OpenFeign](https://docs.spring.io/spring-cloud-openfeign/reference/spring-cloud-openfeign.html).

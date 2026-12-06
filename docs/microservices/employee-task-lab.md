# Employee/Task resilience lab

This standalone Maven multi-module example lives at `examples/microservices-resilience` in the repository. It is an in-memory teaching system, not a production service. It has Employee Service, Task Service, optional Eureka registry and Gateway. Configuration server, message broker, persistent idempotency, telemetry exporters and security are design lessons, not configured lab dependencies.

## Run the direct mode

From the repository root with JDK 17 and Maven:

```bash
cd examples/microservices-resilience
mvn clean package
# Run these in different terminals:
java -jar employee-service/target/employee-service-1.0.0-SNAPSHOT.jar
java -jar task-service/target/task-service-1.0.0-SNAPSHOT.jar
```

The direct profile uses Employee at localhost:8081; Task listens on 8082. The lab uses Feign connect/read timeouts and core Resilience4j decorators, not an AOP starter. RateLimiter wraps Bulkhead, CircuitBreaker and Retry in that order.

```bash
curl -i http://localhost:8082/tasks -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: create-one' \
  -d '{"employeeId":1,"title":"Check customer file"}'
curl http://localhost:8082/tasks
curl http://localhost:8082/lab/policy
```

Employee 1 is active, 2 inactive, all other IDs missing. Send the same key and payload again: the existing task is returned. Change the payload with the same key: 409. Use a fresh key for the inactive employee: 422.

## Exercise failures

Restart Employee with `--lab.mode=FAIL` for 503 responses or `--lab.mode=SLOW` for a 1-second delay.

| Experiment | Expected result |
| --- | --- |
| Active employee | 201, one attempt |
| Inactive/missing employee | 422, not retried or counted by breaker |
| Same successful key and payload | Same 201 result, no remote call |
| Same key with changed payload | 409 |
| Dependency unavailable | 503 after up to two eligible attempts; no task saved |
| Four fresh logical failed calls on a fresh breaker | OPEN, later call rejected without new attempt |
| Restore Employee, wait at least five seconds, send two fresh eligible requests | HALF_OPEN probes then CLOSED on recovery |
| Five simultaneous slow calls on a fresh breaker | At least one rejected if all overlap; concurrency cap 4 |
| Exhaust local quota in one refresh period | Admission rejection, 503 |

Use fresh keys. Restart Task to reset its in-memory data and policy state. If a burst overlaps refresh periods or calls finish before the next arrives, rate/bulkhead rejection is not deterministic. The observed attempt counter is process-local. The optional HTTP smoke script in the example runs the deterministic success, replay, rejection and breaker-recovery cases against running services.

## Optional discovery mode

Run the registry jar on port 8761, then Employee and Task jars with `--spring.profiles.active=discovery`, then the Gateway jar on 8080. Wait for service registration and registry cache refresh. The Feign URL in the default direct profile no longer applies. Call `http://localhost:8080/tasks` using the same POST headers. Gateway routes using `lb://task-service`; Task independently resolves Employee through Eureka.

## Production changes

- Persist tasks and caller-scoped idempotency keys atomically; maintain key retention and reconciliation.
- Authenticate and authorize all operations; restrict direct service access and protect observability endpoints.
- Configure pooled HTTP resources, retries with jitter, deadlines, per-dependency policy sizing and metrics.
- Handle employee status changes with [distributed consistency](distributed-consistency.md).
- Use controlled failure injection and [observability](observability.md) in staging before rollout.

Version compatibility: [Spring Cloud 2025.1.2 release](https://spring.io/blog/2026/06/11/spring-cloud-2025-1-2-aka-oakwood-has-been-released/) identifies Spring Boot 4.1.0 support. Resilience4j 2.3.0 core APIs are used directly. The full Java/Maven dependency build and discovery startup have not been executed in the editing environment; run the Maven build and HTTP smoke test locally before treating this as runtime-verified.

# Microservices and Resilience4j

A service boundary is a business ownership boundary, not just a separate Spring Boot process. Learn how to split the Employee/Task system, communicate across boundaries and tolerate partial failure.

| Stage | Lessons |
| --- | --- |
| Architecture | [Service boundaries](service-boundaries.md), [Communication and contracts](communication-contracts.md) |
| Platform | [Discovery, load balancing and gateway](discovery-gateway.md), [Configuration](configuration.md) |
| Data | [Distributed consistency](distributed-consistency.md) |
| Resilience | [Timeouts and deadlines](timeouts-deadlines.md), [Circuit breaker](circuit-breaker.md), [Retry](retry.md), [Bulkhead](bulkhead.md), [Rate limiter](rate-limiter.md), [Policy composition](policy-composition.md) |
| Production | [Observability](observability.md), [Employee/Task lab](employee-task-lab.md) |

Use [quick revision](../quick-revision/microservices.md) before an interview and [the study tracker](../study-tracker/microservices-progress.md) to check your understanding.

The lab uses Java 17, Spring Boot 4.1.0, Spring Cloud 2025.1.2 and explicit Resilience4j 2.3.0 core decorators, not a Boot 3 starter. See the lab's validation limitations before running it.

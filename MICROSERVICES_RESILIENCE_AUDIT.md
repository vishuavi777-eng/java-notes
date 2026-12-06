# Milestone 10 — Microservices and Resilience4j coverage audit

## Evidence and scope

Reviewed original conversations *Microservices Masterclass* and *Microservices Masterclass Implementation* (architecture phases, Resilience4j theory and Employee/Task implementation); existing architecture deep/compact/visual/tutorial notes, Resilience4j deep/compact/visual notes, Spring production and system-design pages. No source transcripts are published. Existing addresses and headings remain intact, with new canonical lessons linked from the older interview pages.

| Original concept | Prior coverage / issue | Canonical target and treatment |
| --- | --- | --- |
| Monolith, modular monolith, business boundaries, Employee vs Task and Department | Adequate summary; data ownership trade-offs partial | service-boundaries: criteria, independent writes, status lifecycle and ownership diagram |
| REST vs async, HTTP contract, RestClient vs Feign, versioning | Partial hands-on direct HTTP | communication-contracts: typed Feign, error mapping, compatibility and ambiguity |
| Eureka registry, LoadBalancer, gateway | Partial theory; missing executable topology | discovery-gateway: explicit roles and Boot/Cloud route namespace; four-module lab |
| Config server, profile/label, client import, refresh | Partial | configuration: safe startup/refresh/rollout and secrets |
| Idempotency, local transactions, saga, outbox | Adequate high-level; missing detailed duplicate/replay mechanism | distributed-consistency: fingerprints, transaction boundaries, relay/consumer and compensation diagram |
| Connection/read/pool and end-to-end deadlines | Partial; TimeLimiter async semantics need emphasis | timeouts-deadlines: numerical budget and cancellation vs actual I/O |
| Circuit breaker states, window, minimum calls, thresholds, slow calls, per-instance scope and in-flight work | Adequate interview notes | circuit-breaker: worked quantitative example, special states, granularity and classification |
| Retry transient classification, backoff, jitter, Retry-After, multiplication, non-idempotent writes | Adequate summary | retry: decision table, 27-attempt example, transaction cautions |
| Semaphore and thread pool bulkheads, saturation | Adequate summary | bulkhead: isolation, fail-fast, queue and cancellation caveats |
| Local rate limiter vs fleet quota | Adequate summary | rate-limiter: period/burst and quota placement |
| Annotation ordering vs explicit execution order, logical vs physical counters | Adequate theory; no standalone demonstration | policy-composition: alternate nesting and explicit decorators |
| Logging/correlation, traces, Micrometer, Zipkin, actuator, Prometheus/Grafana, Loki/Alloy | Partial | observability: metric cardinality, real PromQL examples, alert and incident workflow |
| Employee/Task service implementation, error cases and failure protection | Existing minimal direct HTTP tutorial; no full checked-in lab for this milestone | employee-task-lab and examples/microservices-resilience: direct/optional discovery, in-memory idempotency, policy introspection, controlled failures and smoke script |

Deeper persistence, security, and validation are covered by earlier milestones. Redis, RabbitMQ/Kafka, Docker/CI and later system-design material remain separate. Config Server, distributed outbox persistence, complete telemetry stack and async TimeLimiter are explanatory designs, not wired into the lab; the lab deliberately focuses on blocking Feign, explicit decorators, discovery routing and observable failure behavior.

## Version checks

- [Spring Cloud 2025.1.2 release](https://spring.io/blog/2026/06/11/spring-cloud-2025-1-2-aka-oakwood-has-been-released/): Boot 4.1.0 compatibility.
- [Spring Cloud Gateway documentation](https://docs.spring.io/spring-cloud-gateway/reference/), [OpenFeign](https://docs.spring.io/spring-cloud-openfeign/reference/), [Netflix Eureka](https://docs.spring.io/spring-cloud-netflix/reference/), [Config](https://docs.spring.io/spring-cloud-config/reference/): platform configuration, default Feign retry policy, client discovery.
- [Resilience4j release history](https://github.com/resilience4j/resilience4j/releases) and linked component reference pages: explicit 2.3.0 core dependencies, decorator APIs and failure semantics. Avoid assuming Boot 3 starter compatibility with Boot 4.
- [Spring Framework 7 deprecations](https://docs.spring.io/spring-framework/docs/7.0.x/javadoc-api/deprecated-list.html): use UNPROCESSABLE_CONTENT for 422.

## Validation

- Five dependency-free reference tests passed using real loopback HTTP against a small Python policy model: transient recovery, ignored business rejections, contract error, replay/conflict, opening and recovery. These are not tests of Resilience4j or the Java service runtime.
- The separate Spring HTTP smoke script is checked in and designed to test live jars, including no downstream call on replay/open breaker and two recovery probes. It requires a successful Maven build; do not describe it as passed.
- Static checks passed: new pages in navigation, changed relative links, YAML, POM/SVG XML, Python syntax, and original interview-note headings preserved. The existing study-progress dashboard gets one new section entry; its behavior, theme, hooks, old paths and deployment configuration are otherwise unchanged.
- Full build attempts blocked: Maven is not installed; Python MkDocs module is not installed; Spring smoke cannot start without the built jars. JRE 21 is present, but javac/JDK 17 is unavailable. Strict MkDocs and Java runtime checks remain outstanding.

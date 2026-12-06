# Milestone 5 — Spring Framework and Spring Boot foundations, MVC and REST

## Baseline and scope

Reviewed the existing Spring core, REST, validation, production, quick-revision and technical-interview-prep pages against the original **Branch · Spring Boot Interview Prep** learning conversation and official Spring Framework 7 / Spring Boot 4.1 documentation. Kept the existing MkDocs structure and canonical URLs; the technical-interview-prep summaries remain available with links back to the canonical lessons.

The learning context is Java 17 and Spring Boot 4.1.0 (the user's learning project version). The repository is a documentation site rather than the original Employee/Task services. The new Employee API is a separate example designed for learning, not a modification of those services. Version-sensitive claims distinguish Spring contracts from Boot defaults.

Status below describes the baseline, not a claim that every possible Spring concept is now covered.

| Concept | Baseline finding | Refactoring destination |
|---|---|---|
| Spring Framework vs Boot, starters and BOM | Introductory, limited dependency/version context | [Core overview](docs/spring/core/index.md), [startup annotation](docs/spring/core/springbootapplication.md) |
| Application startup, component scan, discovery and embedded server | Brief annotation-centric description | [Startup annotation](docs/spring/core/springbootapplication.md), [startup internals](docs/spring/core/auto-configuration-and-startup.md) |
| Auto-configuration imports, conditions, back-off and diagnostics | Partial; no standalone debugging path | [Startup internals](docs/spring/core/auto-configuration-and-startup.md) |
| IoC, BeanFactory vs ApplicationContext, registration and lifecycle | Partial, lacked sequential detail | [Beans and context](docs/spring/core/beans-and-application-context.md) |
| Singleton/prototype/web scopes, lazy and prototype injection | Partial | [Beans and context](docs/spring/core/beans-and-application-context.md) |
| Component stereotypes, factory methods, configuration proxy behavior | Partial | [Beans and context](docs/spring/core/beans-and-application-context.md), [startup annotation](docs/spring/core/springbootapplication.md) |
| Constructor selection, candidate resolution, qualifiers, circular dependencies | Partial | [Dependency injection](docs/spring/core/dependency-injection.md) |
| Typed configuration, profiles, property sources and precedence | Scattered | [Configuration properties](docs/spring/core/configuration-properties.md), [profiles](docs/spring/production/profiles.md), [external configuration](docs/spring/production/external-configuration.md) |
| AOP advice, JDK/class proxies, self-invocation | Scattered; standalone deep lesson missing | [AOP and proxies](docs/spring/core/aop-and-proxies.md) |
| DispatcherServlet, handler mapping/adapter, converters and exception resolvers | Duplicated high-level summaries; missing cohesive internals lesson | [Request flow](docs/spring/rest-api/dispatcher-servlet-and-request-flow.md) |
| Filters versus interceptors versus controller advice | Partial | [Request flow](docs/spring/rest-api/dispatcher-servlet-and-request-flow.md) |
| Controller stereotypes, route conditions, params, media types | Partial | [Controllers](docs/spring/rest-api/controller-restcontroller.md), [request mapping](docs/spring/rest-api/request-mapping.md) |
| DTOs, ResponseEntity and HTTP semantics (PUT/PATCH/idempotency) | Partial, disconnected examples | [DTOs](docs/spring/rest-api/request-response-dto.md), [HTTP status](docs/spring/validation-exception/http-status-codes.md) |
| Layer boundaries, shared state, uniqueness | High-level | [Layered architecture](docs/spring/rest-api/layered-architecture.md), [Employee lab](docs/spring/rest-api/employee-api-lab.md) |
| Validation constraints, nested DTOs, validation versus conversion | Partial | [Validation DTO](docs/spring/validation-exception/validation-dto.md), [common traps](docs/spring/validation-exception/common-traps.md) |
| Local/global advice and exception handler selection | Partial | [Global exception handler](docs/spring/validation-exception/global-exception-handler.md) |
| RFC 9457 ProblemDetail, stable error codes, HTTP status, safe detail | Partial | [Error response](docs/spring/validation-exception/custom-error-response.md), [HTTP status](docs/spring/validation-exception/http-status-codes.md), [common traps](docs/spring/validation-exception/common-traps.md) |
| Actuator, readiness/liveness, exposure and operational tradeoffs | Introductory | [Actuator](docs/spring/production/actuator.md) |
| End-to-end implementation | Fragmented snippets; standalone project missing | [Employee API lab](docs/spring/rest-api/employee-api-lab.md), [example source](examples/spring-employee-api/) |

## Delivered

- Rewrote 16 canonical pages: 5 core, 5 REST, 6 validation/error pages.
- Added 4 lessons: startup and auto-configuration, AOP/proxies, dispatcher/request flow, Employee API lab.
- Added 4 SVG diagrams: startup, bean lifecycle, AOP proxy and MVC pipeline.
- Enhanced 3 production pages, the Spring landing page, request-flow cross-reference, quick-revision notes, study tracker, and six existing interview foundation/MVC summaries; registered all new lessons in MkDocs navigation.
- Added a separate Maven example with constructor injection, controller/service/store, request and response records, CRUD including explicit active-status PATCH, validation, ProblemDetail advice, and case-normalized uniqueness in a synchronized in-memory store.

## Verification and limitations

- MkDocs strict build succeeded. Four new SVG files parse as XML; no manual browser rendering test was conducted.
- All three complete Java files parsed using Java 17 syntax through the available Java 21 compiler.
- Standalone EmployeeStore check compiled targeting Java 17 and passed: create, duplicate email, replace, patch, list, delete and concurrent uniqueness.
- Maven and Spring dependencies are unavailable in this environment; the full Spring Boot project was **not** dependency-compiled, started or exercised over HTTP. Curl commands and their expected responses are exercises, not actual test results.
- Existing page paths are preserved; rewritten headings can change old deep-link fragments. Existing legacy summaries were retained rather than deleted.
- References use official [Spring Boot 4.1 docs](https://docs.spring.io/spring-boot/4.1/reference/) and [Spring Framework 7 docs](https://docs.spring.io/spring-framework/reference/7.0/), plus HTTP standards; the example version is pinned to the user's 4.1.0 context rather than implying it is the latest patch.

## Deferred scope

Keep persistence and transaction management (JPA/Hibernate, entity lifecycle, flush, propagation/isolation, query performance, locking), Spring Security/JWT, and testing for their dedicated milestones. The proxy and request-flow lessons establish boundaries without claiming to replace those modules. Additional advanced topics (Spring events, reactive WebFlux, asynchronous MVC, custom starter implementation and full integration tests) remain candidates for a later focused expansion.

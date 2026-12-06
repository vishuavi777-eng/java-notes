# Spring Boot Progress

## Core Fundamentals

- [ ] [Spring Boot overview](../spring/index.md)
- [ ] [`@SpringBootApplication`](../spring/core/springbootapplication.md)
- [ ] [Beans and ApplicationContext](../spring/core/beans-and-application-context.md)
- [ ] [Dependency injection](../spring/core/dependency-injection.md)
- [ ] [Constructor injection](../spring/core/dependency-injection.md)
- [ ] [Configuration properties](../spring/core/configuration-properties.md)
- [ ] [Profiles](../spring/production/profiles.md)

## REST API Development

- [ ] [`@Controller` vs `@RestController`](../spring/rest-api/controller-restcontroller.md)
- [ ] [Request mapping](../spring/rest-api/request-mapping.md)
- [ ] [HTTP methods](../spring/rest-api/request-mapping.md)
- [ ] [`@RequestBody`](../spring/rest-api/request-response-dto.md)
- [ ] [`@PathVariable`](../spring/rest-api/request-mapping.md)
- [ ] [`@RequestParam`](../spring/rest-api/request-mapping.md)
- [ ] [`ResponseEntity`](../spring/rest-api/request-response-dto.md)
- [ ] [DTO vs entity](../spring/rest-api/request-response-dto.md)
- [ ] [Layered architecture](../spring/rest-api/layered-architecture.md)

## Validation and Exception Handling

- [ ] [Validation DTO](../spring/validation-exception/validation-dto.md)
- [ ] [`@Valid`](../spring/validation-exception/validation-dto.md)
- [ ] [Bean Validation annotations](../spring/validation-exception/validation-dto.md)
- [ ] [Global exception handler](../spring/validation-exception/global-exception-handler.md)
- [ ] [Custom error response](../spring/validation-exception/custom-error-response.md)
- [ ] [HTTP status codes](../spring/validation-exception/http-status-codes.md)
- [ ] [Common validation traps](../spring/validation-exception/common-traps.md)

## Data JPA

- [ ] [Entity and repository](../spring/data-jpa/entity-and-repository.md)
- [ ] [CrudRepository vs JpaRepository](../spring/data-jpa/crudrepository-vs-jparepository.md)
- [ ] [Query methods](../spring/data-jpa/entity-and-repository.md)
- [ ] [`@Transactional`](../spring/data-jpa/transactional.md)
- [ ] [Lazy vs eager loading](../spring/data-jpa/lazy-vs-eager-loading.md)
- [ ] [N+1 query problem](../spring/data-jpa/n-plus-one-problem.md)

## Security

- [ ] [Authentication vs authorization](../spring/security/authentication-vs-authorization.md)
- [ ] [Security filter chain](../spring/security/security-filter-chain.md)
- [ ] [JWT flow](../spring/security/jwt-flow.md)
- [ ] [Password hashing](../spring/security/password-hashing.md)
- [ ] [Role-based access](../spring/security/role-based-access.md)
- [ ] [Common security traps](../spring/security/common-security-traps.md)

## Testing

- [ ] [Service unit test](../spring/testing/service-unit-test.md)
- [ ] [MockMvc controller test](../spring/testing/mockmvc-controller-test.md)
- [ ] [Repository test](../spring/testing/repository-test.md)
- [ ] [Integration test](../spring/testing/integration-test.md)
- [ ] [Common testing traps](../spring/testing/common-testing-traps.md)

## Production

- [ ] [Profiles](../spring/production/profiles.md)
- [ ] [Actuator](../spring/production/actuator.md)
- [ ] [Logging](../spring/production/logging.md)
- [ ] [External configuration and secrets](../spring/production/external-configuration.md)
- [ ] [External calls and timeouts](../spring/production/external-calls-timeouts.md)
- [ ] [Common production traps](../spring/production/common-production-traps.md)

## Interview and System Design

- [ ] [Request flow](../spring/interview-system-design/request-flow.md)
- [ ] [Layered architecture review](../spring/interview-system-design/layered-architecture-review.md)
- [ ] [Design principles in Spring Boot](../spring/interview-system-design/design-principles-in-spring.md)
- [ ] [Common Spring Boot interview questions](../spring/interview-system-design/common-spring-boot-interview-questions.md)
- [ ] [Employee Task project explanation](../spring/interview-system-design/employee-task-project-explanation.md)

## Foundations and MVC — Additional Topics

- [ ] [Bean lifecycle and scopes](../spring/core/beans-and-application-context.md)
- [ ] [Auto-configuration and condition report](../spring/core/auto-configuration-and-startup.md)
- [ ] [AOP, JDK and CGLIB proxies](../spring/core/aop-and-proxies.md)
- [ ] [DispatcherServlet, filters and interceptors](../spring/rest-api/dispatcher-servlet-and-request-flow.md)
- [ ] [Employee API hands-on lab](../spring/rest-api/employee-api-lab.md)
- [ ] [ProblemDetail and method validation](../spring/validation-exception/custom-error-response.md)

## JPA advanced concepts (Milestone 6)

- [ ] [Persistence Context and Lifecycle](../spring/data-jpa/persistence-context.md)
- [ ] [Relationships and Cascade](../spring/data-jpa/relationships.md)
- [ ] [Propagation and Isolation](../spring/data-jpa/propagation-isolation.md)
- [ ] [Optimistic and Pessimistic Locking](../spring/data-jpa/locking.md)
- [ ] [Queries and Pagination](../spring/data-jpa/query-methods.md)
- [ ] [Hibernate Performance and Schema](../spring/data-jpa/performance-and-schema.md)
- [ ] [Employee JPA Lab](../spring/data-jpa/employee-jpa-lab.md)

## Security advanced concepts (Milestone 7)

- [ ] [Authentication Internals](../spring/security/authentication-internals.md)
- [ ] [Bearer Authentication and Resource Server](../spring/security/bearer-authentication.md)
- [ ] [Access and Refresh Tokens](../spring/security/refresh-token-lifecycle.md)
- [ ] [Logout and Revocation](../spring/security/revocation.md)
- [ ] [Sessions CSRF and CORS](../spring/security/web-security.md)
- [ ] [OAuth 2.0 and OIDC](../spring/security/oauth-oidc.md)
- [ ] [Employee Security Lab](../spring/security/employee-security-lab.md)

## Testing advanced concepts (Milestone 8)

- [ ] [JUnit Jupiter and Assertions](../spring/testing/junit-basics.md)
- [ ] [JUnit Lifecycle and Parameterized Tests](../spring/testing/junit-lifecycle-parameterized.md)
- [ ] [Mockito Core](../spring/testing/mockito-core.md)
- [ ] [Stubbing Verification and Captors](../spring/testing/mockito-stubbing-verification.md)
- [ ] [Security Testing](../spring/testing/security-testing.md)
- [ ] [Testcontainers](../spring/testing/testcontainers.md)
- [ ] [JaCoCo and CI](../spring/testing/coverage-and-ci.md)
- [ ] [Employee Testing Lab](../spring/testing/employee-testing-lab.md)

See the dedicated [Microservices and Resilience4j lessons](../microservices/index.md) and [study tracker](../study-tracker/microservices-progress.md).

See [Redis and Caching](../redis-caching/index.md) and its [study tracker](../study-tracker/redis-caching-progress.md).

See [RabbitMQ and Kafka](../messaging/index.md) and its [study tracker](../study-tracker/messaging-progress.md).

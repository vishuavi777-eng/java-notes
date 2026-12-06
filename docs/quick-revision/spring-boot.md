# Spring Boot Quick Revision

## Core

- Spring Framework provides IoC, MVC and AOP; Boot adds starters, dependency management, conditional auto-configuration and startup.
- SpringBootApplication = Boot configuration + auto-configuration + component scan. Scanning registers definitions, not all instances immediately.
- BeanFactory manages beans; ApplicationContext adds events, resources and infrastructure. Singleton per definition/context, not thread-safe by default.
- Lifecycle: instantiate → inject → init callbacks → post-process/proxy → destroy singleton on graceful shutdown.
- Constructor injection exposes required dependencies; Qualifier narrows candidates, Primary prefers default. Redesign circular dependencies.
- Auto-configuration imports candidates, evaluates conditions, can back off for user beans. Use --debug condition report.
- ConfigurationProperties binds typed groups; profile-specific configuration and external property sources override defaults.
- AOP: proxy intercepts calls; JDK interface vs subclass proxy; self-invocation bypasses new advice boundary.

## REST API

- Filter → DispatcherServlet → HandlerMapping → HandlerAdapter (convert/bind/validate) → controller → service → repository → return handler/converter.
- Controller may render views; RestController defaults to response body. ResponseEntity sets status, headers, body.
- DTO protects public contract; services enforce rules; repository persists. Stateless singleton controllers/services.
- GET safe/idempotent; PUT replace; PATCH documented partial changes; DELETE idempotent. 201 Location, 204 no body.
- Content-Type = sent format; Accept = wanted format; 415 unsupported body, 406 unacceptable response.
- Filter wraps servlet chain, interceptor wraps MVC handler, AOP wraps managed methods.

## Validation and exception handling

- Jakarta validation: NotBlank for required strings, Email for format; Valid cascades, NotNull ensures presence.
- Conversion error before validation; MethodArgumentNotValidException for DTO; HandlerMethodValidationException for direct constraints.
- Controller advice resolves MVC errors (local handlers first); filters/security have own error boundaries.
- ProblemDetail provides standard error contract; do not leak internals. 400 malformed/invalid, 404 missing, 409 conflict, 500 unexpected.
- Business and persistence invariants separate from DTO validation.

[Spring foundations](../spring/core/index.md) · [MVC request flow](../spring/rest-api/dispatcher-servlet-and-request-flow.md) · [Employee API lab](../spring/rest-api/employee-api-lab.md)

## JPA

- JDBC sends SQL; Jakarta Persistence defines ORM contracts; Hibernate implements them; Spring Data generates repository proxies.
- Entity identity: persistence context tracks one managed instance per identity. New → managed → detached/removed; save chooses persist or merge; use returned instance.
- Dirty checking tracks managed changes; flush sends SQL, commit makes DB effects durable; rollback can undo flushed writes.
- L1 per context; L2 optional across contexts; JPQL may still execute SQL.
- FK owner controls relationship writes; mappedBy names Java field. Cascade propagates operations; orphanRemoval deletes private children.
- Modern paging/sorting interfaces separate from CRUD; JpaRepository combines both and JPA methods.
- Service transaction via proxy; runtime/Error rollback by default, checked needs rule. Self-invocation bypasses advice. readOnly is a hint.
- REQUIRED joins; REQUIRES_NEW independent; NESTED savepoint support is limited for JPA. Inner REQUIRED rollback-only may cause UnexpectedRollbackException.
- Isolation controls concurrent visibility; version detects lost edits, pessimistic locks hold database locks; use fresh transaction for safe retry.
- EAGER not necessarily join; LAZY hint; map DTO in service; avoid OSIV-driven SQL. N+1 fix fetch join/entity graph/projection/batching, verify SQL.
- JPQL uses entity attributes; native SQL uses tables; Page may count, Slice avoids totals; stable sort; bulk DML bypasses tracked state and callbacks.
- JDBC batching not the same as saveAll; IDENTITY prevents insert batching. Production migrations + constraints, not create-drop.

[Detailed JPA roadmap](../spring/data-jpa/index.md) · [Employee JPA lab](../spring/data-jpa/employee-jpa-lab.md)

## Security

- Authentication = trusted identity; authorization = permission plus record/tenant ownership.
- DelegatingFilterProxy → FilterChainProxy (first matching chain) → context/defenses/authentication → AuthorizationFilter → MVC.
- ProviderManager delegates to DaoAuthenticationProvider; UserDetailsService loads record, PasswordEncoder matches hash; SecurityContext holds Authentication.
- Adaptive salted password encoder; no plaintext passwords, fast raw hashes or logged secrets.
- Signed JWT = header + claims + signature, not encryption. Allowlist algorithm and verify trusted key, issuer, audience, expiry, subject and token purpose.
- BearerTokenAuthenticationFilter → JwtAuthenticationProvider → JwtDecoder → converter → context. Prefer resource server over custom JWT filter.
- hasRole("ADMIN") checks ROLE_ADMIN; hasAuthority exact match; default scope conversion SCOPE_. Method security plus ownership.
- Missing/invalid bearer → 401; valid but insufficient authority → 403; filter errors may precede MVC advice.
- Refresh opaque high-entropy secret; store digest, rotate atomically, revoke family on reuse. Logout refresh doesn't instantly invalidate access JWT.
- Redis denylist issuer+jti through expiry/skew; explicit failure policy. Role changes need short lifetime or current checks/revocation.
- Cookie/session authentication needs CSRF; header-only bearer may disable for that chain. CORS is browser policy, not authorization.
- OAuth delegates authorization; OIDC adds identity; JWT is format. Authorization code + PKCE and client credentials for appropriate scenarios.

[Detailed security roadmap](../spring/security/index.md) · [Employee security lab](../spring/security/employee-security-lab.md)

## Testing and Production

- JUnit Jupiter: AAA, assertThrows, lifecycle PER_METHOD, parameterized inputs. Boot 4.1.0 manages Jupiter 6.0.3, Mockito 5.23.0.
- Mockito: mock collaborators, not subject; when/thenReturn, doReturn for spies, verify meaningful interactions, ArgumentCaptor.
- @Mock (plain) vs @MockitoBean (Spring context override); Boot 4 uses modular test starters.
- @WebMvcTest + MockMvc tests conversion/validation/status/JSON/security filters; @DataJpaTest flush/clear and real DB query, roll back by default.
- @SpringBootTest MOCK vs RANDOM_PORT; actual server writes need cleanup, not test rollback.
- Security jwt() checks authorization; signed bearer with real decoder checks token validation.
- Testcontainers for target database behavior; H2 doesn't prove MySQL. JaCoCo execution coverage is not correctness.
- [Testing roadmap and lab](../spring/testing/index.md).
- Actuator, logging, profiles, timeouts, and external config matter in production.


See the dedicated [Microservices and Resilience4j lessons](../microservices/index.md) and [study tracker](../study-tracker/microservices-progress.md).

See [Redis and Caching](../redis-caching/index.md) and its [study tracker](../study-tracker/redis-caching-progress.md).

See [RabbitMQ and Kafka](../messaging/index.md) and its [study tracker](../study-tracker/messaging-progress.md).

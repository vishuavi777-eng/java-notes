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

- Entity maps to table.
- Repository handles database operations.
- `JpaRepository` provides CRUD, paging, sorting.
- `@Transactional` defines transaction boundary.
- Watch lazy loading and N+1 query problem.

## Security

- Authentication: who are you?
- Authorization: what can you access?
- JWT is stateless token-based auth.
- Passwords must be hashed.
- Backend must enforce role-based access.

## Testing and Production

- Unit test: service logic.
- `@WebMvcTest`: controller.
- `@DataJpaTest`: repository.
- `@SpringBootTest`: integration.
- Actuator, logging, profiles, timeouts, and external config matter in production.


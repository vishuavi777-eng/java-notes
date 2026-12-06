# Layered Architecture in Spring Boot

## Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | HTTP mapping, binding, status and headers |
| Application/service | Use cases, business rules, transaction boundaries |
| Repository | Persistence abstraction, queries |
| Domain | Invariants and business state |
| DTO | Public request/response contract |
| External client | Encapsulates downstream HTTP/messaging calls |

Employee create flow: Controller accepts CreateEmployeeRequest, validates it, passes it to EmployeeService. Service normalizes/validates business rules, checks duplicate email, persists employee and maps response DTO. Repository stores data; controller returns 201 Location. Database uniqueness is still required because concurrent requests can pass an application-level check simultaneously.

## Dependency direction

Prefer constructor injection and one-way dependencies. Service should not depend on controller or HTTP status objects; throw domain exception and map it at the web boundary. Controller may call service interface or concrete class depending on design; an interface for every class is not mandatory. Repository should not invoke controller/service to complete a query.

```java
interface EmployeeRepository {
    boolean existsByEmail(String email);
}

class EmployeeService {
    private final EmployeeRepository repository;
    EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }
    boolean canRegister(String email) {
        return !repository.existsByEmail(email);
    }
}
```

This is pure Java design illustrating injection; canRegister is advisory, not a durable uniqueness guarantee. For real writes enforce unique DB constraint and map conflict appropriately.

## Production considerations

Controllers/services are singleton by default; do not store request data in fields. Put transaction at use case boundary, avoid remote calls inside long transactions where possible, and design retry/idempotency explicitly. Separate external client DTOs from persistence model. Use dedicated pagination and projection where needed. Keep application logs free of sensitive payloads.

See [Employee API lab](employee-api-lab.md), [transaction boundaries](../data-jpa/transactional.md) and [AOP](../core/aop-and-proxies.md).

## Interview answer

I separate HTTP, business and persistence concerns. Controllers delegate to services; services own use cases and collaborate with repositories/clients. DTOs protect public contracts and dependency injection enables isolated testing. I avoid putting business logic in controller or relying on per-request mutable singleton fields.

## References

[Spring IoC](https://docs.spring.io/spring-framework/reference/7.0/core/beans/basics.html) · [MVC controllers](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-controller/ann.html)

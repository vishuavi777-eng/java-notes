# Lazy vs Eager Loading

## Definition

Fetch strategy says when associated data must be available, not how many SQL statements are used. EAGER requires related data to be fetched; LAZY permits deferred loading (a provider hint). To-one associations default to EAGER; to-many default to LAZY.

```java
@ManyToOne(fetch = FetchType.LAZY)
private Department department;
```

Hibernate may hold a proxy for Department and issue SQL when its name is first accessed. Simply getting the reference or its ID may not initialize it. Collections are often provider-managed wrappers. Bytecode enhancement can change the mechanism; do not depend on a specific proxy class.

## What happens outside a session?

```java
@Transactional(readOnly = true)
public EmployeeSummary findEmployee(long id) {
    Employee employee = employees.findById(id).orElseThrow();
    return new EmployeeSummary(employee.getName(), employee.getDepartment().getName());
}
```

Mapping to DTO occurs while the persistence context is available. Returning an uninitialized lazy association to a caller after context close can cause Hibernate LazyInitializationException. Catching it and setting fields null hides a bug. Making all mappings EAGER is not a solution: Hibernate can use secondary selects, producing N+1 or fetching too much.

## Open EntityManager in View

Boot MVC JPA apps normally keep an EntityManager open across request rendering by default. This is not the same as a single business transaction. JSON serialization can trigger extra DB reads outside the service transaction, making latency unpredictable and data views inconsistent. Prefer explicit fetch plans and DTO mapping, and consider disabling OSIV:

```properties
spring.jpa.open-in-view=false
```

Disable only when service boundaries and queries are ready; regression-test endpoints for missing associations.

## Choosing a fetch plan

| Need | Choice |
|---|---|
| Employee detail and department | To-one fetch join or entity graph |
| Summary listing | DTO projection of just needed columns |
| Many employees plus collections | Batch fetch or two-step select IDs then fetch |
| Bulk export | Projection with bounded batches |
| No department needed | Leave lazy association unaccessed |

Use [N+1 solutions](n-plus-one-problem.md) to verify actual SQL. An entity graph changes a query's fetch plan; it does not promise one SQL statement. A fetch graph treats unspecified attributes as lazy in graph semantics, whereas load graph retains mapped defaults. Provider may fetch extra data.

## Interview Answer

Lazy defers loading if supported; eager requires loading but doesn't guarantee a join. I choose fetch plans per use case and convert to DTO inside the transaction, rather than exposing entities or relying on OSIV.

[Hibernate fetching](https://docs.hibernate.org/orm/7.4/userguide/html_single/) · [Boot OSIV](https://docs.spring.io/spring-boot/4.1/reference/data/sql.html)

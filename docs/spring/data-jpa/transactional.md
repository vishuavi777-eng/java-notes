# `@Transactional`

## What problem does it solve?

A department assignment or task update may involve multiple SQL operations. If one fails, a local database transaction must not leave half the use case committed. The service defines the unit of work.

| ACID | Practical meaning |
|---|---|
| Atomicity | All database changes in the unit commit or roll back |
| Consistency | Constraints and correct business logic preserve invariants |
| Isolation | Concurrent transactions see data according to isolation/locking rules |
| Durability | Committed changes survive failures under database guarantees |

A local transaction covers its enlisted resources, not a remote Employee/Task HTTP request or a message broker by magic.

## How Spring actually works

![Transaction proxy flow](../../assets/diagrams/jpa-transaction-proxy.svg)

1. Caller obtains a Spring-managed service proxy. Transaction advice reads metadata from method/class.
2. Transaction interceptor requests a transaction from PlatformTransactionManager (commonly JpaTransactionManager for local JPA).
3. Depending on propagation, it starts a physical transaction or joins an existing one. Resources such as the EntityManager and JDBC connection are associated with the current execution thread for imperative transactions; acquisition may be lazy.
4. Target method loads/manipulates managed entities; repository methods participate in the transaction.
5. At the owning outer boundary, the manager completes the transaction. Normal commit typically flushes first; rollback undoes uncommitted database effects. Commit itself can fail.
6. Resources are cleaned up and released; outer suspended context resumes if applicable.

```java
@Transactional
public void assignTask(Long taskId, Long employeeId) {
    Task task = taskRepository.findById(taskId).orElseThrow();
    Employee employee = employeeRepository.findById(employeeId).orElseThrow();
    task.assignTo(employee);
}
```

This is a single-database teaching scenario. If Employee lives in another service, use an ID and separate consistency design, not a cross-service JPA relation.

## Rollback rules

| Situation crossing the proxy | Default outcome |
|---|---|
| Normal return | Commit at owning boundary, unless rollback-only |
| RuntimeException / Error | Rollback |
| Checked exception | Commit unless a configured rule says rollback |
| Checked exception with rollbackFor | Rollback |
| Caught exception | Spring interceptor may not see it; already rollback-only still cannot commit |

```java
@Transactional(rollbackFor = IOException.class)
public void importEmployees() throws IOException {
    // database work and checked failure
}
```

Use type-safe rules, not overly broad string matches. Spring also supports global rollback policy customization (e.g. ALL_EXCEPTIONS since Framework 6.2); the table describes the conventional default. A persistence exception can leave the underlying transaction marked rollback-only even if caught. If inner REQUIRED marks rollback-only and outer returns normally, the outer boundary may throw UnexpectedRollbackException. Do not swallow errors to make the API claim success.

## Proxy limitations

- Calling this.inner() within the target bypasses Spring proxy advice, so inner annotations (including REQUIRES_NEW) are not applied on that call. The outer transaction still exists if opened.
- Private/static methods cannot be advised by ordinary proxy interception. Final methods cannot be overridden by class proxies; interface proxies intercept calls through their interface. Public non-final service entry methods are the clearest portable convention.
- Do not instantiate a transactional service with new or rely on proxy advice during initialization. Inject a separate bean or use TransactionTemplate for explicit boundaries.
- Imperative transaction context does not automatically travel to a new thread, @Async task or remote process. Reactive transaction management is a separate model.

See [Spring AOP](../core/aop-and-proxies.md).

## Read only, timeout and programmatic control

```java
@Transactional(readOnly = true)
public EmployeeSummary getEmployee(long id) {
    Employee employee = repository.findById(id).orElseThrow();
    return new EmployeeSummary(employee.getId(), employee.getName());
}
```

readOnly is a hint, not an authorization mechanism or universal database write prohibition. Hibernate integration can adjust flush mode and tracking. Timeout and isolation apply to newly started transactions when supported. Use TransactionTemplate.execute(status -> ...) for an explicit boundary (including retries at an outer non-transactional caller), not manual commit on a Spring-managed connection.

## Production boundaries

Keep transactions short. Slow network calls hold resources and may hold locks; avoid large loops and long HTTP calls inside a write transaction. A transactional outbox records an event alongside local DB changes, then a separate relay sends it reliably with deduplication. AFTER_COMMIT listeners alone are not a durable delivery guarantee.

## Interview Answer

Spring uses transaction advice on a managed proxy to open or join a transaction, run the service and complete it at the owning boundary. I place annotation on business use cases, understand rollback rules and proxy boundaries, and keep related database changes together without holding a transaction across slow remote operations.

[Spring declarative transactions](https://docs.spring.io/spring-framework/reference/7.0/data-access/transaction/declarative.html) · [Transaction propagation](propagation-isolation.md)

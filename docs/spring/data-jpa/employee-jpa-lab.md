# Hands-on Employee JPA and Transactions Lab

## Goal

Extend the previous in-memory [Employee REST lab](../rest-api/employee-api-lab.md) concept into relational persistence. This is a separate command-line project, so we can observe SQL without HTTP noise. Department is a local entity, not a remote microservice. Java 17 / Boot 4.1.0 with Hibernate, Spring Data JPA and H2 (disposable in-memory DB).

[Complete Maven source project](https://github.com/vishuavi777-eng/java-notes/tree/docs/technical-refactoring/examples/spring-employee-jpa)

```bash
cd examples/spring-employee-jpa
mvn spring-boot:run
```

Prerequisites: JDK 17+, Maven 3.6.3+ and dependency access. No wrapper or credentials are included. The app starts as a CLI, creates the H2 schema, executes assertions in the runner, and finishes. Do not reuse create-drop against real data.

## Model and data

Department has an inverse employee collection; Employee owns the required department FK and has a nullable Long @Version. The runner seeds Asha in Engineering and Ravi in Operations in one transaction. Injected service calls go through a proxy; the runner itself has no encompassing transaction. Each scenario gets a fresh context.

| Step | What the service does | Expected observation |
|---|---|---|
| A | find same ID twice; change name without save | Same managed object; UPDATE at flush; next transaction sees Asha Rao |
| B | Change to Temporary name, flush, throw runtime exception | UPDATE logged, exception crosses proxy; next transaction still sees Asha Rao |
| C | Load both employees then access distinct departments | 3 prepared statements: one list and two department SELECTs |
| D | Fetch join department before mapping | 1 prepared statement; same DTO results |
| E | Read detached employee, commit newer edit, merge stale object | Optimistic conflict; newer name remains |

Counts are expected for this small data set, with L2 cache and batch fetching disabled, not general performance guarantees. Hibernate statistics count prepared statements between the runner's resets, including any other statements if you modify the scenario.

## Walk through the source

```java
@Transactional
public void rename(long id, String name) {
    Employee employee = findEmployee(id);
    if (employee != findEmployee(id)) throw new AssertionError("Identity map broken");
    employee.rename(name);
}
```

The context tracks the changed instance. The versioned UPDATE includes original version in the WHERE predicate. When the proxy completes the transaction successfully the new name becomes visible to a fresh transaction.

```java
@Transactional
public void renameAndRollBack(long id, String name) {
    Employee employee = findEmployee(id);
    employee.rename(name);
    entityManager.flush();
    throw new LabRollbackException();
}
```

The actual source also logs the flush. The runner catches the exception outside the proxy; it checks the old value in a new transaction. This is the difference between flushed SQL and a committed change.

```java
@Query("select e from Employee e join fetch e.department order by e.id")
List<Employee> findAllWithDepartments();
```

Step D reads the same data as step C, but uses a fetch plan before mapping each employee to a summary DTO.

## Explore further

- Detach an employee before rename (adjust the runner expectation to the original name); no tracked update should occur.
- Remove the rollback exception (adjust expected name and runner flow); compare SQL and committed value.
- Assign both employees to one department; adjust statement assertion to 2 vs 1 and explain identity reuse.
- Replace fetch join with @EntityGraph, count statements again, and inspect query shape.
- Try pessimistic locking with two independently started transactions on a real dedicated database; add bounded timeout and assertions rather than assuming H2 mirrors MySQL.

## Verification limitations

Java source syntax, Maven XML and configuration are checked separately. Maven/Spring dependencies are not available here, so the lab has not been compiled against them or run. The assertions describe expected behavior and can detect runtime discrepancies; no SQL counts or database outcomes have been experimentally observed in this environment. Integration tests and real-DB Testcontainers are a later testing milestone.

# Repository Test

## Purpose

A mock repository cannot prove that SQL, ORM mappings or constraints work. Use @DataJpaTest for a focused JPA slice with a test database. Boot 4.1 import is org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest and starter is spring-boot-starter-data-jpa-test.

```java
@DataJpaTest
class EmployeeRepositoryTest {
    @Autowired EmployeeRepository repository;
    @PersistenceContext EntityManager em;

    @Test
    void findsEmployeeIgnoringCase() {
        Long id = repository.saveAndFlush(new Employee("Asha")).getId();
        em.clear();

        Employee found = repository
            .findFirstByNameIgnoreCaseOrderByIdAsc("aSHA").orElseThrow();
        assertEquals(id, found.getId());
        assertEquals("Asha", found.getName());
    }
}
```

DataJpaTest configures JPA test infrastructure and generally an embedded DB when available under default replacement rules; test transactions roll back by default. flush sends SQL, clear detaches managed objects, so a read verifies persistence rather than merely the identity map. A constraint error can happen at persist, flush or commit; scope assertion to actual database operation. After a failed flush, don't continue using that transaction.

## Important checks

- Derived/JPQL/native query correctness including no matches and case boundaries.
- Required columns, unique/FK constraints, entity relationships and cascade.
- Stable sorting and pagination with ties; query count/SQL performance on realistic data.
- Optimistic version conflicts, isolation and locks need separate transactions, not just two calls within the same context. See [JPA lessons](../data-jpa/index.md).

H2 is quick, but does not prove MySQL/PostgreSQL dialect, locking or case collation. Use target-engine Testcontainers for database-specific behavior. Never target production. @AutoConfigureTestDatabase(replace = NONE) can keep explicitly configured test data source; check Boot replacement rules and use dedicated config. @Commit or TestTransaction can verify commit semantics but require cleanup.

## Interview Answer

DataJpaTest verifies mappings and queries using a real test DB. I persist/flush, clear and query, assert actual rows and use default rollback for isolation. For production-specific SQL or locks I test the real engine.

[Boot JPA testing](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html) · [Testcontainers](testcontainers.md)

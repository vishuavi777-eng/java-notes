# Hibernate Performance, Batching and Schema Management

## Configuration and real database setup

For the local lab use the Boot 4.1 data-jpa starter plus H2 runtime driver. For MySQL use com.mysql:mysql-connector-j instead, with external environment configuration:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
```

Credentials stay outside Git. Boot configures DataSource (usually HikariCP when available), Hibernate EntityManagerFactory and transaction manager; Hibernate can typically determine dialect from JDBC metadata. Do not force a dialect from a different DB/version.

| ddl-auto | Effect |
|---|---|
| none | No schema generation/validation |
| validate | Verify mappings against schema |
| update | Attempt schema updates; not a controlled migration |
| create | Create schema, replacing existing objects |
| create-drop | Create and drop on shutdown |

Use Flyway/Liquibase migrations and validate or none in production. Never point a create/create-drop learning profile at real data. Persistent DB unique constraints, FK constraints and indexes matter more than Java pre-checks. H2 is useful for local learning but does not reproduce all MySQL locking, SQL or type behavior.

## Write batching

```properties
spring.jpa.properties.hibernate.jdbc.batch_size=25
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true
```

These options enable/group compatible SQL statements; measure rather than assuming performance. IDENTITY insert generation prevents Hibernate JDBC insert batching. saveAll is a loop over saves, not a single bulk insert. A sequence can allocate identifiers before insertion on a DB that supports it.

```java
@Transactional
public void importRows(List<EmployeeInput> rows) {
    for (int i = 0; i < rows.size(); i++) {
        EmployeeInput input = rows.get(i);
        em.persist(new Employee(input.name(), input.email()));
        if ((i + 1) % 25 == 0) {
            em.flush();
            em.clear();
        }
    }
}
```

Fragment for the Employee entity from the mapping lesson. Flush and clear cap managed-object memory, not transaction size; the final remainder flushes at commit. For huge imports, chunk transactions from an external orchestrator and choose explicit restart/idempotency/error semantics; partial commits change atomicity. Bulk JPQL DML is a separate operation.

## Read performance

Use use-case projections, bounded pagination, proper association fetch plans and indexes matching predicates/order. EXPLAIN on target DB reveals scan, joins and index choice. Avoid over-indexing, huge IN lists, unbounded findAll, holding locks during remote requests, and expensive count queries. Cache only when consistency requirements allow it; see [cache layers](persistence-context.md#cache-layers).

## Observe safely

```properties
# Local diagnosis only
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.orm.jdbc.bind=TRACE
spring.jpa.properties.hibernate.generate_statistics=true
```

Bind logs may reveal email, credentials or other sensitive values; never enable blindly in production. Hibernate statistics, datasource pool metrics, application timing and slow query logs help isolate connection-wait vs SQL vs mapping cost. Test query counts and actual database semantics; measure lock waits, deadlocks and retry rate.

## Interview Answer

I start with correct transactions and constraints, then measure SQL count, execution plan, data volume and connection usage. I choose projections, fetch plans, batching and indexes based on evidence. Production schemas use versioned migrations, not automatic destructive DDL.

[Boot SQL databases](https://docs.spring.io/spring-boot/4.1/reference/data/sql.html) · [Hibernate ORM guide](https://docs.hibernate.org/orm/7.4/userguide/html_single/)

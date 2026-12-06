# Data Access with Spring Data JPA

## Definition

Object-relational mapping (ORM) translates object state and relationships into relational operations. JPA (Jakarta Persistence) defines the mapping and entity lifecycle contract; Hibernate is an implementation; Spring Data JPA removes repetitive repository code. They do not replace SQL knowledge.

| Layer | Responsibility |
|---|---|
| JDBC | Connections, prepared statements, result sets, database driver |
| Jakarta Persistence | Entity mapping, EntityManager, JPQL, persistence lifecycle and locks |
| Hibernate ORM | Implements JPA, generates SQL, tracks changes, manages fetching and caches |
| Spring Data JPA | Generates repository proxies, query methods, pagination and projections |
| Spring ORM / Boot | Transaction integration, dependency management, data source and EntityManagerFactory configuration |
| Database | Executes SQL, enforces constraints, isolation and durability |

An Employee service call crosses these layers: service transaction proxy → repository proxy → EntityManager/Hibernate → JDBC connection → database. The result becomes an entity or projection. Convert it to a DTO before leaving the service.

## Learning sequence

1. [Entity mapping and repository](entity-and-repository.md): annotations, identity and bootstrapping.
2. [Repository interfaces](crudrepository-vs-jparepository.md): what each adds.
3. [Persistence context and lifecycle](persistence-context.md): managed state, save, dirty checking, flush, caches.
4. [Relationships and cascade](relationships.md): foreign keys, ownership, lifecycle.
5. [Transactions](transactional.md): ACID, proxies, rollback and service boundaries.
6. [Propagation and isolation](propagation-isolation.md): concurrent database transactions.
7. [Concurrent writes and locks](locking.md): version checks, database locks, conflict handling.
8. [Lazy versus eager](lazy-vs-eager-loading.md) and [N+1 problem](n-plus-one-problem.md).
9. [Queries and pagination](query-methods.md): JPQL, SQL, specifications and bulk updates.
10. [Production performance](performance-and-schema.md): batching, schema migrations, observability.
11. [Employee persistence lab](employee-jpa-lab.md): follow SQL, verify rollback, detect N+1 and conflicts.

## Project boundary

The local Employee and Department example uses its own database to demonstrate associations. In actual independent Employee and Task microservices, Task should normally store an employee ID (not a JPA association to a different service's database). Transactions here cover a single database; distributed consistency needs explicit coordination, not one local annotation.

## Interview Answer

JPA defines persistence APIs. Hibernate implements those APIs and uses JDBC to execute SQL. Spring Data JPA builds repository implementations, while Spring manages transaction boundaries. The database still determines query performance and concurrency guarantees.

[Official Spring Boot SQL data access](https://docs.spring.io/spring-boot/4.1/reference/data/sql.html) · [Jakarta Persistence 3.2](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2.html)

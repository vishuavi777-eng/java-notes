# Entity and Repository

## Definition

An entity is an object with persistent identity. A repository abstracts data access for an aggregate or query use case. An entity is neither a database row at every instant nor a DTO for an API.

## Mapping an Employee

```java
import jakarta.persistence.*;

@Entity
@Table(name = "employees",
       uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Version
    private Long version;

    protected Employee() { }

    public Employee(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public void rename(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
}
```

Use Jakarta imports (not old javax.persistence) on Boot 4.1. Place the annotation on fields or getters consistently; the location of @Id ordinarily chooses access strategy. JPA requires a public/protected no-argument constructor; avoid final entity classes/methods for portable proxy use. Use records for DTOs, not ordinary entities.

| Mapping | Meaning |
|---|---|
| @Entity / @Table | Entity name for JPQL / physical table name |
| @Id / @EmbeddedId | Simple / composite identifier (or use @IdClass) |
| @GeneratedValue | Generated primary key |
| @Column | Column mapping and schema generation metadata |
| @Transient | Not persisted by JPA |
| @Enumerated(EnumType.STRING) | Store enum name, not ordinal; renaming requires migration |
| @Embeddable / @Embedded | Value object stored as columns of owner |
| @ElementCollection | Values without independent entity identity in collection table |
| @Convert | AttributeConverter translates value between Java and DB representation |
| @Version | Optimistic conflict detection |

Annotations such as nullable/unique describe mapping/schema generation; a production migration must actually create corresponding DB constraints. API validation is different. Never rely on checking existsByEmail alone for uniqueness under concurrency.

## Identifier strategies

| Strategy | How | Trade-off |
|---|---|---|
| IDENTITY | DB generates ID on INSERT | Often requires early insert; Hibernate cannot JDBC-batch identity inserts |
| SEQUENCE | Allocate IDs from DB sequence | Supports allocation and batching; DB must support sequences |
| TABLE | Provider uses ID table | Extra contention; less common |
| UUID | Provider creates UUID | Distributed generation, larger indexes; DB representation matters |
| AUTO | Provider selects strategy | Do not assume the same result on every DB |

For assigned IDs, tell Spring Data how to detect a new entity (see [persistence context](persistence-context.md)). Equality/hash code need a stable policy: generated IDs change from null to assigned, so do not use mutable ID hash codes for entities placed in a HashSet before persist. Avoid including lazy associations or all mutable fields in equals, hashCode and toString.

## Repository and startup internals

```java
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
}
```

1. Boot's data JPA starter brings Spring ORM, Spring Data and Hibernate. Configure a JDBC driver plus datasource.
2. Entity scanning discovers mapped classes; EntityManagerFactory holds shared mapping metadata.
3. Repository scanning discovers interfaces; Spring Data creates proxies backed by repository implementations such as SimpleJpaRepository and query interceptors.
4. A CRUD call delegates to EntityManager; query methods are parsed/validated and executed using JPA. Transaction manager binds resources for a transaction. A shared injected EntityManager proxy resolves the appropriate context, not one global mutable session.

Boot scans below the application package by default. If repositories/entities are elsewhere, configure scanning explicitly. A missing repository bean may instead mean package scanning or auto-configuration failed; inspect startup logs.

## Common Repository Methods

findById returns Optional; getReferenceById may return a lazy reference and fail later if missing; findAll can be unbounded; save may persist or merge; delete and bulk delete differ. See [queries](query-methods.md) and [repository interfaces](crudrepository-vs-jparepository.md).

## Lifecycle callbacks and auditing

JPA callbacks @PrePersist, @PostPersist, @PreUpdate, @PostUpdate, @PreRemove, @PostRemove and @PostLoad handle lifecycle events. Do not assume a setter immediately fires a callback or use callbacks to publish reliable external events. Bulk JPQL updates bypass ordinary entity lifecycle callbacks. Spring Data auditing uses @EnableJpaAuditing, AuditingEntityListener, @CreatedDate, @LastModifiedDate and optionally AuditorAware with @CreatedBy/@LastModifiedBy. For full revision history consider Envers separately.

## Interview Answer

An entity has identity and mapping information; the repository proxy provides persistence operations. I use a service transaction to manage the full use case, enforce database constraints, and map entities to API DTOs.

[Jakarta Persistence specification](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2.html) · [Boot entity scanning](https://docs.spring.io/spring-boot/4.1/reference/data/sql.html)

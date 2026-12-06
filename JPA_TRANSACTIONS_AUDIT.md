# Milestone 6 — Spring Data JPA, Hibernate and Transactions

## Scope and sources

Compared the six canonical JPA pages, the four existing technical-interview-prep pages (theory, compact notes, visual revision, tutorial), Spring quick revision and tracker against the original Branch · Spring Boot Interview Prep conversation (JPA section: JDBC/ORM, mapping, repository internals, persistence context/states, dirty checking/flush, transaction/proxy mechanics, relationships/cascade, N+1, locking and query/optimization backlog). The older deep notes already explained many core ideas; the issue was short canonical pages, uneven depth and duplicated explanations. The original transcript is not published. Java 17 and Boot 4.1.0 match the learning project, not a claim about the current patch release. Boot manages Hibernate; official Boot 4.1 dependency coordinates and Hibernate 7.4 guide support version-sensitive details.

| Concept | Baseline | Revised canonical destination |
|---|---|---|
| JDBC/JPA/Hibernate/Spring Data roles | Partial canonical; adequate in deep notes | [Overview](docs/spring/data-jpa/index.md) |
| Entity mapping, ids, access, equality, constraints | Partial; limited generated ID details | [Entity and repository](docs/spring/data-jpa/entity-and-repository.md) |
| Repository proxy, scan, entity manager factory | Partial | [Entity and repository](docs/spring/data-jpa/entity-and-repository.md) |
| Interface hierarchy | Inaccurate: sorting interface shown extending CRUD | [Repository interfaces](docs/spring/data-jpa/crudrepository-vs-jparepository.md) |
| Persistence context, identity map and entity states | Duplicate in interview notes; no canonical lesson | [Persistence context](docs/spring/data-jpa/persistence-context.md) |
| persist/merge/save, assigned ID newness, dirty checking | Partial in deep notes; missing standalone | [Persistence context](docs/spring/data-jpa/persistence-context.md) |
| Flush versus commit, modes, early IDENTITY insert | Partial; prior diagram retained | [Persistence context](docs/spring/data-jpa/persistence-context.md) |
| L1/L2/query cache and invalidation | Partial; no comparison in canonical | [Persistence context](docs/spring/data-jpa/persistence-context.md) |
| Relationships, ownership, mappedBy, join tables | Partial; scattered deep notes | [Relationships](docs/spring/data-jpa/relationships.md) |
| Cascade types, orphan removal, DB cascade | Partial; no canonical lesson | [Relationships](docs/spring/data-jpa/relationships.md) |
| Proxy, transaction manager and ACID | Partial in canonical | [Transactional](docs/spring/data-jpa/transactional.md) |
| Checked/runtime rollback, readOnly, self-invocation | Partial | [Transactional](docs/spring/data-jpa/transactional.md) |
| All seven propagation modes, rollback-only, pool pressure, savepoint limitations | Partial: three modes summarized elsewhere | [Propagation and isolation](docs/spring/data-jpa/propagation-isolation.md) |
| Isolation levels, anomalies, lost update/write skew, DB variation | Partial | [Propagation and isolation](docs/spring/data-jpa/propagation-isolation.md) |
| Optimistic version, stale client edit, pessimistic locks | Partial; no canonical lesson | [Locking](docs/spring/data-jpa/locking.md) |
| LAZY/EAGER defaults, proxy, OSIV, fetch graphs | Partial; oversimplified eager/lazy wording | [Lazy vs eager](docs/spring/data-jpa/lazy-vs-eager-loading.md) |
| N+1 count and fixes, to-many pagination | Partial | [N+1](docs/spring/data-jpa/n-plus-one-problem.md) |
| Derived properties, JPQL/native, specifications, projections | Partial | [Query methods](docs/spring/data-jpa/query-methods.md) |
| Page/Slice, keyset, bulk DML context/version/callbacks | Partial | [Query methods](docs/spring/data-jpa/query-methods.md) |
| Lifecycle callbacks, auditing | Partial | [Entity and repository](docs/spring/data-jpa/entity-and-repository.md) |
| Hikari/DataSource, DDL modes, DB migrations, batching, indexes, stats | Partial or missing | [Performance and schema](docs/spring/data-jpa/performance-and-schema.md) |
| Practical demonstration | Manual inline lab already existed; no checked-in source or assertions | [Employee JPA lab](docs/spring/data-jpa/employee-jpa-lab.md) |

## Changes

Six canonical pages rewritten. Seven new lessons, five new SVG diagrams, one existing flush diagram reused. Four technical-interview-prep pages retain their useful content and link to the canonical path; the older inline lab is identified as an alternate manual version. Updated quick revision, study tracker and navigation; kept old URLs and tracker labels. The new standalone Java 17 / Boot 4.1.0 Maven CLI lab includes the original Employee/Department scenario with explicit assertions for identity reuse, dirty checking, flush rollback, three versus one statements (expected under configured isolated conditions), and stale edit rejection. It is a separate project, not a change to your actual Employee/Task services or the previous REST example.

## Verification and limitations

MkDocs strict build and SVG/XML parsing are checked in this milestone. Java syntax checked using available Java 21 compiler with Java 17 language level. Maven/Spring dependencies unavailable: no dependency compilation, actual H2 run, SQL count or locking test observed. The lab runner contains assertions designed to validate those claims locally. No real MySQL runtime, multi-user load test or manual browser rendering. Original page paths retained but rewritten heading anchors may differ. Security/JWT, integration testing, distributed transactions and broker delivery remain separate; advanced provider-specific mappings/caching and real DB benchmarks are future extensions.

## References

- [Boot 4.1 SQL databases](https://docs.spring.io/spring-boot/4.1/reference/data/sql.html)
- [Boot 4.1.0 dependency BOM](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-dependencies/4.1.0)
- [Jakarta Persistence 3.2](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2.html)
- [Hibernate ORM 7.4](https://docs.hibernate.org/orm/7.4/userguide/html_single/)
- [Spring Data JPA reference](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring transaction propagation](https://docs.spring.io/spring-framework/reference/7.0/data-access/transaction/declarative/tx-propagation.html)
- [MySQL isolation](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html)

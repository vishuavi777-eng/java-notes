# N+1 Query Problem

## Definition

A query fetches N rows, then code triggers additional queries individually for associated data. With 100 employees in 100 distinct departments, an uncached lazy to-one loop may issue 101 SELECTs, instead of one suitable join. Shared departments, batching, and caches change the count. EAGER can also produce secondary queries.

![N+1 versus join](../../assets/diagrams/jpa-n-plus-one.svg)

```java
@Transactional(readOnly = true)
public List<EmployeeSummary> list() {
    return repository.findAll().stream()
        .map(e -> new EmployeeSummary(e.getName(), e.getDepartment().getName()))
        .toList();
}
```

The loop can still trigger SQL even if rewritten as a Stream. N+1 is not a Java loop problem; the query did not fetch the data the use case consumes.

## Fixes and trade-offs

```java
@Query("select e from Employee e join fetch e.department")
List<Employee> findAllWithDepartments();

@EntityGraph(attributePaths = "department")
List<Employee> findAllByOrderByIdAsc();
```

For a nullable association, left join fetch preserves employees without a department; inner join excludes them. A DTO query reads only needed fields:

```java
@Query("select new com.example.EmployeeSummary(e.name, d.name) " +
       "from Employee e join e.department d")
List<EmployeeSummary> findSummaries();
```

Use the actual fully qualified record/class name. DTOs do not become managed entities.

| Technique | Benefit | Risk |
|---|---|---|
| Fetch join | Load entity and association together | Row multiplication for collections |
| EntityGraph | Per-use-case fetch plan | Provider chooses SQL, may fetch extra |
| DTO projection | Less data and no entity tracking for scalar DTO | Cannot edit as managed entity |
| Batch fetching | Group lazy loads into IN queries | Still extra queries; batch size trade-off |
| Subselect fetching (Hibernate) | Load collections for group of parents | Scope/SQL may be bigger than intended |

Hibernate supports default_batch_fetch_size and @BatchSize. For 100 unique associations and batch size 20, roughly one main query plus five batch queries may be possible; exact behavior depends on provider and access pattern. Do not confuse fetch batching (SELECT) with JDBC write batching.

## Pagination and collections

Joining one-to-many expands SQL rows. Paginating the multiplied rows can lose or truncate parent results; Hibernate may paginate in memory instead. Do not combine pageable with to-many fetch join blindly. Use stable ID page first, then fetch graph for those IDs in a second query and restore page order; or project a suitably grouped response. Add an explicit count query when needed. Multiple fetched collections may explode rows or fail for multiple bags; split the queries. To-one joins do not multiply a parent if constraints enforce cardinality.

## Detect and verify

1. Use a fresh context for each scenario, clear caches or understand their effects.
2. Enable SQL logs locally and optionally Hibernate statistics; count SELECTs around the same operation.
3. Seed different departments to avoid first-level cache masking the issue.
4. Inspect SQL row count, query plans, transfer size and latency, not only number of statements.
5. Add a query-count regression test for important paths; see the [lab](employee-jpa-lab.md).

## Interview Answer

N+1 is one list query followed by individual association queries. I reproduce it with SQL counts, select the smallest useful fetch plan or projection, and verify it on realistic data. I never fix every relation by making it eager.

[Hibernate fetching and batching](https://docs.hibernate.org/orm/7.4/userguide/html_single/)

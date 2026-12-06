# Repository Query Methods, JPQL, SQL and Pagination

## Choose the simplest query that expresses intent

```java
interface EmployeeRepository extends JpaRepository<Employee, Long>,
        JpaSpecificationExecutor<Employee> {
    Optional<Employee> findByEmail(String email);
    List<Employee> findByDepartment_NameOrderByNameAsc(String departmentName);
    Page<Employee> findByNameContainingIgnoreCase(String text, Pageable pageable);

    @Query("select e from Employee e where e.department.id = :id")
    List<Employee> inDepartment(@Param("id") long id);

    @Query(value = "select * from employees where department_id = :id",
           nativeQuery = true)
    List<Employee> inDepartmentNative(@Param("id") long id);
}
```

Derived methods parse property paths and keywords (And, Or, Between, In, IsNull, Containing, OrderBy). Underscore can disambiguate traversal. Invalid property names often fail at query creation/startup. Use parameters, not concatenated user input; validate sort fields and native query requirements.

| Query style | Best fit | Caution |
|---|---|---|
| Derived | Short common condition | Long names become difficult |
| JPQL | Entity-based join, filtering, aggregation | Uses entity and attribute names, not physical table names |
| Native SQL | DB-specific functions, CTEs, window functions | Mapping, count query and portability |
| Criteria / Specification | Composable dynamic filters | Verbose; avoid unwanted joins/count behavior |
| Query by Example | Matching a simple probe | Limited complex logic |
| Custom repository fragment | Complex optimized SQL or provider behavior | More code and tests |

```java
Specification<Employee> departmentIs(long id) {
    return (root, query, cb) -> cb.equal(root.get("department").get("id"), id);
}
// Combine optional filters, then repository.findAll(spec, pageable).
```

## Projections

Interface projection maps accessor names (e.g. getName) to selected values. A closed projection can allow query optimization; open expressions may need entity state. DTO/record constructor projection is explicit:

```java
// record EmployeeSummary(String name, String department) in com.example
@Query("select new com.example.EmployeeSummary(e.name, d.name) " +
       "from Employee e join e.department d")
List<EmployeeSummary> findSummaries();
```

With native SQL, alias/interface mapping or DTO constructor/result mapping must match types and column order as appropriate. Nested projections can cause joins; verify selected columns.

## Pagination and sorting

```java
Pageable pageable = PageRequest.of(0, 25,
        Sort.by("name").ascending().and(Sort.by("id")));
Page<Employee> page = repository.findByNameContainingIgnoreCase("a", pageable);
```

| Result | Meaning |
|---|---|
| List | Results; no total metadata |
| Page | Content, total elements/pages; may execute count query |
| Slice | Content and whether another slice exists; avoids total count |
| Window + ScrollPosition | Iterative scrolling when supported by query style |

Page is zero-indexed; cap size at API boundary. Use stable unique tie-breaker (id), especially for nonunique names. Offset cost grows on deep pages; concurrent inserts/deletes can shift positions. Keyset uses last sort key (e.g. where name > :name OR name = :name AND id > :id). Index accordingly, use stable non-null sort keys and include sort fields in projection. Query plans and count cost matter.

## Bulk changes and transaction boundaries

```java
@Modifying(flushAutomatically = true, clearAutomatically = true)
@Query("update Employee e set e.name = :name, e.version = e.version + 1 " +
       "where e.id = :id and e.version = :expected")
int renameIfVersion(@Param("id") long id, @Param("name") String name,
                    @Param("expected") long expected);
```

Illustrative versioned Employee mapping. Call in a write transaction; return 1 for success, 0 for stale/missing. Bulk JPQL DML bypasses regular dirty checking, version handling, callbacks and entity cascades. Explicitly update/check version if required. Flushing before clearing protects pending changes; clearing detaches all entities. Declared query methods need an appropriate transaction boundary, unlike inherited CRUD defaults. Do not confuse @Modifying with transaction creation.

## Interview Answer

I use derived methods for small queries, JPQL for entity joins and projections, native SQL for DB-specific needs, and specifications for dynamic filtering. I use stable bounded paging and inspect counts and plans. Bulk DML must synchronize or clear stale context and handle version checks explicitly.

[Spring Data JPA query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) · [Projections](https://docs.spring.io/spring-data/jpa/reference/repositories/projections.html) · [Specifications](https://docs.spring.io/spring-data/jpa/reference/jpa/specifications.html)

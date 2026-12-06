# CrudRepository vs JpaRepository

## Definition and interface hierarchy

Modern Spring Data (3.x onward, including Boot 4.1) separates sorting repositories from CRUD interfaces. PagingAndSortingRepository does **not** extend CrudRepository. List variants return List instead of Iterable for applicable methods.

| Interface | Main capabilities |
|---|---|
| `Repository<T, ID>` | Marker; selectively expose operations |
| CrudRepository | save, saveAll, findById, findAll, existsById, count, delete |
| ListCrudRepository | CRUD with List return types for relevant operations |
| PagingAndSortingRepository | findAll(Pageable), findAll(Sort) |
| ListPagingAndSortingRepository | Sorting uses List; paging returns Page |
| JpaRepository | List CRUD + list paging/sorting + JPA flush, saveAndFlush, getReferenceById, batch deletes; also QueryByExampleExecutor |

```java
interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Page<Employee> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
```

Pagination example (zero-based page):

```java
Pageable request = PageRequest.of(0, 20, Sort.by("name").and(Sort.by("id")));
Page<Employee> page = repository.findByNameContainingIgnoreCase("asha", request);
```

## Method choices

| Method | Important semantics |
|---|---|
| save | Newness detection, persist or merge; use returned object |
| saveAll | Multiple saves, not automatically one SQL statement or JDBC batch |
| saveAndFlush | Save then flush pending context changes; not a commit |
| getReferenceById | Reference may defer SELECT and missing-row failure |
| deleteAllInBatch | Bulk DML; can leave persistence context stale and bypass callbacks/cascades |
| findAll | Potentially loads everything; prefer a bounded query for large tables |

Inherited CRUD read methods typically run read-only transactions and write methods use regular transactions. Declared query methods don't automatically inherit that transaction configuration. Put transaction boundaries on the service coordinating the use case; outer transaction settings normally take precedence.

## Interview Answer

CrudRepository gives basic CRUD. Sorting and paging are separate interfaces in modern Spring Data. JpaRepository combines list CRUD, paging/sorting and JPA-specific operations. I use it when the aggregate needs these capabilities, but expose only appropriate methods to callers.

[Spring Data repository definitions](https://docs.spring.io/spring-data/jpa/reference/data-commons/repositories/definition.html) · [JPA transactionality](https://docs.spring.io/spring-data/jpa/reference/jpa/transactions.html)

# Spring Data JPA and Transactions — Deep Preparation

[Canonical JPA roadmap and detailed lessons](../../spring/data-jpa/index.md) · [Checked-in Employee JPA lab](../../spring/data-jpa/employee-jpa-lab.md)

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Transaction diagram](diagrams.md)

Use the [Employee and Department lab](tutorial.md) as you read. You can see the SQL for an update made without a second `save()`, roll back an update after it has been flushed, and compare two ways to read each employee's department.

## 1. JDBC, JPA, Hibernate, and Spring Data JPA

**JDBC** is the Java API for talking to a relational database through a driver. **Jakarta Persistence (JPA)** defines how Java objects map to database rows and how an application works with them using an `EntityManager`. **Hibernate ORM** is a JPA provider that implements those rules and uses JDBC to run SQL. **Spring Data JPA** creates repository implementations from interfaces such as `JpaRepository<Employee, Long>`. A repository delegates persistence work to JPA and can build queries from method names or use queries you provide. Spring Boot supplies the common configuration that connects these parts. [Jakarta Persistence](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2) · [Spring Data JPA query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) · [Hibernate architecture](https://docs.hibernate.org/orm/current/userguide/html_single/#architecture)

## 2. Map an entity to the database

`@Entity` tells JPA that a class can be stored. `@Table` supplies a table name, `@Id` identifies a row, and `@Column` can set a column name or options such as nullability. Add a public or protected no-argument constructor for JPA. When you put `@Id` on a field, JPA normally uses field access, so it reads and writes the fields directly unless you configure another access type.

`@GeneratedValue` controls how IDs are assigned. **IDENTITY** uses a database-generated value from the INSERT, so Hibernate can issue the insert early to get the ID. **SEQUENCE** gets IDs from a database sequence and can allocate them before inserts. **AUTO** lets the provider choose a strategy. Choose based on the database and how the application writes rows. Align annotations with the real schema. Use database constraints to protect rules such as uniqueness across all writers. [Jakarta Persistence entity mapping](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2) · [Hibernate identifier generators](https://docs.hibernate.org/orm/current/userguide/html_single/#identifiers-generators)

## 3. Persistence context and entity states

The **persistence context** tracks managed entity objects. Within one context, looking up the same entity type and ID can return the same Java object. This is the **first-level cache**. For instance, a second `findById` in the same transaction can reuse the employee it already loaded. A JPQL query can still send SQL even when some results are already in the context. The context reuses the managed objects for those rows. Hibernate can also use an optional second-level cache across contexts when configured. [Jakarta Persistence entity operations](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2) · [Hibernate caching](https://docs.hibernate.org/orm/current/userguide/html_single/#caching)

| State | What it means | How you get there |
| --- | --- | --- |
| New or transient | A Java object that JPA has not started tracking. | Create an employee with `new Employee(...)`. |
| Managed | The current persistence context tracks the entity and can write changes. | Load it in the context, or pass a new entity to `persist()`. |
| Detached | The object still has its values, but the current context is no longer tracking it. | Call `detach()`, clear the context, or let its transaction-scoped context close. |
| Removed | A managed entity is marked for deletion. | Call `remove()` on a managed entity. The delete reaches the database during synchronization. |

### What does repository save do?

Spring Data JPA calls `persist()` for an entity it considers new and `merge()` otherwise. It normally checks a nullable version field first, then the ID when no suitable version field exists. A null value indicates a new entity under that strategy. Applications with assigned IDs can supply their own new-state check, for example through `Persistable`. [Spring Data JPA entity state detection](https://docs.spring.io/spring-data/jpa/reference/jpa/entity-persistence.html)

**Persist** makes a new object managed. **Merge** copies the submitted state to a managed instance and returns that instance. When the submitted object was detached, it stays detached. Use the result of `save()` if a merge may have occurred. For a change to one field, loading the row inside a transaction and changing that field is often clearer than merging an object built from an incomplete request. [Jakarta Persistence merge semantics](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)

## 4. Dirty checking, flush, and commit

**Dirty checking** means Hibernate detects changes to managed entities. Hibernate can compare their current values with saved state or use enhanced change tracking. During a write transaction, changing a managed employee with a setter is enough for Hibernate to write the change at flush time. This works with a transaction managed by Spring or one started explicitly through the JPA API. The annotation is one way to set up that transaction. A detached employee can still be changed in Java, but that change is outside the persistence context until you apply it to a managed entity or merge it. [Hibernate persistence context](https://docs.hibernate.org/orm/current/userguide/html_single/#pc) · [Jakarta Persistence synchronization](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)

**Flush** sends pending changes to the database inside the active transaction. **Commit** finishes the transaction and makes its changes permanent. A database constraint can fail at flush, and some checks can also happen at commit. If a transaction rolls back after flush, the database discards the changes from that transaction. Clear or reload the Java objects before relying on their state after rollback.

| When | What can happen |
| --- | --- |
| The method changes a managed field | Java state changes. SQL can wait until flush. |
| A query needs the pending changes | With the default `AUTO` mode, Hibernate can flush before a query affected by the pending changes. |
| Code calls `flush()` or `saveAndFlush()` | Hibernate synchronizes pending changes in the persistence context. The transaction can still roll back. |
| The transaction completes successfully | Hibernate flushes outstanding changes as needed and the database commits. |

`FlushModeType.COMMIT` calls for synchronization at commit. A provider can still flush earlier. Under that mode, JPA does not define how pending changes affect a query's results. Choose an explicit flush when you need SQL to run at a specific point. [Jakarta Persistence flush modes](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2) · [Hibernate flush behavior](https://docs.hibernate.org/orm/current/userguide/html_single/#flushing)

## 5. Transactions in a Spring service

Put a transaction boundary around a complete business action. For example, assigning an employee to a department may read existing rows, check a rule, and change an association. A service method can keep all those operations in one transaction. Inherited CRUD methods in Spring Data JPA have transaction settings of their own. A surrounding service transaction can join those operations into one unit. Custom query methods do not all get a transaction by default. The lab calls them inside a service transaction. [Spring Data JPA transactionality](https://docs.spring.io/spring-data/jpa/reference/jpa/transactions.html)

**ACID** describes four useful properties of database transactions. **Atomicity** groups writes so they take effect together or roll back together. **Consistency** means the transaction should leave the data valid according to its rules. **Isolation** controls how concurrent transactions affect what each one sees. **Durability** means a committed change survives a failure according to the database's durability guarantees. [MySQL InnoDB and the ACID model](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/mysql-acid.html)

### What the proxy does

1. Another bean calls a transactional service method through the Spring proxy.
2. The proxy starts or joins a transaction. The repository and the service can now work with the same transaction-bound persistence context.
3. The service method runs. On a normal return, the proxy attempts to commit a transaction it started. If the exception matches the rollback rules, it rolls back or marks the shared transaction for rollback.
4. After the boundary ends, a new call can open a new transaction and read the committed database state.

A call such as `this.renameAndRollBack(...)` inside the same service bypasses Spring's default proxy. The inner annotation then does not start a separate transaction. A transaction from the outer method can still be running. Choose the boundary on a method reached through the proxy, or move the inner action to another managed bean when it needs its own boundary. [Spring @Transactional and self-invocation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)

### Rollback rules and read-only

By default, Spring rolls back for an unchecked exception or an `Error` that crosses the transaction boundary. A checked exception does not trigger that default rule. Use a rule such as `rollbackFor = IOException.class` when it should. If you catch the exception inside the method and return normally, the proxy may attempt to commit. This still depends on whether the transaction was already marked rollback-only. Catching a failure outside the proxied method, as the lab does, lets the proxy handle rollback first.

`readOnly = true` tells Spring and the provider that the method is for reading. It can enable optimizations, such as skipping some dirty checking with Hibernate. Treat it as a hint and keep writes out of that method. [Spring rollback rules](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html) · [Read-only transactions](https://docs.spring.io/spring-data/jpa/reference/jpa/transactions.html)

### Propagation, isolation, and locking

**Propagation** is what Spring does when a transactional method is called with a transaction already active. **REQUIRED** joins it or starts one if none exists. Two REQUIRED calls can share the same database transaction, so an inner failure may mark the whole transaction for rollback. **REQUIRES_NEW** starts an independent transaction and suspends the outer one. It can commit independently and usually needs an additional database connection. **NESTED** uses a savepoint when the transaction manager and resource support it. A JDBC savepoint does not rewind managed JPA objects, so check the capabilities of the actual transaction manager before using it. [Spring transaction propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html) · [JpaTransactionManager](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/orm/jpa/JpaTransactionManager.html)

**Isolation** describes which effects of concurrent transactions a database transaction can observe. A **dirty read** sees another transaction's uncommitted change. A **non-repeatable read** finds a different value when rereading the same row. A **phantom read** finds a changed set of rows when repeating a range query. Know the four names from READ UNCOMMITTED through READ COMMITTED, REPEATABLE READ, and SERIALIZABLE. READ COMMITTED prevents dirty reads. REPEATABLE READ also targets stable rereads of the same row. SERIALIZABLE provides the strongest isolation. Details such as snapshots and range locks depend on the database. Check the database behavior before changing isolation in a service. [MySQL InnoDB isolation levels](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-transaction-isolation-levels.html)

**Optimistic locking** uses a version value to detect a conflicting update. With `@Version`, Hibernate can include the old version in the UPDATE condition. If another transaction changed the row, the update fails and the application can ask the client to reload or retry the full operation where safe. **Pessimistic locking** asks the database for a lock during the transaction. Other writers may wait. Use short transactions and decide how to handle timeouts or deadlocks. Spring Data JPA can request a lock mode with `@Lock` on a repository method. [Jakarta Persistence locking and versioning](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2) · [Spring Data JPA locking](https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html)

## 6. Relationships, ownership, and cascade

In the lab, many employees belong to one department. The foreign key is `employees.department_id`. The `Employee.department` field owns the relationship through `@ManyToOne` and `@JoinColumn`. On the other side, `Department.employees` uses `@OneToMany(mappedBy = "department")`. The value of `mappedBy` is the Java field on Employee. JPA uses the owning side to write the foreign key. A helper such as `addEmployee` sets the owning reference and updates the Java collection so both sides agree.

A **one-to-one** association normally has a unique foreign key or a shared primary key. A **many-to-many** association commonly uses a join table. If that join has data of its own, such as the date an employee joined a project, model the join as a separate entity. [Jakarta Persistence relationship mapping](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)

**Cascade** tells JPA to pass an operation to related entities. `PERSIST` can save a new child when its owner is persisted. `MERGE` can copy changes through the association. `REMOVE` deletes related entities when the operation cascades from the owner. `ALL` includes those operations and others. In an employee-to-department relationship, a department belongs to many employees. Give it its own lifecycle so deleting one employee leaves the department available.

**Orphan removal** can delete a privately owned child when it is removed from its parent's one-to-one or one-to-many association. Cascade REMOVE covers removing a parent, while orphan removal also covers removing a child from the relationship. Use these settings for ownership rules in the domain. [Jakarta Persistence cascade and orphan removal](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)

## 7. Lazy loading and the N+1 query problem

**Lazy loading** lets Hibernate fetch related data when the code accesses it. **Eager loading** requires the association to be loaded for the result, and the provider can use a join or extra queries. JPA defaults to eager for to-one relationships and lazy for collections. The lab explicitly uses lazy for Employee's department so the difference is visible. A lazy association can raise `LazyInitializationException` if code needs to load it after the Hibernate session has closed. Fetch the fields for the use case and map to a response DTO while the persistence context is available. [Hibernate fetching and lazy loading](https://docs.hibernate.org/orm/current/userguide/html_single/#fetching)

**N+1** starts with one query for the main list and adds queries when related data is accessed one by one. The lab loads two employees and two different departments, so its lazy path runs three SELECTs. If employees share a department in the same persistence context, Hibernate can reuse it. Check actual SQL or query counts instead of assuming a fixed number.

Pick a fetch plan for each endpoint. **Fetch join** loads a relationship with the main query. An **entity graph** asks JPA to fetch named associations for a query. A **DTO projection** selects the fields needed for the response. **Batch fetching** groups some lazy loads and can help with collections when a join would return too many rows. Avoid pairing collection fetch joins with pagination without checking the SQL. The join can produce multiple rows per root entity, and Hibernate can apply pagination in memory. A page of root IDs followed by a fetch for those IDs is one option. [Spring Data JPA entity graphs](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) · [Hibernate fetching strategies](https://docs.hibernate.org/orm/current/userguide/html_single/#fetching)

**Open Session in View (OSIV)** keeps the persistence context available through web response handling. In Spring Boot's JPA setup this uses Open EntityManager in View. JSON serialization can then trigger extra SQL outside the service method. For an API with explicit service fetch plans, you can set `spring.jpa.open-in-view=false` and return DTOs. [Spring Boot open-in-view](https://docs.spring.io/spring-boot/reference/data/sql.html#data.sql.jpa-and-spring-data.open-entity-manager-in-view)

## 8. Repository query choices, paging, and updates

Use a **derived method** for a simple condition, a **JPQL query** for a readable query using entities and their fields, and **native SQL** when you need a database feature or exact SQL. Native SQL can be used for many queries. It also ties them to table names, SQL dialect, and the result mapping, so moving a schema or switching databases can require more changes. JPQL can express entity relationships directly and lets the provider generate SQL. Check the generated SQL and execution plan when performance matters. [Spring Data JPA query methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)

These are three repository signatures for the same Employee model.

~~~java
Page<Employee> findByDepartment_Name(String name, Pageable pageable);

@Query("select e from Employee e where e.department.name = :name")
List<Employee> findInDepartment(@Param("name") String name);

@Query(value = "select e.* from employees e where e.department_id = :id",
        nativeQuery = true)
List<Employee> findByDepartmentIdWithSql(@Param("id") long id);
~~~

A `Pageable` holds the page number, size, and sort order. A `Page` includes totals and can run a count query. A `Slice` can tell whether there is another slice without asking for a total. A stable sort, such as name followed by ID, gives tied rows a clear order. A Spring Data **Specification** helps build a query from several optional filters. [Paging and sorting](https://docs.spring.io/spring-data/commons/reference/repositories/query-methods-details.html) · [Spring Data JPA Specifications](https://docs.spring.io/spring-data/jpa/reference/jpa/specifications.html)

For a bulk UPDATE or DELETE through `@Query`, use `@Modifying` and a write transaction. It acts directly on rows. Entities already in the persistence context can still hold old data. Plan when to flush pending changes and when to clear or refresh the context. [Spring Data JPA modifying queries](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)

JPA also offers **lifecycle callbacks** such as `@PrePersist` and `@PreUpdate`. Spring Data **auditing** can record when a row was created or changed and who made the change when auditing is configured. Treat those as separate concerns from the database transaction itself. [Spring Data JPA auditing](https://docs.spring.io/spring-data/jpa/reference/auditing.html) · [Jakarta Persistence lifecycle callbacks](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2)

## Explain it aloud

> I put the transaction on the service method. When I load an employee in that transaction, the persistence context tracks it. After I change a field, Hibernate detects the change and sends an UPDATE at flush. The database only keeps it when the transaction commits. For a list that needs each department, I choose a query that fetches the departments and map the result to a DTO inside the service. I check the SQL to see how many queries actually ran.

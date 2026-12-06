# Spring Data JPA and Transactions — Compact Interview Notes

[Canonical JPA roadmap and detailed lessons](../../spring/data-jpa/index.md) · [Checked-in Employee JPA lab](../../spring/data-jpa/employee-jpa-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Transaction diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## JDBC, JPA, Hibernate, and Spring Data JPA

**JDBC** lets Java send SQL to a database through a driver. **JPA** defines how Java objects map to database rows. It gives you APIs such as `EntityManager`. **Hibernate** implements JPA and uses JDBC to run SQL. **Spring Data JPA** creates repositories from interfaces so you can use common methods such as `save` and `findById` and add your own queries.

## Entities and relationships

An **entity** is a Java class that JPA can store. `@Id` marks its primary key, and `@GeneratedValue` can let the database or provider assign it. With **IDENTITY**, Hibernate can insert early to get the generated ID. With a **sequence**, it can get an ID before the insert.

In the Employee and Department model, each employee has one department, so Employee uses `@ManyToOne`. Its `department_id` foreign key makes it the owning side. Department can use `@OneToMany(mappedBy = "department")` to show the relationship from the other side. `mappedBy` names the Java field on Employee. When you change a relationship, set the owning side and keep both Java references in sync. A **one-to-one** relationship generally uses a unique foreign key, and a **many-to-many** relationship commonly uses a join table.

## Persistence context and entity states

The **persistence context** keeps track of managed objects. It acts as a first-level cache. If you look up the same entity by ID again in the same context, Spring Data and Hibernate can reuse the object and avoid a second SELECT. A query can still send SQL to find which rows match. Hibernate can also use an optional **second-level cache** shared across contexts.

- **New or transient** means you created the object in Java and JPA has yet to manage it.
- **Managed** means the current context tracks the object.
- **Detached** means the object is outside the context. You can read values already loaded into it and change it in memory.
- **Removed** means JPA has marked the entity for deletion.

## Save, dirty checking, flush, and commit

Spring Data JPA uses `persist()` when `save()` receives an entity it treats as new. Otherwise it uses `merge()`. Merge copies the state into a managed object. Use the returned object, because the detached object you passed in remains detached.

**Dirty checking** means Hibernate finds changes to managed objects. If a service loads an employee and changes the name in the same write transaction, Hibernate can update the row without another `save()`. The transaction can be opened by Spring or directly through JPA.

**Flush** sends pending SQL to the database. It can happen before a query that needs the changes, before commit, or when you call `flush()`. **Commit** makes the transaction's changes permanent. If the transaction rolls back after flush, the database discards the changes even though you saw the UPDATE in the logs.

## @Transactional and rollback

Use `@Transactional` on a service method when several database actions should succeed or fail together. Spring normally applies it through a **proxy**, an object in front of the service. A call from another bean can pass through the proxy. A direct call from one method to another in the same object skips it, so the inner method's annotation does not start a new transaction for that call.

**ACID** describes what transactions give you. **Atomicity** keeps related writes together. **Consistency** means the data should still follow its rules after the change. **Isolation** controls how concurrent work affects what each transaction sees. **Durability** means committed data is kept even after a failure, according to the database's guarantees.

By default, a runtime exception or an `Error` that leaves the method makes Spring roll back. For a checked exception, you can specify `rollbackFor` when that exception should roll back the transaction. Catching an error inside a method can allow a commit if the transaction has not already been marked for rollback. `readOnly = true` is a hint that the method should only read, and the provider can use it to reduce work.

## Propagation, isolation, and locking

**Propagation** controls how a method uses an existing transaction. **REQUIRED** joins it or starts one if needed. **REQUIRES_NEW** starts a separate transaction that can commit or roll back on its own. **NESTED** uses a savepoint where the transaction manager supports it. A savepoint lets the database roll back to a point inside a transaction.

**Isolation** controls which changes from other transactions a transaction can see. READ UNCOMMITTED can allow dirty reads, which are reads of changes that have yet to commit. READ COMMITTED prevents dirty reads. REPEATABLE READ gives stronger protection when the same row is read again. SERIALIZABLE gives the strongest isolation. Exact behavior depends on the database and the type of read.

**Optimistic locking** uses a version field such as `@Version` to detect a conflicting update. **Pessimistic locking** asks the database to hold a lock while the transaction works. Version checks suit many normal edits. A database lock can suit an operation that must prevent concurrent changes while it runs.

## Cascade and orphan removal

**Cascade** passes an operation to related entities. For example, `CascadeType.PERSIST` can save new children when the parent is saved. Use cascade only for operations the relationship should share. A department has its own lifecycle, so deleting an employee should leave the department available for other employees.

**Orphan removal** deletes a privately owned child when you remove it from its parent's relationship. Cascade REMOVE deletes related children when their parent is deleted. Choose the setting that matches when that child should stop existing.

## Lazy loading and N+1

**Lazy loading** loads related data when the code asks for it. **Eager loading** loads the relationship for the result and can still use separate queries. If the Hibernate session has closed and some lazy data is still missing, reading it can cause `LazyInitializationException`.

**N+1** means one query loads a list and extra queries fetch its related data one item at a time. Check the SQL to see what happened. A fetch join or an entity graph can load relationships for that use case. A DTO projection can read just the fields the response needs. Map to a response DTO while the data is available. In a web app, Open EntityManager in View can let response serialization run extra SQL, so it matters where the application chooses its fetch plan.

## Queries, pagination, and auditing

A **derived query** comes from a method name, such as `findByName`. **JPQL** uses entity names and Java fields. **Native SQL** uses the database's table names and syntax. Use native SQL when the query needs database-specific features or more control over the SQL. For optional search filters that can be combined in several ways, a **Specification** can build the filter in code.

`Pageable` carries page number, size, and sort order. A `Page` can run a count query so it can report totals. A `Slice` tells you whether more results exist. Give the result a stable sort order so records with the same name have a clear order between pages.

JPA callbacks such as `@PrePersist` run during entity events. Spring Data auditing can fill creation and update dates and, when configured, who made a change. For a bulk UPDATE or DELETE, use a write transaction and check whether already loaded objects need to be cleared or refreshed afterward.

## Practice questions

Answer each question aloud before opening it.

??? question "1. How do JPA, Hibernate, and Spring Data JPA fit together?"

    JPA defines the mapping and persistence APIs. Hibernate implements them and runs SQL through JDBC. Spring Data JPA creates repository implementations that use the JPA APIs.

    **Follow-up** — Which layer decides whether `save()` calls persist or merge?

??? question "2. Why can an update work without calling save?"

    I load the employee in a write transaction, so it becomes managed. After I change a field, Hibernate sees the change and sends an UPDATE when it flushes.

    **Follow-up** — What would change if you detached the employee before changing it?

??? question "3. Can an UPDATE in the SQL log still roll back?"

    Yes. Flush can send an UPDATE while the transaction is still open. If the transaction rolls back before commit, a later read still sees the old value.

    **Follow-up** — When can Hibernate flush before the service method ends?

??? question "4. Why can @Transactional fail to start a transaction on a call in the same class?"

    Spring usually applies it through a proxy. A direct call in the same object skips the proxy. I'd put the transaction on the right entry method or call a separate Spring-managed service.

    **Follow-up** — What happens when the outer method already has a transaction?

??? question "5. What happens when a REQUIRED inner method fails?"

    REQUIRED can join the same transaction as the outer method. If the inner call marks it for rollback, the outer transaction cannot commit even if the outer method catches the exception.

    **Follow-up** — What changes with REQUIRES_NEW?

??? question "6. Which side owns the Employee–Department relationship?"

    Employee owns it because Employee has the department foreign key. The Department collection uses `mappedBy = "department"` to point to that Java field. I'd set the employee's department and update the collection to keep them in sync.

    **Follow-up** — Why should deleting one employee leave the department in the database?

??? question "7. How would you find and fix an N+1 problem?"

    I'd count the SQL statements for the list request. If it loads employees once and then fetches departments one by one, I'd use a fetch join, an entity graph, or a DTO query for the fields the response needs. Then I'd count again.

    **Follow-up** — Why might several employees in one department produce fewer queries?

??? question "8. Can we use native SQL everywhere instead of JPQL?"

    Native SQL works for many queries. I'd use JPQL when the query reads clearly in terms of entities and their relationships. I'd use native SQL when I need SQL features or an exact query. With native SQL, I'd check the result mapping and how the query fits the database.

    **Follow-up** — Why might a paged query need a separate count query?

??? question "9. How does @Version help when two users edit the same employee?"

    Hibernate checks the old version when it updates the row. If another transaction already changed that version, the second write detects the conflict instead of silently overwriting the first change.

    **Follow-up** — When would you choose a database lock instead of a version check?

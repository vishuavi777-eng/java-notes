# Entity Relationships, Ownership, Cascade and Orphan Removal

## Relational model first

An employee belongs to one department; a department has many employees. Foreign key employees.department_id refers to departments.id. A local employee/department lab is not a cross-microservice relationship.

![Employee relationship](../../assets/diagrams/jpa-relationship.svg)

| Association | Relational representation | Default JPA fetch |
|---|---|---|
| ManyToOne | Foreign key on many side | EAGER |
| OneToMany | FK on child (bidirectional), or join table / FK for unidirectional mapping | LAZY |
| OneToOne | Unique FK or shared primary key | EAGER |
| ManyToMany | Join table holding two FKs | LAZY |

JPA treats EAGER as a requirement and LAZY as a hint. Explicitly request lazy to-one mappings where useful, but do not assume every provider can defer every association. See [fetching](lazy-vs-eager-loading.md).

## Ownership and mappedBy

```java
// In Employee
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "department_id", nullable = false)
private Department department;

// In Department
@OneToMany(mappedBy = "department")
private List<Employee> employees = new ArrayList<>();

public Employee addEmployee(String name) {
    Employee employee = new Employee(name, this); // sets owning field
    employees.add(employee);                     // sync inverse collection
    return employee;
}
```

Employee owns the relation because its table has the FK. mappedBy names the *Java attribute* on the owning side, not a DB column. Updating only the inverse collection may not update the FK. Maintain both references when assigning, moving or deleting; a move removes from old collection and adds to new one. The DB can enforce non-null and referential integrity.

One-to-one puts a unique constraint on the FK. Many-to-many with @JoinTable can model simple membership; if the join has attributes (role, joined date, status), map it as an entity with two many-to-one associations and a unique pair constraint. A bidirectional association is not mandatory; omit inverse navigation if the application does not need it.

## Cascade vs orphanRemoval

Cascade propagates JPA operations, not arbitrary SQL or all business rules.

| Cascade | Meaning |
|---|---|
| PERSIST | Persist new related objects |
| MERGE | Merge related state |
| REMOVE | Remove related objects |
| REFRESH | Refresh related state |
| DETACH | Detach related instances |
| ALL | All five operations |

Example: a TaskChecklist owns ChecklistItems that cannot exist independently.

```java
@OneToMany(mappedBy = "checklist", cascade = CascadeType.ALL,
           orphanRemoval = true)
private List<ChecklistItem> items = new ArrayList<>();
```

Removing a managed child from this private collection schedules its deletion at flush. With orphanRemoval, removing the parent also removes children; without it, cascade REMOVE propagates parent deletion but taking a child out of the collection need not delete it. For shared objects such as Department, avoid cascade REMOVE from Employee; deleting a single employee must not delete the department. Do not cascade ALL blindly, especially across many-to-many.

Database ON DELETE CASCADE is a schema operation, separate from JPA cascade and callbacks. Bulk deletes and native SQL may bypass JPA lifecycle actions; check schema constraints and context staleness.

## Common traps

- A mappedBy typo breaks mapping at startup. Duplicate ownership may create unexpected extra joins or writes.
- Avoid serializing bidirectional entities directly: recursion, lazy SQL, and unintended fields. Map to DTO.
- Avoid mutable entity collection hash codes; use stable identity policy.
- Select only relationships needed for a use case. Huge collections are better queried independently with paging.

## Interview Answer

Ownership determines which association updates the foreign key or join table. I synchronize both sides in Java, use cascade only to match the aggregate lifecycle, and use orphan removal for privately owned children, not shared references.

[Jakarta Persistence mapping and relationship semantics](https://jakarta.ee/specifications/persistence/3.2/jakarta-persistence-spec-3.2.html)

# Primary Key and Foreign Key

Keys identify rows and enforce relationships. Constraints are database guarantees, not just validations in Java.

| Key | Meaning |
|---|---|
| Candidate | Minimal set uniquely identifying a row |
| Primary | Chosen candidate key; unique, non-null, one per table; may be composite |
| Unique | Enforces distinct non-null keys; MySQL permits multiple NULLs in a nullable UNIQUE index |
| Foreign | Enforces a reference to a parent key; nullable FK permits no parent |
| Surrogate | Generated identifier without domain meaning |
| Natural | Business identifier, e.g. email; consider changes and collation |

~~~sql
CREATE TABLE employee_roles (
 employee_id INT NOT NULL, role_id INT NOT NULL,
 PRIMARY KEY(employee_id,role_id),
 FOREIGN KEY(employee_id) REFERENCES employees(employee_id),
 FOREIGN KEY(role_id) REFERENCES roles(role_id)
);
~~~

This bridge models many-to-many and prevents duplicate assignments. A unique FK can model one-to-one; a regular FK models many-to-one. A self-reference can represent a manager but does not prevent cycles.

In MySQL 8.4 prefer references to primary/unique keys; nonstandard nonunique referenced keys are deprecated/restricted. Match column types, signedness and string collation. InnoDB requires supporting FK indexes and may create a child index automatically; check SHOW INDEX before adding another. RESTRICT/NO ACTION reject an invalid parent delete; CASCADE propagates it; SET NULL requires a nullable child key. Choose based on ownership and audit requirements.

Do not rely on checking email in the application before insertion: concurrent inserts can race. The unique constraint is the final arbiter; handle duplicate-key errors. A PK is also the usual InnoDB clustered index; a wide PK enlarges secondary indexes.

**Interview answer:** A PK identifies a row; a FK protects referential integrity. A unique constraint enforces business uniqueness. I use bridge tables for many-to-many and match indexes to real query paths.

[MySQL FK constraints](https://dev.mysql.com/doc/refman/8.4/en/create-table-foreign-keys.html) · [Indexes](indexes.md) · [Normalization](normalization.md)

# Normalization

Normalization decomposes relations around functional dependencies, avoiding insert, update and delete anomalies. A functional dependency A → B means each value of A determines one value of B in valid data.

| Form | Rule | Example fix |
|---|---|---|
| 1NF | Atomic domain values; no repeating groups | Separate phone entries from a comma-separated list |
| 2NF | 1NF and no nonprime attribute depends on part of a candidate key | In order_items(order_id,product_id), move product name to products |
| 3NF | For each nontrivial X → A, X is a superkey or A is prime | Move department name from employees into departments |
| BCNF | Every determinant of a nontrivial dependency is a superkey | Split relations with overlapping candidate-key anomalies |

A prime attribute belongs to some candidate key. Preserve lossless joins; dependency preservation is desirable and sometimes trades off with BCNF. Do not claim a single surrogate key alone normalizes a table; dependencies and candidate keys still matter.

## Employee Task design

Store employees and departments separately. Tasks hold employee_id rather than copied email; a bridge table associates employees and roles. Store historical facts such as an order's agreed unit price on order_items (not the mutable product price). An intentional historical snapshot is not uncontrolled duplication.

Denormalization, aggregates, materialized summaries and caches can improve reads at the cost of write complexity and staleness. Measure workloads; define ownership, refresh/rebuild strategy and consistency guarantees.

**Interview answer:** I normalize to keep each fact in the correct place and enforce relationships. I denormalize only for a measured read path and explain how duplicated values remain consistent.

[Keys](primary-key-foreign-key.md) · [Employee Task schema](employee-task-database-design.md)

# Subqueries and Set Operations

A subquery supplies a scalar, row, or set of values to a surrounding query. A scalar subquery must produce at most one row (zero rows yields NULL); a multirow result usually uses IN, EXISTS, ANY or ALL. A derived table is a subquery in FROM with an alias.

~~~sql
SELECT e.name,e.salary
FROM employees e
WHERE e.salary > (
 SELECT AVG(x.salary) FROM employees x
 WHERE x.department_id=e.department_id
);
~~~

This correlated subquery depends on the outer department. It returns employees above their department average, not global average. Unassigned employees are intentionally excluded by equality to NULL; if they should form a group, choose a null-safe comparison. A logically correlated query is not necessarily physically executed once per row; optimizers can transform or materialize it.

## EXISTS versus IN

~~~sql
SELECT c.name FROM customers c
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id=c.customer_id);
~~~

EXISTS tests for at least one row and does not multiply customers. IN tests membership. NOT IN can yield UNKNOWN for nonmatches if its subquery returns NULL; NOT EXISTS with an explicit matching condition is usually clearer for anti-joins. Neither EXISTS nor IN is universally faster: inspect plans.

## Salary and duplicate patterns

~~~sql
SELECT MAX(salary) AS second_distinct_salary
FROM employees
WHERE salary < (SELECT MAX(salary) FROM employees);
~~~

With fewer than two distinct non-null salaries this returns NULL. To retrieve people, match against the value; to choose exactly N people, use ROW_NUMBER. To keep duplicate employees visible, find duplicated keys with GROUP BY/HAVING then join or use IN. Clean duplicates only after choosing a survivor deterministically; preview candidate IDs, use a transaction on disposable data and enforce the missing unique constraint afterward.

## Set operations

UNION removes duplicate result rows; UNION ALL preserves them. INTERSECT and EXCEPT are supported in modern MySQL (8.0.31+); ALL variants preserve multiplicities where supported. Query arms need compatible column counts/types; final aliases come from the first arm. Apply final ORDER BY to the combined result. Use the [full outer join emulation](joins.md) rather than assuming MySQL supports FULL OUTER JOIN.

**Interview answer:** I use a subquery to express a dependent value, EXISTS to test presence, and a join when I actually need columns from the related table. NULL and multiplicity determine the correct choice.

[Subqueries](https://dev.mysql.com/doc/refman/8.4/en/subqueries.html) · [Set operations](https://dev.mysql.com/doc/refman/8.4/en/set-operations.html)

## Safe duplicate cleanup example (MySQL)

Use only a disposable staging table without a uniqueness constraint. Create/seed it before opening the transaction:

~~~sql
CREATE TABLE duplicate_demo (id INT PRIMARY KEY, email VARCHAR(120) NOT NULL);
INSERT INTO duplicate_demo VALUES (1,'a@example.test'),(2,'a@example.test'),(3,'b@example.test');
START TRANSACTION;
SELECT DISTINCT d.id
FROM duplicate_demo d JOIN duplicate_demo keep
 ON d.email=keep.email AND d.id>keep.id;
DELETE d FROM duplicate_demo d JOIN duplicate_demo keep
 ON d.email=keep.email AND d.id>keep.id;
SELECT * FROM duplicate_demo ORDER BY id;
ROLLBACK;
~~~

The preview selects ID 2; the DELETE keeps the lowest ID for each email. In production, define the real business key and survivor, account for child references, control concurrent writers, verify affected rows, and enforce the unique constraint after committing a reviewed cleanup. Adding a constraint is DDL and implicitly commits.

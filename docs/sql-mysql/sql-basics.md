# SQL Basics

Relational tables represent facts and relationships; SQL is declarative. MySQL supports data definition (CREATE/ALTER/DROP), manipulation (INSERT/UPDATE/DELETE), queries (SELECT), transaction control (COMMIT/ROLLBACK) and access control (GRANT/REVOKE). These categories are teaching conventions, not separate execution engines.

## Query reasoning order

FROM/JOIN → WHERE → GROUP BY → HAVING → window calculations and SELECT projection → DISTINCT → ORDER BY → LIMIT. This is a logical model, not a guarantee of physical execution order; MySQL may rewrite predicates and reorder joins.

~~~sql
SELECT employee_id, name, salary AS monthly_salary
FROM employees
WHERE active = 1 AND salary >= 100000
ORDER BY monthly_salary DESC, employee_id
LIMIT 5;
~~~

A SELECT alias is not generally available to WHERE in the same query block. MySQL allows aliases in GROUP BY, HAVING and ORDER BY. Sort by a unique tie-breaker to make results repeatable; without ORDER BY, no ordering is promised.

## NULL, predicates and CASE

NULL means missing/unknown, not zero or an empty string. Comparisons with NULL normally yield UNKNOWN; WHERE and HAVING keep only TRUE. Use IS NULL/IS NOT NULL; MySQL's null-safe equality operator is `<=>`. AND/OR/NOT follow three-valued logic. Use parentheses for business rules.

~~~sql
SELECT name, CASE
    WHEN stock_quantity = 0 THEN 'OUT OF STOCK'
    WHEN stock_quantity <= 5 THEN 'CRITICAL'
    WHEN stock_quantity < 20 THEN 'LOW STOCK'
    ELSE 'IN STOCK'
END AS inventory_status
FROM products
WHERE active = 1;
~~~

CASE evaluates the first matching branch; missing ELSE yields NULL. COALESCE returns the first non-null argument. NULLIF(a,b) returns NULL if equal (useful for guarding division by zero). BETWEEN includes both endpoints. For DATETIME, use a half-open range:

~~~sql
SELECT order_id FROM orders
WHERE order_date >= '2024-02-01' AND order_date < '2024-03-01';
~~~

Use LIKE 'A%' for a prefix, LIKE '%A%' for contains (ordinary B-tree indexes rarely narrow the latter); collation controls case sensitivity. Use CONCAT, TRIM, CHAR_LENGTH, DATE_ADD and TIMESTAMPDIFF as appropriate; distinguish byte LENGTH from character length. Bind date and other values in prepared statements; do not concatenate user input.

## Safe data modification

~~~sql
START TRANSACTION;
UPDATE employees SET active=0 WHERE employee_id=7;
SELECT employee_id,active FROM employees WHERE employee_id=7;
ROLLBACK;
~~~

INSERT specifies columns; UPDATE/DELETE without WHERE affects all eligible rows. Preview predicates, use a transaction, inspect affected rows. DELETE is transactional on InnoDB; TRUNCATE and DROP are DDL with implicit commit, not rollbackable row deletes. AUTO_INCREMENT need not be gapless.

**Interview answer:** I choose the result grain first, filter with WHERE, group only when needed, and add deterministic sorting. I treat NULL explicitly and bind inputs. For writes I check predicates and transaction boundaries.

[MySQL SELECT](https://dev.mysql.com/doc/refman/8.4/en/select.html) · [NULL](https://dev.mysql.com/doc/refman/8.4/en/working-with-null.html) · [Lab](mysql-lab.md)

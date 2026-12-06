# SQL Joins

A join combines matching rows. Its result grain depends on cardinality, not just the tables' names.

| Join | Result |
|---|---|
| INNER | Matching pairs only |
| LEFT | Every left row plus its matching right rows; unmatched right fields NULL |
| RIGHT | Symmetric to LEFT |
| CROSS | Cartesian combinations without a matching predicate |
| Self | Same table with different aliases |
| FULL OUTER | All matches plus unmatched from both sides; emulate in MySQL |

## Filter placement and counts

~~~sql
SELECT d.name, COUNT(e.employee_id) AS active_count
FROM departments d LEFT JOIN employees e
 ON e.department_id=d.department_id AND e.active=1
GROUP BY d.department_id,d.name
ORDER BY d.department_id;
~~~

![Filter placement in LEFT JOIN](../assets/diagrams/mysql-left-join-filter.svg)

The empty Support department is retained with count zero. Moving active=1 into WHERE removes unmatched departments (and departments with only inactive employees). COUNT(*) counts the NULL-extended row, not employees. For a null-safe anti-join use NOT EXISTS, or check a non-nullable right-side key IS NULL after LEFT JOIN.

## Self join

~~~sql
SELECT e.name,m.name AS manager
FROM employees e LEFT JOIN employees m ON m.employee_id=e.manager_id;
~~~

Use INNER JOIN with e.salary > m.salary to find employees earning more than their manager. For colleague pairs use a.manager_id=b.manager_id AND a.employee_id<b.employee_id (prevents self-pairs and mirrored pairs). Join repeatedly for fixed depth; [recursive CTE](common-table-expressions.md) handles variable depth.

## FULL OUTER JOIN in MySQL

~~~sql
SELECT d.department_id,e.employee_id
FROM departments d LEFT JOIN employees e ON e.department_id=d.department_id
UNION ALL
SELECT d.department_id,e.employee_id
FROM employees e LEFT JOIN departments d ON d.department_id=e.department_id
WHERE d.department_id IS NULL;
~~~

The first arm includes matches and unmatched departments; the second adds only unmatched employees. UNION ALL preserves legitimate repeated results.

## Multiplication and wrong totals

An order with two items and two payments produces four rows if both children are joined directly. SUM(item amount) and SUM(payment amount) then each overcount. Preaggregate each child to one row per order before joining; COUNT(DISTINCT order_id) can fix an order count but not duplicated sums. Never add DISTINCT blindly; verify the intended grain. Multi-column relationships require every component of the key. Equality does not match NULL to NULL.

**Interview answer:** INNER returns matching pairs, LEFT preserves the left side. I put optional-side filters in ON when unmatched rows must remain. I check cardinality before aggregating.

[MySQL join syntax](https://dev.mysql.com/doc/refman/8.4/en/join.html) · [Practice](advanced-sql-practice.md) · [ORM N+1](../spring/data-jpa/n-plus-one-problem.md)

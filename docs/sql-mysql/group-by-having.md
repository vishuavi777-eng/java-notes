# Group By and Having

GROUP BY reduces rows to one per grouping key. WHERE filters input rows; HAVING filters groups after aggregation. ORDER BY is separate from grouping.

| Aggregate | NULL behavior |
|---|---|
| COUNT(*) | Counts every input row |
| COUNT(col) | Counts non-null values |
| COUNT(DISTINCT col) | Counts distinct non-null values |
| SUM/AVG/MIN/MAX | Ignore NULL; return NULL without non-null input |

~~~sql
SELECT department_id,COUNT(*) AS total,
       ROUND(AVG(salary),2) AS avg_salary,
       SUM(CASE WHEN active=1 THEN 1 ELSE 0 END) AS active_count
FROM employees
WHERE department_id IS NOT NULL
GROUP BY department_id
HAVING COUNT(*) >= 4
ORDER BY avg_salary DESC,department_id;
~~~

WHERE removes unassigned employees, GROUP BY creates department buckets, HAVING keeps groups with at least four members. A conditional aggregate keeps every input row but counts only those satisfying the CASE condition.

## Common failed interview queries

- `WHERE salary > AVG(salary)` is invalid: a row filter cannot evaluate an aggregate from the same block. Use `WHERE salary > (SELECT AVG(salary) FROM employees)`.
- `SELECT AVG(salary) FROM employees HAVING AVG(salary)>60000` is valid in MySQL: the whole input is one implicit group.
- `SELECT name FROM employees HAVING salary > AVG(salary)` does not express an employee-to-average comparison and is rejected with ONLY_FULL_GROUP_BY (default in MySQL 8.4).
- `SELECT department_id,name,MAX(salary) ... GROUP BY department_id` does not identify the top earner. Use a correlated subquery or rank; do not disable ONLY_FULL_GROUP_BY. Nonaggregates may be legal if the grouped columns functionally determine them or they are constrained to a single value.

## Reporting traps

Count employee IDs after LEFT JOIN to preserve zero-count departments. For sales reports, SUM(quantity*unit_price*(1-discount_percent/100.0)) computes booked revenue at line grain. To get average order value, first aggregate per order then AVG; a line average is not an order average. Round for display only; use decimal monetary types and approved rounding policy. COALESCE missing sums to 0 only when that is the intended business meaning.

**Interview answer:** WHERE filters individual rows before grouping; HAVING filters aggregate groups. COUNT(*) counts rows, COUNT(column) ignores null, and MAX returns a value, not the row which owns it.

[GROUP BY handling](https://dev.mysql.com/doc/refman/8.4/en/group-by-handling.html) · [Aggregate functions](https://dev.mysql.com/doc/refman/8.4/en/aggregate-functions.html)

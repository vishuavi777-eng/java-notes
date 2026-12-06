# SQL Window Functions

Window functions compute over related rows without collapsing them like GROUP BY. MySQL supports them from 8.0. OVER defines partition, order and (where applicable) frame.

## Ranking

| Salary | ROW_NUMBER (with ID tie-break) | RANK | DENSE_RANK |
|---:|---:|---:|---:|
| 120000 | 1 | 1 | 1 |
| 100000 | 2 | 2 | 2 |
| 100000 | 3 | 2 | 2 |
| 80000 | 4 | 4 | 3 |

~~~sql
WITH ranked AS (
 SELECT employee_id,department_id,name,salary,
 DENSE_RANK() OVER(PARTITION BY department_id ORDER BY salary DESC) AS r
 FROM employees WHERE department_id IS NOT NULL
)
SELECT department_id,name,salary FROM ranked WHERE r=2
ORDER BY department_id,employee_id;
~~~

Use DENSE_RANK for nth distinct value, RANK for competition positions, ROW_NUMBER with unique tie-breaker for exactly N rows where enough exist. Adding employee ID to DENSE_RANK's ORDER BY would break salary ties. Window results cannot be filtered in the same block's WHERE; use CTE/derived table. Final ORDER BY is still necessary.

## Aggregates and frames

~~~sql
SELECT name,salary,
 SUM(salary) OVER(PARTITION BY department_id
 ORDER BY hired_on,employee_id
 ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS running_payroll,
 AVG(salary) OVER(PARTITION BY department_id) AS department_avg,
 LAG(salary) OVER(PARTITION BY department_id ORDER BY hired_on,employee_id) AS prev_salary
FROM employees WHERE department_id=10
ORDER BY hired_on,employee_id;
~~~

PARTITION BY resets the calculation. ROWS uses row positions; RANGE treats peers with equal ORDER BY values together for the usual default ordered frame (RANGE UNBOUNDED PRECEDING to CURRENT ROW). Specify ROWS for row-by-row totals and mark the end explicitly if using LAST_VALUE over the whole partition. LAG/LEAD access previous/next rows; default is NULL when absent. NTILE divides ordered rows into buckets, not equal salary ranges. Frame rules differ by function; ranking and offset functions do not use the frame to limit their ranking/offset.

**Interview answer:** GROUP BY collapses rows; a window adds an analytical column while retaining rows. For ranking, I first clarify whether ties share a rank or I need a fixed row count.

[Window functions](https://dev.mysql.com/doc/refman/8.4/en/window-functions-usage.html) · [Frames](https://dev.mysql.com/doc/refman/8.4/en/window-functions-frames.html) · [Practice](advanced-sql-practice.md)

-- Read-only MySQL-specific exercises; tiny table plans may prefer scans.
SELECT VERSION(), @@sql_mode, @@transaction_isolation;
SHOW INDEX FROM employees;
EXPLAIN SELECT employee_id,salary FROM employees WHERE department_id=10 AND salary>=90000 ORDER BY salary,employee_id;
EXPLAIN ANALYZE SELECT employee_id,salary FROM employees WHERE department_id=10 AND salary>=90000 ORDER BY salary,employee_id;
EXPLAIN SELECT name FROM employees WHERE YEAR(hired_on)=2024;
EXPLAIN SELECT name FROM employees WHERE hired_on>='2024-01-01' AND hired_on<'2025-01-01';
SELECT employee_id FROM employees WHERE department_id <=> NULL ORDER BY employee_id;
SELECT DATE_FORMAT(order_date,'%Y-%m') AS month_key, COUNT(*) AS orders FROM orders GROUP BY DATE_FORMAT(order_date,'%Y-%m') ORDER BY month_key;

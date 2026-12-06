# Common Table Expressions and Recursive Queries

A CTE is a named result scoped to one statement; it is not a persisted table. Use it to separate calculation stages and make grain explicit. MySQL may merge or materialize a nonrecursive CTE; it is not automatically a speed improvement.

~~~sql
WITH per_order AS (
 SELECT order_id,SUM(quantity*unit_price*(1-discount_percent/100.0)) AS revenue
 FROM order_items GROUP BY order_id
)
SELECT o.customer_id,COUNT(*) AS orders,SUM(p.revenue) AS revenue
FROM orders o JOIN per_order p ON p.order_id=o.order_id
WHERE o.status<>'CANCELLED'
GROUP BY o.customer_id;
~~~

One row per order first, then one row per customer; this avoids counting line items as orders. Decide whether zero-item orders count before choosing INNER or LEFT JOIN.

## Recursive CTE

~~~sql
WITH RECURSIVE team AS (
 SELECT employee_id,name,0 AS depth FROM employees WHERE employee_id=1
 UNION ALL
 SELECT e.employee_id,e.name,t.depth+1
 FROM employees e JOIN team t ON e.manager_id=t.employee_id
 WHERE t.depth<20
)
SELECT name,depth FROM team ORDER BY depth,employee_id;
~~~

Anchor selects Asha. Recursive step expands one level at a time until no matches or the explicit depth cap. The lab hierarchy is acyclic; depth cap bounds work but is not cycle detection. For arbitrary graphs, maintain a visited path (with sufficient CAST width in the anchor), omit already visited IDs, and bound depth; enforce acyclicity when writing manager assignments if required. MySQL limits recursion with cte_max_recursion_depth (default 1000). Recursive column types come from the nonrecursive term, so size path columns deliberately.

**Interview answer:** CTEs make multi-stage queries readable and reusable inside a statement. Recursive CTEs express hierarchies using an anchor, recursive member and stopping condition. Plans determine performance.

[MySQL WITH](https://dev.mysql.com/doc/refman/8.4/en/with.html) · [Window functions](window-functions.md)

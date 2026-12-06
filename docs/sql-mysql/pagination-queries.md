# Pagination Queries

Offset pagination is simple for random page numbers but deep offsets can read/discard many rows. Keyset (cursor) pagination uses the last sort key to resume an index range, usually better for sequential navigation.

~~~sql
SELECT employee_id,name,salary FROM employees
WHERE department_id=10
ORDER BY salary DESC,employee_id DESC LIMIT 2 OFFSET 0;
~~~

First page returns Asha and Mina. For the next page, pass both last values (100000, 3):

~~~sql
SELECT employee_id,name,salary FROM employees
WHERE department_id=10
 AND (salary<100000 OR (salary=100000 AND employee_id<3))
ORDER BY salary DESC,employee_id DESC LIMIT 2;
~~~

This returns Ravi and Dev. An ID-only predicate does not match the salary ordering. For ascending keys reverse the comparison; for mixed directions construct the corresponding lexicographic rule. Include unique tie-breaker and define NULL sort policy. A matching composite index (department_id,salary,employee_id) can support this backward scan. Verify actual plans.

Use opaque validated cursor tokens binding filter/order parameters; cap page size, fetch size+1 for hasNext, and do not trust unvalidated cursor inputs. Keyset paging cannot jump directly to arbitrary page numbers. Neither strategy automatically guarantees a stable snapshot across HTTP requests: inserts/deletes and updates to sort keys may change later pages. Consider immutable sort key and high-water mark or a defined snapshot for exports. Avoid expensive COUNT(*) on every page unless required.

**Interview answer:** Offset is convenient but expensive at depth. I use keyset with a stable composite order and last-row values for high-volume sequential APIs.

[MySQL LIMIT optimization](https://dev.mysql.com/doc/refman/8.4/en/limit-optimization.html) · [Indexes](indexes.md)

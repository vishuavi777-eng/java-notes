# Query Optimization and EXPLAIN

Start with real latency, affected requests, query fingerprint, rows examined, table sizes and workload. Optimize the costly part of a correct query, not an imagined cost.

~~~sql
EXPLAIN SELECT employee_id,salary
FROM employees WHERE department_id=10 AND salary>=90000
ORDER BY salary,employee_id;

EXPLAIN ANALYZE SELECT employee_id,salary
FROM employees WHERE department_id=10 AND salary>=90000
ORDER BY salary,employee_id;
~~~

EXPLAIN estimates access and cardinality; EXPLAIN ANALYZE executes a supported statement and shows actual iterator timings, rows and loops (use safe SELECTs on nonproduction data). Do not assume tiny lab tables select the intended index; a scan may be cheapest. MySQL supports EXPLAIN ANALYZE since 8.0.18.

| Field (traditional EXPLAIN) | Meaning |
|---|---|
| type | Access method: const (single unique match), eq_ref (unique match per preceding row), ref (nonunique equality), range, index scan, ALL table scan |
| possible_keys / key | Candidate / chosen index |
| key_len | Maximum length of key parts used, affected by types/nullability |
| rows / filtered | Estimated rows examined per scan and percentage passing condition |
| Extra | Using index: covering; Using index condition: index condition pushdown; Using filesort: extra sort (not necessarily on disk); Using temporary: intermediate table |

EXPLAIN FORMAT=TREE/JSON provides additional detail. Compare actual rows/loops to estimates; stale statistics, skew and correlated predicates can produce inaccurate estimates. ANALYZE TABLE updates statistics; histograms can help selectivity estimates when appropriate. MySQL can select nested-loop/index lookups or hash joins depending on query and version.

## Before and after

| Avoid blindly | Prefer when semantics match |
|---|---|
| YEAR(hired_on)=2024 | hired_on >= '2024-01-01' AND hired_on < '2025-01-01' |
| SELECT * for list API | Required columns (may enable covering) |
| Leading wildcard LIKE '%abc%' | Prefix if requirement permits; full-text/search tool for contains |
| Mixed parameter types | Match types and collation |
| DISTINCT hiding fan-out | Correct join grain or preaggregate |
| Deep OFFSET | Keyset cursor if sequential paging fits |
| One query per employee (ORM N+1) | Fetch join/projection/batch; see [JPA N+1](../spring/data-jpa/n-plus-one-problem.md) |

Use a representative dataset, compare latency/query plan and write/storage cost before/after. Log slow queries safely, inspect performance_schema and sys views; use the real query with actual bound values and assess contention. Avoid forcing indexes unless evidence and maintenance plan justify it. EXISTS versus IN is a semantic and plan choice, not a universal performance hierarchy.

**Interview answer:** I first confirm the bottleneck, then read EXPLAIN for access path, rows and chosen indexes. I compare estimates against safe EXPLAIN ANALYZE measurements, change query/index design, and verify the impact.

[EXPLAIN](https://dev.mysql.com/doc/refman/8.4/en/explain.html) · [Plan fields](https://dev.mysql.com/doc/refman/8.4/en/explain-output.html)

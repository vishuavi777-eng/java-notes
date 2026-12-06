# MySQL Indexes

An index organizes searchable keys so the engine can locate a range of records rather than scan every row. InnoDB normally uses B-tree structures (often described as B+ trees, with record data at leaf pages). High fan-out keeps tree depth small; total cost also depends on matching rows, page caching and random I/O, not just O(log n).

![Primary and secondary InnoDB index lookup](../assets/diagrams/mysql-index-lookup.svg)

## Clustered, secondary and covering

InnoDB has one clustered index: the declared PK, otherwise the first suitable UNIQUE NOT NULL index, otherwise a hidden row ID. Leaf records hold the row. A secondary index holds indexed columns and the clustered key, so a read of non-indexed fields may need a second lookup. A narrow stable primary key reduces secondary space. Sequential IDs often favor insertion locality but can create hotspots.

~~~sql
CREATE INDEX ix_employee_dept_salary
ON employees(department_id,salary,employee_id);
SELECT employee_id,salary FROM employees
WHERE department_id=10 AND salary>=90000
ORDER BY salary,employee_id;
~~~

The lab already creates this index. It is covering for this projection; coverage is query-specific. Under MVCC, some secondary reads still need clustered records to check visibility.

## Composite indexes

| Query condition with index (department_id,salary,employee_id) | Typical usefulness |
|---|---|
| department_id=10 | Equality prefix |
| department_id=10 AND salary>=90000 | Prefix + range |
| department_id=10 AND salary=100000 AND employee_id>2 | Two equalities + range |
| salary>=90000 alone | Usually no direct leftmost-prefix seek; scan, skip scan or another plan possible |
| department_id=10 AND salary>90000 AND employee_id=2 | Later key can help filtering/coverage; not generally a single narrower contiguous range |

The range rule is about building search bounds, not an absolute ban on using subsequent columns. Index condition pushdown can filter with index entries before fetching full rows. Equalities followed by range/sort columns often work well; selectivity and actual query patterns determine design. MySQL can consider index merge across separate indexes, not a substitute for every purpose-built composite.

## Trade-offs

- Unique indexes enforce uniqueness (nullable keys can contain multiple NULLs).
- Sargable predicates allow direct key searching: compare raw indexed columns to matching typed parameters. Functional indexes can support indexed expressions where appropriate.
- An index may help ORDER BY/GROUP BY only when order and predicates fit; mixed sort directions may require a matching descending index.
- Low-cardinality columns can be useful as a prefix with another selective/range column; never assume they are always useless.
- Extra indexes consume cache/storage and slow writes. FK supporting indexes may already exist. Inspect SHOW INDEX and plans before adding redundant prefixes; uniqueness constraints are not interchangeable with ordinary indexes.

**Interview answer:** InnoDB stores rows in a clustered index and PK values in secondary indexes. A covering index can satisfy a query without a normal row lookup. I design composite indexes for real filter/sort patterns and verify using EXPLAIN.

[Clustered and secondary indexes](https://dev.mysql.com/doc/refman/8.4/en/innodb-index-types.html) · [Multiple-column indexes](https://dev.mysql.com/doc/refman/8.4/en/multiple-column-indexes.html) · [EXPLAIN](query-optimization.md)

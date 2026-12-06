# MySQL advanced SQL practice lab

Disposable, synthetic Employee/Sales data. Target: MySQL 8.4 InnoDB, default strict SQL modes including ONLY_FULL_GROUP_BY. Run once in a new empty local database. Do not reuse production credentials or schema.

Open the MySQL client using your usual secure local login configuration, then:

```sql
CREATE DATABASE employee_sql_lab;
USE employee_sql_lab;
SET SESSION default_storage_engine=InnoDB;
SOURCE schema.sql;
SOURCE queries.sql;
SOURCE mysql_plans.sql;
```

Run from this directory (or supply full paths). If the DB exists, choose a new name rather than dropping it. Queries include NULLs, ties, cancelled and open orders, split payments and absent customers. Revenue means non-cancelled booked line value, not cash collected. Monetary values in MySQL use DECIMAL; the portable checker uses SQLite numeric affinity and is not a financial precision test.

`expected.json` contains the expected ordered rows (without headers; JSON null represents SQL NULL). For a dependency-free sanity check:

```bash
python3 check_queries.py
```

The checker executes 30 queries on an isolated SQLite database, verifies fixed results plus three constraint/rollback cases. MySQL-specific plans, session isolation, gap locks, collation and exact decimal semantics are not exercised by this checker. See the repository's [lab lesson](../../docs/sql-mysql/mysql-lab.md) for two-session cases. No server is provisioned by this project.

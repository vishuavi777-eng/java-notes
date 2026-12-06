# MySQL Interview Preparation — Visual Revision

**Canonical module:** [SQL / MySQL roadmap](../../sql-mysql/index.md) · [30 worked exercises and expected results](../../sql-mysql/advanced-sql-practice.md) · [Checked-in MySQL lab](../../sql-mysql/mysql-lab.md). The earlier tutorial remains a smaller independent Employee dataset; do not mix datasets.

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## Where to put a filter in a LEFT JOIN

![Departments are left joined to employees. Filtering active employees in ON keeps Engineering, Operations, and Support. Filtering active employees in WHERE removes Support because its joined employee fields are null.](../../assets/diagrams/mysql-left-join-filter.svg)

Support has no employees. With the active condition in ON, the left join still keeps Support and `COUNT(e.employee_id)` returns zero. With the condition in WHERE, the joined row's null active value fails the filter and Support disappears. [Run both joins in the tutorial](tutorial.md#2-count-employees-and-keep-empty-departments)

**Recall check.** Which version should a report use when it must list all departments? Why does `COUNT(*)` give a different result for Support?

## InnoDB architecture

![InnoDB architecture](../../assets/diagrams/mysql-innodb-flow.svg)

## Secondary index lookup

![Secondary index lookup](../../assets/diagrams/mysql-index-lookup.svg)

## Snapshot visibility

![Snapshot visibility](../../assets/diagrams/mysql-mvcc-snapshot.svg)

## Employee Task relationships

![Employee Task relationships](../../assets/diagrams/mysql-employee-erd.svg)

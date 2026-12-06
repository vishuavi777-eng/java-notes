# Spring Data JPA and Transactions — Visual Revision

[Canonical JPA roadmap and detailed lessons](../../spring/data-jpa/index.md) · [Checked-in Employee JPA lab](../../spring/data-jpa/employee-jpa-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## When does an update become permanent?

![The service opens a transaction and changes a managed employee. Flush sends an UPDATE while the transaction is open. Commit keeps the new name. Rollback discards the update and a later read still returns the old name.](../../assets/diagrams/jpa-flush-and-commit.svg)

Read the diagram with Step B of the [hands-on tutorial](tutorial.md#b-flush-a-change-and-roll-it-back). The UPDATE appears in the log. The method then throws an exception and the transaction rolls back. The next transaction reads the last committed value. [Hibernate flushing](https://docs.hibernate.org/orm/current/userguide/html_single/#flushing)

**Recall check.** Which step notices the changed field? Which step makes it permanent? What happens if you detach the employee before changing it?

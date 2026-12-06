# Isolation Levels

Isolation controls what concurrent transactions can observe and change. Dirty reads observe uncommitted changes; non-repeatable reads see a changed row on reread; phantoms change the set of rows matching a repeated predicate.

| Level | Ordinary InnoDB reads | Typical behavior |
|---|---|---|
| READ UNCOMMITTED | Can see uncommitted versions | Dirty/nonrepeatable/phantom possible |
| READ COMMITTED | New view for each consistent read | No dirty reads; changed rows/sets possible |
| REPEATABLE READ (default) | Reuses first consistent-read snapshot | Repeated ordinary reads see same versions/sets except own writes |
| SERIALIZABLE | Stricter; with autocommit off converts plain SELECT to shared locking reads | Strongest SQL isolation; more blocking |

Standard SQL's minimum REPEATABLE READ guarantee allows phantoms; InnoDB repeatable consistent snapshots prevent other transactions' newly committed rows appearing in the repeated plain SELECT. For locking range reads, next-key locks generally block inserts in scanned gaps at RR. At RC most gap locks are disabled except FK/duplicate-key checks. Do not mix snapshot and current reads assuming identical results.

![Snapshot visibility in RC and RR](../assets/diagrams/mysql-mvcc-snapshot.svg)

## Two-session exercise

Session A sets isolation before START TRANSACTION and reads employee 1 salary (120000). Session B updates to 125000 and commits. Session A reads again: RR sees 120000, RC sees 125000. After COMMIT, the next read sees 125000. Restore the lab row afterward. See [lab](mysql-lab.md) for exact steps.

Isolation is not a substitute for enforcing write invariants. Example: two transactions read a stock count and overwrite with an independently calculated number. Use a conditional atomic update, version column or appropriate locking. Write skew across multiple rows may require a shared invariant lock or stronger isolation with retry. Measure contention and choose the level based on invariant.

**Interview answer:** RC obtains a fresh snapshot per plain consistent read; InnoDB RR reuses a snapshot. Locking reads are different. I choose transaction and lock strategy around the invariant, not blindly the highest level.

[InnoDB isolation levels](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html) · [MVCC](innodb-architecture.md)

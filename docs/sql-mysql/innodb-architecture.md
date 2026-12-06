# InnoDB Architecture and MVCC

MySQL's server layer parses SQL, resolves names, checks permissions, optimizes and executes a plan through a storage engine. InnoDB supplies pages, B-tree indexes, transactions, row versions and recovery.

![InnoDB read and write paths](../assets/diagrams/mysql-innodb-flow.svg)

## Read and write paths

- Read: executor requests rows through an index or scan; InnoDB uses pages in the buffer pool or fetches them from disk. The clustered index stores whole rows; secondary entries contain the primary key.
- Modify: InnoDB obtains needed locks, creates undo information and updates in-memory pages; redo records describe changes needed during crash recovery. Dirty pages can be flushed later.
- Commit: under durable settings, redo is made persistent before acknowledgement; if binary logging is enabled, coordinated redo/binlog commit supports consistent recovery and replication. Group commit can share flush work.
- Recovery: redo reapplies logged changes where needed; undo rolls back incomplete transactional work. The doublewrite mechanism helps protect against torn page writes. Redo is not an unlimited backup; backups and binary logs can enable point-in-time recovery.

| Component | Purpose |
|---|---|
| Buffer pool | Cache data and index pages |
| Undo log | Rollback and reconstruct older row versions |
| Redo log | Crash recovery for InnoDB changes |
| Binary log | Server-level change events for replication / point-in-time recovery |
| Purge | Reclaim versions no longer needed by active read views |

## MVCC

Multi-version concurrency control allows ordinary consistent reads without locking every row read. A read view determines which transaction versions are visible. Hidden transaction metadata and undo pointers enable reconstruction of earlier row versions; a long-running snapshot can delay purge and increase storage/work. A read view is not a copy of the entire database.

At READ COMMITTED each ordinary consistent read opens a new snapshot; at REPEATABLE READ the first consistent read usually establishes the snapshot reused in that transaction. Own changes are visible. Locking reads and writes use current records and locks rather than just the earlier snapshot.

**Interview answer:** InnoDB caches pages, uses clustered and secondary indexes, keeps undo for rollback and MVCC, and redo for crash recovery. MVCC helps readers coexist with writers, but writes and locking reads still use locks.

[InnoDB architecture](https://dev.mysql.com/doc/refman/8.4/en/innodb-architecture.html) · [MVCC](https://dev.mysql.com/doc/refman/8.4/en/innodb-multi-versioning.html) · [Isolation](isolation-levels.md)

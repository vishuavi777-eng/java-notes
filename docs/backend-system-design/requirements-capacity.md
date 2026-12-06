# Requirements, capacity estimates and SLOs

Functional requirements describe behavior. Non-functional requirements define performance, availability, security, freshness, recovery and scale. Start with a specific use case and a measurable target.

## Illustrative Employee/Task estimates

Assume 20,000 employees, 100,000 task writes/day, 1,000,000 reads/day, 10x peak factor and 1 KB average task payload (estimates, not production measurements).

| Estimate | Result |
| --- | --- |
| Average writes/s | 100,000 / 86,400 ≈ 1.16 |
| Peak writes/s | ≈ 12 |
| Average reads/s | ≈ 11.6 |
| Peak reads/s | ≈ 116 |
| Raw payload growth/day | ≈ 100 MB |
| Raw payload growth/year | ≈ 36.5 GB before indexes, metadata, histories, replicas and backups |

A read-heavy workload can initially fit one managed relational primary with sensible indexes; measure before introducing shards. At 116 reads/s and 100 ms average service time, Little's Law gives approximately 12 concurrent in-flight requests in a stable flow (not a capacity guarantee; peak and tail latency matter).

Define p95/p99 latency targets, uptime and explicit freshness: e.g. task mutation must commit safely; dashboard may lag 30 seconds. An availability SLO of 99.9% allows roughly 43.2 minutes unavailable in a 30-day month, depending on measurement definition. RPO is acceptable data loss window, RTO restoration time target; replicas alone are not backups.

Measure load tests with representative query distribution, concurrency and failures. Size connection/thread pools from measured capacity, not requests per second alone. Plan retention and archive strategy for history/outbox/notifications.

**Interview answer:** I make assumptions explicit, estimate average and peak rates and storage, choose a simple baseline, then verify through load tests and observable SLOs.

# Employee department cache lab

Use the checked-in standalone project at `examples/redis-employee-cache`. Java 17, Spring Boot 4.1.0, Redis 7.4+, an H2 JDBC backing store, explicit cache configuration and a separate transactional writer. This expands the earlier [minimal in-memory tutorial](../technical-interview-prep/redis-caching/tutorial.md). No production secrets or Redis instance required.

## Run locally

Use an isolated Redis process, bound to loopback, with persistence disabled:

```bash
redis-server --bind 127.0.0.1 --port 6380 --save "" --appendonly no
```

In another terminal from the repository:

```bash
cd examples/redis-employee-cache
mvn clean package
java -jar target/redis-employee-cache-1.0.0-SNAPSHOT.jar
```

The app listens on 8083 with H2 seeded with employee 1 / Engineering and employee 2 / Operations. Redis cache TTL is 30 seconds; key for employee 1 is `employee-lab:v2:employee-departments:1`. All state is local and H2 is in-memory. Restart both lab processes together or clear only the lab key namespace to avoid reusing stale entries from a previous source instance. Do not flush a real Redis instance.

## Prove the cache path

```bash
url=http://127.0.0.1:8083/employees/1/department
key=employee-lab:v2:employee-departments:1
curl -sS "$url"
redis-cli -p 6380 GET "$key"
redis-cli -p 6380 TTL "$key"
curl -sS "$url"
curl -sS http://127.0.0.1:8083/lab/stats
```

Two reads within TTL: initial cache miss queries H2, second serves cache. sourceReads = 1 (fresh DB/app). TTL does not refresh on a normal GET. After expiry the next GET reads H2 again.

## Update then roll back

```bash
curl -i -X PUT "$url" -H 'Content-Type: application/json' \
  -d '{"department":"Platform"}'
redis-cli -p 6380 EXISTS "$key"
curl -sS "$url"
curl -i -X PUT "$url?simulateRollback=true" -H 'Content-Type: application/json' \
  -d '{"department":"Never committed"}'
redis-cli -p 6380 GET "$key"
curl -sS "$url"
```

The separate transactional JDBC writer commits before the cache facade's post-return eviction. The key disappears after successful PUT and refills with Platform. The lab-only rollback flag throws after SQL update, before transaction commit: 409, old row and cached value remain Platform. Delete the lab key manually and GET again to verify the source row, not merely the cached copy. A missing employee returns 404 without filling cache; blank department returns 400.

## Outage modes

Default `lab.cache.fail-open=false`: stop Redis in its lab terminal and GET the endpoint. Expected HTTP 503 for Redis availability errors; sourceReads does not increase. Restart the application with `--lab.cache.fail-open=true` and repeat (the source resets to seed data when the app restarts).

- Redis connection/timeout errors during GET/PUT are counted; the optional read cache falls back to JDBC with a four-permit source-read semaphore. If all permits are held, new source reads get 503.
- Serialization or other unexpected errors propagate instead of being hidden. The exact translated availability exceptions are a live-runtime verification target.
- During the outage, a department PUT may commit, then the eviction fails and returns 503. The next fail-open GET reads the new committed value. This is intentionally not a claim of rollback. A partial outage may leave old Redis keys alive; production requires durable invalidation retries/reconciliation. This lab does not implement them.
- Restart Redis, then GET should refill. H2 is authoritative during the application process lifetime.

All endpoints and debug counters are local teaching features. Set realistic timeouts and a total deadline, authorization, durable DB/outbox, bounded source capacity, telemetry and cache-recovery policy in production. The lab does not solve the stale-refill race or distributed single-flight.

## Executable checks

```bash
python3 checks/reference_checks.py
python3 checks/redis_commands.py
python3 checks/spring_http_smoke.py
```

The first uses SQLite transactions and a deterministic Python model, with 11 reference scenarios. The second exercises actual Redis key/field TTL, data types, lock owner checks and Streams on a private instance. The third starts real Spring/H2/Redis processes and validates cache behavior through HTTP, then cleans them up. Redis and Maven were not installed in the editing environment: only the reference checks have run; the actual Redis command and Spring HTTP checks still require runtime verification.

See [data structures](data-structures.md) and [locking](distributed-locking.md) for additional CLI exercises.

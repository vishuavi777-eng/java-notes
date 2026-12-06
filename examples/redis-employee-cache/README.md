# Employee department Redis cache lab

Java 17 · Spring Boot 4.1.0 · Redis 7.4+ · H2 (in-memory JDBC backing store).

Read the [lab guide](../../docs/redis-caching/employee-cache-lab.md) for startup, assertions, caveats and cleanup. Run from this directory:

```bash
mvn clean package
python3 checks/reference_checks.py
python3 checks/redis_commands.py
python3 checks/spring_http_smoke.py
```

The reference tests exercise SQLite transactions and a Python cache/lease model; they do not test Redis, H2 or Spring. The separate command and HTTP smoke scripts start private local processes and require the actual tools; they are not yet runtime-verified. Use no production Redis instance. The lab uses a lab-only rollback flag, local debug endpoints, no authentication, and non-durable H2; it is not a production deployment.

# Java 17 design and LLD lab

Dependency-free code demonstrating SOLID, Strategy, domain state/transition rules, ports, idempotency, atomic process-local assignment and immutable outbox events. Also includes token bucket and parking lot LLD models. No database/broker, network or Spring dependency. Real services must use durable transactional persistence and authorization.

From this folder with JDK 17+:

```bash
mkdir -p /tmp/employee-task-lld-classes
javac --release 17 -d /tmp/employee-task-lld-classes src/com/vishwambhar/design/*.java
java -cp /tmp/employee-task-lld-classes com.vishwambhar.design.DesignChecks
java -cp /tmp/employee-task-lld-classes com.vishwambhar.design.PatternChecks
```

See [Employee Task LLD](../../docs/backend-system-design/employee-task-lld.md), [Parking lot](../../docs/backend-system-design/parking-lot-lld.md), [Rate limiter](../../docs/backend-system-design/rate-limiter-lld.md).

The editing environment has JRE 21 with compiler module but no ct.sym/JDK 17 or javac launcher, so checks were compiled with Java 17 syntax/classfile target via the compiler module and run on JRE 21. The normal --release 17 build is still required for strict Java 17 API verification.

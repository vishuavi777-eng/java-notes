# Production Concurrency Diagnostics and Tuning

## Diagnose first, tune second

| Symptom | Possible cause | Inspect |
|---|---|---|
| High CPU | Busy loop, CAS contention, excessive runnable threads | JFR CPU samples, repeated thread dumps |
| High latency, low CPU | Blocking I/O, lock contention, saturated pool | Queue wait, thread dump, downstream latency |
| Requests never finish | Deadlock, starvation, unbounded wait | Lock ownership and dependency chains |
| Increasing memory | Unbounded queue, ThreadLocal retained data, thread creation | Heap/threads, queued tasks, allocation profile |
| Rejections | Arrival rate exceeds configured capacity | Active workers, queue depth, rejection counters |

For authorized local JVM processes, replace PID with actual process ID:

```text
jcmd PID Thread.print -l
jcmd PID JFR.start name=concurrency duration=60s filename=/secure/path/concurrency.jfr
```

Take multiple thread dumps to distinguish a stable block from transient waits. jcmd requires appropriate permissions and can impose overhead. Recordings/dumps may contain sensitive details; store them securely. ThreadMXBean.findDeadlockedThreads detects certain monitor and ownable synchronizer cycles in platform threads (not all application-level dependency cycles). Java 21 virtual threads have dedicated dump facilities; check the JDK version.

## Read a thread dump

- BLOCKED at synchronized: identify owner and monitor ID, then its stack.
- WAITING/TIMED_WAITING: identify wait, park, join, queue or other blocking call; not all waiting is a problem.
- RUNNABLE: may be CPU-active or blocked in native operations, so correlate with CPU measurements.
- Thread pool starvation: workers all await Futures whose tasks remain queued in the same pool. No monitor cycle is required.

## Measure executor capacity

Monitor active and total workers, queue size/capacity, oldest task age, submitted/completed/rejected counts, task queue wait and runtime percentiles. Pool metrics are approximate under concurrency. Distinguish queueing time from actual execution and client latency.

Use bounded queues, bounded downstream concurrency, request budgets and explicit overload responses. Avoid blindly increasing maximum workers; database pool or CPU may be the bottleneck. Rate limiting controls rate; a semaphore controls in-flight concurrency. Retries need bounded attempts and jitter, not unbounded synchronized retries.

## Testing concurrent code

Use CountDownLatch/Barrier to arrange phases instead of sleep-based ordering. Join or get results with deadlines, assert invariants (total balance, no lost items), repeat under contention and vary worker counts. One successful stress run is not a proof of correctness. Use tools such as jcstress for memory-model litmus tests and JMH for benchmarking (warmup/forks). Do not benchmark using a single nanoTime call.

See [hands-on lab](hands-on-concurrency-problems.md), [pool configuration](threadpoolexecutor-and-queues.md) and [JVM diagnostics](../jvm/memory-leaks-and-diagnostics.md).

## References

[Java 17 jcmd](https://docs.oracle.com/en/java/javase/17/docs/specs/man/jcmd.html) · [ThreadMXBean](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/java/lang/management/ThreadMXBean.html) · [OpenJDK jcstress](https://openjdk.org/projects/code-tools/jcstress/) · [JMH](https://openjdk.org/projects/code-tools/jmh/)

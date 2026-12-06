# Virtual Threads (Java 21+)

## Why virtual threads?

Platform threads generally map to OS threads and have relatively high per-thread resource costs. Virtual threads are JVM-managed lightweight threads introduced as a permanent feature in Java 21. Many virtual threads can share a smaller number of platform carrier threads.

A virtual thread mounts onto a carrier to run; many supported blocking operations unmount it while waiting, freeing the carrier for another virtual thread. It can later resume on another carrier. This allows straightforward blocking-style code at high I/O concurrency. It does not make CPU-bound calculations faster or eliminate the need for locks.

| Platform thread pool | Virtual thread per task |
|---|---|
| Reuse comparatively expensive worker threads | Create fresh lightweight thread for each task |
| Bound concurrent work via pool/queue | Bound scarce external resources separately |
| Suitable for CPU workers and existing managed executors | Particularly useful for many blocking I/O tasks |

## Java 21 example (not Java 17)

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws Exception {
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<Boolean> result = pool.submit(() -> Thread.currentThread().isVirtual());
            System.out.println(result.get());
        }
    }
}
```

Output: true. Thread.ofVirtual().start(task) is another Java 21 API. Virtual threads are daemon threads. Use join or executor ownership to await required work.

## Practical constraints

- Do not pool virtual threads to limit their number; use semaphore or resource pools to limit downstream concurrency. An unlimited number of requests can still exhaust heap, connections or service quotas.
- Java 21–23: blocking while inside synchronized or native/foreign code can pin a virtual thread to its carrier. Java 24 removes monitor-related pinning in ordinary synchronized operations; native/foreign cases can remain. Pinning is a scalability issue, not a correctness issue. Avoid long I/O under locks regardless.
- ThreadLocal works but per-thread expensive state is especially wasteful with large numbers of virtual threads. Do not use thread locals to cache scarce resources.
- Virtual threads do not guarantee better latency; measure throughput, CPU, memory and external bottlenecks. Keep deadlines, cancellation and backpressure.
- Structured concurrency and scoped values have separate version histories; do not assume Java 21 preview APIs are permanent in that release.

## Interview answer

Virtual threads are lightweight JVM-scheduled threads, useful for blocking I/O at high concurrency. Blocking often frees the carrier; CPU work still needs CPU cores. I use one virtual thread per task and limit downstream resources separately. Java 17 code cannot use these APIs.

## References

[Oracle Java 21 virtual threads](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html) · [Oracle Java 24 virtual threads](https://docs.oracle.com/en/java/javase/24/core/virtual-threads.html) · [Java 21 Executors](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Executors.html)

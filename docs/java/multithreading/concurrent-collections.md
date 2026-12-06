# Concurrent Collections in Multithreaded Code

## Choosing the right collection

For implementation details see the canonical [concurrent collections guide](../collections-framework/concurrent-collections.md). Here the focus is choosing safe operations.

| Collection | Best use | Caveat |
|---|---|---|
| ConcurrentHashMap | Concurrent key lookups/updates | No null keys/values; individual operations not multi-key atomic |
| Collections.synchronizedMap | Simple externally synchronized map | Lock wrapper during iteration/compound operations |
| CopyOnWriteArrayList | Read-mostly listeners | Copies array on mutation; snapshot iterator |
| ConcurrentLinkedQueue | Concurrent nonblocking FIFO | No capacity bound; size can be expensive/inexact during mutation |
| BlockingQueue | Producer-consumer handoff | Choose capacity, interruption and shutdown policy |
| ConcurrentSkipListMap | Concurrent sorted keys | Expected logarithmic operations |

HashMap is not safe for unsynchronized concurrent mutation; lost updates, visibility failures or structural inconsistency may occur. Avoid claiming a particular corruption is universal.

## Atomic per-key update

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws InterruptedException {
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
        Runnable hit = () -> {
            for (int i=0; i<1000; i++) counts.merge("java", 1, Integer::sum);
        };
        Thread a = new Thread(hit), b = new Thread(hit);
        a.start(); b.start(); a.join(); b.join();
        System.out.println(counts.get("java"));
    }
}
```

Output: 2000. get+put is not atomic; use merge, compute, computeIfAbsent or putIfAbsent based on the contract. Mapping functions should be short, avoid updating the same map recursively and avoid blocking network calls. A map's values themselves may be mutable and unsafe.

## Iteration and internals

Modern OpenJDK ConcurrentHashMap uses CAS for some insertions and synchronization for contended bins, with cooperative resize and generally nonblocking retrieval. Old Java 7 segment-lock descriptions are historical. Its iterators are weakly consistent, not snapshots and not fail-fast. CopyOnWriteArrayList iterators are snapshots and do not support iterator mutations.

Collections.synchronizedMap protects operations with the wrapper monitor, so iterate while holding that monitor. For multi-key invariant such as debit/credit, use a separate transaction or lock protecting the entire operation rather than a concurrent map alone.

## Interview answer

ConcurrentHashMap provides thread-safe key-level operations and typically allows many readers and writers. I use atomic map methods rather than check-then-act; use CopyOnWriteArrayList for rarely changed subscribers, and bounded BlockingQueue for workload handoff.

## References

[ConcurrentHashMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html) · [CopyOnWriteArrayList](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CopyOnWriteArrayList.html) · [Collections](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Collections.html)

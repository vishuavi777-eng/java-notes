# Garbage Collection

## Reachability, not reference counting

A managed object is eligible for reclamation when it is no longer reachable according to GC reachability rules. HotSpot traces from roots such as active thread references, JNI handles and reachable class-associated references. Cycles do not prevent collection if unreachable. Eligibility does not guarantee when memory will be reclaimed.

```java
class Node { Node next; }
class Example {
    public static void main(String[] args) {
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a;
        a = null;
        b = null;
        System.out.println("No application reference remains");
    }
}
```

Output: No application reference remains. Both nodes can become unreachable despite their cycle. Do not use System.gc to test when they are collected; it is a request, not a guarantee.

## Generational collection

Many objects die young; generational collectors exploit this observation. In common HotSpot generational designs objects often start in young space, surviving objects may move through survivor regions and eventually promote to old space. G1 uses regions rather than a single contiguous young/old layout. Allocation and promotion policies depend on the selected collector and workload.

## Collection mechanics

| Technique | Trade-off |
|---|---|
| Mark | Identify reachable objects |
| Sweep | Reclaim unmarked memory; can leave fragmentation |
| Compact / evacuate | Move survivors and update references; reduces fragmentation at movement cost |
| Concurrent work | Reduce pauses by doing parts of GC alongside application threads; still has overhead and some pauses |

Young collection, mixed collection (G1) and full GC are not universal synonyms. Collector logs specify the actual event.

## Collectors in HotSpot Java 17

| Collector | Primary trade-off | Flag |
|---|---|---|
| Serial | Simple, single-threaded GC for smaller workloads | -XX:+UseSerialGC |
| Parallel | Throughput via parallel GC work | -XX:+UseParallelGC |
| G1 | Region-based generational GC balancing pause goals and throughput; default on many server-class configurations | -XX:+UseG1GC |
| ZGC | Low-pause concurrent GC, non-generational in Java 17 | -XX:+UseZGC |
| Shenandoah | Low-pause concurrent compaction; availability depends on JDK distribution | -XX:+UseShenandoahGC |

CMS was removed before Java 17. No collector guarantees zero pauses or freedom from allocation stalls.

## Finalization and resource cleanup

Object.finalize is deprecated in Java 17; it is unpredictable and can resurrect an object by making it reachable again. It is not a destructor and is not guaranteed to run. Use try-with-resources for deterministic disposal; Cleaner is only a fallback where appropriate.

## Interview questions

- Is nulling a reference sufficient? Only if no other path keeps the object reachable.
- Is a memory leak possible in Java? Yes, when unnecessary objects remain reachable.
- Does minor GC always imply a short pause? No; live data volume and collector behavior matter.
- Can GC reclaim files and connections promptly? No contract guarantees that; close them.

See [memory leaks and diagnostics](memory-leaks-and-diagnostics.md).

## References

[Java 17 GC tuning guide](https://docs.oracle.com/en/java/javase/17/gctuning/) · [Reference API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ref/package-summary.html)

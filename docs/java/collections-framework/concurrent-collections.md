# Concurrent Collections and ConcurrentHashMap Internals

## Why ordinary collections are unsafe

Shared mutable HashMap or ArrayList is not safe for concurrent structural modifications without synchronization. Concurrent updates can lose data or observe inconsistent state. Synchronization is needed for visibility and atomicity, not merely to avoid ConcurrentModificationException.

## ConcurrentHashMap internals (OpenJDK 17)

ConcurrentHashMap implements ConcurrentMap. Reads generally do not acquire locks and can overlap updates. Null keys and values are forbidden, so null from a retrieval means no mapping at that point.

### Java 7 vs Java 8+

| Java 7 design | Java 8+ design |
|---|---|
| Segment-based locking | Table bins, CAS, synchronization on occupied bins |
| Separate segment structures | Single table with list/tree bins |
| Locking on segments for updates | More fine-grained synchronization during updates |

The concurrencyLevel constructor argument is still accepted as a sizing hint; it does not create fixed segments in modern implementations.

### How put works

1. Spread the key hash and find the target bin, initializing the table if necessary.
2. When the bin is empty, attempt a compare-and-set (CAS) to publish a new node without taking a bin lock.
3. When the bin is occupied, coordinate updates using synchronization on the bin's first node or the tree-bin mechanism, rechecking that it is still current.
4. Update an existing key or insert a new node; update count.
5. When resizing, forwarding nodes mark transferred bins. Threads encountering the resize can help transfer work.

CAS compares an expected memory value to the actual value and conditionally changes it atomically. A failed CAS can retry or take another path. Different bins may be updated concurrently; writes to the same occupied bin may contend. The map is **not completely lock-free**.

### How get works

It reads the table/bin references with visibility guarantees and searches list or tree nodes. If it encounters a forwarding node during resize, it follows the next table. A completed update for a key happens-before a non-null retrieval that reports that update. Whole-map operations do not provide a single atomic snapshot while updates are concurrent.

### Counters and tree bins

OpenJDK uses a base count plus striped counter cells under contention to reduce contention on one count. Tree bins reduce collision costs under heavy collisions. Capacity, treeification and counter layout are implementation details, not API requirements.

## Atomic single-key operations

Incorrect check-then-act:

```java
// Even on a ConcurrentHashMap, this pair is not atomic.
if (!map.containsKey("A")) {
    map.put("A", 1);
}
```

Use putIfAbsent when insertion must not overwrite another thread's entry. For increments, use merge or compute.

```java
ConcurrentMap<String, Integer> counts = new ConcurrentHashMap<>();
counts.merge("OPEN", 1, Integer::sum);
counts.merge("OPEN", 1, Integer::sum);
System.out.println(counts.get("OPEN")); // 2
```

computeIfAbsent performs a per-key computation atomically when necessary. Keep computation short, avoid blocking I/O or recursive updates to other mappings in the same map.

```java
ConcurrentHashMap<String, LongAdder> metrics = new ConcurrentHashMap<>();
metrics.computeIfAbsent("requests", key -> new LongAdder()).increment();
System.out.println(metrics.get("requests").sum()); // 1
```

LongAdder is useful for high-contention counters, not for atomic read-and-reset or coordination decisions requiring a precise snapshot.

Operations affecting multiple keys still need an explicit consistency strategy (lock, immutable snapshot, transaction in durable storage, or other design).

## ConcurrentHashMap vs Hashtable vs synchronizedMap

| Feature | ConcurrentHashMap | Hashtable | Collections.synchronizedMap |
|---|---|---|---|
| Reads | Generally non-blocking | Synchronized | Synchronized on wrapper |
| Updates | Per-bin coordination/CAS | Synchronized methods | Wrapper synchronization |
| Null keys/values | No | No | Backing-map dependent |
| Iteration | Weakly consistent | Fail-fast iterators; legacy enumeration differs | Backing iterator; external lock required |
| Check-then-act | Use atomic map methods | External synchronization when multiple calls | External synchronization when multiple calls |

A weakly consistent iterator may observe some concurrent updates, never throws CME for concurrent map modification, and is not a snapshot. size and isEmpty can reflect transient states and should not drive correctness-sensitive coordination while concurrent updates are active.

## CopyOnWriteArrayList

CopyOnWriteArrayList publishes a new backing array on mutation. Iterators capture a stable array snapshot. Reads are efficient; writes require O(n) copying and allocation. Iterators do not support remove, add or set. Good fit for small read-mostly listener registries; poor fit for frequently modified large lists.

```java
CopyOnWriteArrayList<String> listeners = new CopyOnWriteArrayList<>();
listeners.add("audit");
Iterator<String> before = listeners.iterator();
listeners.add("metrics");
System.out.println(before.next());    // audit
System.out.println(before.hasNext()); // false
```

CopyOnWriteArraySet uses a copy-on-write list internally and is useful for small read-mostly sets.

## Concurrent queues and maps

| Collection | Use |
|---|---|
| ConcurrentLinkedQueue | Concurrent unbounded FIFO, non-blocking offer/poll |
| ArrayBlockingQueue | Bounded array-backed FIFO, producer backpressure |
| LinkedBlockingQueue | Linked-node FIFO, optional bounded capacity |
| PriorityBlockingQueue | Concurrent priority ordering, logically unbounded |
| SynchronousQueue | Direct producer-consumer handoff, no storage capacity |
| ConcurrentSkipListMap / Set | Concurrent sorted keys/elements |

BlockingQueue put waits for space, take waits for an element; both are interruptible. offer/poll can use immediate or timed variants. Pick bounded capacities deliberately so overload produces backpressure rather than unbounded memory growth. See [producer-consumer and BlockingQueue](../multithreading/wait-notify-producer-consumer-blockingqueue.md).

## Interview Answer

ConcurrentHashMap in Java 8+ uses CAS for empty bins and fine-grained coordination for updates to existing bins. Reads generally avoid locks; different bins can be updated simultaneously. Atomic methods like putIfAbsent, compute and merge prevent races for individual keys. It disallows nulls and supports weakly consistent iterators. I use CopyOnWriteArrayList only in read-mostly workloads and bounded BlockingQueue for producer-consumer handoffs.

## Quick Revision

- CHM is not fully lock-free and is not a transaction across multiple keys.
- Java 7 segments; Java 8+ bin-level coordination.
- Do not use containsKey + put for atomic insertion.
- Weak consistency is not a snapshot.
- Copy-on-write reads cheap, writes expensive.
- Synchronize externally during synchronized-wrapper traversal.

[ConcurrentHashMap API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html) · [OpenJDK 17 implementation](https://github.com/openjdk/jdk17u/blob/master/src/java.base/share/classes/java/util/concurrent/ConcurrentHashMap.java) · [CopyOnWriteArrayList API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CopyOnWriteArrayList.html)

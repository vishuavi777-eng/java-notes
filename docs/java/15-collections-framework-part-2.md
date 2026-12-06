# Collections Framework Part 2 — Advanced Topics and Complexity

## Overview

This page is the advanced learning and interview revision map. Follow the linked canonical pages for detailed internals and implementation examples. All examples use Java 17 unless noted.

| Topic | Detailed notes |
|---|---|
| Red-black tree, sorted collections and comparators | [TreeMap and iteration](collections-framework/fail-fast-treemap-comparable-comparator.md) |
| ConcurrentHashMap, CAS, weak consistency, copy-on-write | [Concurrent collections](collections-framework/concurrent-collections.md) |
| Generics, invariance, wildcards, PECS and erasure | [Generics](collections-framework/generics.md) |
| Queue, stack, heap and legacy classes | [Queues and deques](collections-framework/queues-and-deques.md) |
| Views, defensive copies, immutable collections, utilities | [Collection utilities](collections-framework/collection-utilities-and-immutability.md) |
| LRU, hashing and common Map operations | [HashMap internals](collections-framework/hashmap-internals.md) |

## Time complexity master table

All costs assume ordinary comparison, hashing and equality cost. Expected hash operations assume good distribution. Amortized means averaged across an operation sequence; an individual growth operation can cost more.

### Lists and deques

| Operation | ArrayList | LinkedList | ArrayDeque |
|---|---|---|---|
| get(index) | O(1) | O(n) | Not supported |
| Append | Amortized O(1) | O(1) | Amortized O(1) |
| Prepend | O(n) | O(1) | Amortized O(1) |
| Remove last | O(1) by index | O(1) | O(1) |
| Remove first | O(n) by index | O(1) | O(1) |
| Insert/remove at arbitrary index | O(n) | O(n) | Not supported |
| contains(element) | O(n) | O(n) | O(n) |
| Iterate | O(n) | O(n) | O(n) |

ArrayList.removeFirst and removeLast are available starting with Java 21, not Java 17. On Java 17 use indexed removal when appropriate.

### Sets

| Operation | HashSet | LinkedHashSet | TreeSet |
|---|---|---|---|
| add / contains / remove | Expected O(1) | Expected O(1) | O(log n) |
| Iteration | O(size + capacity) | O(size) | O(size) |
| Ordering | Unspecified | Insertion | Sorted |
| Null | One | One | Comparator-dependent |

### Maps

| Operation | HashMap | LinkedHashMap | TreeMap | ConcurrentHashMap |
|---|---|---|---|---|
| get / put / remove | Expected O(1) | Expected O(1) | O(log n) | Expected O(1) absent contention |
| Iteration | O(size + capacity) | O(size) | O(size) | Weakly consistent traversal |
| Order | Unspecified | Insertion or access | Sorted keys | Unspecified |
| Null key | One | One | Comparator-dependent | No |
| Null values | Yes | Yes | Yes | No |
| Thread-safe | No | No | No | Yes, individual operations |

HashMap and ConcurrentHashMap can suffer severe collision costs. A tree bin improves many collision cases but does not unconditionally guarantee O(log n) lookup for arbitrary keys. Resizing can cost O(n) or more when accounting for table traversal.

### PriorityQueue

| Operation | Cost |
|---|---|
| peek | O(1) |
| offer / poll | O(log n) heap adjustment, occasional growth |
| contains / remove(Object) | O(n) |
| Iterate | O(n), not sorted |

## Design scenarios

| Scenario | Recommended collection | Important caveat |
|---|---|---|
| Return page of DTOs from DB | ArrayList | Pre-size if known and appropriate |
| Deduplicate while retaining input order | LinkedHashSet | Uses equality contract |
| Maintain top K scores | PriorityQueue | Heap order is not sorted iteration |
| In-memory LRU | Access-order LinkedHashMap | Not thread-safe; not TTL-based |
| Concurrent request counters | ConcurrentHashMap + LongAdder | sum not atomic snapshot |
| Sorted range by employee ID | TreeMap | Comparison defines key equivalence |
| Read-mostly event listeners | CopyOnWriteArrayList | Writes copy array |
| Bounded task queue | ArrayBlockingQueue | Define overload/backpressure policy |

## Interview scenarios and answers

**Why not use LinkedList everywhere when inserts are O(1)?** Only endpoint or already-positioned node updates are constant time; indexed lookup is linear and allocation/locality costs often favor ArrayList.

**What if equals is true but hashCode differs?** The key contract is broken; a hash-based map/set can retain duplicate logical keys or fail to find an expected entry.

**Why does TreeSet remove a second employee with the same salary?** A comparator returning zero treats them as equivalent. Use a tie-breaker consistent with intended equality.

**Why is ConcurrentHashMap preferable to Hashtable?** Reads generally avoid locks, writes coordinate at bins, and independent operations can scale better. Atomic map methods avoid per-key check-then-act races.

**Why does Collections.unmodifiableList change when the source changes?** It exposes a backed read-only view. List.copyOf gives an unmodifiable shallow snapshot instead.

**Why choose List<? extends Number> instead of List<Number>?** It accepts lists of Number subtypes for reading. For writing Integer values to a collection, choose List<? super Integer>.

**When would you use ArrayDeque rather than Stack?** ArrayDeque offers efficient endpoint operations without the legacy Vector synchronization and exposes the Deque API. It is not a concurrent stack.

**What is the difference between size and capacity?** Size counts actual elements; capacity counts available backing positions. ArrayList size is public but internal capacity is not.

**When exactly does HashMap resize?** It normally resizes after insertion pushes size beyond its threshold; collision handling may resize earlier. Capacity 16 with load factor 0.75 typically grows after the 13th distinct mapping.

**Does a ConcurrentHashMap iterator reflect every change?** No. It is weakly consistent. It can observe some changes and does not provide a snapshot or throw CME for concurrent updates.

**What if a collection has to support concurrent writes and iteration?** Choose based on behavior. Copy-on-write is suited to read-mostly lists, concurrent maps to key lookups/updates, and blocking queues to producer-consumer handoffs.

**Why does Arrays.asList(intArray).size() return 1?** An int[] is one reference type element of the generic varargs list. Box the primitive stream to form a List<Integer>.

## Complete revision checklist

- [Overview and interface choices](collections-framework/index.md)
- [ArrayList growth and overloads](collections-framework/arraylist-internals.md)
- [LinkedList endpoint and traversal behavior](collections-framework/linkedlist-internals.md)
- [HashSet and equality contract](collections-framework/hashset-internals.md)
- [HashMap resizing, tree bins, LinkedHashMap and LRU](collections-framework/hashmap-internals.md)
- [Fail-fast, red-black trees, Comparator and Comparable](collections-framework/fail-fast-treemap-comparable-comparator.md)
- [Queues, stacks and heaps](collections-framework/queues-and-deques.md)
- [Concurrent collections](collections-framework/concurrent-collections.md)
- [Views, utilities and immutability](collections-framework/collection-utilities-and-immutability.md)
- [Generics and PECS](collections-framework/generics.md)

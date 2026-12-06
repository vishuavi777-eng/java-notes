# Java Collections Framework — Overview and Interfaces

## Definition

The Java Collections Framework provides reusable interfaces, implementations and algorithms for storing and processing objects. It separates **what operations a data structure supports** from **how those operations are implemented**. Introduced in Java 1.2, it standardized many operations previously handled by arrays and legacy classes such as Vector and Hashtable.

## Why It Matters

An employee search by ID, an ordered task history, a queue of pending requests and a set of unique permissions each need different behavior. Choosing the wrong structure can make an otherwise correct service slow, memory-heavy or unsafe under concurrent requests.

## Core interface hierarchy (Java 17)

| Interface | Extends | Meaning | Common implementations |
|---|---|---|---|
| Iterable | — | Can provide an iterator | All Collection implementations |
| Collection | Iterable | Group of elements | Parent of List, Set, Queue |
| List | Collection | Positional sequence | ArrayList, LinkedList |
| Set | Collection | No duplicate elements | HashSet, LinkedHashSet, TreeSet |
| SortedSet / NavigableSet | Set / SortedSet | Sorted elements, then navigation | TreeSet |
| Queue | Collection | Elements awaiting processing | PriorityQueue, ArrayDeque, LinkedList |
| Deque | Queue | Operations at both ends | ArrayDeque, LinkedList |
| Map | Separate hierarchy | Unique keys mapped to values | HashMap, LinkedHashMap, TreeMap |
| SortedMap / NavigableMap | Map / SortedMap | Sorted keys, then navigation | TreeMap |
| ConcurrentMap | Map | Concurrent-safe map operations | ConcurrentHashMap |

Map is part of the framework, but **does not extend Collection**. A collection represents individual elements; a map represents associations. Its `keySet()`, `values()` and `entrySet()` expose collection views.

Iterable defines `iterator()` and also has default methods `forEach()` and `spliterator()`. Collection adds operations such as `add`, `remove`, `size`, `contains` and `clear`. Some operations are optional; an unmodifiable implementation can throw UnsupportedOperationException.

Collection is an interface; Collections is a utility class with static algorithms and wrappers. Arrays is a utility class for arrays. Arrays have fixed length and can hold primitives; generic collections grow or shrink when supported and hold reference types.

## Core Example

Code snippets in this module assume the usual java.util imports. Concurrent examples additionally use java.util.concurrent and java.util.concurrent.atomic. Method snippets belong inside a class; runnable examples belong inside a method unless explicitly shown as a class.

```java
List<String> history = new ArrayList<>();
history.add("OPEN");
history.add("OPEN"); // duplicates permitted

Set<String> permissions = new HashSet<>();
permissions.add("READ");
permissions.add("READ"); // one element

Map<Integer, String> employees = new HashMap<>();
employees.put(1, "Asha");
employees.put(2, "Asha"); // values may repeat
employees.put(1, "Ravi"); // replaces the value for key 1
System.out.println(employees.size()); // 2
```

Declare variables using the relevant interface where possible. Use implementation-specific types only when you need extra methods, such as ArrayList.ensureCapacity.

## Choose the right implementation

| Need | Prefer | Reason |
|---|---|---|
| Random access and append | ArrayList | Array indexing, amortized constant append |
| FIFO queue or LIFO stack | ArrayDeque | Efficient operations at both ends |
| Priority-based processing | PriorityQueue | Efficient retrieval of smallest/highest-priority element |
| Unique membership | HashSet | Expected constant-time membership |
| Unique elements in insertion order | LinkedHashSet | Retains encounter order |
| Sorted unique values | TreeSet | Sorted traversal and range operations |
| Lookup by key | HashMap | Expected constant-time lookup |
| Predictable map iteration / simple LRU | LinkedHashMap | Insertion or access order |
| Sorted keys, floor/ceiling lookup | TreeMap | Ordered map |
| Concurrent key-value updates | ConcurrentHashMap | Atomic per-key operations |
| Producer-consumer handoff | BlockingQueue | Capacity and blocking semantics |

Order and uniqueness are different concepts. A List preserves its current positional order, not necessarily its original insertion order after sorting or insertion at an index. HashSet and HashMap do not promise any iteration order. Sorted collections determine uniqueness by comparison; hash-based collections use hashing and equality.

## Learning path

1. [ArrayList internals](arraylist-internals.md) — capacity, growth, shifting and views.
2. [LinkedList internals](linkedlist-internals.md) — nodes, traversal and trade-offs.
3. [Queues, deques and heaps](queues-and-deques.md) — FIFO, LIFO, priority queues and legacy classes.
4. [HashSet internals](hashset-internals.md) — equality contract, uniqueness and ordered sets.
5. [HashMap internals](hashmap-internals.md) — hashing, collisions, resizing, map methods.
6. [Sorted collections, comparators and iteration](fail-fast-treemap-comparable-comparator.md) — red-black trees, sorting and traversal.
7. [Advanced Collections and complexity](../15-collections-framework-part-2.md) — implementation selection and quick revision.
8. [Collection utilities, views and immutability](collection-utilities-and-immutability.md).
9. [Concurrent collections](concurrent-collections.md).
10. [Generics and PECS](generics.md).

## Common Traps

- Do not assume a HashMap's iteration order is stable because it looks sorted in a small test.
- The interface contract does not guarantee all implementations accept null or support mutation.
- A map key is unique under that map's equality rules; inserting the same key with put replaces its mapping.
- Thread-safe implementation does not make an arbitrary sequence of calls atomic.

## Interview Answer

The Collections Framework offers standard interfaces for sequences, unique elements, queues and key-value mappings. I choose an implementation using access pattern, ordering, equality, time complexity and thread-safety requirements. For example, I use ArrayList for indexed access, HashMap for lookup, ArrayDeque for FIFO or stack operations, and ConcurrentHashMap for shared concurrent updates.

## Quick Revision

- List: ordered positions; duplicates usually allowed.
- Set: uniqueness; order depends on implementation.
- Queue: processing order; not always FIFO.
- Map: separate hierarchy; unique keys, repeatable values.
- Collection vs Collections: interface vs utility class.

[Java 17 Collections Framework overview](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/doc-files/coll-overview.html)

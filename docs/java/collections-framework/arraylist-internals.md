# ArrayList Internals

## Definition

ArrayList is a resizable array implementation of List. It supports indexed access, duplicates and null elements. It is not synchronized.

## Why It Matters

ArrayList is a good default for a collection of database results or DTOs that will be traversed, read by index or appended to. Knowing how growth and shifting work explains its performance better than memorizing a complexity table.

## Internal structure

OpenJDK 17 uses an Object[] array called elementData and a separate size field. The array contains references (not the full objects).

```text
index       0      1      2      3      4
elementData [ A ][ B ][ C ][null][null]
size = 3; capacity = 5
```

Size is the number of stored elements; capacity is the backing array length. Capacity is not exposed as a public getter. get(3) fails in this example even though the array has that position.

## Constructors and growth

| Constructor | OpenJDK 17 initial allocation |
|---|---|
| new ArrayList<>() | Empty backing array, first ordinary add allocates capacity 10 |
| new ArrayList<>(0) | Explicit zero capacity, first add allocates capacity 1 |
| new ArrayList<>(2) | Capacity 2, size 0 |
| new ArrayList<>(collection) | Copies elements into a new backing array |

When adding to a full list:

1. Compute the minimum required capacity.
2. Prefer growth by approximately half the old capacity (roughly 1.5×), subject to minimum required length and maximum array size handling.
3. Allocate a new array and copy old references.
4. Store the new element and increase size.

Typical default growth: 10 → 15 → 22 → 33. These are implementation details, not promises of the List or ArrayList API. Small capacities and bulk additions may grow by a different factor.

```java
ArrayList<Integer> list = new ArrayList<>(2);
list.add(1);
list.add(2);
list.add(3);
System.out.println(list.size()); // 3
```

Capacity becomes 3 in this OpenJDK 17 example; adding a fourth element grows it to 4. The default constructor and explicit zero constructor use different empty-array sentinels. An explicitly zero-sized list grows to 1, then 2, then 3. Never infer capacity from size alone.

![ArrayList grows from a full backing array of capacity two to a new array of capacity three](../../assets/diagrams/java-arraylist-growth.svg)

## Why add is amortized O(1)

Most appends perform one array write. A resize copies O(n) references, but geometric growth means the total copying across n appends is O(n). Therefore the average cost per append across that sequence is constant. An individual resizing append remains O(n).

## Indexed insertion and removal

Insert at index 1 in [A, B, C]:

```text
Before:    A B C _
Shift:     A _ B C
Insert X:  A X B C
```

Elements after the index shift right on insertion and left on deletion. OpenJDK uses bulk array copying; it clears vacated references on removal so unreachable objects can be collected.

| Operation | Cost |
|---|---|
| get / set | O(1) |
| add at end | Amortized O(1); O(n) when growing |
| add / remove by index | O(n) worst case |
| remove last by index | O(1) |
| contains / indexOf / remove(Object) | O(n) |
| Iterate | O(n) |
| sort | O(n log n) worst case for ordinary comparator cost |

Java 17 does not have ArrayList.removeFirst/removeLast. Use remove(0) and remove(size() - 1) after checking emptiness. The sequenced collection API was added in Java 21.

## Core Example — overloaded remove

```java
List<Integer> values = new ArrayList<>(List.of(10, 20, 30));
values.remove(1);                  // index 1: removes 20
values.remove(Integer.valueOf(10)); // object: removes 10
System.out.println(values); // [30]
```

The index overload returns the removed element; the object overload returns whether removal occurred.

## Capacity management and views

- ensureCapacity(n): reserve enough capacity for planned additions; does not change size.
- trimToSize(): reduce capacity to current size; may allocate/copy.
- clear(): removes references but normally retains allocated capacity.
- subList(from, to): backed range view, not a copy. Structural modifications through the parent outside the view invalidate its semantics.
- new ArrayList<>(list.subList(0, 2)): independent shallow copy of that range.

ArrayList implements RandomAccess, a marker interface that signals fast indexed access. Generic algorithms can choose indexed traversal for RandomAccess lists and iterator traversal for sequential lists.

## ArrayList vs LinkedList

ArrayList usually has better locality and lower per-element overhead because it stores references contiguously. LinkedList allocates a node per element and follows pointers. A linked list only gets constant-time insertion when the position is already known or is an endpoint; finding an arbitrary index takes linear time.

See [LinkedList internals](linkedlist-internals.md) for the full comparison.

## Common Traps

- Size and capacity differ; setting beyond size throws IndexOutOfBoundsException.
- ArrayList is not thread-safe; fail-fast iteration is not synchronization.
- Copying a list copies references, not necessarily objects.
- Arrays.asList returns a fixed-size backed list, not a resizable ArrayList.
- Repeated remove(0) shifts the remaining elements; prefer ArrayDeque for FIFO.

## Interview Answer

ArrayList uses a backing Object array and a separate size. Indexed access is constant-time. When capacity is exhausted, OpenJDK typically grows the array by around 50 percent and copies old references, so appending is amortized O(1). Inserting and deleting in the middle require shifting, which is O(n). It is an excellent default list for read-heavy and sequential processing but not a thread-safe collection.

## Quick Revision

- Default constructor allocates 10 slots on first ordinary add in OpenJDK 17.
- Explicit zero capacity grows differently.
- Capacity growth is an implementation detail.
- get/set O(1), middle insertion/deletion O(n), append amortized O(1).
- Preserve capacity if reusing; pre-size if a large size is known.

[Java 17 ArrayList API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ArrayList.html) · [OpenJDK 17 ArrayList source](https://github.com/openjdk/jdk17u/blob/master/src/java.base/share/classes/java/util/ArrayList.java)

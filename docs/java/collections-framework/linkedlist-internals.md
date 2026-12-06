# LinkedList Internals

## Definition

LinkedList is a doubly linked implementation of both List and Deque. It supports positional list operations and insertion/removal at both ends. It accepts duplicates and null elements, but is not synchronized.

## Internal structure

OpenJDK 17 maintains first and last node references and a size. Each node contains an item, previous node reference and next node reference.

```text
first                              last
  |                                  |
[ A ] <----> [ B ] <----> [ C ]
prev=null                       next=null
```

Unlike ArrayList, there is no backing array or capacity growth. Nodes are allocated individually.

## Traversal and update

For get(index), the implementation traverses from whichever end is closer. This reduces average traversals but the worst case remains O(n). At a known node, inserting between two nodes updates their links and the new node's links; deleting updates neighboring links and clears the removed node's references.

```text
Before: A <-> C
After:  A <-> B <-> C
```

addFirst/addLast are constant time because the endpoints are already known. removeFirst/removeLast are also constant time. add(index, item) is linear in the worst case because it first locates the node. A ListIterator at the correct position can add or remove in constant time without a new search.

## Core Example

```java
Deque<String> queue = new LinkedList<>();
queue.offerLast("Task A");
queue.offerLast("Task B");
System.out.println(queue.pollFirst()); // Task A
System.out.println(queue.peekFirst()); // Task B
```

Use ArrayDeque by default for a single-threaded queue or stack unless LinkedList's List operations are also necessary. Although LinkedList permits null, avoid storing null when using queue operations because poll returning null means an empty queue.

## Comparison

| Operation | ArrayList | LinkedList |
|---|---|---|
| get / set(index) | O(1) | O(n) worst case |
| Append | Amortized O(1) | O(1) |
| Add at beginning | O(n) | O(1) |
| Delete last | O(1) by index | O(1) |
| Insert/delete at arbitrary index | O(n) shifting | O(n) locating |
| Modify at positioned ListIterator | O(n) worst case shifting | O(1) |
| Sequential traversal | O(n) | O(n) |
| Memory | Backing reference array + spare capacity | Allocated nodes with two links |

ArrayList is typically faster for random reads, traversal and many ordinary workloads due to locality and fewer allocations. A LinkedList is not always faster for insertion: pointer maintenance, cache misses, object allocation and traversal cost matter. Benchmark actual workloads before treating a table as a performance guarantee.

## Performance trap: indexed traversal

```java
List<Integer> list = new LinkedList<>(List.of(1, 2, 3));
for (Integer value : list) {
    System.out.println(value);
}
```

Prefer the iterator-based loop above. Repeated get(i) in a loop over a LinkedList is O(n²); iterator traversal is O(n).

## Queue and Deque methods

| Action | Throwing method | Special-value method |
|---|---|---|
| Insert first | addFirst | offerFirst |
| Remove first | removeFirst | pollFirst |
| Examine first | getFirst | peekFirst |
| Insert last | addLast | offerLast |
| Remove last | removeLast | pollLast |
| Examine last | getLast | peekLast |

Removal/examination on an empty deque throws NoSuchElementException for the throwing forms; polling/peeking returns null. Inserting into a bounded deque may fail or return false. LinkedList itself is unbounded except resource limits.

## Common Traps

- LinkedList.get(0) and get(size()-1) are constant time, not all indexed operations.
- An O(1) node update does not imply O(1) lookup.
- Neither ArrayList nor LinkedList is thread-safe.
- A queue interface is a better declaration when only queue operations are needed.

## Interview Answer

LinkedList is a doubly linked list with references to its first and last nodes. Endpoint operations are O(1), but indexed access requires traversal and is O(n) in the worst case. ArrayList is generally preferable for indexed access and traversal, while a deque is preferable for FIFO and LIFO operations. I would not choose LinkedList for arbitrary indexed inserts unless I also avoid repeated traversal.

## Quick Revision

- Node: item + prev + next.
- No array resizing; per-node allocation.
- O(1) endpoint operations, O(n) arbitrary indexed access.
- Iterator traversal is linear; repeated get(i) can be quadratic.

[Java 17 LinkedList API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/LinkedList.html)

# Queues, Deques, PriorityQueue and Legacy Collections

## Queue and Deque

A queue holds work awaiting processing. FIFO removes the oldest entry first; priority queues choose by priority instead. A Deque (double-ended queue) supports both endpoints, so it implements both queue and stack behavior.

| Operation | Throws on failure/empty | Special result |
|---|---|---|
| Insert | add | offer (false if capacity restriction) |
| Remove head | remove | poll (null if empty) |
| Inspect head | element | peek (null if empty) |

Prefer offer/poll/peek when an empty/full condition is normal. Null is best avoided in queue designs because poll/peek use it as an empty signal.

## ArrayDeque internals

ArrayDeque uses a resizable circular array with head and tail positions. The array can wrap around: removing the head advances a pointer instead of shifting all elements. Most endpoint methods are amortized O(1); growth copies elements. Search/removal by value is O(n). It does not permit null and is not thread-safe.

```java
Deque<String> queue = new ArrayDeque<>();
queue.offerLast("A");
queue.offerLast("B");
System.out.println(queue.pollFirst()); // A

Deque<String> stack = new ArrayDeque<>();
stack.push("A");
stack.push("B");
System.out.println(stack.pop()); // B
```

For a stack, push adds to the front, pop removes from the front, peek examines the front. Prefer ArrayDeque over legacy Stack for single-threaded LIFO work.

## PriorityQueue internals

A PriorityQueue is generally implemented using an array-backed binary min-heap. Each parent is ordered no later than its children. It is not a fully sorted array.

```text
       1
     /   \
    3     2
   /
  8
```

offer appends then sifts the element up; poll removes the root, moves the last element to the root, then sifts down. peek returns the head without moving elements.

| Operation | Complexity |
|---|---|
| peek / element / size | O(1) |
| offer / add / poll / remove() | O(log n) heap adjustment; occasional allocation |
| contains / remove(Object) | O(n) |
| Iteration | O(n), no sorted-order guarantee |

Natural ordering gives smallest first. A Comparator can choose largest first or order custom jobs. Null prohibited, duplicates allowed, ties not guaranteed FIFO. It is not synchronized.

```java
PriorityQueue<Integer> largestFirst = new PriorityQueue<>(Collections.reverseOrder());
largestFirst.offer(5);
largestFirst.offer(20);
largestFirst.offer(10);
System.out.println(largestFirst.poll()); // 20
```

### Example — top K largest values

```java
int k = 3;
PriorityQueue<Integer> minHeap = new PriorityQueue<>();
for (int n : List.of(4, 8, 1, 9, 2, 6)) {
    minHeap.offer(n);
    if (minHeap.size() > k) minHeap.poll();
}
System.out.println(minHeap.peek()); // 6, third largest
```

For positive k, keep only k elements. Complexity O(n log k) for k ≥ 2 (O(n) for k = 1), O(k) extra space. The heap contains the three largest values, but iteration does not guarantee their sorted order.

## Legacy implementations

| Class | Behavior | Modern preference |
|---|---|---|
| Vector | Resizable array, synchronized individual methods | ArrayList, or a suitable concurrent list |
| Stack | Extends Vector, exposes LIFO plus inherited list operations | ArrayDeque |
| Hashtable | Synchronized map, no null keys/values | ConcurrentHashMap or HashMap depending on concurrency |

Synchronization of individual calls does not make a compound check-then-act sequence atomic.

## Concurrent queues

Use ConcurrentLinkedQueue for concurrent non-blocking FIFO operations. Use BlockingQueue for handoff or bounded backpressure (ArrayBlockingQueue, LinkedBlockingQueue). See [concurrent collections](concurrent-collections.md) and [producer-consumer](../multithreading/wait-notify-producer-consumer-blockingqueue.md).

## Interview Answer

ArrayDeque is an efficient resizable circular array for FIFO or LIFO work; most endpoint operations are amortized constant time. PriorityQueue uses a binary heap, with logarithmic insertion and removal and constant-time peek. Use BlockingQueue for producer-consumer workloads where waiting and bounded capacity are necessary.

[Deque API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Deque.html) · [ArrayDeque API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ArrayDeque.html) · [PriorityQueue API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/PriorityQueue.html)

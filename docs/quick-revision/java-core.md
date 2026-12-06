# Java Core Quick Revision

## Must Know

- JVM loads, verifies, and executes Java bytecode.
- JRE runs Java applications.
- JDK includes tools for development.
- Java is platform independent because bytecode runs on JVM.

## OOP

- Encapsulation: hide data using classes and access methods.
- Inheritance: reuse behavior from parent class.
- Polymorphism: same method call behaves differently.
- Abstraction: hide implementation details.

## String

- `String` is immutable.
- String literals are stored in String pool.
- `StringBuilder` is mutable and not thread-safe.
- `StringBuffer` is mutable and synchronized.

## Collections

- ArrayList: dynamic reference array; O(1) get, amortized O(1) append, O(n) indexed insertion/deletion.
- LinkedList: doubly linked nodes; O(1) endpoints, O(n) indexed access.
- HashMap: expected O(1) lookup; default capacity 16, load factor 0.75; tree bins improve collisions but don't guarantee logarithmic lookup for every key.
- HashSet: HashMap-backed uniqueness; equality and hash-code contract.
- LinkedHashMap: insertion or access order; access-order supports LRU.
- TreeMap / TreeSet: red-black tree, logarithmic operations, comparison zero defines uniqueness.
- ArrayDeque: efficient FIFO/LIFO; PriorityQueue: heap, not sorted iteration.
- ConcurrentHashMap: atomic per-key operations, weakly consistent iteration, no null keys/values.
- List.copyOf: unmodifiable shallow snapshot; unmodifiableList: backed read-only view.
- Generics: invariant; producer extends, consumer super; type erasure.

[Detailed Collections learning path](../java/collections-framework/index.md) · [Complexity and interview revision](../java/15-collections-framework-part-2.md)

## Multithreading

- `synchronized` protects critical section.
- `volatile` gives visibility, not atomicity.
- `ExecutorService` manages thread pools.
- Deadlock happens when threads wait for each other forever.

## Interview Tip

For Java answers, explain concept, internal working, trap, and one example.


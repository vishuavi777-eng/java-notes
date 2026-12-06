# Java Core Quick Revision

## Must Know

- JVM loads, verifies, and executes Java bytecode.
- JRE is the runtime environment (JVM and libraries); modern JDKs need not package a separate JRE.
- JDK includes tools for development.
- Bytecode is portable across compatible JVMs, subject to platform-specific dependencies.

## Core language

- Primitives are values; references are values too. Java passes both by value.
- Widening may lose precision; narrowing may truncate or wrap. Unboxing null throws.
- Fields get default values; local variables require definite assignment.
- String equality uses equals; wrapper identity is not numeric equality.
- Constructor order: superclass first, then subclass field/instance initializers, then subclass body; avoid virtual calls from constructors.
- final reference does not imply immutable object. Prefer private state and defensive copies.
- Java 17 baseline: records, sealed types, switch expressions, instanceof patterns. Java 21 adds permanent switch patterns, virtual threads and sequenced collections.

## OOP

- Encapsulation: hide data using classes and access methods.
- Inheritance: reuse behavior from parent class.
- Polymorphism: overload resolution uses compile-time types; overriding dispatches on the actual receiver. Static methods and fields are hidden, not overridden.
- Abstraction: hide implementation details.

## String

- `String` is immutable.
- String literals are stored in String pool.
- `StringBuilder` is mutable and not thread-safe.
- `StringBuffer` is mutable and synchronized.

## Exceptions

- Checked exceptions must be caught or declared; unchecked exceptions need not be.
- Catch the most specific matching type first. A finally return or throw can replace an earlier result or failure.
- Try-with-resources closes in reverse order, preserves the body failure and attaches close failures as suppressed exceptions.

## JVM and troubleshooting

- Heap: shared objects; JVM stacks: per-thread frames; method area: class structures; HotSpot Metaspace: native class metadata.
- Load, link (verify, prepare, resolve), initialize; class identity also includes defining loader.
- GC traces reachability, can collect unreachable cycles, and cannot fix unnecessary reachable objects.
- Java 17 HotSpot: G1 is common default, Parallel favors throughput, ZGC and Shenandoah target low pauses.
- JIT can inline, deoptimize and eliminate allocations; escape analysis does not guarantee stack allocation.
- Diagnose heap and native memory separately; correlate GC logs, JFR, thread dumps and retention paths.

[Detailed JVM learning path](../java/jvm/index.md) · [Core Java features](../java/modern-java-features.md) · [OOP](../java/oop/index.md) · [Exceptions](../java/exception-handling/index.md)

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

## Stream API and functional programming

- Stream is a single-use pipeline, not storage. Intermediate stages are lazy; terminal drives traversal and may skip stages.
- filter keeps matches; map transforms one-to-one; flatMap flattens zero/many. sorted/distinct are stateful; limit/findFirst can short-circuit.
- takeWhile operates on an ordered matching prefix; filter does not stop at the first nonmatch.
- reduce needs neutral identity, associative operations and compatible combiner. collect supplies independent containers and merges partial results.
- groupingBy classifies with downstream aggregation; toMap needs duplicate-key policy; partitioningBy provides true/false groups.
- Stream.toList (Java 16+) is unmodifiable; Collectors.toList has no mutability guarantee.
- Optional.orElse is eager, orElseGet lazy; flatMap avoids nested Optionals.
- mapToInt/mapToLong avoid boxing; check overflow and empty aggregates.
- Spliterator partitions and reports source characteristics. Parallel streams are not automatically faster; avoid shared mutation and blocking I/O.
- Predicate tests, Function maps, Consumer acts, Supplier creates. andThen applies first function then next; compose reverses that application order.
- For second highest distinct salary, map salary → distinct → descending sort → skip(1) → findFirst. Define ties, order and absence.

[Stream API learning path](../java/stream-api/index.md) · [27 worked coding problems](../java/stream-api/hands-on-stream-interview-problems.md)

## Multithreading

- start creates a concurrent thread; run is an ordinary call; join waits for termination and establishes visibility.
- Race condition: correctness depends on interleaving; volatile count++ is not atomic.
- JMM: same-monitor unlock/lock, volatile write/read, start/join and documented concurrent handoffs establish happens-before.
- synchronized is reentrant and protects a specific monitor; static locks Class, instance locks this.
- CAS atomically compares and updates one variable; LongAdder suits contended statistics, not exact concurrent snapshots.
- wait releases the receiver monitor; sleep does not. Always recheck conditions in while loops.
- Deadlock: cyclic wait; prevent by consistent lock order. ReentrantLock offers timed/interruptible acquisition; unlock in finally.
- Executor admission: core → queue → max → reject. Bound queues and monitor saturation.
- Future.get blocks; submit captures failures. Interrupt is cooperative; shutdownNow does not guarantee termination.
- Latch waits once, barrier coordinates phases, semaphore caps in-flight tasks (not rate).
- CompletableFuture: thenCompose for dependent futures, thenCombine for independent results; use explicit executors and timeouts.
- ThreadLocal: remove in finally, especially in reused workers; use safe publication/immutable snapshots.
- Virtual threads (Java 21+) scale blocking I/O, not CPU; limit scarce resources separately.

[Concurrency learning path](../java/multithreading/index.md) · [Hands-on problems](../java/multithreading/hands-on-concurrency-problems.md)

## Interview Tip

For Java answers, explain concept, internal working, trap, and one example.


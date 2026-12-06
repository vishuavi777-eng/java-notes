# Java Memory Model, volatile, Atomic Classes and CAS

## Three distinct concerns

| Concern | Meaning | Example |
|---|---|---|
| Atomicity | Operation appears indivisible | AtomicInteger.incrementAndGet |
| Visibility | A thread can observe another thread's writes under the memory model | volatile publication |
| Ordering | Constraints on what writes may be observed | monitor release/acquire |

Compiler/JIT and CPU optimizations can reorder operations as long as legal observable behavior is preserved. Caches, registers and store buffers help explain why races are possible, but the JMM is the contract: volatile is not simply a command to always read physical RAM. Cache coherence alone cannot make unsynchronized programs correct.

## Happens-before

A happens-before edge orders actions and makes eligible earlier writes visible to later actions (subject to intervening writes). It is a partial order, not a wall-clock measurement.

| Edge | Example |
|---|---|
| Program order | Earlier action in same thread before later |
| Monitor unlock → later lock | Same monitor |
| volatile write → subsequent read | Same field |
| start → started thread actions | Publish state before start |
| Thread completion → successful join | Observe completed work |
| Transitivity | A→B and B→C imply A→C |

Concurrency utilities also document memory consistency guarantees: submit→task→Future.get; BlockingQueue put→access/remove; CountDownLatch countDown→successful await. Properly synchronized data-race-free code has sequentially consistent behavior, but compound invariants still need atomicity.

## volatile publication example

```java
class Example {
    static int data;
    static volatile boolean ready;
    public static void main(String[] args) throws InterruptedException {
        Thread reader = new Thread(() -> {
            while (!ready) Thread.onSpinWait();
            System.out.println(data);
        });
        reader.start();
        data = 42;
        ready = true;
        reader.join();
    }
}
```

Output: 42. Once reader observes true, the write of data before the volatile write is visible by transitivity. This is a short demonstration, not a production busy-wait design. Use a latch or queue rather than spinning indefinitely. Without volatile, the JMM does not guarantee the loop sees the update. volatile reference does not make fields of the object volatile; array elements are not volatile merely because the reference is.

## CAS — compare-and-set

CAS atomically compares current value with an expected value and writes an update if it matches. A failed attempt can retry using the latest value. Example: A reads 10, B changes 10→11, A's CAS(10,11) fails, A reads 11 and CAS(11,12) succeeds.

```java
import java.util.concurrent.atomic.AtomicInteger;
class Example {
    static final AtomicInteger count = new AtomicInteger();
    static void increment() {
        int old;
        do {
            old = count.get();
        } while (!count.compareAndSet(old, old + 1));
    }
    public static void main(String[] args) throws InterruptedException {
        Runnable job = () -> {
            for (int i=0; i<1000; i++) increment();
        };
        Thread a = new Thread(job), b = new Thread(job);
        a.start(); b.start(); a.join(); b.join();
        System.out.println(count.get());
    }
}
```

Output: 2000. Prefer incrementAndGet when available. JVM implementations use atomic instructions or equivalent mechanisms; CAS does not guarantee every thread progresses quickly. Under heavy contention retries cost CPU. The ABA problem occurs when a value changes A→B→A; CAS sees A again and cannot detect the history. AtomicStampedReference can encode a version for algorithms where this matters.

## Choosing a concurrency primitive

| Tool | Use |
|---|---|
| volatile | Independent state flag, safely published immutable reference |
| AtomicInteger/Long/Boolean/Reference | Independent variable with atomic updates |
| LongAdder | High-contention statistics, striped updates; sum is not an atomic snapshot |
| synchronized or Lock | Multiple related updates, invariants |
| Immutable object + volatile/atomic reference | Publish whole consistent snapshots |

AtomicReference compares reference identity, not equals. updateAndGet functions may run multiple times, so avoid side effects. volatile count++ is still read-modify-write. A volatile reference and mutable object's unsynchronized updates are not enough.

## Interview answer

The JMM defines legal observations between threads. volatile provides visibility and ordering but not compound atomicity. CAS updates one variable only if its expected value matches, while a lock protects multi-variable invariants. I use the lightest mechanism that preserves correctness.

See [safe publication and ThreadLocal](threadlocal-and-safe-publication.md).

## References

[JLS 17.4 memory model](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.4) · [Atomic classes](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/atomic/package-summary.html) · [LongAdder](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/atomic/LongAdder.html)

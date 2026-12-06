# Race Conditions, sleep and wait

## Race condition and data race

A race condition occurs when correctness depends on unpredictable order. A data race is conflicting accesses to the same variable by different threads, with at least one write, not ordered by happens-before. A compound operation can be incorrect even when individual accesses are thread-safe.

count++ is read, add, write. If two threads read 10 before either writes, both write 11: one update is lost. join waits for both threads but cannot fix the lost update.

```java
class Example {
    static int count;
    static synchronized void increment() { count++; }
    public static void main(String[] args) throws InterruptedException {
        Runnable job = () -> {
            for (int i = 0; i < 10000; i++) increment();
        };
        Thread a = new Thread(job), b = new Thread(job);
        a.start(); b.start();
        a.join(); b.join();
        System.out.println(count);
    }
}
```

Output: 20000. Removing synchronized makes the result nondeterministic, potentially still 20000. AtomicInteger.incrementAndGet is another option for one independent counter. For multiple related fields, use a lock around the entire invariant.

## sleep vs wait vs join

| Operation | Purpose | Releases monitor? | Ownership required? |
|---|---|---|---|
| Thread.sleep | Delay current thread | No | No |
| Object.wait | Wait for a condition | Only the receiver's monitor | Yes |
| Thread.join | Wait for target thread termination | Does not release arbitrary held monitors | No |

Both wait and sleep can throw InterruptedException; sleep duration is not precise. wait can return after notification, timeout, interruption (exception), or spurious wakeup. It reacquires the receiver monitor before returning or throwing. Do not use sleep as a synchronization mechanism.

```java
class Example {
    public static void main(String[] args) throws InterruptedException {
        Object lock = new Object();
        synchronized (lock) {
            Thread.sleep(1); // still owns lock
            System.out.println(Thread.holdsLock(lock));
            lock.wait(1);   // releases lock, then reacquires it
            System.out.println(Thread.holdsLock(lock));
        }
    }
}
```

Output: true, true. wait outside the receiver's monitor throws IllegalMonitorStateException. Calling sleep through a Thread instance still sleeps the current thread because sleep is static.

## Interview answer

Race conditions arise when shared operations interleave incorrectly. I protect a compound update using a common lock or an atomic operation for a single variable. sleep only delays the current thread; wait temporarily releases the specific monitor and must be paired with a condition loop.

See [producer-consumer](wait-notify-producer-consumer-blockingqueue.md) and [JMM](volatile-atomic-and-happens-before.md).

## References

[JLS wait sets and memory model](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html) · [Object API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html) · [Thread API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.html)

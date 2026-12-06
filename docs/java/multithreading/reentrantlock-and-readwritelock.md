# ReentrantLock, ReadWriteLock and StampedLock

## Explicit locking

ReentrantLock supports reentry, optional fairness, interruptible acquisition, timed acquisition and multiple Condition wait sets. Like synchronized, successful lock/unlock provide memory synchronization. Always release in finally after successful acquisition.

```java
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
class Example {
    public static void main(String[] args) throws InterruptedException {
        ReentrantLock lock = new ReentrantLock();
        if (lock.tryLock(100, TimeUnit.MILLISECONDS)) {
            try { System.out.println("locked"); }
            finally { lock.unlock(); }
        }
    }
}
```

Output: locked. lockInterruptibly responds to interruption while waiting; plain lock does not abort acquisition on interrupt. Never unlock if acquisition failed. Fair mode favors waiting threads but does not guarantee OS scheduling fairness, and untimed tryLock can barge. ReentrantLock uses AbstractQueuedSynchronizer in OpenJDK: acquisition state, CAS and a wait queue with parking/unparking; do not assume all Lock implementations work this way.

| Feature | synchronized | ReentrantLock |
|---|---|---|
| Release | Automatic | finally required |
| Timed acquisition | No | tryLock(timeout) |
| Interruptible acquisition | No | lockInterruptibly |
| Wait sets | One monitor wait set | Multiple Conditions |
| Reentrant | Yes | Yes |

Condition.await releases its associated lock and reacquires it before returning. signal/signalAll require owning that lock; guard with while, just like wait/notify. This enables separate notEmpty and notFull wait sets for a bounded queue.

## ReadWriteLock

Read locks can coexist; a write lock excludes other readers and writers. Useful for long read operations and infrequent writes, but overhead may outweigh benefits for small operations. Always protect reads and writes using the same read/write lock.

```java
import java.util.*;
import java.util.concurrent.locks.*;
class Cache {
    private final Map<String, String> map = new HashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    String get(String key) {
        lock.readLock().lock();
        try { return map.get(key); }
        finally { lock.readLock().unlock(); }
    }
    void put(String key, String value) {
        lock.writeLock().lock();
        try { map.put(key, value); }
        finally { lock.writeLock().unlock(); }
    }
}
class Example {
    public static void main(String[] args) {
        Cache cache = new Cache();
        cache.put("id", "employee");
        System.out.println(cache.get("id"));
    }
}
```

Output: employee. Read-to-write upgrade is not supported by ReentrantReadWriteLock: release read, acquire write, recheck condition. Downgrade by acquiring read while holding write, then releasing write. Nonfair mode can indefinitely postpone readers/writers.

## StampedLock (advanced)

StampedLock is not reentrant. Optimistic read obtains a stamp, copies fields into local variables, then validates the stamp. If invalid, retry under a real read lock. Use only read operations until validated; do not act on potentially inconsistent data. It is not a drop-in replacement for ReentrantLock and does not support Condition.

## Interview answer

I choose synchronized for simple critical sections, ReentrantLock for timeout/interruptible acquisition or multiple conditions, and ReadWriteLock for measured read-heavy workloads. I release explicit locks in finally and avoid lock upgrades or lock order cycles.

## References

[ReentrantLock](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/locks/ReentrantLock.html) · [ReentrantReadWriteLock](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/locks/ReentrantReadWriteLock.html) · [StampedLock](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/locks/StampedLock.html)

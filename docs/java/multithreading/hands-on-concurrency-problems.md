# Hands-on Concurrency Interview Problems

These exercises teach design through invariants, not memorized APIs. Each solution is deliberately small and uses Java 17. Real services require deadlines, cancellation, lifecycle management and load tests.

## 1. Print odd and even using two threads

Requirement: print 1 through 6 exactly once in order. Store the next number under a shared monitor. Each worker waits if it is not its turn, and both are notified after increment (including at termination).

```java
class Printer {
    private int next = 1;
    synchronized void print(boolean odd) throws InterruptedException {
        while (next <= 6) {
            while (next <= 6 && ((next % 2 == 1) != odd)) wait();
            if (next > 6) return;
            System.out.print(next++ + " ");
            notifyAll();
        }
    }
}
class Example {
    static void run(Printer p, boolean odd) {
        try { p.print(odd); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    public static void main(String[] args) throws InterruptedException {
        Printer p = new Printer();
        Thread a = new Thread(() -> run(p, true));
        Thread b = new Thread(() -> run(p, false));
        a.start(); b.start(); a.join(); b.join();
    }
}
```

Output: 1 2 3 4 5 6. The finite demo assumes no external cancellation. A production version must signal both workers when one fails or is cancelled. Generalize to printing ABC repeatedly by maintaining a turn index modulo 3 or using three semaphores initialized 1,0,0; each worker releases the next after its turn.

### Print ABC with semaphores

The same turn-taking rule can be represented without a shared counter: each thread acquires its own semaphore and releases the next after printing. All threads execute exactly three turns.

```java
import java.util.concurrent.Semaphore;
class Example {
    static Runnable print(char value, Semaphore mine, Semaphore next) {
        return () -> {
            try {
                for (int i = 0; i < 3; i++) {
                    mine.acquire();
                    System.out.print(value);
                    next.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
    }
    public static void main(String[] args) throws InterruptedException {
        Semaphore a = new Semaphore(1), b = new Semaphore(0), c = new Semaphore(0);
        Thread t1 = new Thread(print('A', a, b));
        Thread t2 = new Thread(print('B', b, c));
        Thread t3 = new Thread(print('C', c, a));
        t1.start(); t2.start(); t3.start();
        t1.join(); t2.join(); t3.join();
    }
}
```

Output: ABCABCABC. As with odd/even, cancellation must be coordinated across the group; the example assumes no external interruption. A traffic-signal exercise uses the same turn machine with externally defined phase lengths and a stop condition.

## 2. Producer-consumer and custom queue

[Worked bounded buffer](wait-notify-producer-consumer-blockingqueue.md) uses wait/notifyAll and a capacity invariant. An alternative uses ReentrantLock with two Conditions (notEmpty and notFull). Await in a loop, signal the opposite condition after mutation, unlock in finally. Built-in BlockingQueue is preferable in production.

## 3. Thread-safe counter and singleton

Use [CAS/AtomicInteger](volatile-atomic-and-happens-before.md) for an independent counter, or synchronized for multiple dependent fields. For [lazy singleton](threadlocal-and-safe-publication.md), prefer class initialization; double-checked locking requires volatile. Singleton methods still need a state-safety strategy.

## 4. Bank account transfer without deadlock

Two transfers may run in opposite directions. Lock accounts in ascending unique ID order. Check funds, debit and credit while holding both monitors. The balance sum must remain constant.

```java
class Account {
    final int id;
    int balance;
    Account(int id, int balance) { this.id = id; this.balance = balance; }
    static boolean transfer(Account from, Account to, int amount) {
        if (from == to || from.id == to.id || amount <= 0)
            throw new IllegalArgumentException();
        Account first = from.id < to.id ? from : to;
        Account second = from.id < to.id ? to : from;
        synchronized (first) {
            synchronized (second) {
                if (from.balance < amount) return false;
                int credited = Math.addExact(to.balance, amount);
                from.balance -= amount;
                to.balance = credited;
                return true;
            }
        }
    }
}
class Example {
    public static void main(String[] args) throws InterruptedException {
        Account a = new Account(1, 100), b = new Account(2, 100);
        Thread t1 = new Thread(() -> Account.transfer(a, b, 10));
        Thread t2 = new Thread(() -> Account.transfer(b, a, 20));
        t1.start(); t2.start(); t1.join(); t2.join();
        System.out.println(a.balance + " " + b.balance);
        System.out.println(a.balance + b.balance);
    }
}
```

Output: 110 90, then 200. The example assumes unique IDs, nonnegative initial balances and no other unsynchronized access. Production accounts should encapsulate balances; this JVM lock cannot coordinate multiple processes. Database transactions and lock ordering are needed for durable cross-service transfers.

## 5. Dining philosophers

Each philosopher needs two shared forks. If everyone takes the left fork first, a circular wait can occur. Order forks by ID and always acquire the lower first, then higher, or restrict admission to N-1 philosophers using a semaphore. Release both forks/permit in finally, and handle partial acquisition and interruption. Consistent global ordering prevents cycles but does not guarantee starvation freedom.

### Worked lock-order solution

```java
import java.util.concurrent.atomic.AtomicInteger;
class Example {
    public static void main(String[] args) throws InterruptedException {
        Object[] forks = new Object[5];
        for (int i=0; i<5; i++) forks[i] = new Object();
        AtomicInteger meals = new AtomicInteger();
        Thread[] philosophers = new Thread[5];
        for (int i=0; i<5; i++) {
            int first = Math.min(i, (i+1)%5);
            int second = Math.max(i, (i+1)%5);
            philosophers[i] = new Thread(() -> {
                synchronized (forks[first]) {
                    synchronized (forks[second]) {
                        meals.incrementAndGet();
                    }
                }
            });
            philosophers[i].start();
        }
        for (Thread philosopher : philosophers) philosopher.join();
        System.out.println(meals.get());
    }
}
```

Output: 5. Every philosopher eats once; ascending order prevents circular wait. A repeated simulation should test progress and fairness, not just completion.

## 6. Reader-writer cache

See [ReadWriteLock example](reentrantlock-and-readwritelock.md). Multiple readers can proceed together; writers require exclusive access. Avoid a read-to-write lock upgrade. For cache loading, do not hold global write lock during network requests; define how competing updates are resolved.

## 7. Thread-safe LRU cache

LinkedHashMap in access-order mode moves an entry on get, so even reads modify order. Use one lock protecting every access; a read lock would be incorrect for get.

```java
import java.util.*;
class Lru<K,V> {
    private final Map<K,V> map;
    Lru(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException();
        map = new LinkedHashMap<K,V>(16, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<K,V> eldest) {
                return size() > capacity;
            }
        };
    }
    synchronized V get(K key) { return map.get(key); }
    synchronized void put(K key, V value) { map.put(key, value); }
}
class Example {
    public static void main(String[] args) {
        Lru<Integer,String> cache = new Lru<>(2);
        cache.put(1,"A"); cache.put(2,"B"); cache.get(1);
        cache.put(3,"C");
        System.out.println(cache.get(2));
        System.out.println(cache.get(1));
    }
}
```

Output: null, then A. This is a simple bounded in-process cache; no TTL or async loading. Use a mature cache library if production requirements include expiry, metrics and stampede prevention.

## 8. Rate limiter vs concurrent access limiter

A semaphore controls simultaneous work, not rate. A fixed-window limiter bounds admissions per time window using one atomic critical section. It can allow bursts across adjacent window boundaries. Token bucket allows controlled bursts with gradual refill.

```java
class Limiter {
    private final int limit;
    private long start = System.nanoTime();
    private int count;
    Limiter(int limit) {
        if (limit <= 0) throw new IllegalArgumentException();
        this.limit = limit;
    }
    synchronized boolean allow() {
        long now = System.nanoTime();
        if (now - start >= 1_000_000_000L) {
            start = now;
            count = 0;
        }
        if (count == limit) return false;
        count++;
        return true;
    }
}
class Example {
    public static void main(String[] args) {
        Limiter limiter = new Limiter(2);
        System.out.println(limiter.allow());
        System.out.println(limiter.allow());
        System.out.println(limiter.allow());
    }
}
```

Expected output in one window: true, true, false (time-dependent). For distributed limits, coordinate shared state atomically across instances; per-JVM locks do not suffice.

## 9. Design a custom worker pool

Interview design: bounded `BlockingQueue<Runnable>`, fixed worker threads repeatedly take and run tasks, reject submissions when capacity is exhausted or shutdown begins. Define RUNNING/SHUTDOWN/TERMINATED transitions and synchronize admission with shutdown so no task is silently enqueued after workers exit. Isolate task exceptions, support cancellation, wake idle workers at shutdown, handle pending tasks and await termination. Avoid hand-rolled production pools; [ThreadPoolExecutor](threadpoolexecutor-and-queues.md) already handles these races.

## 10. Production design interview scenarios

| Scenario | Starting design | Critical follow-up |
|---|---|---|
| Parallel file parsing | Partition independent inputs, bounded CPU/I/O workers | Combine partial results; close files; memory limits |
| Web server | Bounded executor / virtual thread per request (21+) | Timeouts, admission, overload and downstream caps |
| Asynchronous order | Independent inventory/payment stages, dependent continuation | Failure compensation, idempotency, no fake success |
| Web crawler | Bounded task queue and concurrent visited set | Atomic deduplication, per-host rate limit, termination detection |
| Notification service | Bounded queue, worker executor | Retry with backoff, deduplication, DLQ, shutdown |
| Ride matching | Atomic reservation per driver, release on failure | Multiple instances need durable coordination |
| Payment gateway | Limit in-flight calls, deadline, idempotency keys | Avoid duplicate charges; reconcile uncertain results |
| Message queue | Producer-consumer with ack/retry protocol | Delivery guarantees, ordering, poison messages; in-memory queue is not durable |

## How to explain a solution

State the invariant, identify the shared state and race, choose synchronization, demonstrate concrete interleaving, explain failure and cancellation handling, then test with simultaneous starts and bounded completion. See [diagnostics and testing](concurrency-diagnostics.md).

## References

[JLS threads](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html) · [LinkedHashMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/LinkedHashMap.html) · [BlockingQueue](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/BlockingQueue.html)

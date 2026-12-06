# synchronized, Locks and Deadlock

## Intrinsic monitor

Every object has an associated monitor. synchronized requires owning the selected monitor: competing threads using that same lock cannot enter concurrently. Unlock establishes a happens-before edge to a subsequent acquisition of the same monitor. It is reentrant: the owning thread can acquire it again. Normal and exceptional exits release the acquisition.

| Form | Monitor |
|---|---|
| synchronized instance method | this |
| static synchronized method | Declaring class's Class object |
| synchronized(lock) block | Object referenced by lock |

Different instances have different monitors. A static and instance synchronized method can run at the same time. An unsynchronized method can still run; the monitor does not magically protect all fields.

```java
class Counter {
    private int count;
    private final Object lock = new Object();
    void add() { synchronized (lock) { count++; } }
    int get() { synchronized (lock) { return count; } }
}
class Example {
    public static void main(String[] args) throws InterruptedException {
        Counter c = new Counter();
        Thread a = new Thread(c::add), b = new Thread(c::add);
        a.start(); b.start(); a.join(); b.join();
        System.out.println(c.get());
    }
}
```

Output: 2. All accesses use the same private final monitor; avoid publicly accessible objects, interned strings and changing lock references. HotSpot implements method/block monitors differently in bytecode (ACC_SYNCHRONIZED vs monitorenter/monitorexit), but the language contract is the same.

## Deadlock

Two threads can each hold one lock and wait for the other. Conditions: mutual exclusion, hold-and-wait, no forced preemption and circular wait. Break at least one condition.

![Deadlock vs ordered locking](../../assets/diagrams/java-lock-order.svg)

For a transfer between bank accounts, lock both accounts in a stable global order (e.g. unique account ID), regardless of transfer direction, validate balance, then debit and credit within both locks. A full working example is in [hands-on concurrency problems](hands-on-concurrency-problems.md). Do not hold locks during network I/O or call unknown code inside locks.

## Deadlock vs livelock vs starvation

| Problem | Example | Mitigation |
|---|---|---|
| Deadlock | A holds X and waits for Y; B holds Y and waits for X | Global lock order, avoid nested locks |
| Livelock | Two tasks repeatedly back off simultaneously | Bounded retries and randomized backoff |
| Starvation | One task rarely acquires resources | Fairness where supported, reduce contention |

tryLock with timeout can help recover, but retries must release held locks and avoid livelock; plain wait/notify is not a general deadlock fix. Thread dumps reveal monitor ownership and wait cycles.

## Interview answer

synchronized is reentrant mutual exclusion plus memory visibility for a particular monitor. Static methods lock the Class object, instance methods lock this. I prevent deadlocks using consistent lock order and avoid long blocking operations while holding locks.

See [explicit locks](reentrantlock-and-readwritelock.md) and [diagnostics](concurrency-diagnostics.md).

## References

[JLS monitors](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html) · [ThreadMXBean](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/java/lang/management/ThreadMXBean.html)

# wait/notify, Producer-Consumer and BlockingQueue

## Guarded condition

wait must be called while holding the receiver's monitor. It atomically releases that monitor and enters its wait set. notify wakes one arbitrary waiter; notifyAll wakes all. Notification does not release the monitor; awakened threads must reacquire it. There is no stored notification for a future waiter.

Always check the condition in a while loop while holding the same monitor: another thread may change the condition before the waiter runs, or a spurious wakeup may occur.

## Custom bounded queue

```java
import java.util.*;
class Buffer<T> {
    private final Queue<T> queue = new ArrayDeque<>();
    private final int capacity;
    Buffer(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException();
        this.capacity = capacity;
    }
    synchronized void put(T item) throws InterruptedException {
        Objects.requireNonNull(item);
        while (queue.size() == capacity) wait();
        queue.add(item);
        notifyAll();
    }
    synchronized T take() throws InterruptedException {
        while (queue.isEmpty()) wait();
        T item = queue.remove();
        notifyAll();
        return item;
    }
}
class Example {
    public static void main(String[] args) throws Exception {
        Buffer<Integer> buffer = new Buffer<>(1);
        Thread producer = new Thread(() -> {
            try { buffer.put(10); buffer.put(20); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        producer.start();
        System.out.println(buffer.take());
        System.out.println(buffer.take());
        producer.join();
    }
}
```

Output: 10 then 20. A full buffer blocks producers; an empty buffer blocks consumers. notifyAll is safe for different predicates sharing one wait set. Using notify may wake a waiter whose predicate is false; use separate Condition objects to target waiters when needed. The demonstration has finite, matched work; a production queue also needs cancellation or an explicit close protocol.

## BlockingQueue in production

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(1);
        queue.put("task1");
        System.out.println(queue.offer("task2", 10, TimeUnit.MILLISECONDS));
        System.out.println(queue.take());
    }
}
```

Output: false then task1. A timed offer lets a caller respond to overload rather than waiting forever.

| Operation | Exception form | Immediate special value | Blocking | Timed |
|---|---|---|---|---|
| Insert | add | offer | put | offer(timeout) |
| Remove | remove | poll | take | poll(timeout) |
| Inspect head | element | peek | — | — |

Null is prohibited. ArrayBlockingQueue is bounded FIFO; LinkedBlockingQueue is optionally bounded; PriorityBlockingQueue is priority-ordered and effectively unbounded; DelayQueue releases expired elements; SynchronousQueue is a handoff. BlockingQueue has no built-in close; use interruption, explicit shutdown or a correctly designed poison-pill protocol (one termination signal per consumer, coordinated producers).

## Interview answer

Producer-consumer decouples production from processing using a bounded buffer. wait releases the receiver monitor; notifyAll signals waiters, and while rechecks the condition. In real code I prefer BlockingQueue, bounded capacity, timeout/interrupt handling and an explicit shutdown policy.

## References

[Object wait and notify](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html) · [BlockingQueue](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/BlockingQueue.html) · [JLS wait sets](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.2)

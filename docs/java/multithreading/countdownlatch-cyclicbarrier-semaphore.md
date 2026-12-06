# CountDownLatch, CyclicBarrier and Semaphore

## Coordination vs mutual exclusion

| Utility | Purpose | Reusable? |
|---|---|---|
| CountDownLatch | Wait for N events | No |
| CyclicBarrier | N parties meet before continuing | Yes, across successful generations |
| Semaphore | Limit concurrent access with permits | Yes |

## CountDownLatch

A worker calls countDown after work (often in finally so waiters are not stuck). await waits until count reaches zero, not until all work succeeded. Transfer errors separately, use timed await where appropriate. Extra countDown calls at zero have no effect.

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch done = new CountDownLatch(2);
        Runnable work = () -> {
            try { System.out.println("work"); }
            finally { done.countDown(); }
        };
        new Thread(work).start();
        new Thread(work).start();
        done.await();
        System.out.println("finished");
    }
}
```

Output: work twice, then finished. Actions before countDown happen-before actions after successful await.

## CyclicBarrier

Each party calls await. The last arrival runs the optional barrier action before releasing the group. After successful release the barrier can be reused. Failure, interruption or timeout while waiting can break the generation, causing other waiters to receive BrokenBarrierException; reset can break current waits. Ensure sufficient executor workers for all parties.

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(2, () -> System.out.println("phase ready"));
        Runnable task = () -> {
            try { barrier.await(2, TimeUnit.SECONDS); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            catch (BrokenBarrierException | TimeoutException e) {
                throw new IllegalStateException(e);
            }
        };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start(); a.join(); b.join();
        System.out.println("done");
    }
}
```

Output: phase ready then done. Phaser supports dynamic registration and multiple phases for more flexible coordination.

## Semaphore

Acquire a permit before using a limited resource (e.g. database connections or a downstream API). Return it exactly once after successful acquisition even on failure. A semaphore limits concurrent in-flight tasks, not requests per second.

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws InterruptedException {
        Semaphore permits = new Semaphore(2);
        permits.acquire();
        try { System.out.println(permits.availablePermits()); }
        finally { permits.release(); }
        System.out.println(permits.availablePermits());
    }
}
```

Output: 1 then 2. A binary semaphore has one permit but unlike ReentrantLock it does not enforce ownership and is not reentrant. Over-release can increase available permits. Fair mode generally orders blocked acquires but untimed tryAcquire may bypass fairness. Use tryAcquire(timeout) for bounded waits.

## Interview answer

Latch waits for events once, barrier coordinates reusable phases, and semaphore controls access to a limited concurrent resource. Choose based on the coordination contract, not simply whether threads block.

## References

[CountDownLatch](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CountDownLatch.html) · [CyclicBarrier](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CyclicBarrier.html) · [Semaphore](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Semaphore.html)

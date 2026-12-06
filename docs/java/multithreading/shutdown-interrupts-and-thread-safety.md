# Shutdown, Interrupts and Thread Safety

## Executor lifecycle

| Operation | Behavior |
|---|---|
| shutdown | Reject new tasks; let existing queued/running tasks finish |
| shutdownNow | Attempt to interrupt workers, return pending tasks not started |
| isShutdown | Shutdown initiated |
| isTerminated | All tasks completed following shutdown |
| awaitTermination | Wait for termination or timeout; does not initiate shutdown |

shutdownNow does not guarantee tasks stop. Returned queued tasks are not necessarily cancelled Futures; arrange cancellation/handling if callers depend on them.

```java
import java.util.concurrent.*;
class Example {
    static void stop(ExecutorService pool) {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(2, TimeUnit.SECONDS)) {
                pool.shutdownNow();
                if (!pool.awaitTermination(2, TimeUnit.SECONDS))
                    System.err.println("Pool did not terminate");
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    public static void main(String[] args) {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        pool.execute(() -> System.out.println("work"));
        stop(pool);
        System.out.println(pool.isTerminated());
    }
}
```

Output: work then true for this finite task. Java 17 ExecutorService is not AutoCloseable. Java 19 added close; use explicit shutdown on baseline.

## Cooperative cancellation

interrupt sets the interrupt status, or causes an interruptible blocking method (sleep/wait/join, many queue operations) to throw InterruptedException and clear the flag. isInterrupted reads status without clearing; static Thread.interrupted reads and clears the current thread flag.

```java
import java.util.concurrent.CountDownLatch;
class Example {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        Thread worker = new Thread(() -> {
            started.countDown();
            try {
                Thread.sleep(60000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("cancelled: " + Thread.currentThread().isInterrupted());
            }
        });
        worker.start();
        started.await();
        worker.interrupt();
        worker.join();
    }
}
```

Output: cancelled: true. CPU loops must poll interruption and exit voluntarily. IO cancellation depends on API (e.g. interruptible channels vs legacy blocking operations); use timeouts/close as appropriate. Never use deprecated Thread.stop: abrupt termination can expose inconsistent state.

## Thread-safety checklist

- Prefer immutable values and confinement to a single request or task.
- Protect every state access with one consistent locking policy.
- Avoid holding locks while doing network calls, waiting on dependent tasks or invoking external callbacks.
- Propagate InterruptedException if possible; otherwise restore interrupt at a boundary and stop work. Do not silently swallow it.
- Track deadlines, clean resources in finally, and distinguish interruption from failure.
- Thread-safe components do not automatically make multi-step workflows atomic.

See [safe publication and ThreadLocal](threadlocal-and-safe-publication.md).

## References

[ExecutorService](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ExecutorService.html) · [Thread](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.html)

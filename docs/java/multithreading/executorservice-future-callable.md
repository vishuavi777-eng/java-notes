# ExecutorService, Future and Callable

## Why a thread pool?

Creating a new platform thread for every short request costs stack memory and scheduling overhead. Executors separate task submission from thread management. A pool reuses workers, queues tasks and limits concurrency according to its configuration.

| Type | Purpose |
|---|---|
| Executor | execute(Runnable), no result handle |
| ExecutorService | submit, bulk operations, lifecycle control |
| ScheduledExecutorService | Delayed and recurring execution |
| Runnable | void run(), no checked exception declaration |
| `Callable<T>` | T call(), may throw checked exceptions |
| `Future<T>` | Result, cancellation and completion status |

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> result = pool.submit(() -> 20 + 22);
            System.out.println(result.get(2, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }
    }
}
```

Output: 42. submit wraps a task in a Future; caller can continue until get is needed. get blocks and can throw InterruptedException, ExecutionException (inspect cause), CancellationException or TimeoutException for timed get. A timeout does not automatically cancel work.

## execute vs submit

execute accepts Runnable; an uncaught RuntimeException from a ThreadPoolExecutor task may terminate the worker and reach its uncaught exception handler. submit captures the task's failure in the Future; ignoring it may hide errors. Future.get on normal completion also establishes memory consistency for the task actions.

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<?> result = pool.submit(() -> {
                throw new IllegalStateException("failed");
            });
            try { result.get(); }
            catch (ExecutionException e) {
                System.out.println(e.getCause().getMessage());
            }
        } finally { pool.shutdownNow(); }
    }
}
```

Output: failed. cancel(true) requests interruption of a running task where supported; it is not a forceful kill. isDone is also true for failure or cancellation.

## Bulk and scheduled tasks

invokeAll waits for all tasks (timed overload cancels unfinished tasks); invokeAny returns one successfully completed result and cancels unfinished tasks. ExecutorCompletionService lets you consume completed tasks in completion order rather than submission order.

ScheduledExecutorService.schedule runs once after a relative delay. scheduleAtFixedRate targets periodic start times; scheduleWithFixedDelay waits after each completion. Periodic executions do not overlap for one task; an uncaught exception suppresses further executions. Keep scheduling and lengthy execution separated where useful.

## Interview answer

ExecutorService manages execution lifecycle and workers. Runnable has no result; Callable returns a result or throws. submit returns a Future; get waits and exposes failure. I use bounded pools, explicit timeouts and shutdown, rather than unlimited thread creation.

See [pool admission](threadpoolexecutor-and-queues.md), [shutdown](shutdown-interrupts-and-thread-safety.md) and [CompletableFuture](async-completablefuture-forkjoin.md).

## References

[ExecutorService](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ExecutorService.html) · [Future](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Future.html) · [ScheduledExecutorService](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ScheduledExecutorService.html)

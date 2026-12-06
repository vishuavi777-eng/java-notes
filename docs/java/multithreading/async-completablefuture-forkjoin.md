# Async Execution, CompletableFuture and ForkJoin

## Synchronous vs asynchronous

Synchronous caller waits for an operation before proceeding. Asynchronous submission lets the caller continue while a result is produced later; it does not guarantee parallelism or nonblocking I/O. A CompletableFuture pipeline expresses dependencies, success/failure and completion callbacks.

| Method | Purpose |
|---|---|
| runAsync | Runnable, no result (Void) |
| supplyAsync | Supplier produces value |
| thenApply | Transform value |
| thenAccept / thenRun | Consume result / run after completion |
| thenCompose | Chain dependent future and flatten |
| thenCombine | Combine two independent results |
| allOf / anyOf | Wait for all / first completion (including failure) |
| exceptionally | Recover failure with fallback value |
| handle | Transform either success or failure |
| whenComplete | Observe success/failure, normally preserve result |

## Independent and dependent calls

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<String> employee =
                CompletableFuture.supplyAsync(() -> "Employee 7", pool);
            CompletableFuture<Integer> tasks =
                CompletableFuture.supplyAsync(() -> 3, pool);
            String result = employee.thenCombine(tasks,
                (name, count) -> name + ": " + count).join();
            System.out.println(result);
        } finally { pool.shutdown(); }
    }
}
```

Output: Employee 7: 3. Independent calls can overlap; thenCombine runs after both succeed. For a dependent lookup use thenCompose (e.g. find employee then fetch tasks using the employee ID); thenApply would otherwise yield a nested future.

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) {
        CompletableFuture<Integer> failed = new CompletableFuture<>();
        failed.completeExceptionally(new IllegalStateException("downstream error"));
        int value = failed.exceptionally(error -> -1).join();
        System.out.println(value);
    }
}
```

Output: -1. A fallback must be semantically valid; do not turn real failures into fake success.

## Execution and cancellation traps

Non-Async continuations may execute in the thread completing a stage or a caller performing completion (including immediately if already complete). Async methods without executor generally use ForkJoinPool.commonPool (fallback threads if parallelism below two). Use an explicit isolated executor for blocking I/O and ensure it remains alive until dependent tasks are submitted/completed.

get reports checked ExecutionException and interruption; join throws unchecked CompletionException (or CancellationException). allOf returns Void, not collected values; after successful completion retrieve individual results. anyOf completes with the first completion, not necessarily first success; it does not cancel others.

orTimeout and completeOnTimeout (Java 9+) complete the same future exceptionally or with a fallback after a timeout; the underlying work may still continue. CompletableFuture.cancel treats cancellation as exceptional completion; mayInterruptIfRunning does not interrupt its processing. Set timeouts at the I/O client and arrange cancellation separately.

## ForkJoinPool and work stealing

ForkJoin divides CPU tasks recursively. Worker-local deques reduce contention; idle workers steal available work from other workers. Use `RecursiveTask<T>` for result and RecursiveAction for void. Split until a sensible sequential threshold; fork one branch, compute the other, join.

```java
import java.util.concurrent.*;
class Sum extends RecursiveTask<Integer> {
    private final int[] values;
    private final int from, to;
    Sum(int[] values, int from, int to) {
        this.values = values; this.from = from; this.to = to;
    }
    protected Integer compute() {
        if (to - from <= 2) {
            int sum = 0;
            for (int i=from; i<to; i++) sum += values[i];
            return sum;
        }
        int mid = (from + to) / 2;
        Sum left = new Sum(values, from, mid);
        left.fork();
        int right = new Sum(values, mid, to).compute();
        return left.join() + right;
    }
}
class Example {
    public static void main(String[] args) {
        ForkJoinPool pool = new ForkJoinPool(2);
        try { System.out.println(pool.invoke(new Sum(new int[]{1,2,3,4}, 0, 4))); }
        finally { pool.shutdown(); }
    }
}
```

Output: 10. Tiny tasks add overhead; unstructured blocking can starve ForkJoin workers. Parallel streams often use the common pool; avoid relying on undocumented pool-selection behavior. ManagedBlocker can help certain blocking operations but dedicated I/O executors are usually simpler.

## Interview answer

CompletableFuture models an asynchronous dependency graph. thenCompose chains dependent stages, thenCombine joins independent ones; handle failures and use explicit executors/timeouts. ForkJoinPool specializes in splitting CPU-bound tasks and work stealing.

## References

[CompletableFuture](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CompletableFuture.html) · [ForkJoinPool](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ForkJoinPool.html)

# ThreadPoolExecutor and Queues

## Configuration

| Parameter | Meaning |
|---|---|
| corePoolSize | Baseline worker count; workers generally created on demand |
| maximumPoolSize | Upper worker limit |
| keepAliveTime/unit | Idle timeout above core (core can also time out if configured) |
| workQueue | Pending Runnable tasks |
| threadFactory | Thread creation, naming and other properties |
| handler | Rejected execution policy |

## Admission algorithm

![Thread pool admission with core=1, max=2 and queue capacity=1](../../assets/diagrams/java-thread-pool-admission.svg)

The diagram uses a small pool with one core worker, one queue slot and two maximum workers; the larger dry run below uses different capacities.

1. If worker count is below core, try to start a worker with this task.
2. Otherwise try to enqueue the task if running. Recheck state after enqueue (shutdown can race); ensure a worker exists.
3. If queue does not accept, try to start a worker up to maximum.
4. If no worker can be added, reject (also reject submissions after shutdown).

This is not core → maximum → queue. Queue capacity is central.

### Dry run

core=2, max=4, queue capacity=3. Assume tasks remain running or queued with no completion during submission.

| Tasks | Outcome |
|---|---|
| 1–2 | Start core workers |
| 3–5 | Queue |
| 6–7 | Start extra workers |
| 8 | Rejected |

A task started on an extra worker may execute ahead of older queued tasks.

```java
import java.util.concurrent.*;
class Example {
    public static void main(String[] args) throws Exception {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 4, 30,
            TimeUnit.SECONDS, new ArrayBlockingQueue<>(3),
            new ThreadPoolExecutor.AbortPolicy());
        CountDownLatch release = new CountDownLatch(1);
        try {
            Runnable work = () -> {
                try { release.await(); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            };
            for (int i=0; i<7; i++) pool.execute(work);
            System.out.println(pool.getPoolSize() + " " + pool.getQueue().size());
            try { pool.execute(work); }
            catch (RejectedExecutionException e) { System.out.println("rejected"); }
        } finally {
            release.countDown();
            pool.shutdown();
            pool.awaitTermination(2, TimeUnit.SECONDS);
        }
    }
}
```

Output: 4 3, then rejected. The latch prevents tasks from finishing before the admission demonstration.

## Queue and rejection choices

| Queue | Behavior |
|---|---|
| ArrayBlockingQueue | Bounded array, FIFO |
| LinkedBlockingQueue | Optional bound; default capacity Integer.MAX_VALUE |
| SynchronousQueue | No storage; direct handoff |

An effectively unbounded queue usually makes maximumPoolSize irrelevant and can build enormous latency/memory pressure. A SynchronousQueue tends to create workers when no idle receiver is ready.

| Policy | On saturation |
|---|---|
| AbortPolicy | Throws RejectedExecutionException |
| CallerRunsPolicy | Submitting thread executes task if executor not shut down; otherwise discards |
| DiscardPolicy | Silently drops task |
| DiscardOldestPolicy | Drops head of queue and retries if not shut down |

CallerRuns can slow producers but is not always safe (event-loop blocking, lock cycles, latency); silent discard may leave submitted Futures incomplete. Prefer observable rejection with explicit overload behavior.

## Factory methods and production sizing

newFixedThreadPool and newSingleThreadExecutor use unbounded queues; newCachedThreadPool uses direct handoff and may create many workers. newScheduledThreadPool has an unbounded delayed queue. Use an explicit bound when workload can exceed capacity.

CPU work: start near available processors, measure utilization. Blocking I/O: estimate concurrency from throughput × service time, cap by downstream connections/rate limits and memory. A common starting heuristic Ncpu × (1 + wait/compute) is not a universal prescription. Keep separate pools for distinct resources; avoid tasks waiting on other tasks queued to the same saturated pool (thread starvation deadlock).

Observe active count, queue length, rejections, task wait time, latency and completed count; measure under realistic load. Bound request deadlines, not just worker counts.

## Interview answer

ThreadPoolExecutor first fills core workers, then queues, then grows up to max if the queue is full, and finally rejects. I choose a bounded queue and explicit rejection policy based on downstream capacity and measure queue delay, utilization and failures.

## References

[ThreadPoolExecutor API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html) · [Executors API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executors.html)

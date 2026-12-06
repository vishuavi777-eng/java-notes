# Java Multithreading — Deep Preparation

[Updated canonical concurrency lessons](../../java/multithreading/index.md) · [Hands-on interview problems](../../java/multithreading/hands-on-concurrency-problems.md) · [Java 21 virtual threads](../../java/multithreading/virtual-threads.md)

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Thread pool diagram](diagrams.md)

Use the [concurrency lab](tutorial.md) alongside these notes. It recreates a lost update, fills a thread pool, cancels a running task, and combines two future results. The choice of threads, locks, and queues is easier to explain when you can trace one task from submission to completion.

## 1. Processes, threads, and scheduling

A **process** is a running program with its own address space. Threads in the same JVM share heap objects and each has its own call stack. **Concurrency** means tasks can make progress in overlapping time. **Parallelism** means work runs at the same instant, such as on different CPU cores. Threads can improve throughput when one task can work while another waits. A two-thread program that prints odd and even numbers in strict alternation mainly shows coordination. Its tasks take turns, and that alone gives no speed-up.

`Thread.start()` lets the JVM schedule a new thread's work. Calling `run()` directly just executes a Java method on the current thread. A `Thread` instance can be started once. Use `join()` when the current thread needs to wait for another thread to finish. Thread scheduling alone should never decide whether the program gives the right answer. [Thread API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Thread.html)

| Java thread state | What it tells you |
| --- | --- |
| NEW | The thread object has been created and is waiting to be started. |
| RUNNABLE | The thread is running or ready for the JVM and operating system to run. |
| BLOCKED | It is waiting to enter an intrinsic monitor, such as a `synchronized` block. |
| WAITING | It is waiting without a time limit through an operation such as `wait()` or `join()`. |
| TIMED_WAITING | It is waiting up to a set time, such as during `sleep`. |
| TERMINATED | Its work has finished. |

A Java state is a snapshot. `BLOCKED` specifically refers to monitor acquisition. Other waits can show different states. A thread dump with several worker threads waiting on the same dependency gives a better starting point than one state by itself. [Thread.State](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Thread.State.html)

## 2. Atomicity, visibility, and happens-before

**Atomicity** means an operation can be treated as one step by other threads. **Visibility** is whether one thread sees changes made by another. **Ordering** is which actions a thread is allowed to observe before others. The Java Memory Model uses **happens-before** relationships to give visibility and ordering guarantees.

Common edges to know are a monitor unlock before a later lock of that same monitor, a volatile write before a later read of that same field, actions before `Thread.start()` before actions in the started thread, and actions in a thread before another thread returns successfully from `join()` on it. Executor submission and successful retrieval with `Future.get()` also give memory guarantees for the task. Correct synchronization matters even on one CPU. [Java Memory Model](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.4.5) · [Executor memory effects](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ExecutorService.html)

A **race condition** means correctness depends on the timing or order of actions. A **data race** is a specific memory-model problem where two conflicting accesses are unordered by happens-before and at least one is a write. In the lab, both workers read the same count, add one, and write the same result. This loses an update. A check-then-act operation can also be unsafe when each individual method call is thread-safe.

`volatile` fits a flag or a reference that threads publish and read. It gives visibility and ordering for access to that field. `count++` still reads, adds, and writes as separate steps, so two threads can lose an update even if the field is volatile. `AtomicInteger.incrementAndGet()` is one atomic update. Use a shared lock or another design when an update must maintain a rule across several fields. [AtomicInteger](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/AtomicInteger.html) · [Lost update in the lab](tutorial.md#2-follow-the-lost-update)

## 3. Atomic classes, locks, and deadlock

**Compare-and-set (CAS)** updates a value only when it still matches an expected value. If another thread has already changed it, the compare can fail and the caller can try again with a fresh value. Atomic update functions can be applied more than once under contention, so keep them free of side effects. CAS is useful for independently updated values. `LongAdder` spreads updates across cells to reduce contention on a frequently updated metric. Reading its sum during concurrent updates does not give one atomic snapshot. [Atomic classes](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/package-summary.html) · [LongAdder](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/LongAdder.html)

`synchronized` uses an object's **monitor**, which is an intrinsic lock. An instance method locks its receiver. A static synchronized method locks the class object. All threads must use the same lock to protect the same shared state. The lock is **reentrant**. A thread that holds it may enter another section that uses that same lock. Java releases the monitor when execution leaves the synchronized block, including when an exception leaves it. [Java synchronization](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.1)

`ReentrantLock` provides explicit lock and unlock calls, timed lock attempts, and an interruptible lock wait. Release a successfully acquired lock in `finally`. A **read-write lock** allows multiple readers and gives one writer exclusive access. It can help a read-heavy workload when the protected work is large enough to justify the extra lock overhead. Keep lock ordering consistent if more than one lock is needed. [ReentrantLock](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/locks/ReentrantLock.html) · [ReentrantReadWriteLock](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/locks/ReentrantReadWriteLock.html)

**Deadlock** means tasks are stuck waiting on one another. Classic lock deadlock involves exclusive ownership, holding one resource while waiting for another, no forced release by another thread, and a circular wait. If two transfers acquire account locks in opposite orders, each can hold the lock the other needs. Acquire both in a consistent order based on a stable account ID. A timed `tryLock` can also let a task back out if your code releases held locks and the operation can be retried safely.

**Starvation** means one task keeps missing the resources it needs while others progress. **Livelock** means tasks stay active and react to each other but still make no useful progress. Losing the ability to make progress is also possible without two monitor locks. For example, workers in a fixed pool can all wait for child work queued behind them in the same pool. [Existing notes on locks and deadlock](../../java/multithreading/synchronized-locks-and-deadlock.md)

## 4. Wait, notify, and coordinate work

`Thread.sleep()` pauses the current thread and keeps any monitors it holds. `Object.wait()` requires ownership of that object's monitor, releases it while waiting, and reacquires it before returning. It releases that monitor only. `notify()` selects one waiting thread, and `notifyAll()` wakes the wait set for that monitor. The notifying thread still holds the monitor until it exits the synchronized section. Recheck the condition in a **while** loop after waking, because another worker may change it or the wait may wake without a notification. Update shared state and notify while holding the same monitor. [Java wait sets and notification](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html#jls-17.2)

| Tool | When it fits |
| --- | --- |
| `BlockingQueue` | Hand work from producers to consumers. With a bounded queue, `put` waits for space and `take` waits for an item. |
| `CountDownLatch` | Wait for a known number of events. One thread can wait while others count down. The latch is used once. |
| `CyclicBarrier` | Have a fixed set of threads wait for each other at a common step. The barrier can be reused for later steps. |
| `Semaphore` | Limit access to a resource by a count of permits. Release a permit in `finally` after a successful acquire. |

The lab uses a barrier so both workers read the counter before either can write. It uses latches to hold the pool workers until the submitting thread can inspect the queue. Use a queue for handoff and a semaphore for access limits. These tools express different coordination rules. [Java concurrency utilities](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html)

## 5. Concurrent collections and thread-local data

`ConcurrentHashMap` lets threads access one map concurrently and provides operations such as `putIfAbsent`, `merge`, and `computeIfAbsent` for updates that need to be atomic for a key. Keep a mapping function short and avoid changing the same map from inside it. With separate `containsKey` and `put` calls, another thread can change the map between them. Its iteration can see some changes made during traversal, so it is not a snapshot. It also rejects null keys and values. [ConcurrentHashMap](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)

`CopyOnWriteArrayList` makes a new array for changes and gives iterators a snapshot. It suits lists that are read often and rarely changed, such as a small listener list. A synchronized collection wrapper protects individual operations. Follow its locking rules during iteration or when several operations must act together. [CopyOnWriteArrayList](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CopyOnWriteArrayList.html) · [Synchronized collection wrappers](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Collections.html)

`ThreadLocal` gives a thread its own value. A worker from a pool can run many unrelated tasks, so clear request-specific thread-local state in `finally`, using `remove()` when appropriate. A context value stored in the request thread does not automatically follow work submitted to another pool. Use explicit parameters or the application's supported context propagation. [ThreadLocal](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ThreadLocal.html)

## 6. ExecutorService, queues, and overload

An **Executor** accepts work and decides where it runs. **ExecutorService** adds task results and shutdown. A **Runnable** performs work and returns no value from `run()`. A **Callable** can return a value and throw checked exceptions. `execute` submits a Runnable without returning a Future. `submit` returns a Future. If a submitted task throws, read or observe its result so the failure is visible. `ScheduledExecutorService` adds delayed and repeated work. Fixed rate uses a target schedule, while fixed delay waits a set time after the previous run finishes. [Java executor APIs](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html)

For a running `ThreadPoolExecutor`, follow this order under load.

1. Start a worker for the task while the worker count is below the core size.
2. Otherwise, try to put the task in the work queue.
3. If it cannot queue, try to start another worker up to the maximum size.
4. If there is no worker or queue space, use the rejection policy.

An unbounded queue can keep accepting work while waiting time and memory use grow. A separate maximum size then typically does not come into play once core workers are busy. With a bounded queue, plan what happens when callers submit too fast. **AbortPolicy** throws an exception. **CallerRunsPolicy** can run the task in the caller's thread when the executor is still running. That slows down the submitter, but it also makes the caller wait. Decide how to handle rejection at the service boundary. [ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html) · [Full pool in the lab](tutorial.md#3-follow-the-full-thread-pool)

For CPU-heavy work, use the available cores as a starting point for sizing. For blocking work, consider how many requests can wait, how many connections or downstream slots exist, and how long users can wait. Watch active workers, queue size, waiting time, and rejected tasks. Measure before changing pool sizes.

## 7. Future, interruption, and shutdown

`Future.get()` waits for a result. A timed get can throw `TimeoutException` and leave the task running. Task errors are reported in `ExecutionException`. `cancel(true)` requests interruption of a running task when the implementation supports it. The task must respond to interruption. This is why the lab waits for the worker to confirm that it received the request. [Future](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Future.html)

An **interrupt** is a request. Some blocking calls such as `sleep()`, `wait()`, and `join()` throw `InterruptedException` and clear the interrupt status when interrupted. Propagate that exception when you can. If you catch it at a boundary and return, restore the status with `Thread.currentThread().interrupt()` when the caller or surrounding code still needs to see it. In longer CPU loops, check `isInterrupted()` and exit or clean up at an appropriate point. `Thread.interrupted()` checks and clears the current thread's flag. [Thread interruption](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Thread.html)

`shutdown()` rejects new work and lets accepted tasks finish. Use a bounded `awaitTermination` to wait. `shutdownNow()` returns tasks that did not start and attempts to interrupt running tasks. A task can continue if it ignores interruption. Give blocking operations their own timeouts, and close pools owned by the component when that component stops. [ExecutorService shutdown](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ExecutorService.html)

## 8. CompletableFuture chains and errors

Use a `CompletableFuture` when you want to describe what should happen after a result is available. Start a supplier with `supplyAsync` or a returnless task with `runAsync`. Pass an executor when the workload needs a specific pool. Async methods without a supplied executor normally use the common ForkJoinPool. A non-async continuation can run on the completing thread or another caller involved in completing the stage. [CompletableFuture execution policies](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html)

| Method | What it does |
| --- | --- |
| `thenApply` | Transforms a successful result. |
| `thenCompose` | Starts a stage that depends on the previous result and keeps a single stage for the final value. |
| `thenCombine` | Combines the successful values of two stages. |
| `allOf` | Completes after all supplied futures finish. Read the individual futures for their values. |
| `anyOf` | Follows the first supplied future to complete, including an exceptional completion. |
| `exceptionally` | Provides a fallback for failure. |
| `handle` | Can transform either a result or a failure. |
| `whenComplete` | Observes completion, often for logging. The original outcome normally passes through. |

`join()` can throw an unchecked `CompletionException`. `get()` uses checked exceptions such as `ExecutionException` and `InterruptedException`. A stage timeout such as `orTimeout` can complete the future exceptionally while the underlying work continues. `CompletableFuture.cancel(true)` does not use interruption to stop the supplier. Use a timeout or cancellation mechanism supported by the work itself when you need that work to stop. [CompletableFuture failure and cancellation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html)

## 9. ForkJoinPool and virtual threads

**ForkJoinPool** is designed for work that can split into smaller tasks and combine their results. An idle worker can take a task from another worker's queue. This is **work stealing**. Split CPU work until the pieces are large enough to justify the overhead. Blocking an I/O call inside a common-pool task can tie up workers used by other work, including parallel streams in typical setups. [ForkJoinPool](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ForkJoinPool.html)

A **platform thread** is backed by an OS thread. A **virtual thread** is scheduled by the JVM and runs on a platform thread called a **carrier**. For many blocking I/O operations, a virtual thread can give up the carrier while it waits. This lets the same application handle more concurrent waiting tasks. It still has the same CPU cores and the same downstream limits.

Java 21 added standard virtual-thread APIs such as `Thread.ofVirtual()` and `Executors.newVirtualThreadPerTaskExecutor()`. Use one virtual thread per task, and use a semaphore or resource pool to limit calls to a busy downstream service. Java 21 can pin a virtual thread that blocks inside synchronized code. Java 24 changed monitor behavior so synchronized code generally no longer pins it in that way. Some native or foreign calls can still pin. Say which Java version you mean when explaining performance. [Java 21 virtual threads](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html) · [Java 24 virtual threads](https://docs.oracle.com/en/java/javase/24/core/virtual-threads.html)

## Explain it aloud

> I first identify the shared state and which updates need to happen together. For a single counter I can use an atomic update. For a rule across several fields I use a lock or a design that avoids shared mutation. I choose an executor based on whether work uses CPU or waits for I/O. I set limits for the actual resources, and I check how the system behaves when its queue or downstream service is full.

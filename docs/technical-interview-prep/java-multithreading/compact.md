# Java Multithreading — Compact Interview Notes

[Updated canonical concurrency lessons](../../java/multithreading/index.md) · [Hands-on interview problems](../../java/multithreading/hands-on-concurrency-problems.md) · [Java 21 virtual threads](../../java/multithreading/virtual-threads.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Thread pool diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Threads, concurrency, and parallelism

A **process** is a running program with its own memory space. Threads in the same JVM share heap objects. Each thread has its own call stack. **Concurrency** lets tasks make progress in overlapping time. **Parallelism** means work runs at the same time. Using more threads helps when there is useful work to run while other tasks are using CPU cores or waiting for I/O.

`start()` starts a thread that the JVM can schedule. Calling `run()` directly runs the method on the current thread. You can start a Thread object once. Use `join()` to wait for it to finish. The six Java states are NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, and TERMINATED. BLOCKED specifically means the thread is waiting to enter a monitor.

## Race conditions, volatile, and atomic updates

A **race condition** means the result depends on which thread reaches a step first. Two threads can read the same counter value, both add one, and both write the same result. That loses one update. An **atomic update** makes the full change act as one step.

**Visibility** means one thread can see another's changes. **Happens-before** is the Java rule that tells you when earlier actions are visible to later ones. Examples include unlocking and later locking the same monitor, writing and later reading the same volatile field, and waiting successfully for a thread with `join()`.

`volatile` is useful for sharing a flag. It gives visibility and ordering for access to that field. It leaves `count++` as a read, add, and write. Use `AtomicInteger.incrementAndGet()` for a single counter. **Compare-and-set (CAS)** updates a value when it still matches the value you expected. An atomic operation can retry if the value changed. `LongAdder` fits metrics with many concurrent updates and a total that can be read without an exact snapshot. Use a shared lock when several fields must change together.

## Locks and deadlock

`synchronized` lets one thread at a time enter code guarded by the same monitor. An instance method locks its object. A static synchronized method locks the class object. Java releases the monitor when the block ends. `ReentrantLock` gives you more control, such as a timed or interruptible wait for the lock. Release it in `finally` after acquiring it. A read-write lock allows several readers together and gives a writer exclusive access.

A **deadlock** happens when threads wait for each other and none can continue. A simple prevention is to take multiple locks in the same order. **Starvation** means one task keeps missing out while others progress. **Livelock** means threads keep reacting to one another without finishing the work.

## Wait, sleep, and coordination

`sleep()` pauses the current thread and keeps the locks it holds. `wait()` must be called while holding that object's monitor. It releases that monitor while waiting and acquires it again before returning. A waiting thread should check its condition in a while loop when it wakes, because the condition may still be false. `notify()` wakes one waiter, and `notifyAll()` wakes all waiters on that monitor.

- **CountDownLatch** waits for a number of events, such as two workers starting. A latch is used once.
- **CyclicBarrier** makes a group of threads wait for one another at a shared step. It can be reused.
- **Semaphore** gives out a fixed number of permits. Use it to limit how many tasks use a resource at once.
- **BlockingQueue** hands work from producers to consumers. A bounded queue can make producers wait when there is no space.

## Concurrent collections and thread-local values

`ConcurrentHashMap` supports concurrent access. Use an operation such as `putIfAbsent` or `computeIfAbsent` when a check and update need to happen together for one key. Two separate calls can let another thread change the entry between them. `CopyOnWriteArrayList` takes a copy when data changes, so it fits a small list with many reads and few writes.

`ThreadLocal` stores a value for one thread. A pool worker can process many requests, so remove request-specific values when the task finishes. Passing work to another pool does not automatically pass those values with it.

## Executors, thread pools, and queues

An **ExecutorService** manages tasks and can return a `Future`. A **Runnable** returns no result from `run()`. A **Callable** can return a value and throw checked exceptions. `execute` accepts a Runnable and gives no task result. `submit` returns a Future. Use a `ScheduledExecutorService` for work that should start later or repeat.

In a running `ThreadPoolExecutor`, new work first gets a worker up to the core size. After that, it goes to the queue. If the queue is full, the pool can add workers up to the maximum size. When the queue and worker slots are both full, the rejection policy runs. `AbortPolicy` throws an exception. `CallerRunsPolicy` can make the caller run the task itself while the pool is active. An unbounded queue can hide overload by making work wait longer and using more memory. Choose limits based on the CPU, the queue delay you can allow, and the capacity of services the tasks call.

## Future, interruption, and shutdown

`Future.get()` waits for a result. A timed get can stop waiting while the task continues in the background. `cancel(true)` can ask the executor to interrupt a running task. The task still has to respond to the interrupt. Some waiting methods throw `InterruptedException` and clear the interrupt flag. Propagate it when possible, or restore the flag at a boundary where you handle it.

`shutdown()` rejects new tasks and lets accepted work finish. `shutdownNow()` attempts to interrupt running tasks and returns work that never started. Use `awaitTermination()` to wait for a set amount of time.

## CompletableFuture

Use `CompletableFuture` to describe what should run after a task finishes. `thenApply` transforms one result. `thenCompose` starts another future that needs that result. `thenCombine` combines two results. `allOf` waits for every future and lets you read the values from the individual futures.

Use `exceptionally` when a failure can have a fallback. `handle` can act on either success or failure, and `whenComplete` can observe the outcome for logging. `join()` reports task failures with an unchecked `CompletionException`. An asynchronous stage can use a pool you supply. Setting a timeout on the future can end the wait while the actual work keeps running.

## ForkJoinPool and virtual threads

**ForkJoinPool** suits work you can split into smaller tasks. If a worker has no work, it can take a task from another worker's queue. This is called **work stealing**. Long blocking calls can hold workers that other tasks need.

**Virtual threads** became standard in Java 21. The JVM can run many of them on fewer platform threads. A virtual thread can often give up its carrier thread while it waits for I/O. This can help a server handle more waiting requests. CPU cores and database connections still have limits. Start one virtual thread per task, and use a permit or connection limit for the shared resource. Java 21 could pin a virtual thread blocked inside a synchronized block. Java 24 improved that behavior, so mention the Java version when discussing pinning.

## Practice questions

Answer each question aloud before opening it.

??? question "1. What is the difference between start and run?"

    start schedules the work as a separate thread. A direct call to run executes it on the current thread.

    **Follow-up** — How do you wait for the new thread to finish?

??? question "2. Why can volatile count++ lose an update?"

    Two threads can see the same value before either writes. Volatile gives visibility. The read, add, and write still happen as separate steps. I'd use an atomic increment or a lock around the whole operation.

    **Follow-up** — When would an atomic counter be insufficient?

??? question "3. Why should you check a wait condition in a while loop?"

    A thread may wake when the condition is still false, or another worker may change the state before it gets the lock back. The thread needs to check the condition again.

    **Follow-up** — Which lock does wait release, and what does sleep do with it?

??? question "4. How do you prevent two transfers from deadlocking?"

    I'd always take the account locks in the same order, such as by account ID. Both requests then try the first lock in the same order, which prevents a circular wait on those locks.

    **Follow-up** — When would you choose a timed tryLock?

??? question "5. What happens when a thread pool receives too many tasks?"

    It uses workers up to the core size, then tries the queue. If the queue is full, it can grow up to the maximum. When it cannot accept more tasks, it applies the rejection policy.

    **Follow-up** — What changes if the queue is unbounded?

??? question "6. Does a timed Future.get stop a running task?"

    It can stop waiting and throw a timeout. The task may still run. I'd use a timeout on the actual operation or request cancellation and have the task handle it.

    **Follow-up** — Why would you restore the interrupt flag after catching InterruptedException?

??? question "7. When do you use thenCompose or thenCombine?"

    I'd use thenCompose when the next asynchronous call needs the previous result. I'd use thenCombine when I have two results that can be produced separately and I need both.

    **Follow-up** — How would you return a fallback when one stage fails?

??? question "8. When would you use a latch, a barrier, or a semaphore?"

    I'd use a latch to wait for known events, a barrier to make a group wait for each other at a step, and a semaphore to limit how many tasks can use something at once.

    **Follow-up** — Which one can I use to protect a database from too many calls?

??? question "9. Where do virtual threads help?"

    They help when many tasks spend time waiting on I/O. While one waits, its carrier can often run another task. I'd still limit the number of calls to resources such as a database.

    **Follow-up** — What is the difference between virtual threads and ForkJoinPool for a CPU-heavy job?

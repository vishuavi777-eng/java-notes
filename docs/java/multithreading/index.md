# Multithreading Fundamentals and Thread Lifecycle

## Interview notes and lab

[Deep notes](../../technical-interview-prep/java-multithreading/deep.md) · [Compact notes](../../technical-interview-prep/java-multithreading/compact.md) · [Visual revision](../../technical-interview-prep/java-multithreading/diagrams.md) · [Runnable Java examples](../../technical-interview-prep/java-multithreading/tutorial.md)

## Process, thread, concurrency and parallelism

A process owns its address space and resources. Threads within a Java process share heap objects but have separate JVM stacks and execution state. Concurrency means multiple tasks make progress over overlapping periods; parallelism means work executes simultaneously. A single core can run concurrent tasks by scheduling them in turns.

Threads help keep a service responsive during blocking I/O or exploit multiple cores for independent CPU work. More threads are not always faster: stacks, scheduling, context switches, contention and downstream capacity cost resources.

## Creating threads

Extend Thread or supply Runnable (prefer separating the task from its execution). For managed application tasks use [ExecutorService](executorservice-future-callable.md).

```java
class Example {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.println(Thread.currentThread().getName());
        Thread worker = new Thread(task, "worker");
        worker.run();   // ordinary call on main
        worker.start(); // new thread
        worker.join();  // wait for termination
    }
}
```

Output: main then worker. Calling run does not start a thread. start can be called once; repeating it throws IllegalThreadStateException even after termination. Starting A before B does not guarantee A runs first. join establishes visibility of completed actions; it does not release arbitrary locks the caller holds.

## Thread lifecycle

![Java thread states](../../assets/diagrams/java-thread-states.svg)

| State | Meaning / example |
|---|---|
| NEW | Created, not started |
| RUNNABLE | Eligible to run or executing (also some native blocking operations) |
| BLOCKED | Waiting to enter a synchronized monitor |
| WAITING | Indefinite Object.wait, join, LockSupport.park |
| TIMED_WAITING | sleep, timed wait/join, timed park |
| TERMINATED | run has completed or exited via uncaught exception |

These are Java-level states, not OS scheduler states; there is no separate RUNNING enum. A monitor waiter must reacquire the monitor before returning. ReentrantLock contention often parks in WAITING rather than BLOCKED.

## Scheduling and daemon threads

Thread priorities and yield are hints, not ordering guarantees. sleep(0) does not guarantee a switch. Daemon threads do not keep the JVM alive; never rely on them for required cleanup. Set daemon status before start. Uncaught exceptions terminate the affected thread and reach an uncaught-exception handler. They do not necessarily terminate the process.

## Interview answer

A thread is an execution path with its own stack sharing the process heap. start schedules a new thread, run is a normal method, and join waits for completion. Scheduler ordering is nondeterministic. Use pools for managed tasks and choose synchronization based on shared state.

## Learning path

- [Race conditions and sleep vs wait](race-condition-sleep-wait.md)
- [Monitors and deadlock](synchronized-locks-and-deadlock.md)
- [Java Memory Model and CAS](volatile-atomic-and-happens-before.md)
- [Executors](executorservice-future-callable.md) and [pool sizing](threadpoolexecutor-and-queues.md)
- [Cancellation and shutdown](shutdown-interrupts-and-thread-safety.md)
- [Concurrent collections](concurrent-collections.md), [producer-consumer](wait-notify-producer-consumer-blockingqueue.md), [explicit locks](reentrantlock-and-readwritelock.md)
- [Coordination primitives](countdownlatch-cyclicbarrier-semaphore.md), [async pipelines](async-completablefuture-forkjoin.md)
- [ThreadLocal and safe publication](threadlocal-and-safe-publication.md), [virtual threads (21+)](virtual-threads.md)
- [Hands-on interview problems](hands-on-concurrency-problems.md), [production diagnostics](concurrency-diagnostics.md)

## References

[Thread API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.html) · [Thread states](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.State.html) · [JLS threads](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html)

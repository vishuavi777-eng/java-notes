# Java Multithreading — Hands-on Tutorial

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Thread pool diagram](diagrams.md)

This lab uses small programs with expected results. Barriers and latches control when threads reach key steps, so you can reproduce the lost update and full queue without relying on thread timing.

## 1. Run the Java 17 lab

Save the program as `ConcurrencyLab.java`. It uses the Java standard library and needs no Spring Boot or Maven setup.

~~~java
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.concurrent.TimeUnit.SECONDS;

public class ConcurrencyLab {
    public static void main(String[] args) throws Exception {
        showLostUpdate();
        showFullPool();
        showCancellation();
        showFutureResults();
    }

    private static void showLostUpdate() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Counter counter = new Counter();
            CyclicBarrier bothHaveRead = new CyclicBarrier(2);
            Future<?> first = pool.submit(() -> {
                incrementInSteps(counter, bothHaveRead);
                return null;
            });
            Future<?> second = pool.submit(() -> {
                incrementInSteps(counter, bothHaveRead);
                return null;
            });
            first.get(5, SECONDS);
            second.get(5, SECONDS);
            System.out.println("Lost update result: " + counter.value);

            AtomicInteger atomic = new AtomicInteger();
            Future<Integer> firstAtomic = pool.submit(atomic::incrementAndGet);
            Future<Integer> secondAtomic = pool.submit(atomic::incrementAndGet);
            firstAtomic.get(5, SECONDS);
            secondAtomic.get(5, SECONDS);
            System.out.println("Atomic counter result: " + atomic.get());
        } finally {
            stop(pool);
        }
    }

    private static void incrementInSteps(Counter counter, CyclicBarrier barrier) throws Exception {
        int previous = counter.value;
        barrier.await(5, SECONDS);
        counter.value = previous + 1;
    }

    private static void showFullPool() throws Exception {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                1, 2, 30, SECONDS, new ArrayBlockingQueue<>(1),
                new ThreadPoolExecutor.AbortPolicy());
        CountDownLatch bothWorkersStarted = new CountDownLatch(2);
        CountDownLatch releaseWorkers = new CountDownLatch(1);
        try {
            Future<String> first = pool.submit(() -> hold("First", bothWorkersStarted, releaseWorkers));
            Future<String> queued = pool.submit(() -> "Queued");
            Future<String> third = pool.submit(() -> hold("Third", bothWorkersStarted, releaseWorkers));

            await(bothWorkersStarted);
            System.out.println("Workers: " + pool.getPoolSize() + ", queued: " + pool.getQueue().size());
            try {
                pool.submit(() -> "Fourth");
                throw new IllegalStateException("Expected the fourth task to be rejected");
            } catch (RejectedExecutionException expected) {
                System.out.println("Fourth task: rejected");
            }

            releaseWorkers.countDown();
            System.out.println("Results in submission order: "
                    + first.get(5, SECONDS) + ", " + queued.get(5, SECONDS) + ", " + third.get(5, SECONDS));
        } finally {
            releaseWorkers.countDown();
            stop(pool);
        }
    }

    private static String hold(String label, CountDownLatch started, CountDownLatch release)
            throws InterruptedException, TimeoutException {
        started.countDown();
        if (!release.await(10, SECONDS)) {
            throw new TimeoutException("Worker was not released");
        }
        return label;
    }

    private static void showCancellation() throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch handledInterrupt = new CountDownLatch(1);
        CountDownLatch waitHere = new CountDownLatch(1);
        try {
            Future<?> task = pool.submit(() -> {
                started.countDown();
                try {
                    waitHere.await();
                } catch (InterruptedException expected) {
                    Thread.currentThread().interrupt();
                    handledInterrupt.countDown();
                }
            });

            await(started);
            boolean cancelled = task.cancel(true);
            await(handledInterrupt);
            System.out.println("Cancellation requested: " + cancelled + ", worker handled interruption");
        } finally {
            waitHere.countDown();
            stop(pool);
        }
    }

    private static void showFutureResults() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<String> employee = CompletableFuture.supplyAsync(() -> "Asha", pool);
            CompletableFuture<Integer> taskCount = CompletableFuture.supplyAsync(() -> 3, pool);
            String summary = employee
                    .thenCombine(taskCount, (name, count) -> name + " has " + count + " tasks")
                    .get(5, SECONDS);
            System.out.println("Combined result: " + summary);

            CompletableFuture<String> failed = CompletableFuture.supplyAsync(() -> {
                throw new IllegalStateException("Task service unavailable");
            }, pool);
            try {
                failed.join();
            } catch (CompletionException error) {
                System.out.println("Failure cause: " + error.getCause().getMessage());
            }
            String fallback = failed.exceptionally(error -> "Task count unavailable").get(5, SECONDS);
            System.out.println("Fallback: " + fallback);
        } finally {
            stop(pool);
        }
    }

    private static void await(CountDownLatch latch) throws InterruptedException, TimeoutException {
        if (!latch.await(5, SECONDS)) {
            throw new TimeoutException("Lab step timed out");
        }
    }

    private static void stop(ExecutorService pool) {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(5, SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException error) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private static class Counter {
        private int value;
    }
}
~~~

Compile and run from the directory containing the file.

~~~bash
javac ConcurrencyLab.java
java ConcurrencyLab
~~~

The output should include these values.

~~~text
Lost update result: 1
Atomic counter result: 2
Workers: 2, queued: 1
Fourth task: rejected
Results in submission order: First, Queued, Third
Cancellation requested: true, worker handled interruption
Combined result: Asha has 3 tasks
Failure cause: Task service unavailable
Fallback: Task count unavailable
~~~

## 2. Follow the lost update

Both workers read 0 before either can leave the barrier. Each works out 0 + 1 and writes 1. One update is lost. The main thread waits for both tasks with `Future.get()`, so the result is not simply an early read. The problem is that the workers split the increment into separate read and write steps.

Change the counter field to `volatile int value` and run the lab again. Both workers still read 0 before writing. The result is still 1. The atomic counter holds 2 because each `incrementAndGet()` performs the complete increment as one operation. A lock around the complete read-modify-write operation can also protect it. Use the barrier **before** the critical section if you try that change. Waiting at this barrier inside the same lock would leave the second worker unable to reach it. [Java Memory Model](https://docs.oracle.com/javase/specs/jls/se21/html/jls-17.html) · [AtomicInteger API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/AtomicInteger.html)

## 3. Follow the full thread pool

The first task gets the core worker. The second task goes into the queue because the core worker is busy. The third arrives when the queue is full, so the pool starts a second worker. Both workers wait on the release latch. The fourth task finds the queue and both worker slots full, so the rejection policy throws an exception.

`get()` retrieves the results in the order the caller asks for them. The third task started before the second one could leave the queue. Try a queue capacity of two. Submit a fourth task using `hold("Fourth", bothWorkersStarted, releaseWorkers)` before calling `await(bothWorkersStarted)`. Change the rejection check to submit a fifth task. Now the second and third tasks fill the queue, the fourth starts the second worker, and the fifth is rejected. [ThreadPoolExecutor task admission](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html)

## 4. Follow cancellation and the future result

The cancellation worker announces that it started, then waits on a latch. `cancel(true)` asks the executor to interrupt that running task. The wait throws `InterruptedException`, and the worker restores the interrupt flag before returning. A separate latch shows that the worker saw the interrupt. The return value from `cancel` alone only tells you whether cancellation was accepted.

In the future stage, the employee name and task count can be produced independently. `thenCombine` waits for both successes and builds the summary. In the failure path, `join()` reports the underlying error in a `CompletionException`. `exceptionally` creates a new stage that returns a fallback string. In an API, use a fallback only if the caller can use the partial result safely. [Future API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Future.html) · [CompletableFuture API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html)

## 5. Try virtual threads on Java 21 or later

Save this as `VirtualThreadLab.java`. Each submitted task gets a virtual thread. The semaphore models a dependency that can handle only two calls at once. The short wait stands in for an I/O call. You can see that the tasks run on virtual threads without using timing to judge performance.

~~~java
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;

public class VirtualThreadLab {
    public static void main(String[] args) throws Exception {
        Semaphore dependencySlots = new Semaphore(2);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> results = new ArrayList<>();
            for (int i = 1; i <= 4; i++) {
                int taskId = i;
                results.add(executor.submit(() -> {
                    dependencySlots.acquire();
                    try {
                        Thread.sleep(100);
                        return "Task " + taskId + " ran on virtual thread: " + Thread.currentThread().isVirtual();
                    } finally {
                        dependencySlots.release();
                    }
                }));
            }
            for (Future<String> result : results) {
                System.out.println(result.get());
            }
        }
    }
}
~~~

~~~bash
javac VirtualThreadLab.java
java VirtualThreadLab
~~~

All four tasks print `true`. The executor creates a virtual thread per task. The semaphore limits the scarce resource rather than pooling the threads. A real service can use a similar limit for concurrent calls to a database or another API. [Java virtual threads guide](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html)

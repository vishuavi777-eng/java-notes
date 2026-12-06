# Parallel Streams

## Sequential vs parallel

Sequential stream executes pipeline without parallel partitioning. A parallel stream allows work to be partitioned and combined. The mode is a property of the pipeline; sequential() and parallel() set it, with last selection controlling evaluation. Parallel does not guarantee tasks run on multiple cores or improve latency.

![Parallel stream partition and reduction](../../assets/diagrams/java-stream-collector.svg)

OpenJDK generally uses ForkJoin tasks, typically common pool when invoked externally; caller can participate. Stream API does not promise a particular executor or thread count. Do not depend on undocumented custom ForkJoinPool behavior. See [ForkJoin and concurrency](../multithreading/async-completablefuture-forkjoin.md).

## When it can help

| Better candidate | Poor candidate |
|---|---|
| Large, easily split arrays/lists | Tiny lists or expensive source splitting |
| Independent CPU-heavy operations | Blocking database/HTTP calls |
| Associative reductions | Stateful mutation, cross-element dependencies |
| Limited ordering constraints | Frequent ordered limit/skip/distinct or sorted |

Splitting, task scheduling, memory locality and merging partial results cost time. Workload size, per-element CPU cost and available processors matter. In a busy server, parallel streams compete for shared CPU and pool capacity; use measured concurrency design.

## Correct parallel reduction

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        long seq = LongStream.rangeClosed(1, 10000).sum();
        long par = LongStream.rangeClosed(1, 10000).parallel().sum();
        System.out.println(seq == par);
        System.out.println(par);
        List<Integer> values = IntStream.rangeClosed(1, 6).boxed()
            .parallel().map(n -> n*n).toList();
        System.out.println(values);
    }
}
```

Output: true, 50005000, [1, 4, 9, 16, 25, 36]. Ordered stream.toList preserves encounter order although mapper invocations can occur in different order/threads.

## Avoid shared mutable state

An unsafe pattern is a parallel forEach adding elements to one external ArrayList. Even synchronized side effects may lose desired ordering, add contention or hide incorrect semantics. Use collect or reduction with isolated partial state.

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        List<Integer> out = IntStream.rangeClosed(1,1000).boxed()
            .parallel().filter(n -> n % 2 == 0).collect(Collectors.toList());
        System.out.println(out.size());
        System.out.println(out.get(0) + " " + out.get(out.size()-1));
    }
}
```

Output: 500 then 2 1000. Ordinary collector containers need not themselves be concurrent: the framework isolates partial accumulation then combines it. External shared mutation is different.

## Ordering and short-circuiting

forEach does not guarantee encounter order in parallel; forEachOrdered processes actions in encounter order if defined, which can reduce throughput. findAny is nondeterministic by contract; findFirst preserves the first in an ordered stream. unordered removes order constraint, not necessarily shuffles. Ordered limit/skip and distinct may need coordination.

Floating-point sum can differ slightly for different accumulation orders; use tolerances for numerical tests, exact representations when required. Subtraction is not associative; reduce with it is unsafe for parallel equivalence. See [reduction](terminal-operations.md).

## Production checklist

- Measure representative sequential vs parallel workloads using JMH, warmup, forks and results that cannot be optimized away.
- Check source splitting and operations requiring buffering; avoid nested parallel streams.
- Do not parallelize DB calls by default (transaction/session context and connection limits). Use explicit executor/structured I/O strategy with timeouts and appropriate resource limits.
- Do not assume ThreadLocal context propagates to ForkJoin workers.
- Prefer sequential unless measured benefits justify parallel; Java 21 virtual threads target I/O concurrency, not parallel CPU reductions.

## Interview answer

Parallel streams split work and merge partial results, usually using ForkJoin in OpenJDK. They are useful for sufficiently large independent CPU-heavy work with associative reductions. Shared mutation, blocking I/O, poor splitting and ordering costs can undermine performance or correctness.

## References

[Stream package](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/package-summary.html) · [ForkJoinPool](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ForkJoinPool.html) · [Spliterator](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Spliterator.html)

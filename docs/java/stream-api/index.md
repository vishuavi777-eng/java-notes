# Stream API Overview

## What is a Stream?

A stream represents a sequence of elements and a pipeline of operations on those elements. Introduced in Java 8, it supports declarative filtering, mapping, aggregation and reduction. A collection owns data; a stream typically traverses a source rather than storing the elements itself. It is not java.io.Stream or a collection replacement.

## Why use streams?

Suppose a service needs uppercase names for active employees. A loop makes the iteration and output mutation explicit. A pipeline describes what to select and transform.

```java
import java.util.*;
import java.util.stream.*;
class Example {
    record Employee(String name, boolean active) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(
            new Employee("Asha", true), new Employee("Ravi", false),
            new Employee("Neha", true));
        List<String> loop = new ArrayList<>();
        for (Employee e : employees) {
            if (e.active()) loop.add(e.name().toUpperCase(Locale.ROOT));
        }
        List<String> stream = employees.stream()
            .filter(Employee::active)
            .map(e -> e.name().toUpperCase(Locale.ROOT))
            .toList();
        System.out.println(loop);
        System.out.println(stream);
    }
}
```

Output: [ASHA, NEHA] twice. The result list from Stream.toList is unmodifiable (Java 16+); the loop list is mutable. Do not assume the two return contracts are identical.

## Stream pipeline

![Pipeline execution](../../assets/diagrams/java-stream-pipeline.svg)

1. Source: collection, array, generator, file or another traversable sequence.
2. Intermediate operations: filter/map/sorted etc. describe stages and return a new stream. No traversal is required at pipeline construction.
3. Terminal operation: count, collect, reduce, findFirst etc. requests a result and consumes the pipeline. It may short-circuit or optimize away stages.

Example: filter accepts only matching elements; map produces the new value; toList collects the results. Stages can operate element-by-element rather than materializing each intermediate list. See [pipeline internals](pipeline-internals-and-spliterator.md) for the mechanism.

## Collection vs Stream

| Property | Collection | Stream |
|---|---|---|
| Storage | Data structure | Pipeline/traversal abstraction |
| Reuse | Can traverse repeatedly | Single-use, including linked upstream streams |
| Evaluation | Data already stored | Intermediate operations lazy |
| Size | Usually finite | May be unbounded |
| Mutation | Depends on collection | Non-interfering operations recommended |
| Processing | External iteration or forEach | Internal traversal, sequential or parallel |

Reusing a consumed or linked stream is invalid and often throws IllegalStateException; detection is not guaranteed in every case. Create a fresh stream from the source or use a supplier that creates a new stream every time.

## Stream creation

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        System.out.println(Stream.of("a", "b").toList());
        System.out.println(Arrays.stream(new int[]{2, 3}).sum());
        System.out.println(IntStream.range(1, 4).boxed().toList());
        System.out.println(Stream.iterate(1, n -> n + 2).limit(4).toList());
        System.out.println(Stream.generate(() -> "x").limit(3).toList());
        System.out.println(Stream.ofNullable(null).count());
    }
}
```

Output: [a, b], 5, [1, 2, 3], [1, 3, 5, 7], [x, x, x], 0 (one per line).

| Factory | Notes |
|---|---|
| collection.stream / parallelStream | Source encounter order depends on collection |
| Stream.of / empty / ofNullable | Values, empty, or zero/one nullable value (ofNullable Java 9+) |
| Arrays.stream | Specialized streams for int[], long[], double[] |
| IntStream.range / rangeClosed | Exclusive/inclusive upper bound |
| Stream.iterate / generate | Potentially infinite; bound with limit or a suitable stopping condition |
| Files.lines | Lazily reads file; close stream with try-with-resources |
| Stream.concat | Concatenate two streams; both consumed by resulting pipeline |

## Version guide

Java 8 baseline APIs include filter, map, collect, reduce and primitive streams. Java 9 adds takeWhile, dropWhile, ofNullable and predicate-based iterate; Java 16 adds toList and mapMulti. Do not use newer methods when targeting Java 8. Examples here target Java 17 unless marked otherwise.

## When to use streams

Use for data transformations, summaries and readable composition. Prefer loops for complex state machines, early imperative control flow and error-handling workflows. Push filtering, pagination and aggregation into SQL when the database can do it efficiently instead of fetching all rows into memory.

## Interview answer

A stream is a single-use processing pipeline, not a data structure. Intermediate stages are lazy; a terminal operation drives traversal and may short-circuit. I choose streams for readable transformations and reductions while avoiding shared mutable state.

## Learning path

- [Functional interfaces and lambdas](../functional-interfaces-and-lambdas.md)
- [Intermediate operations](intermediate-operations.md)
- [Terminal operations and reduce](terminal-operations.md)
- [Collectors and grouping](collectors-and-grouping.md)
- [Optional](optional-and-null-handling.md)
- [Primitive streams](primitive-streams.md)
- [Pipeline internals and Spliterator](pipeline-internals-and-spliterator.md)
- [Parallel streams](parallel-streams.md)
- [Interview traps](interview-traps-and-best-practices.md)
- [Employee and coding interview problems](hands-on-stream-interview-problems.md)

## References

[Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html) · [Stream package](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/package-summary.html)

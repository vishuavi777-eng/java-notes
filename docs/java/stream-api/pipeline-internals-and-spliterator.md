# Stream Pipeline Internals and Spliterator

## Contract vs implementation

The API defines lazy intermediate stages, single-use streams, operation semantics and sequential/parallel execution. The next explanation describes typical OpenJDK implementation, not guarantees that every JVM must use identical classes or scheduling.

![Pipeline execution](../../assets/diagrams/java-stream-pipeline.svg)

OpenJDK represents stages as linked pipeline objects (AbstractPipeline, ReferencePipeline and primitive pipeline variants). Intermediate stages record operations and flags; they normally do not create materialized lists. A terminal operation selects evaluation strategy and obtains the source Spliterator. For sequential stateless stages, sinks can be wrapped into a chain; each traversed input passes through filter/map stages into the terminal sink. Cancellation checks allow short-circuiting. Stateful operations such as sorted can introduce buffering and barriers, especially in parallel. Source characteristics and operation flags permit optimizations such as size-based count.

## Dry run: filter → map → findFirst

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        Optional<Integer> result = List.of(1,2,3,4).stream()
            .filter(n -> {
                System.out.println("filter " + n);
                return n % 2 == 0;
            })
            .map(n -> {
                System.out.println("map " + n);
                return n * 10;
            })
            .findFirst();
        System.out.println(result.orElseThrow());
    }
}
```

Typical sequential trace: filter 1, filter 2, map 2, 20. Elements 3 and 4 are unnecessary. This demonstrates typical traversal; do not rely on callback side effects for required behavior. Unlike map/filter, sorting unsorted input generally buffers before downstream emits first element.

## Spliterator

Spliterator means splittable iterator: traversal and optional partitioning of elements. It underlies many stream sources.

| Method | Purpose |
|---|---|
| tryAdvance(action) | Process next element if available; returns boolean |
| forEachRemaining(action) | Traverse remaining elements |
| trySplit() | Return another spliterator for a partition, or null |
| estimateSize() | Estimate remaining elements |
| characteristics() | Bit mask of known properties |

| Characteristic | Meaning |
|---|---|
| ORDERED | Defined encounter order; split should cover strict prefix |
| DISTINCT | Elements distinct according to equals |
| SORTED | Encounter order follows sort order |
| SIZED | Exact size before traversal/splitting under contract |
| SUBSIZED | Splits also report SIZED and SUBSIZED |
| NONNULL | Source guarantees non-null |
| IMMUTABLE | Source structurally immutable during traversal |
| CONCURRENT | Source can be safely concurrently modified under its policy |

An ArrayList spliterator typically reports ORDERED, SIZED, SUBSIZED and splits by index. HashSet has DISTINCT but no iteration-order guarantee. Iterator has hasNext/next and no built-in partitioning API. Late-binding sources may capture traversal state only when used, but do not modify the source during traversal. Spliterators are normally confined to one thread; parallel processing splits them instead of sharing the same one across workers.

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        Spliterator<Integer> rest = new ArrayList<>(List.of(1,2,3,4,5,6)).spliterator();
        Spliterator<Integer> prefix = rest.trySplit();
        List<Integer> a = new ArrayList<>(), b = new ArrayList<>();
        if (prefix != null) prefix.forEachRemaining(a::add);
        rest.forEachRemaining(b::add);
        System.out.println(a);
        System.out.println(b);
    }
}
```

Typical OpenJDK ArrayList output: [1, 2, 3] and [4, 5, 6]. Exact split size is implementation dependent. The combined ordered partition traversal reproduces source order.

## Building a stream from traversal

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        Spliterator<String> source = List.of("java","sql").spliterator();
        Stream<String> stream = StreamSupport.stream(source, false);
        System.out.println(stream.map(String::length).toList());
    }
}
```

Output: [4, 3]. StreamSupport makes a stream from a Spliterator; the boolean selects initial parallel mode. Do not falsely advertise characteristics in a custom Spliterator; the framework can use them to skip work (e.g. count for sized sources). Efficient balanced splitting matters more than simply calling parallelStream.

## Interview answer

A typical JDK pipeline links lazy stages, then a terminal operation drives source traversal through sink chains. Stateless stages can fuse, stateful stages may buffer, and short-circuiting avoids unnecessary elements. Spliterator partitions and describes the source; those characteristics help optimize execution. Parallel mode combines partial results.

See [parallel streams](parallel-streams.md) and [collector internals](collectors-and-grouping.md).

## References

[Stream package](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/package-summary.html) · [Spliterator](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Spliterator.html) · [StreamSupport](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/StreamSupport.html) · [OpenJDK AbstractPipeline source](https://github.com/openjdk/jdk17u/blob/master/src/java.base/share/classes/java/util/stream/AbstractPipeline.java)

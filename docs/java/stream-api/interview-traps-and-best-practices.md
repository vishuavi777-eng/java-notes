# Stream API Interview Traps and Best Practices

## 1. Lazy does not mean every stage runs

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        var pipeline = List.of(1,2,3).stream()
            .map(n -> { System.out.println("map " + n); return n * 2; });
        System.out.println("built");
        System.out.println(pipeline.count());
    }
}
```

Typical JDK 17/21 output: built, 3. No mapper output is required because source size is known and map cannot change cardinality. This optimization is permitted, not a universal output guarantee. Do not use map or peek for mandatory side effects.

## 2. Stream reuse and source interference

```java
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;
class Example {
    public static void main(String[] args) {
        Supplier<Stream<Integer>> fresh = () -> List.of(1,2,3).stream();
        System.out.println(fresh.get().count());
        System.out.println(fresh.get().filter(n -> n > 1).toList());
    }
}
```

Output: 3 then [2, 3]. A consumed/linked pipeline is not reusable; attempting a second terminal operation often throws IllegalStateException. Re-create from the original source. Do not mutate a non-concurrent source during traversal, even sequentially; ConcurrentModificationException is best effort, not a guaranteed symptom. Mutating elements may also violate downstream assumptions.

## 3. Side effects and stateful lambdas

Do not accumulate in external mutable list, increment non-atomic counters in parallel or rely on order of intermediate callbacks. Even using AtomicInteger inside a map does not guarantee mapping order or deterministic results. Use collect for accumulation, and independent functions for transformations. If business operations are side effects (send notifications, write transactions), an explicit loop or managed executor is often clearer and easier to retry.

## 4. Nulls, duplicates and return mutability

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        List<String> result = Arrays.asList("x", null).stream().toList();
        System.out.println(result);
        try { result.add("y"); }
        catch (UnsupportedOperationException e) { System.out.println("unmodifiable"); }
        try {
            List.of("a","a").stream().collect(Collectors.toMap(s -> s, s -> 1));
        } catch (IllegalStateException e) { System.out.println("duplicate"); }
    }
}
```

Output: [x, null], unmodifiable, duplicate. Stream.toList permits nulls but is unmodifiable; toUnmodifiableList rejects nulls; Collectors.toList does not guarantee mutability. toMap requires an explicit duplicate key policy. distinct uses object equality, not a chosen field.

## 5. Empty and infinite streams

- Empty allMatch and noneMatch true, anyMatch false.
- Empty max/min/identity-free reduce produces Optional.empty.
- limit on an infinite source may terminate; sorted before limit generally needs exhaustion and cannot finish on an unbounded source. filter may never yield enough matches even with limit.
- A stream of nulls is not an empty stream; findFirst cannot return Optional.of(null).

## 6. Operation order changes results

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<Integer> nums = List.of(4,1,3,2);
        System.out.println(nums.stream().sorted().limit(2).toList());
        System.out.println(nums.stream().limit(2).sorted().toList());
    }
}
```

Output: [1, 2] then [1, 4]. Filtering early can reduce work when equivalent, but moving stateful/short-circuiting stages can change results. Avoid extra sorting if max/min suffices. Sorting all N items to find one maximum is typically O(n log n); max is O(n).

## 7. Exceptions and resource-backed streams

Runtime exceptions propagate from pipeline evaluation (normally at terminal operation, though some arguments are validated earlier). Standard Function/Predicate do not declare checked exceptions; handle expected failures explicitly or translate with cause. Do not silently swallow exceptions to make a pipeline work.

```java
import java.nio.file.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) throws Exception {
        Path path = Files.createTempFile("stream-example", ".txt");
        try {
            Files.writeString(path, "Java\nSQL\n");
            try (Stream<String> lines = Files.lines(path)) {
                System.out.println(lines.filter(s -> s.length() > 3).count());
            }
        } finally { Files.deleteIfExists(path); }
    }
}
```

Output: 1. Terminal operations do not generally close streams. File-backed streams must be explicitly closed, usually try-with-resources; most collection streams require no external cleanup.

## 8. Senior backend checklist

- Push database filtering, projection and pagination to SQL when appropriate; avoid accidental N+1 lazy loads inside streams.
- Use primitive streams for numerical aggregation, but beware overflow and precision.
- Prefer explicit comparator logic, named predicates and small helper methods over deeply nested lambdas.
- Use parallel only after measuring; do not assume transaction or ThreadLocal context propagation.
- Handle missing results, tie-breaking, duplicates, nulls and return mutability explicitly.
- Use direct loops for complex early returns, multi-step stateful algorithms, checked exceptions or side effects.

## Interview answer

Streams improve readable transformations but are single-use, lazy and potentially optimized. I avoid shared state, choose collectors with explicit contracts and handle empty inputs. I use loops if they express the business operation more accurately.

See [practical interview problems](hands-on-stream-interview-problems.md).

## References

[Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html) · [Stream package](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/package-summary.html) · [Files API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/nio/file/Files.html)

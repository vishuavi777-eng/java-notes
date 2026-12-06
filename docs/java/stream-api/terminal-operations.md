# Stream Terminal Operations and Reduction

## Terminal operations

Terminal operations consume a pipeline to return a result or perform traversal. Some return Optional to represent an empty result; others short-circuit.

| Operation | Result |
|---|---|
| count | long count |
| min / max | `Optional<T>`, comparator required for object stream |
| findFirst / findAny | `Optional<T>`, short-circuit |
| anyMatch / allMatch / noneMatch | boolean, short-circuit |
| forEach / forEachOrdered | void, action |
| reduce | Combine elements into value |
| collect | Mutable reduction into container or summary |
| toList (Java 16) | Unmodifiable list |
| toArray | Object[] or typed array with generator |
| iterator / spliterator | Escape hatch for external traversal |

## Matching and selection

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        List<Integer> values = List.of(3, 8, 2);
        System.out.println(values.stream().anyMatch(n -> n > 5));
        System.out.println(values.stream().allMatch(n -> n > 5));
        System.out.println(values.stream().noneMatch(n -> n < 0));
        System.out.println(values.stream().filter(n -> n % 2 == 0).findFirst().orElse(-1));
        System.out.println(values.stream().max(Integer::compare).orElseThrow());
        System.out.println(Stream.<Integer>empty().allMatch(n -> n > 0));
    }
}
```

Output: true, false, true, 8, 8, true. Empty anyMatch is false; empty allMatch and noneMatch are true (vacuous truth). No predicate call is needed for empty input. findFirst respects encounter order if present, findAny may return any element. Neither guarantees a selected null can be represented (NullPointerException). min/max on empty returns empty.

## Reduction

reduce folds elements into one result. An identity is a neutral value (0 for sum, 1 for product), not an arbitrary seed or default. A binary operator must be associative: grouping operations must not alter the result.

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<Integer> nums = List.of(2,3,4);
        int sum = nums.stream().reduce(0, Integer::sum);
        int product = nums.stream().reduce(1, (a,b) -> a*b);
        Optional<Integer> maximum = nums.stream().reduce(Integer::max);
        System.out.println(sum);
        System.out.println(product);
        System.out.println(maximum.orElseThrow());
        System.out.println(List.<Integer>of().stream().reduce(0, Integer::sum));
    }
}
```

Output: 9, 24, 4, 0. With no identity, reduce returns Optional.empty for empty input. It combines a first element with the rest otherwise. Subtraction is not associative, so a parallel reduction with subtraction can give a different answer. Using 10 as sum identity can add 10 once per partition, not just once globally.

## Three-argument reduce

Use when result type differs from element type. Accumulator maps current partial result plus an element to another result; combiner merges two partial results.

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<String> words = List.of("Java", "SQL", "API");
        int letters = words.parallelStream().reduce(
            0, (total, word) -> total + word.length(), Integer::sum);
        System.out.println(letters);
    }
}
```

Output: 10. Combiner identity must be neutral and compatible with accumulation: combining u with accumulation of t into identity must match accumulating t into u. All functions must be non-interfering and stateless. Prefer mapToInt(String::length).sum() for this example.

## reduce vs collect

reduce is best for value reductions (sum, product, min, max, immutable aggregation). Do not mutate a shared identity object such as ArrayList or StringBuilder inside reduce: parallel partitions can share it and corrupt results. collect supplies independent mutable containers when needed, then merges them.

## toList, collect and toArray

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        List<String> data = List.of("a","b");
        List<String> result = data.stream().toList();
        List<String> mutable = data.stream().collect(Collectors.toCollection(ArrayList::new));
        mutable.add("c");
        String[] array = data.stream().toArray(String[]::new);
        System.out.println(result);
        System.out.println(mutable);
        System.out.println(Arrays.toString(array));
    }
}
```

Output: [a, b], [a, b, c], [a, b]. Collectors.toList does not guarantee concrete type or mutability; Stream.toList guarantees an unmodifiable result, not deep immutability. Use explicit collection supplier if mutable is required.

## Side effects and count

forEach is appropriate when the intended result is a side effect (e.g. print), but parallel order is not guaranteed. forEachOrdered respects encounter order if defined. count may compute from known source size without traversing size-preserving stages; map/peek side effects may be skipped.

## Interview answer

Terminal operations request the result and consume the stream. Match and find can stop early. reduce combines immutable values with associative logic and a neutral identity; collect is for mutable accumulation. I use specialized summaries when simpler and handle empty Optional results explicitly.

See [collectors](collectors-and-grouping.md) and [primitive streams](primitive-streams.md).

## References

[Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html) · [Reduction](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/package-summary.html)

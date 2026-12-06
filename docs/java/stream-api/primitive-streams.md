# Primitive Streams and Numeric Aggregation

## Why primitive specialization?

A `Stream<Integer>` holds boxed references. IntStream, LongStream and DoubleStream process primitive values and expose numeric operations without requiring boxing each element. They may improve memory and CPU cost, though performance still depends on workload and implementation. Java has no ByteStream, CharStream or FloatStream.

| Operation | Purpose |
|---|---|
| mapToInt / mapToLong / mapToDouble | Convert object stream to primitive stream |
| mapToObj | Primitive to object mapping |
| boxed | Primitive stream to wrapper stream |
| sum, min, max | Numeric summary (min/max return primitive Optional) |
| average | OptionalDouble |
| summaryStatistics | Count, sum, min, max, average in one traversal |
| range / rangeClosed | IntStream/LongStream exclusive/inclusive upper bound |

```java
import java.util.*;
import java.util.stream.*;
class Example {
    record Employee(String name, int salary) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee("Asha",80),
            new Employee("Ravi",60), new Employee("Neha",100));
        IntSummaryStatistics s = employees.stream()
            .mapToInt(Employee::salary).summaryStatistics();
        System.out.println(s.getCount() + " " + s.getSum() + " " + s.getAverage());
        System.out.println(IntStream.range(1,4).map(n -> n*n).boxed().toList());
        System.out.println(IntStream.empty().average().isEmpty());
    }
}
```

Output: 3 240 80.0; [1, 4, 9]; true. A stream is single-use, so use summaryStatistics rather than trying multiple aggregate operations on the same stream. Empty sum is zero, min/max/average are empty, and empty statistics use sentinel extrema; check count.

## Overflow and precision

```java
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        System.out.println(IntStream.of(Integer.MAX_VALUE,1).sum());
        System.out.println(IntStream.of(Integer.MAX_VALUE,1).asLongStream().sum());
        System.out.println(IntStream.of(1,2).average().orElse(0));
    }
}
```

Output: -2147483648; 2147483648; 1.5. int sum can overflow; even long has bounds. Use mapToLong/wider exact types for appropriate ranges, Math.addExact for explicit overflow detection, and BigDecimal when business rules require decimal precision. Double sum/average can vary due to floating-point rounding and evaluation order.

## Arrays and characters

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        int[] array = {1,2,3};
        System.out.println(Stream.of(array).count());
        System.out.println(Arrays.stream(array).count());
        String input = "A😀";
        System.out.println(input.chars().count());
        System.out.println(input.codePoints().count());
    }
}
```

Output: 1, 3, 3, 2. Stream.of(int[]) is a one-element `Stream<int[]>`; Arrays.stream(int[]) returns IntStream. String.chars returns UTF-16 code units, codePoints returns Unicode code points (still not user-perceived grapheme clusters). For ASCII-only interview solutions chars is sufficient; label assumptions.

## Interview answer

Primitive streams avoid per-value boxing and provide numeric aggregation directly. mapToInt returns IntStream, boxed returns `Stream<Integer>`, and summaryStatistics obtains several summaries at once. I handle overflow, empty primitive Optionals and the distinction between UTF-16 code units and code points.

See [hands-on problems](hands-on-stream-interview-problems.md).

## References

[IntStream](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/IntStream.html) · [LongStream](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/LongStream.html) · [DoubleStream](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/DoubleStream.html) · [String API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/String.html)

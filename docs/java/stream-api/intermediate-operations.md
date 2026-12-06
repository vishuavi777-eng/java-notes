# Stream Intermediate Operations

## Intermediate operations

These return a stream that describes another stage; they are lazy. A stateless stage can process each input without remembering previous elements. Stateful stages keep information about earlier elements and may require buffering. A short-circuiting stage can make an infinite input finite in appropriate pipelines.

| Operation | Function / effect | Category |
|---|---|---|
| filter | Predicate: keep matching elements | Stateless |
| map | Function: one output per input | Stateless |
| flatMap | Function to stream: zero/many outputs | Stateless |
| mapMulti (Java 16) | Emit zero/many values to supplied Consumer | Stateless |
| distinct | Remove equal duplicates | Stateful |
| sorted | Natural or comparator order | Stateful |
| limit | At most N elements | Stateful, short-circuiting |
| skip | Drop first N elements | Stateful |
| takeWhile (Java 9) | Ordered longest matching prefix | Stateful, short-circuiting |
| dropWhile (Java 9) | Drop ordered longest matching prefix | Stateful |
| peek | Observe traversed elements | Stateless |
| unordered | Remove encounter-order constraint | Stateless |

## filter and map

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<String> result = List.of("Java","Go","Spring","C").stream()
            .filter(s -> s.length() > 2)
            .map(s -> s.toUpperCase(Locale.ROOT))
            .toList();
        System.out.println(result);
    }
}
```

Output: [JAVA, SPRING]. filter changes cardinality but not type; map transforms type or value, including possibly null for reference streams. Mapping into an IntStream avoids boxing numeric results.

## map vs flatMap vs mapMulti

Suppose each employee has a list of skills. map gives one list per employee; flatMap traverses each inner stream and produces a flat sequence. mapMulti pushes values to a consumer without explicitly creating a stream per input (implementation may still buffer).

```java
import java.util.*;
class Example {
    record Employee(String name, List<String> skills) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(
            new Employee("Asha", List.of("Java","SQL")),
            new Employee("Ravi", List.of("Java","Kafka")));
        System.out.println(employees.stream().map(Employee::skills).toList());
        System.out.println(employees.stream()
            .flatMap(e -> e.skills().stream()).distinct().toList());
        System.out.println(employees.stream()
            .<String>mapMulti((e, out) -> e.skills().forEach(out))
            .distinct().toList());
    }
}
```

Output: [[Java, SQL], [Java, Kafka]], then [Java, SQL, Kafka] twice. flatMap closes mapped streams after consuming them and treats a null *mapped stream* as empty; a null skills list still causes a NullPointerException before stream creation. Avoid retaining mapMulti's consumer outside the mapper.

## distinct and sorted

distinct uses equals semantics; hash-based implementations also require correct hashCode. For ordered streams it preserves the first encountered representative. sorted is stable for ordered streams, uses natural ordering or a supplied comparator, and may need all input before emitting results.

```java
import java.util.*;
class Example {
    record Employee(String name, int salary) {}
    public static void main(String[] args) {
        System.out.println(List.of(3,1,3,2,1).stream().distinct().sorted().toList());
        List<Employee> employees = List.of(new Employee("Neha", 80),
            new Employee("Asha", 80), new Employee("Ravi", 90));
        Comparator<Employee> bySalaryDesc = (a,b) -> {
            int cmp = Integer.compare(b.salary(), a.salary());
            return cmp != 0 ? cmp : a.name().compareTo(b.name());
        };
        System.out.println(employees.stream().sorted(bySalaryDesc)
            .map(Employee::name).toList());
    }
}
```

Output: [1, 2, 3] then [Ravi, Asha, Neha]. Prefer Integer.compare over subtraction (overflow risk). distinct is not distinct-by-property; use grouping or an explicitly keyed map. Comparator equality is not identical to Object.equals.

## limit, skip, takeWhile and dropWhile

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<Integer> a = List.of(2,4,1,6,8);
        System.out.println(a.stream().filter(n -> n % 2 == 0).toList());
        System.out.println(a.stream().takeWhile(n -> n % 2 == 0).toList());
        System.out.println(a.stream().dropWhile(n -> n % 2 == 0).toList());
        System.out.println(a.stream().skip(1).limit(2).toList());
    }
}
```

Output: [2, 4, 6, 8], [2, 4], [1, 6, 8], [4, 1]. takeWhile stops on first failure for ordered streams; filter tests everything demanded downstream. On unordered streams take/drop can select subsets of matching elements rather than a meaningful prefix. skip/limit can be expensive for ordered parallel streams. Negative count throws IllegalArgumentException.

## peek

Use peek for diagnostic observation only. It may run for only some elements or not at all due to optimizations; parallel calls may be on different threads. Do not use it for business logic, mutations or audit events.

## Interview answer

Intermediate operations are lazy. filter selects, map transforms, flatMap flattens, distinct and sorted retain state, and limit can short-circuit. I arrange cheap selective stages before expensive work when the business semantics permit it, and use a clear comparator.

See [pipeline internals](pipeline-internals-and-spliterator.md) and [terminal operations](terminal-operations.md).

## References

[Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html) · [Stream package](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/package-summary.html)

# Collectors and Grouping

## What is a Collector?

collect performs mutable reduction. A Collector describes how to create an accumulator, add elements, merge partial results and finish. The Collector type is `Collector<T,A,R>`: input T, intermediate accumulator A, result R. For example grouping by department produces a Map of lists.

| Collector | Result / use |
|---|---|
| toList / toSet | List / set (no general mutability or implementation guarantee) |
| toCollection(factory) | Chosen collection type |
| toUnmodifiableList / Set / Map (Java 10) | Unmodifiable output; rejects null elements/keys/values as applicable |
| joining | String concatenation with delimiter, optional prefix/suffix |
| counting | Long count |
| summingInt / Long / Double | Sum |
| averagingInt / Long / Double | Average (0.0 for empty) |
| summarizingInt / Long / Double | Count, sum, min, max, average |
| minBy / maxBy | Optional minimum/maximum |
| toMap | Key/value mapping |
| groupingBy | Map from classifier to downstream result |
| partitioningBy | Map with true/false keys |
| mapping / filtering / flatMapping | Adapt downstream collector (filtering/flatMapping Java 9) |
| collectingAndThen | Finish downstream result with another function |
| teeing (Java 12) | Two downstream summaries, combine results |

## Lists, sets and joining

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        List<String> names = List.of("Java", "SQL", "Java");
        Set<String> orderedSet = names.stream()
            .collect(Collectors.toCollection(LinkedHashSet::new));
        List<String> mutable = names.stream()
            .collect(Collectors.toCollection(ArrayList::new));
        mutable.add("Kafka");
        System.out.println(orderedSet);
        System.out.println(mutable);
        System.out.println(names.stream().collect(Collectors.joining(", ", "[", "]")));
    }
}
```

Output: [Java, SQL], [Java, SQL, Java, Kafka], [Java, SQL, Java]. For a simple unmodifiable list use Stream.toList (Java 16+; may contain null); Collectors.toUnmodifiableList explicitly rejects null. toSet does not promise insertion order.

## toMap and duplicate keys

```java
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
class Example {
    record Employee(int id, String name, int salary) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee(1,"Asha",80),
            new Employee(2,"Ravi",70), new Employee(1,"Asha",90));
        Map<Integer,Employee> byId = employees.stream().collect(Collectors.toMap(
            Employee::id, Function.identity(),
            (oldValue,newValue) -> oldValue.salary() >= newValue.salary()
                ? oldValue : newValue, LinkedHashMap::new));
        System.out.println(byId.get(1).salary());
        System.out.println(byId.keySet());
    }
}
```

Output: 90 then [1, 2]. Without merge function, a duplicate key causes IllegalStateException. Decide the business policy: reject, keep first/last, combine or choose highest. Map type and iteration order are not guaranteed by default; provide LinkedHashMap::new or TreeMap::new when needed. Do not use null mapped values with standard toMap; normalize/filter or use an explicit loop. Function.identity returns its input unchanged.

## groupingBy — grouping and downstream aggregation

```java
import java.util.*;
import java.util.stream.*;
class Example {
    record Employee(String name, String department, int salary) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee("Asha","IT",90),
            new Employee("Ravi","HR",60), new Employee("Neha","IT",80));
        Map<String,List<Employee>> groups = employees.stream().collect(
            Collectors.groupingBy(Employee::department));
        Map<String,Long> counts = employees.stream().collect(
            Collectors.groupingBy(Employee::department, TreeMap::new, Collectors.counting()));
        Map<String,List<String>> names = employees.stream().collect(
            Collectors.groupingBy(Employee::department, TreeMap::new,
                Collectors.mapping(Employee::name, Collectors.toList())));
        Map<String,Integer> totals = employees.stream().collect(
            Collectors.groupingBy(Employee::department, TreeMap::new,
                Collectors.summingInt(Employee::salary)));
        System.out.println(groups.get("IT").size());
        System.out.println(counts);
        System.out.println(names);
        System.out.println(totals);
    }
}
```

Output: 2; {HR=1, IT=2}; {HR=[Ravi], IT=[Asha, Neha]}; {HR=60, IT=170}. Classifier decides key; downstream collector decides the value. groupingBy requires non-null classifier keys in JDK's implementation; use an explicit "Unknown" category if appropriate. Nested groupingBy creates nested maps. partitioningBy always provides both Boolean groups, even if one is empty.

## Downstream filtering, statistics and partitioning

```java
import java.util.*;
import java.util.stream.*;
class Example {
    record Employee(String department, int salary) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee("IT",90),
            new Employee("HR",60), new Employee("IT",80));
        Map<String,Long> high = employees.stream().collect(Collectors.groupingBy(
            Employee::department, TreeMap::new,
            Collectors.filtering(e -> e.salary() >= 80, Collectors.counting())));
        IntSummaryStatistics stats = employees.stream().collect(
            Collectors.summarizingInt(Employee::salary));
        Map<Boolean,List<Employee>> part = employees.stream().collect(
            Collectors.partitioningBy(e -> e.salary() >= 80));
        System.out.println(high);
        System.out.println(stats.getCount() + " " + stats.getSum() + " " + stats.getMax());
        System.out.println(part.get(true).size());
    }
}
```

Output: {HR=0, IT=2}, 3 230 90, 2. Downstream filtering retains existing group keys even when all their elements fail; putting filter before grouping removes such groups. Empty summarizingInt has count/sum zero, min Integer.MAX_VALUE, max Integer.MIN_VALUE and average zero; check count first.

## Nested grouping and downstream flatMapping

```java
import java.util.*;
import java.util.stream.*;
class Example {
    record Employee(String department, boolean active, List<String> skills) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(
            new Employee("IT",true,List.of("Java","SQL")),
            new Employee("IT",false,List.of("Java","Kafka")),
            new Employee("HR",true,List.of("Excel")));
        Map<String,Map<Boolean,Long>> counts = employees.stream().collect(
            Collectors.groupingBy(Employee::department, TreeMap::new,
                Collectors.groupingBy(Employee::active, TreeMap::new, Collectors.counting())));
        Map<String,Set<String>> skills = employees.stream().collect(
            Collectors.groupingBy(Employee::department, TreeMap::new,
                Collectors.flatMapping(e -> e.skills().stream(),
                    Collectors.toCollection(TreeSet::new))));
        System.out.println(counts);
        System.out.println(skills);
    }
}
```

Output: {HR={true=1}, IT={false=1, true=1}} then {HR=[Excel], IT=[Java, Kafka, SQL]}. Nested grouping creates a map per department; flatMapping keeps department keys while flattening the skill lists inside each group. Downstream mapping projects one output per input, whereas flatMapping expands zero or more.

## Collector internals

![Collector accumulation and merge](../../assets/diagrams/java-stream-collector.svg)

Four functions and a set of characteristics:

| Component | Purpose |
|---|---|
| supplier | Fresh empty accumulator |
| accumulator | Add input into accumulator |
| combiner | Merge partial accumulators |
| finisher | Convert intermediate result to final result |
| Characteristics | IDENTITY_FINISH, UNORDERED, CONCURRENT where true |

For non-concurrent collectors, parallel reduction confines each partial container to its segment and merges afterward. Therefore ArrayList-based collection can be safe without synchronized ArrayList, provided users do not share the container externally. CONCURRENT means same container can accept concurrent accumulation; concurrent reduction can occur when stream is unordered or collector declares UNORDERED. IDENTITY_FINISH means finisher is effectively identity, not immutability.

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        Collector<String,StringJoiner,String> csv = Collector.of(
            () -> new StringJoiner(","),
            StringJoiner::add,
            StringJoiner::merge,
            StringJoiner::toString);
        System.out.println(List.of("a","b","c").parallelStream().collect(csv));
        List<Integer> squares = List.of(1,2,3).parallelStream().collect(
            ArrayList::new, (list,n) -> list.add(n*n), ArrayList::addAll);
        System.out.println(squares);
    }
}
```

Output: a,b,c then [1, 4, 9]. The supplier must create a fresh object each time; combining with empty must preserve equivalent content, and splitting/merging must be associative in result. Do not mark a collector concurrent or unordered unless the contract is true.

## Advanced downstream composition

```java
import java.util.*;
import java.util.stream.*;
class Example {
    public static void main(String[] args) {
        List<Integer> values = List.of(2,4,6);
        String result = values.stream().collect(Collectors.teeing(
            Collectors.summingInt(n -> n), Collectors.counting(),
            (sum,count) -> sum + "/" + count));
        List<Integer> copy = values.stream().collect(
            Collectors.collectingAndThen(Collectors.toList(), List::copyOf));
        System.out.println(result);
        System.out.println(copy);
    }
}
```

Output: 12/3 then [2, 4, 6]. teeing forwards each element to both downstream collectors, then combines finished results. groupingByConcurrent returns a concurrent unordered collector; downstream lists do not become general-purpose thread-safe lists after collection. Use only where order does not matter and measure merge/contention costs.

## Interview answer

collect uses a supplier, accumulator, combiner and finisher. groupingBy classifies elements and optionally aggregates each group; toMap maps unique keys and needs an explicit merge policy for duplicates. In parallel, ordinary collectors combine isolated partial containers rather than unsafely sharing one mutable list.

See [hands-on interview examples](hands-on-stream-interview-problems.md).

## References

[Collectors](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collectors.html) · [Collector](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collector.html) · [Collector characteristics](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collector.Characteristics.html)

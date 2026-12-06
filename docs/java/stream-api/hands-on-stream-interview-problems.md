# Hands-on Stream API Interview Problems

## How to practice

Each program below is self-contained; save it separately as Example.java, compile with Java 17 and run. Start from the requirement, identify the output type, then choose the smallest pipeline. The examples use classic comparators with Integer.compare rather than clever chained comparator APIs. Salary is a simplified integer in this interview dataset, not a real currency model.

## Employee dataset and basic queries

| ID | Name | Department | Salary | Active |
|---:|---|---|---:|---|
| 1 | Asha | IT | 90000 | true |
| 2 | Ravi | HR | 60000 | true |
| 3 | Neha | IT | 80000 | true |
| 4 | Aman | IT | 90000 | false |
| 5 | Ravi | HR | 70000 | true |

### Problems 1–6: filter, projection, order, top N and Optional

```java
import java.util.*;
class Example {
    record Employee(int id, String name, String department, int salary, boolean active) {}
    static List<Employee> employees() {
        return List.of(new Employee(1,"Asha","IT",90000,true),
            new Employee(2,"Ravi","HR",60000,true),
            new Employee(3,"Neha","IT",80000,true),
            new Employee(4,"Aman","IT",90000,false),
            new Employee(5,"Ravi","HR",70000,true));
    }
    public static void main(String[] args) {
        List<Employee> employees = employees();

        // 1. Active IT employees' names
        List<String> activeIt = employees.stream()
            .filter(e -> e.active() && e.department().equals("IT"))
            .map(Employee::name).toList();
        System.out.println(activeIt);

        // 2. Unique names in encounter order
        System.out.println(employees.stream().map(Employee::name).distinct().toList());

        // 3. Sort salary descending, then id ascending for ties
        Comparator<Employee> order = (a,b) -> {
            int result = Integer.compare(b.salary(), a.salary());
            return result != 0 ? result : Integer.compare(a.id(), b.id());
        };
        System.out.println(employees.stream().sorted(order).map(Employee::id).toList());

        // 4. Highest-paid employee (smallest ID on ties)
        Employee highest = employees.stream().min(order).orElseThrow();
        System.out.println(highest.name());

        // 5. Top three employees (including ties)
        System.out.println(employees.stream().sorted(order).limit(3)
            .map(Employee::name).toList());

        // 6. Find by ID, handle absence
        System.out.println(employees.stream().filter(e -> e.id() == 99)
            .map(Employee::name).findFirst().orElse("not found"));
    }
}
```

Expected output:

```text
[Asha, Neha]
[Asha, Ravi, Neha, Aman]
[1, 4, 3, 5, 2]
Asha
[Asha, Aman, Neha]
not found
```

Problem 4 uses min with a descending comparator, so the first-ranked employee is selected. max with the same comparator would select the lowest salary. If only the maximum salary is needed, use mapToInt(Employee::salary).max() instead of sorting.

### Problems 7–9: second highest versus second employee

```java
import java.util.*;
class Example {
    record Employee(String name, int salary) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee("Asha",90000),
            new Employee("Aman",90000), new Employee("Neha",80000),
            new Employee("Ravi",70000));
        // 7. Second highest DISTINCT salary
        Optional<Integer> secondSalary = employees.stream().map(Employee::salary)
            .distinct().sorted((a,b) -> Integer.compare(b,a)).skip(1).findFirst();
        System.out.println(secondSalary.orElseThrow());

        // 8. All employees earning the second highest salary
        if (secondSalary.isPresent()) {
            int target = secondSalary.get();
            System.out.println(employees.stream().filter(e -> e.salary() == target)
                .map(Employee::name).toList());
        }

        // 9. Second employee by descending salary (ties allowed)
        System.out.println(employees.stream()
            .sorted((a,b) -> Integer.compare(b.salary(),a.salary()))
            .skip(1).map(Employee::name).findFirst().orElse("none"));
    }
}
```

Output: 80000, [Neha], Aman. Clarify tie semantics before coding. sorted().skip(1) on employees is not second distinct salary. With fewer than two unique salaries, secondSalary is empty. Sorting is typically O(n log n); a two-pass max/follow-up max or one-pass algorithm may be better if only the second distinct value is required.

## Grouping and aggregation

### Problems 10–16: department counts, names, averages, totals, highest, partition and map

```java
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
class Example {
    record Employee(int id, String name, String department, int salary, boolean active) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee(1,"Asha","IT",90000,true),
            new Employee(2,"Ravi","HR",60000,true),
            new Employee(3,"Neha","IT",80000,true),
            new Employee(4,"Aman","IT",90000,false),
            new Employee(5,"Ravi","HR",70000,true));

        // 10. Count employees by department
        Map<String,Long> counts = employees.stream().collect(Collectors.groupingBy(
            Employee::department, TreeMap::new, Collectors.counting()));
        System.out.println(counts);

        // 11. Names by department
        Map<String,List<String>> names = employees.stream().collect(Collectors.groupingBy(
            Employee::department, TreeMap::new,
            Collectors.mapping(Employee::name, Collectors.toList())));
        System.out.println(names);

        // 12. Average salary per department
        Map<String,Double> averages = employees.stream().collect(Collectors.groupingBy(
            Employee::department, TreeMap::new, Collectors.averagingInt(Employee::salary)));
        System.out.println(averages);

        // 13. Total salary per department
        Map<String,Long> totals = employees.stream().collect(Collectors.groupingBy(
            Employee::department, TreeMap::new, Collectors.summingLong(Employee::salary)));
        System.out.println(totals);

        // 14. Highest paid person per department, smallest ID on ties
        Comparator<Employee> bySalary = (a,b) -> {
            int c = Integer.compare(a.salary(), b.salary());
            return c != 0 ? c : Integer.compare(b.id(), a.id());
        };
        Map<String, Optional<Employee>> highest = employees.stream().collect(
            Collectors.groupingBy(Employee::department, TreeMap::new,
                Collectors.maxBy(bySalary)));
        highest.forEach((dept, e) -> System.out.println(dept + ":" + e.orElseThrow().name()));

        // 15. Partition active and inactive
        Map<Boolean, List<Employee>> partition = employees.stream().collect(
            Collectors.partitioningBy(Employee::active));
        System.out.println(partition.get(true).size() + " " + partition.get(false).size());

        // 16. Employee ID to Employee
        Map<Integer, Employee> byId = employees.stream().collect(
            Collectors.toMap(Employee::id, Function.identity()));
        System.out.println(byId.get(3).name());
    }
}
```

Expected output:

```text
{HR=2, IT=3}
{HR=[Ravi, Ravi], IT=[Asha, Neha, Aman]}
{HR=65000.0, IT=86666.66666666667}
{HR=130000, IT=260000}
HR:Ravi
IT:Asha
4 1
Neha
```

TreeMap supplies deterministic department-key order. Highest per group uses maxBy without sorting each group. To get all highest-paid employees for tied salaries, first compute per-department maximum, then filter employees matching that maximum. For nested groups use groupingBy(department, groupingBy(active)).

## Numbers, strings and frequency problems

### Problems 17–22: duplicates, frequency, first unique character, longest word, joining and sorting

```java
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
class Example {
    public static void main(String[] args) {
        List<Integer> nums = List.of(3,1,3,2,1,4,3);
        // 17. Frequency (order of first occurrence)
        Map<Integer,Long> counts = nums.stream().collect(Collectors.groupingBy(
            Function.identity(), LinkedHashMap::new, Collectors.counting()));
        System.out.println(counts);

        // 18. Duplicate values once, in first occurrence order
        System.out.println(counts.entrySet().stream()
            .filter(e -> e.getValue() > 1).map(Map.Entry::getKey).toList());

        // 19. First non-repeating ASCII character
        String input = "swiss";
        Map<Character,Long> frequencies = input.chars().mapToObj(n -> (char)n)
            .collect(Collectors.groupingBy(Function.identity(),
                LinkedHashMap::new, Collectors.counting()));
        Optional<Character> first = frequencies.entrySet().stream()
            .filter(e -> e.getValue() == 1).map(Map.Entry::getKey).findFirst();
        System.out.println(first.orElseThrow());

        // 20. Longest string (first on ties, sequential reduction)
        List<String> words = List.of("Java","Spring","Kafka");
        System.out.println(words.stream().reduce(
            (a,b) -> a.length() >= b.length() ? a : b).orElse(""));

        // 21. Comma-separated string
        System.out.println(words.stream().collect(Collectors.joining(",")));

        // 22. Even squares in ascending order
        System.out.println(nums.stream().filter(n -> n % 2 == 0)
            .map(n -> n*n).distinct().sorted().toList());
    }
}
```

Output:

```text
{3=3, 1=2, 2=1, 4=1}
[3, 1]
w
Spring
Java,Spring,Kafka
[4, 16]
```

For first non-repeating Unicode code point, use input.codePoints(), group integer values and convert the selected value with Character.toChars. LinkedHashMap preserves first-seen keys; ordinary HashMap iteration is not the source order. A loop may be simpler for many character algorithms.

### Problems 23–27: flattening, null-handling, duplicate key merge, sum and predicate

```java
import java.util.*;
import java.util.stream.*;
class Example {
    record Employee(String name, List<String> skills) {}
    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee("Asha",List.of("Java","SQL")),
            new Employee("Ravi",List.of("Java","Kafka")));
        // 23. Unique skills across employees
        System.out.println(employees.stream().flatMap(e -> e.skills().stream()).distinct().toList());

        // 24. Flatten successful Optional lookups
        System.out.println(List.of(Optional.of("Java"), Optional.<String>empty())
            .stream().flatMap(Optional::stream).toList());

        // 25. Repeated key: keep longest string (first on tie)
        Map<Character,String> longestByInitial = List.of("Java","JPA","Spring","SQL")
            .stream().collect(Collectors.toMap(s -> s.charAt(0), s -> s,
                (a,b) -> a.length() >= b.length() ? a : b, TreeMap::new));
        System.out.println(longestByInitial);

        // 26. Primitive sum
        System.out.println(IntStream.rangeClosed(1,10).filter(n -> n % 2 == 0).sum());

        // 27. Is there an employee with Kafka skill?
        System.out.println(employees.stream().anyMatch(e -> e.skills().contains("Kafka")));
    }
}
```

Output: [Java, SQL, Kafka]; [Java]; {J=Java, S=Spring}; 30; true.

## Interview follow-ups and edge cases

| Question | Answer |
|---|---|
| Can I reuse a stream between two operations? | Re-create a stream; use summaryStatistics for multiple numeric aggregates. |
| How do I find Nth distinct salary? | Map salary, distinct, descending sort, skip(n-1), findFirst; validate n > 0. |
| Why groupingBy with LinkedHashMap? | Preserve first-encounter key order in a sequential pipeline. |
| Is there a cheaper way to get maximum? | Use max or mapToInt().max; no full sorting required. |
| Why use Optional? | No result exists for empty list or insufficient unique salaries. |
| Can I replace all loops with streams? | No; complex state, early returns and mutation often read better as loops. |
| Can I use a parallel stream for DB queries? | Not by default; use explicit I/O concurrency and resource limits. |

For production, define tie behavior, null policy, duplicate policy, result order, missing data and numeric precision. Test empty inputs, one item, duplicates, equal values and invalid data. See [collectors](collectors-and-grouping.md), [Optional](optional-and-null-handling.md) and [interview traps](interview-traps-and-best-practices.md).

## References

[Stream API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html) · [Collectors](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Collectors.html) · [Comparator](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Comparator.html)

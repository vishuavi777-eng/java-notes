# Fail-Fast, TreeMap, Comparable, and Comparator

## Fail-fast iteration

An iterator provides sequential traversal with hasNext(), next(), and optionally remove(). A ListIterator additionally supports reverse traversal, positional access, set and add.

Many ordinary collection implementations maintain a modification counter (modCount). When an iterator is created, it records expectedModCount. During relevant iterator operations it compares these counts. A mismatch may cause ConcurrentModificationException (CME). This is **best-effort bug detection**, not a synchronization or correctness guarantee.

A structural change normally adds/removes elements or mappings or otherwise changes traversal structure. ArrayList.set and HashMap.put for an already existing key generally are not structural. ArrayList operations such as sort and trimToSize may also increment modCount; access-order LinkedHashMap.get can change order.

## Core Example — safe removal

```java
List<Integer> numbers = new ArrayList<>(List.of(1, 2, 3, 4));
Iterator<Integer> it = numbers.iterator();
while (it.hasNext()) {
    if (it.next() % 2 == 0) {
        it.remove();
    }
}
System.out.println(numbers); // [1, 3]
```

Do not call numbers.remove inside an enhanced for-loop over numbers. That modifies the list outside its iterator. It may throw CME, but exceptions are not guaranteed on every invalid traversal. Iterator.remove is optional and can only follow a successful next (once per element) where supported.

For bulk removal use numbers.removeIf(n -> n % 2 == 0). It modifies the collection and requires mutation support.

```java
Map<String, Integer> counts = new HashMap<>(Map.of("A", 1, "B", 0));
counts.entrySet().removeIf(entry -> entry.getValue() == 0);
System.out.println(counts); // {A=1}
```

Map entrySet, keySet and values are backed views; removal can remove mappings. Supported Map.Entry.setValue may change values without structural modification of a HashMap. Do not assume all maps support it.

## Iterator behavior comparison

| Type | Example | Behavior |
|---|---|---|
| Fail-fast | ArrayList, HashMap | Best-effort CME on unsupported structural change |
| Snapshot | CopyOnWriteArrayList | Traverses captured array; later mutations not visible |
| Weakly consistent | ConcurrentHashMap | May observe some concurrent changes; no CME |

“Fail-safe” is informal terminology, not a precise Java API contract. Snapshot and weakly consistent iteration differ. A synchronized collection wrapper still requires external synchronization on the wrapper during traversal.

## TreeMap and TreeSet

TreeMap implements NavigableMap using a red-black tree of keys. TreeSet normally delegates to TreeMap. They provide sorted traversal and range operations with O(log n) get/put/remove (TreeMap), add/contains/remove (TreeSet) for ordinary comparison cost.

### Why balance matters

An ordinary binary search tree can degenerate into a chain if keys arrive in sorted order. A red-black tree balances the tree using rotations and recoloring.

- Every node has a red or black color.
- The root and sentinel null leaves are black.
- A red node cannot have a red child.
- Each path from a node to a descendant null leaf has the same black height.

These rules bound the height by approximately 2 log2(n + 1), making search and update logarithmic. Rotation changes parent/child links while preserving search order; recoloring changes colors. They do not move keys into a hash bucket.

```text
         20 (black)
        /          \
    10 (red)      30 (red)
```

TreeMap uses comparison, not hashCode, to locate keys. It can replace a prior mapping when compare returns zero even if equals returns false. TreeSet similarly treats comparator-equal elements as duplicates. For ordinary Map/Set equality expectations use a comparator consistent with equals.

### Ordered lookup

```java
NavigableMap<Integer, String> employees = new TreeMap<>();
employees.put(10, "A");
employees.put(20, "B");
employees.put(30, "C");
System.out.println(employees.floorKey(25));   // 20
System.out.println(employees.ceilingKey(25)); // 30
System.out.println(employees.lowerKey(20));   // 10
System.out.println(employees.higherKey(20));  // 30
System.out.println(employees.subMap(10, true, 30, false)); // {10=A, 20=B}
```

floor/ceiling are inclusive; lower/higher are strict. subMap/headMap/tailMap return backed range views; modifications outside the range are rejected through that view. Natural ordering rejects null keys; a comparator that explicitly supports null can allow them. TreeMap values may be null.

## Comparable vs Comparator

| Feature | Comparable | Comparator |
|---|---|---|
| Package | java.lang | java.util |
| Method | compareTo(T other) | compare(T a, T b) |
| Where | Implemented by class | Separate ordering object |
| Purpose | Natural/default order | Alternate/custom orders |

A negative result means first precedes second, zero means equivalent under ordering, positive means first follows second. Comparison must be sign-consistent and transitive. Do not subtract int values (overflow possible); use Integer.compare, Long.compare or Double.compare.

### Practical example

```java
record Employee(int id, String name, int salary) implements Comparable<Employee> {
    @Override
    public int compareTo(Employee other) {
        int result = Integer.compare(id, other.id());
        if (result != 0) return result;
        result = name.compareTo(other.name());
        if (result != 0) return result;
        return Integer.compare(salary, other.salary());
    }
}

Comparator<Employee> bySalary = new Comparator<Employee>() {
    @Override
    public int compare(Employee a, Employee b) {
        int result = Integer.compare(b.salary(), a.salary());
        if (result != 0) return result;
        result = Integer.compare(a.id(), b.id());
        if (result != 0) return result;
        return a.name().compareTo(b.name());
    }
};

List<Employee> employees = new ArrayList<>(List.of(
    new Employee(1, "A", 50000),
    new Employee(2, "B", 70000)
));
employees.sort(bySalary);
System.out.println(employees.get(0).name()); // B
```

Comparable provides natural order; the classic Comparator above sorts salary descending with tie-breakers. In a List, equal comparison values remain present; a stable sort keeps their relative order. In a TreeSet/TreeMap, comparison zero represents the same element/key. Comparing salary alone would collapse distinct employees with equal salaries in a TreeSet.

Avoid mutating ordering fields while elements reside in a sorted collection: search paths may no longer reflect the new order.

## Common Traps

- A TreeMap is not a HashMap with sorted output.
- TreeSet does not rely on hashCode for duplicate detection.
- HashMap can be faster for exact lookup, but TreeMap supports sorted ranges.
- A comparator with subtraction may overflow.
- Fail-fast is not guaranteed and does not make a collection thread-safe.

## Interview Answer

Fail-fast iterators detect some unsupported structural modifications using a modification count. Safe removal is done through the iterator or removeIf. TreeMap and TreeSet use a balanced tree and comparison-based uniqueness, with logarithmic standard operations. Comparable defines natural order, while Comparator defines external orderings. For sorted sets and maps I ensure the comparison rules match the intended equality semantics.

## Quick Revision

- Iterator.remove after next; use removeIf for bulk filtering.
- ConcurrentHashMap has weakly consistent iterators, CopyOnWriteArrayList has snapshots.
- TreeMap: sorted keys, floor/ceiling and range views.
- compare == 0 determines sorted uniqueness.
- Integer.compare avoids overflow.

[TreeMap API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/TreeMap.html) · [Comparator API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Comparator.html)

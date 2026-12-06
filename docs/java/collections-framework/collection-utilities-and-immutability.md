# Collection Utilities, Views and Immutability

## Collections vs Arrays

Collections provides algorithms and wrappers for collections. Arrays provides algorithms and conversion utilities for arrays.

| API | Purpose / constraint |
|---|---|
| Collections.sort(list) / list.sort(comparator) | Stable list sort; list must permit replacing elements |
| Collections.binarySearch(list, key) | List must already be sorted with same ordering |
| Collections.reverse / shuffle / swap | Modify the supplied list |
| Collections.min / max | Find extremum; empty input throws |
| Collections.frequency | Count equal elements |
| Collections.disjoint | Test whether two collections share an element |
| Arrays.sort(array) | Sort array (primitive and object overloads differ) |
| Arrays.asList(array) | Fixed-size view backed by array |
| List.copyOf / Set.copyOf / Map.copyOf | Unmodifiable shallow copy or reuse of suitable unmodifiable input |
| Collections.unmodifiableList | Read-only backed view |
| Collections.synchronizedList | Synchronized wrapper |

Binary search returns an index if found; if absent returns -(insertion point)-1. Random-access lists perform logarithmic indexed search. Large non-RandomAccess lists may require linear link traversal.

## Fixed-size vs unmodifiable vs mutable

```java
String[] array = {"A", "B"};
List<String> fixed = Arrays.asList(array);
fixed.set(0, "X"); // also changes array[0]
// fixed.add("C"); // UnsupportedOperationException

List<String> mutable = new ArrayList<>(fixed);
List<String> view = Collections.unmodifiableList(mutable);
List<String> snapshot = List.copyOf(mutable);
mutable.add("C");
System.out.println(view);     // [X, B, C]
System.out.println(snapshot); // [X, B]
```

| Construction | add/remove | set | Backing changes visible? | Nulls |
|---|---|---|---|---|
| new ArrayList<>(source) | Yes | Yes | No (structural copy) | Allowed |
| Arrays.asList(array) | No | Yes | Yes | Allowed for object array |
| Collections.unmodifiableList(source) | No | No | Yes | Depends on backing list |
| List.of(...) | No | No | No | Rejected |
| List.copyOf(source) | No | No | No | Rejected |

Unmodifiable means collection operations cannot change its structure through that reference. It does not make referenced objects immutable. Even a snapshot copy is shallow unless object copying is explicitly implemented.

Set.of rejects duplicates, but Set.copyOf deduplicates its input. Map.of and Map.ofEntries reject duplicate keys and nulls. Their iteration order is unspecified. Do not rely on their implementation class or object identity.

### Primitive array trap

```java
int[] data = {1, 2, 3};
List<int[]> one = Arrays.asList(data);
System.out.println(one.size()); // 1
List<Integer> boxed = Arrays.stream(data).boxed().collect(java.util.stream.Collectors.toList());
System.out.println(boxed.size()); // 3
```

Generics cannot use primitive type arguments, so int[] itself becomes the one reference element.

## Backed views

- List.subList(from, to): range of parent, including from and excluding to. Avoid structural changes to parent outside view while it is in use.
- Map.keySet(): backed keys; remove deletes mapping; add unsupported.
- Map.values(): backed values; values can repeat; removing a value removes a matching mapping.
- Map.entrySet(): backed key-value entries; supported setValue updates mapping.
- TreeMap.subMap(): backed key range.

When handing out a result that must not reflect subsequent structural changes, use List.copyOf or an independent mutable copy as appropriate. Choose a defensive copy of mutable contained objects when deep immutability is required.

## Synchronized wrappers

```java
List<String> shared = Collections.synchronizedList(new ArrayList<>());
shared.add("A");
synchronized (shared) {
    for (String value : shared) {
        System.out.println(value);
    }
}
```

The wrapper synchronizes operations; use the wrapper itself as the lock for traversal and compound actions, and do not share an unwrapped mutable backing reference. For independent concurrent map operations, prefer ConcurrentHashMap.

## Specialized collections

| Implementation | Appropriate use |
|---|---|
| EnumSet | Compact set of enum constants; internally bit-vector representation |
| EnumMap | Enum keys; compact array-backed implementation |
| WeakHashMap | Entries with weak keys, subject to GC; values must not retain their keys strongly |
| IdentityHashMap | Identity equality (==), useful for identity-sensitive graph traversal; unusual Map semantics |
| ConcurrentSkipListMap | Concurrent sorted/navigable mappings |

WeakHashMap is not a general-purpose TTL cache; entry retention depends on reachability and GC. IdentityHashMap is not an ordinary equality-based map.

## Interview Answer

Collections is a utility class for sorting, searching and wrappers. Arrays.asList is a fixed-size array-backed list. Unmodifiable wrappers expose a read-only view that still reflects backing mutations, while List.copyOf provides an unmodifiable shallow snapshot. Neither guarantees deep immutability. I use defensive copying when ownership and modification boundaries matter.

[Collections API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Collections.html) · [List API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/List.html)

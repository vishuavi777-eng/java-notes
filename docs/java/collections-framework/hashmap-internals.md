# HashMap Internals

## Definition

HashMap stores mappings between unique keys and values using a hash table. It allows one null key, multiple null values, and provides no iteration-order or thread-safety guarantee. It is a common choice for lookups, frequency counting and grouping.

## Internal structure (OpenJDK 17)

A HashMap has a table of bucket references, size, load factor and threshold. A bucket may be empty, contain a linked chain of nodes, or contain a red-black tree. A normal node stores the spread hash, key, value and next reference.

```text
table (capacity 16)
[0] -> null
[1] -> (hash, key A, value X) -> (hash, key B, value Y)
[2] -> null
 ...
[15] -> (hash, key C, value Z)
```

Capacity is the number of buckets; size is the number of distinct mappings. The default requested capacity is 16 and load factor is 0.75. Allocation is lazy: the default constructor does not immediately allocate 16 buckets.

## How put() works

OpenJDK 17 uses a power-of-two table capacity. For a non-null key, it spreads the hash:

```java
int h = key.hashCode();
int hash = h ^ (h >>> 16);
int index = (capacity - 1) & hash;
```

The unsigned shift mixes high bits into low bits. A power-of-two capacity makes the mask an efficient index calculation. Null is assigned hash 0 and maps to bucket 0 (other keys can also land there).

1. Allocate the table if it is not allocated.
2. Compute the spread hash and bucket index.
3. If the bucket is empty, insert a node.
4. Otherwise, inspect its existing nodes. Compare stored hash first, then key identity or equals. If the key matches, replace the value and return the old value; size does not increase.
5. If no key matches, insert a new node (or use the tree-bin algorithm).
6. Increment size for a new mapping and resize if size exceeds the threshold. Collision-triggered resizing is also possible.

Example: with table capacity 16, spread hashes 1 and 17 both map to bucket 1; they do not necessarily represent equal keys.

## How get() works

1. Spread the supplied key's hash and calculate the bucket index.
2. Check the first node; if hash and identity/equality match, return its value.
3. Otherwise search the chain or use the tree-bin lookup.
4. Return null if no matching key exists.

get returns null both for a missing key and a key mapped to null. Use containsKey to distinguish these cases.

```java
Map<String, Integer> map = new HashMap<>();
map.put("A", 1);
Integer old = map.put("A", 2);
map.put("B", null);
System.out.println(old);                  // 1
System.out.println(map.size());           // 2
System.out.println(map.get("A"));         // 2
System.out.println(map.containsKey("B")); // true
```

## Load factor, threshold and resizing

Threshold controls ordinary size-based resizing. After the default table is allocated, threshold is floor(16 × 0.75) = 12. The 13th distinct mapping normally triggers growth to capacity 32, with threshold 24, assuming no earlier collision-driven resize. Updating an existing mapping does not trigger ordinary size growth.

On a typical doubling from old capacity 16 to new capacity 32:

- If (storedHash & 16) == 0, a node remains at its old index.
- Otherwise it moves to oldIndex + 16.

Example: spread hash 1 stays at index 1; spread hash 17 moves from index 1 to 17. HashMap reuses stored hashes; it does not call every key's hashCode again during this split. It relinks bucket nodes and allocates a new table; resizing itself is O(n) relative to mappings plus traversal of the old capacity.

![HashMap bucket split when table capacity doubles from 16 to 32](../../assets/diagrams/java-hashmap-resize.svg)

For about 1,000 mappings with normal load factor, request at least ceil(1000 / 0.75) = 1334 buckets; OpenJDK rounds to a power of two (2048). This avoids ordinary load-factor resizing but not every possible collision-driven behavior. Do not over-size blindly: iteration cost is proportional to capacity plus size.

## Collision handling and treeification

Java 8 introduced tree bins to reduce the cost of long collision chains. OpenJDK 17 constants:

| Constant | Value | Purpose |
|---|---:|---|
| TREEIFY_THRESHOLD | 8 | Threshold for requesting conversion on insertion into a long list bin |
| MIN_TREEIFY_CAPACITY | 64 | Below this table capacity, resize instead |
| UNTREEIFY_THRESHOLD | 6 | Used when splitting tree bins during resize |

The ordinary putVal path requests treeification when inserting into a bin that already has at least eight nodes (typically the ninth distinct colliding mapping). Different insertion APIs and removal paths can have different trigger details. Do not memorize “exactly eight means tree” as an API guarantee. A tree may also revert to a list during removal according to structural checks.

A red-black tree keeps its height logarithmic. With distinguishable hashes or appropriately comparable colliding keys, tree lookup can be O(log k), where k is bin size. When keys share a hash and cannot be ordered usefully, equality searches may still visit multiple branches. Therefore Java 8+ HashMap is **not unconditionally O(log n) in the worst case**.

| Operation | Cost |
|---|---|
| get / containsKey | Expected O(1), potentially O(n) with pathological keys |
| put / remove | Expected O(1); individual resize can be expensive |
| containsValue | O(capacity + size) worst case |
| Iteration | O(capacity + size) |

These costs assume ordinary constant-time key hashing and equality. Custom expensive hashCode or equals changes the real cost.

## Core Example — frequency counting

```java
Map<String, Integer> counts = new HashMap<>();
for (String status : List.of("OPEN", "DONE", "OPEN")) {
    counts.merge(status, 1, Integer::sum);
}
System.out.println(counts.get("OPEN")); // 2
```

| Method | Meaning |
|---|---|
| put | Always associate key with supplied value |
| putIfAbsent | Insert if absent or currently null |
| getOrDefault | Return default only for absent mapping |
| computeIfAbsent | Compute for absent/null mapping; null result does not insert |
| computeIfPresent | Compute only when present with non-null value |
| compute | Recompute from key and current value (possibly null) |
| merge | Insert non-null value when absent/null; otherwise combine; null result removes |
| replace | Change existing mapping; overload allows expected value check |

HashMap methods are not concurrency control. Concurrent updates need a safe design (see [Concurrent collections](concurrent-collections.md)). Do not structurally modify a map inside its compute callback.

## LinkedHashMap, Hashtable and TreeMap

| Implementation | Order | Null keys / values | Concurrency |
|---|---|---|---|
| HashMap | Unspecified | One / yes | Not synchronized |
| LinkedHashMap | Insertion or access order | One / yes | Not synchronized |
| TreeMap | Sorted keys | Comparator-dependent / yes | Not synchronized |
| Hashtable | Unspecified | No / no | Synchronized methods |
| ConcurrentHashMap | Unspecified | No / no | Concurrent-safe methods |

LinkedHashMap adds a doubly linked list connecting entries in encounter order. Access-order mode moves accessed entries toward the end; it is useful for LRU. An access-order get may structurally modify the iteration order.

### Practical example — bounded LRU cache

```java
Map<Integer, String> cache = new LinkedHashMap<Integer, String>(16, 0.75f, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<Integer, String> eldest) {
        return size() > 2;
    }
};
cache.put(1, "A");
cache.put(2, "B");
cache.get(1);
cache.put(3, "C");
System.out.println(cache.keySet()); // [1, 3]
```

Key 2 was least recently accessed and is evicted. This is a small in-memory cache, not a production distributed cache. It has no TTL, metrics, maximum bytes or built-in thread safety.

Hashtable is a legacy synchronized hash table. Its null policy differs from HashMap. ConcurrentHashMap rejects null to keep absence unambiguous with concurrent changes. It uses a different concurrency design, not one lock for the whole map.

## Common Traps

- Different keys can have the same hash or bucket index.
- Equality-relevant mutable key fields can break lookups after insertion.
- The null key shares bucket 0 with possible non-null keys.
- Returning null from get is ambiguous in HashMap.
- The threshold applies to mappings, not number of occupied buckets.
- Iteration order should never be relied upon in HashMap.

## Interview Answer

HashMap uses a power-of-two array of buckets. It spreads a key's hash, masks it to find a bucket, checks stored hash and equality, and inserts or replaces a mapping. It typically resizes when size exceeds capacity times load factor. Java 8 introduced red-black tree bins for heavy collisions, improving many collision cases. Expected lookup is O(1) with good hashing, but worst-case logarithmic time is not unconditional. HashMap permits nulls and is not thread-safe.

## Quick Revision

- Default capacity 16, load factor 0.75, first allocation lazy.
- Index = (capacity - 1) & spreadHash.
- Default size threshold 12; 13th new mapping normally resizes.
- Tree thresholds: 8, 64, 6; not a public contract.
- LinkedHashMap supports access order for LRU.
- ConcurrentHashMap rejects null and supports atomic per-key operations.

[Java 17 HashMap API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html) · [OpenJDK 17 HashMap source](https://github.com/openjdk/jdk17u/blob/master/src/java.base/share/classes/java/util/HashMap.java) · [LinkedHashMap API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/LinkedHashMap.html)

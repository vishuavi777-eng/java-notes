# HashSet Internals

## Definition

HashSet is a Set implementation that stores unique elements using hashing. It allows one null element, has no guaranteed iteration order and is not synchronized.

## Internal working

OpenJDK 17 implements HashSet using a HashMap. The set element becomes the map key and every entry shares a private dummy value (PRESENT).

Conceptually:

```java
// Simplified implementation model
Map<String, Object> map = new HashMap<>();
Object present = new Object();
map.put("READ", present);
map.put("WRITE", present);
```

add(element) delegates to map.put(element, PRESENT) and returns true only when a new key is added. contains delegates to containsKey; remove removes the mapping. A null element is stored as the null key.

When adding a non-null element, HashMap computes its hash, chooses a bucket, checks candidate keys with matching stored hash and then compares identity or equals. An equal existing element is not replaced with the newly supplied reference. If distinct elements collide they can coexist.

## equals() and hashCode() contract

- If a.equals(b) is true, their hash codes must be equal.
- Equal hashes do not imply equal objects.
- equals must be reflexive, symmetric, transitive, consistent and false for null.
- hashCode must remain consistent while equality-relevant information is unchanged.
- Override both methods together when defining value equality.

Example: two EmployeeId objects representing the same employee should be equal, even if they are different instances.

```java
record EmployeeId(long id) {}
Set<EmployeeId> ids = new HashSet<>();
System.out.println(ids.add(new EmployeeId(42))); // true
System.out.println(ids.add(new EmployeeId(42))); // false
System.out.println(ids.size()); // 1
```

Records generate equals and hashCode from components; design components to remain stable if used as keys.

## Collisions vs duplicates

| hashCode match | equals match | Result |
|---|---|---|
| Yes | Yes | Same logical element; add returns false |
| Yes | No | Collision; both distinct elements can remain |
| No | No | Distinct elements |
| No | Yes | Contract violation; set may retain logically equal elements |

A bucket index collision is not necessarily the same as a matching stored hash. If equal objects return different hash codes, HashMap may skip equals even when they happen to land in the same bucket. The collection's uniqueness guarantee relies on a valid equality contract.

## Mutable key problem

If a field used in equals/hashCode changes after insertion, the stored node retains its original hash. A later contains or remove may search using the changed hash and miss that node. Iteration may still show the object. Prefer immutable identity fields; remove before changing a key and reinsert only when necessary.

### Worked example — mutable key

```java
class Key {
    int id;
    Key(int id) { this.id = id; }
    @Override
    public int hashCode() { return id; }
    @Override
    public boolean equals(Object other) {
        return other instanceof Key k && id == k.id;
    }
}
Key key = new Key(1);
Set<Key> keys = new HashSet<>();
keys.add(key);
key.id = 2;
System.out.println(keys.contains(key)); // false in OpenJDK 17 here
System.out.println(keys.size());        // 1
```

This is intentionally broken usage. The entry remains in its original hash bucket; hash-based lookup cannot reliably recover it after the mutation. Use immutable identity, as in the EmployeeId record above.

## HashSet vs LinkedHashSet vs TreeSet

| Property | HashSet | LinkedHashSet | TreeSet |
|---|---|---|---|
| Order | Unspecified | Insertion order | Natural/comparator order |
| Backing structure | HashMap | LinkedHashMap | NavigableMap (normally TreeMap) |
| add / contains / remove | Expected O(1) | Expected O(1) | O(log n) |
| Uniqueness | hash + equality | hash + equality | Compare result zero |
| Null | One | One | Natural order rejects; comparator may permit |

LinkedHashSet maintains a linked encounter-order chain, so iteration follows insertion order. Re-adding an existing element does not move it in Java 17. HashSet iteration cost depends on size plus backing capacity, while LinkedHashSet iteration is proportional to size.

TreeSet is useful for range queries and nearest values, not just duplicate removal. See [sorted collections](fail-fast-treemap-comparable-comparator.md).

## Core Example — ordered deduplication

```java
List<String> roles = List.of("ADMIN", "USER", "ADMIN");
Set<String> unique = new LinkedHashSet<>(roles);
System.out.println(unique); // [ADMIN, USER]
```

Set operations: addAll for union, retainAll for intersection, removeAll for difference. They modify the receiver; make a copy if preserving the original.

## Common Traps

- Equal hash codes alone do not identify duplicates.
- Default Object equality compares identity; two separately constructed objects need not be equal.
- TreeSet may treat comparator-equal objects as duplicates even if equals returns false.
- HashSet is not guaranteed to return elements in insertion or sorted order.
- Set.of rejects null and duplicates; HashSet's add simply returns false for a duplicate.

## Interview Answer

HashSet is backed by HashMap, with each element used as a key and a shared dummy value. It checks hashing and equality to prevent duplicates. Standard operations are expected O(1) with good hash distribution. For stable insertion order I use LinkedHashSet, and for sorted elements and range queries I use TreeSet.

## Quick Revision

- HashSet stores unique elements through HashMap keys.
- One null; no guaranteed order.
- Hash collisions are not duplicate equality.
- Never mutate equality-relevant fields while an object is in a hash collection.

[Java 17 HashSet API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashSet.html) · [Object contract](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html)

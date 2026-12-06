# equals, hashCode and Identity

## Identity vs logical equality

== on object references checks whether both refer to the same object (or both are null). Object.equals defaults to identity; override it for value semantics.

```java
import java.util.Objects;
record CustomerId(String value) {}
class Example {
    public static void main(String[] args) {
        CustomerId a = new CustomerId("C1");
        CustomerId b = new CustomerId("C1");
        System.out.println(a == b);
        System.out.println(a.equals(b));
        System.out.println(a.hashCode() == b.hashCode());
        System.out.println(Objects.equals(null, null));
    }
}
```

Output: false, true, true, true (one per line). Records generate component-based equality and hash codes, but do not deep-compare array contents automatically.

## Equality contract

| Rule | Meaning |
|---|---|
| Reflexive | x.equals(x) is true |
| Symmetric | x.equals(y) equals y.equals(x) |
| Transitive | x equals y and y equals z implies x equals z |
| Consistent | Repeated calls agree while relevant state is unchanged |
| Non-null | x.equals(null) is false |

Equal objects must have equal hash codes. Unequal objects can share a hash code. A hash code need not be unique or stable across executions.

## Implementing equality correctly

```java
import java.util.Objects;
final class ProductKey {
    private final String sku;
    ProductKey(String sku) { this.sku = Objects.requireNonNull(sku); }
    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ProductKey key)) return false;
        return sku.equals(key.sku);
    }
    @Override public int hashCode() { return sku.hashCode(); }
}
```

A final value class avoids subclass symmetry issues. For extensible classes, choose an equality strategy deliberately; getClass checks exact runtime class, instanceof can include subclasses and can break symmetry if they add equality-relevant state.

## HashMap key trap

```java
import java.util.*;
class Example {
    public static void main(String[] args) {
        List<Integer> key = new ArrayList<>(List.of(1));
        Map<List<Integer>, String> map = new HashMap<>();
        map.put(key, "value");
        key.add(2);
        System.out.println(map.get(key));
        System.out.println(map.size());
    }
}
```

Typical OpenJDK output: null, then 1. The key's hash changed after insertion; the Map contract does not define behavior when key changes affect equality. Use immutable keys.

## Interview follow-ups

- Overloading equals(MyClass) is not overriding equals(Object); use @Override.
- Arrays use identity equality by default; Arrays.equals and Arrays.deepEquals compare contents.
- BigDecimal.equals considers scale; compareTo compares numeric value. A sorted set can therefore treat 1.0 and 1.00 as duplicates even when equals is false.
- System.identityHashCode returns the identity-style hash even if hashCode is overridden; collisions remain possible.

See [HashMap internals](../collections-framework/hashmap-internals.md) and [Object methods](object-methods-tostring-getclass-clone.md).

## References

[Object contract](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html) · [Map contract](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Map.html)

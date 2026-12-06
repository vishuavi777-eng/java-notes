# Arrays, Wrapper Classes and Boxing

## Arrays

Arrays have fixed length and zero-based indexes. Primitive arrays store primitive values; reference arrays store references (initially null). Multidimensional Java arrays are arrays of arrays, so rows may have different lengths.

```java
import java.util.Arrays;
class Example {
    public static void main(String[] args) {
        int[] values = {3, 1, 2};
        int[] copy = values.clone();
        Arrays.sort(copy);
        System.out.println(Arrays.toString(values));
        System.out.println(Arrays.toString(copy));
    }
}
```

Output: [3, 1, 2] then [1, 2, 3]. Use Arrays.copyOf for resizing via a new array, System.arraycopy for copying ranges, Arrays.equals for content equality and Arrays.deepEquals for nested reference arrays. Arrays.binarySearch requires compatible sorted input.

## Covariance and runtime checks

```java
class Example {
    public static void main(String[] args) {
        Number[] numbers = new Integer[2];
        try { numbers[0] = 1.5; }
        catch (ArrayStoreException e) { System.out.println("Wrong type"); }
    }
}
```

Output: Wrong type. Arrays are covariant and retain runtime component type. Generic List<Integer> is not a subtype of List<Number>; generics catch many such errors at compile time.

## Wrapper classes

| Primitive | Wrapper |
|---|---|
| byte / short / int / long | Byte / Short / Integer / Long |
| float / double | Float / Double |
| char | Character |
| boolean | Boolean |

Wrappers are immutable reference objects, useful for generics and nullable values. Autoboxing converts a primitive to its wrapper; unboxing does the reverse. Unboxing null throws NullPointerException.

```java
class Example {
    public static void main(String[] args) {
        Integer a = 127, b = 127;
        Integer c = 128, d = 128;
        System.out.println(a == b);
        System.out.println(c.equals(d));
        System.out.println(Integer.parseInt("123") + 1);
    }
}
```

Output: true, true, 124. The language guarantees identity for boxing certain constant values (including int -128 to 127); outside the guaranteed set, identity is implementation-dependent. Use equals rather than reference == to compare wrappers, and Objects.equals for null-safe comparisons. parseInt returns int; valueOf returns Integer.

## Interview traps

- int[] passed to Arrays.asList forms a one-element list containing the array, not a list of boxed integers.
- Arrays.asList on a reference array is a fixed-size backed list; set is supported, add/remove are not.
- Wrapper equality is type-sensitive: Integer.valueOf(1).equals(Long.valueOf(1)) is false.
- Use primitives in hot numeric loops where possible, and watch for null unboxing.
- A final array reference cannot be reassigned but elements may change.

See [generics](collections-framework/generics.md) and [type conversion](02-type-conversion-and-casting.md).

## References

[JLS arrays](https://docs.oracle.com/javase/specs/jls/se17/html/jls-10.html) · [JLS boxing](https://docs.oracle.com/javase/specs/jls/se17/html/jls-5.html#jls-5.1.7) · [Arrays API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html)

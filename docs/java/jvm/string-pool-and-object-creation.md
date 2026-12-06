# String Pool and Object Creation

## String pool

String literals and string-valued compile-time constant expressions are interned. The pool provides canonical references for equal strings. HotSpot Java 17 stores String objects on the heap. Interning is not the same as class-file constant pools.

```java
class Example {
    public static void main(String[] args) {
        String a = "java";
        String b = new String("java");
        String c = "ja" + "va";
        String prefix = "ja";
        String d = prefix + "va";
        System.out.println(a == b);
        System.out.println(a == c);
        System.out.println(a == d);
        System.out.println(a == d.intern());
        System.out.println(a.equals(b));
    }
}
```

Output: false, true, false, true, true (one per line).

new String("java") explicitly creates a distinct String object and uses the literal as input; do not always claim exactly two fresh objects. The literal might already be interned, the backing storage may be shared, and the JVM may optimize allocation while preserving semantics.

## Object creation sequence

1. Resolve and initialize the class if needed.
2. Allocate storage and default instance fields.
3. Invoke the constructor chain; instance initializers execute according to class hierarchy.
4. Return the initialized reference when the constructor completes normally.

HotSpot often allocates small objects into a thread-local allocation buffer (TLAB), using a fast pointer bump. Large or unusual allocations may follow different paths. Allocation does not necessarily trigger GC.

## Object layout

A typical HotSpot object includes a header, fields and possible alignment padding; arrays also contain length information. Sizes vary by VM options, architecture, compressed references and object alignment. Avoid memorizing a universal object header size.

## Interview questions

- Does intern mutate the String? No, it returns the canonical String reference.
- Does new always mean a physically allocated heap object? The abstract semantics create an object; optimizations may eliminate the allocation if behavior is preserved.
- Can String pool share an object with a normal reference? Yes: canonical Strings are ordinary objects too.

See [String, Builder and Buffer](../13-string-stringbuilder-stringbuffer.md) and [escape analysis](escape-analysis.md).

## References

[JLS string literals](https://docs.oracle.com/javase/specs/jls/se17/html/jls-3.html#jls-3.10.5) · [String API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/String.html) · [JLS object creation](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html#jls-12.5)

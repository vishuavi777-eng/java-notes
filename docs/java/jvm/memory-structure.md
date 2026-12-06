# JVM Memory Structure

## Runtime data areas

| Area | Scope | Contents / role |
|---|---|---|
| Heap | Shared | Objects and arrays in the JVM abstract model |
| Method area | Shared | Per-class structures, method code and runtime constant pools |
| JVM stack | Per thread | Frames, local variables, operand stack and return/linking information |
| PC register | Per thread | Current JVM instruction address; undefined during native methods |
| Native method stack | Typically per thread | Native method execution, if the implementation uses one |

![JVM runtime areas](../../assets/diagrams/jvm-runtime-areas.svg)

HotSpot Java 17 stores much class metadata in native Metaspace, not the old PermGen (removed in Java 8); the method area is a specification concept, not a physical synonym for Metaspace. Code cache, direct buffers, thread stacks, native libraries and GC structures also consume process memory.

## Stack frame vs heap object

```java
class Example {
    static int length(String value) { return value.length(); }
    public static void main(String[] args) {
        String s = new String("abc");
        System.out.println(length(s));
    }
}
```

Output: 3. Conceptually main has a local reference s; length receives a copy in another frame. Both refer to the same String object. Method return pops the frame. Actual optimized machine code may inline methods or eliminate allocations, so do not infer exact physical placement from source.

## Typical failures

| Failure | Common cause |
|---|---|
| StackOverflowError | Deep recursion / exhausted thread stack |
| OutOfMemoryError: Java heap space | Live objects or allocation demands exceed available heap |
| OutOfMemoryError: Metaspace | Class metadata pressure, possibly class loader retention |
| OutOfMemoryError: unable to create native thread | Native memory or OS thread limits |
| Direct buffer memory failure | Direct-buffer allocations exceed configured/native limits |

Heap size flags -Xms and -Xmx are not total process RSS limits. -Xss affects thread stack size. Do not tune without observing actual workloads.

## Interview traps

- A reference can live in a local variable, object field, static field or optimized register.
- Static fields are associated with a class; do not claim all referenced objects are stored in Metaspace.
- The runtime constant pool is per class/interface; the interned String objects are a different concept.
- GC mainly manages heap reachability, and class unloading can reclaim associated metadata.

See [diagnostics](memory-leaks-and-diagnostics.md).

## References

[JVMS runtime data areas](https://docs.oracle.com/javase/specs/jvms/se17/html/jvms-2.html#jvms-2.5) · [Java launcher flags](https://docs.oracle.com/en/java/javase/17/docs/specs/man/java.html)

# Escape Analysis

## What does escaping mean?

An object escapes a scope if references can flow beyond it, for example when stored in an externally reachable field or returned to the caller. Analysis is performed on optimized code and can depend on inlining, not merely syntax.

```java
class Point {
    final int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }
}
class Example {
    static int sum(int x, int y) {
        Point p = new Point(x, y);
        return p.x + p.y;
    }
    static Point create(int x, int y) { return new Point(x, y); }
    public static void main(String[] args) {
        System.out.println(sum(3, 4));
        System.out.println(create(2, 5).x);
    }
}
```

Output: 7 then 2. The first Point is a candidate for allocation elimination. A returned reference may escape the method, but inlining into the caller can make the overall allocation removable too.

## What optimizations can follow?

| Optimization | Meaning |
|---|---|
| Scalar replacement | Replace object fields with scalar values; avoid the physical allocation |
| Lock elimination | Remove locks whose effects cannot be observed by other threads |
| Allocation elimination | Avoid creating an object when its observable behavior can be preserved |

Do not claim HotSpot moves every nonescaping object to the stack. Optimized fields might occupy registers or stack slots; a whole object may not exist physically. These are opportunities, not guarantees or Java language contracts.

## Practical takeaways

Do not write obscure code to force optimization. Use clear, bounded lifetimes, avoid unnecessary shared state, and measure with JMH or profiling. The optimizer can deoptimize and materialize objects as needed to preserve observable behavior.

## Interview questions

- Does escape analysis run in javac? HotSpot's relevant optimizations happen during runtime compilation.
- Can a local reference refer to an escaping object? Yes, if that object is also published or returned.
- Does every local object avoid GC? No. Only successfully eliminated allocations avoid actual heap pressure.
- Does scalar replacement change Java semantics? No; the optimization must preserve behavior.

See [JIT compilation](execution-engine-and-jit.md) and [JVM memory](memory-structure.md).

## References

[HotSpot performance enhancements](https://docs.oracle.com/en/java/javase/17/vm/java-hotspot-virtual-machine-performance-enhancements.html)

# Execution Engine and JIT Compilation

## Bytecode execution

The JVM specification defines instructions and observable semantics. HotSpot typically interprets bytecode and/or compiles it to native code. An interpreter can start quickly; compilation takes CPU time but may improve steady-state throughput.

```java
class Example {
    static int add(int a, int b) { return a + b; }
    public static void main(String[] args) {
        System.out.println(add(10, 20));
    }
}
```

Output: 30. Use javap -c Example to inspect bytecode such as iload, iadd, ireturn. JIT machine code is a different representation.

## Tiered compilation (HotSpot)

C1 enables fast compilation and profiling; C2 performs more expensive optimization using observed behavior. Tiered compilation can select multiple levels and recompile based on hotness/profile information. Not every method is compiled; thresholds and choices vary. On-stack replacement can compile a long-running loop while it is executing.

## Optimizations

- Method inlining removes call overhead and exposes additional opportunities.
- Dead-code elimination removes work without observable effect.
- Escape analysis can enable scalar replacement and lock elimination.
- Speculative optimizations rely on runtime assumptions; deoptimization returns to a less-optimized execution path when assumptions fail.

## Benchmark traps

A one-shot nanoTime measurement may include startup, compilation, allocation and GC. An unused result may be eliminated. Use JMH with warmup, measurement iterations, forks and appropriate result consumption. Benchmark realistic inputs and report JVM versions/configuration.

## Useful inspection

```text
java -XX:+PrintCompilation Example
java -Xint Example
```

These are HotSpot flags, for experimentation rather than default production recommendations. -Xint disables native compilation of Java bytecode. Native methods still exist.

## Interview questions

- Is JIT part of javac? No; javac emits bytecode, JIT operates at runtime.
- Why may code become faster after warmup? Profiling, optimization and compilation, alongside caches and workload effects.
- What is deoptimization? Reverting optimized execution when assumptions no longer hold.

See [escape analysis](escape-analysis.md).

## References

[Java launcher options](https://docs.oracle.com/en/java/javase/17/docs/specs/man/java.html) · [OpenJDK JMH](https://openjdk.org/projects/code-tools/jmh/)

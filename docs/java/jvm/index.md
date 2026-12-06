# JVM Internals

## JDK, JRE and JVM

| Component | Responsibility |
|---|---|
| JDK | Compile, run, diagnose and package applications (javac, java, jcmd, jar) |
| JRE | Runtime environment: JVM and libraries; a concept, not necessarily a separate install in modern JDK distributions |
| JVM | Loads and executes class-file bytecode according to the JVM specification |

Java source is compiled into class files. A JVM implementation for the operating system and architecture executes them; native dependencies and platform-specific APIs can limit portability.

```text
javac Example.java
java Example
javap -c Example
```

```java
class Example {
    public static void main(String[] args) {
        System.out.println(2 + 3);
    }
}
```

Output: 5. javap shows bytecode, not machine instructions.

## Execution lifecycle

1. Load class definitions and create runtime representations.
2. Link: verify, prepare and optionally resolve symbolic references (resolution may be lazy).
3. Initialize classes when required.
4. Execute bytecode in frames; HotSpot may interpret and JIT-compile hot code.
5. Reclaim unreachable managed objects through garbage collection.

The JVMS specifies abstract runtime behavior; HotSpot implementation details are version- and collector-dependent.

## Study sequence

- [Memory structure](memory-structure.md)
- [String pool and object creation](string-pool-and-object-creation.md)
- [Class loaders and lifecycle](classloader-and-class-lifecycle.md)
- [Garbage collection](garbage-collection.md)
- [Execution engine and JIT](execution-engine-and-jit.md)
- [Escape analysis](escape-analysis.md)
- [Memory leaks and diagnostics](memory-leaks-and-diagnostics.md)

## Interview answer

Java is not purely interpreted: HotSpot usually begins interpreting or compiling with tiered compilation, then optimizes hot methods. GC manages heap object lifetime but cannot guarantee that unreachable objects are collected immediately or that external resources are released.

## References

[JVMS introduction](https://docs.oracle.com/javase/specs/jvms/se17/html/jvms-1.html) · [JVMS structure](https://docs.oracle.com/javase/specs/jvms/se17/html/jvms-2.html)

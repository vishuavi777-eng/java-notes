# Class Loader and Class Lifecycle

## Class loaders

| Loader | Typical HotSpot/JDK 17 role |
|---|---|
| Bootstrap | Core platform classes; often represented by null in getClassLoader |
| Platform | Platform classes not defined by bootstrap (replaces extension loader terminology from Java 8) |
| Application/system | Application class path and modules |

Ordinary ClassLoader.loadClass checks loaded classes, delegates to its parent, then tries its own lookup. Custom loaders can use different delegation strategies. Class identity includes binary name and defining loader; two loaders may define classes with identical names that are not assignment-compatible.

## Loading, linking and initialization

![Class lifecycle](../../assets/diagrams/jvm-class-lifecycle.svg)

Loading obtains the class definition. Linking includes verification (valid bytecode), preparation (create static fields and assign default values), and resolution (symbolic references to runtime references; may be lazy). Initialization assigns constant variables and executes remaining static field initializers and static blocks according to the specified order, including required superclass and default-method superinterface initialization.

## Initialization triggers

```java
class Target {
    static final int CONSTANT = 10;
    static int value = 20;
    static { System.out.println("initialized"); }
}
class Example {
    public static void main(String[] args) {
        System.out.println(Target.CONSTANT);
        System.out.println(Target.class.getSimpleName());
        Target[] array = new Target[1];
        System.out.println(Target.value);
    }
}
```

Output:

```text
10
Target
initialized
20
```

Reading a compile-time constant, a class literal or creating an array of that reference type does not by itself initialize Target. Active uses include new Target(), invoking declared static methods, reading/writing nonconstant declared static fields and certain reflection. Access through a subclass initializes the class declaring the field, not necessarily the subclass.

## Class.forName vs loadClass

Class.forName(name) initializes by default; Class.forName(name, false, loader) can load without initialization. Ordinary loadClass(name) generally loads without initialization.

ClassNotFoundException is a checked exception commonly from explicit class lookup. NoClassDefFoundError is a linkage Error when a required definition is unavailable or initialization previously failed. ExceptionInInitializerError wraps non-Error exceptions escaping class initialization.

## Interview questions

- Can the same class name be loaded twice? Yes, by distinct defining loaders.
- When are classes unloaded? A defining loader must be reclaimable for its classes to be eligible; actual unloading depends on JVM/GC behavior.
- Why can a redeployed app leak memory? Old loaders may remain reachable via thread locals, threads or static references from longer-lived classes.

See [initialization traps](../oop/initialization-and-constructor-traps.md).

## References

[JVMS loading and linking](https://docs.oracle.com/javase/specs/jvms/se17/html/jvms-5.html) · [JLS initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html#jls-12.4) · [ClassLoader API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ClassLoader.html)

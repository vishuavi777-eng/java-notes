# Singleton Pattern

## Definition

Singleton is a creational design pattern that controls object creation so there is one shared instance of a class within a defined scope and provides a known access point to that instance.

In a conventional Java implementation, the scope is one defining class loader: each separately defined copy of the class has its own static fields. It is not a guarantee of one instance across all JVMs, containers or microservice replicas.

The basic idea is to prevent callers from constructing independent objects and let the class control the creation and retrieval of its shared object.

## Why It Matters

### 1. Why do we need Singleton?

Imagine an application that reads its environment configuration. Several modules need the same API base URL, application mode and feature settings. Creating independent configuration managers unnecessarily may duplicate initialization or produce inconsistent settings.

Other possible use cases include:

- A shared immutable application configuration.
- A logging or notification manager (not necessarily one logger or sender for every purpose).
- A cache manager that owns one deliberately shared cache.
- A feature flag or environment settings manager.
- A manager for a shared database connection pool, rather than one database connection for all requests.

These are candidates, not rules. If there are different tenants, data sources or configurations, multiple instances may be the correct design. In Spring, the container can manage the shared instance without requiring a static global getter.

### 2. Real-life analogy

Consider a printer spooler in an office. Several employees send print jobs to the same spooler instead of each employee independently controlling the shared printer.

Similarly, several parts of a Java application can use one controlled manager object. The manager can still process many requests. One instance does not mean it can handle only one request at a time.

The analogy describes sharing and coordination. The Singleton pattern itself does not provide a queue, scheduling, coordination across machines or thread safety for the operations.

## Core Example

### 3. Basic lazy Singleton

Save this example as SingletonDemo.java.

~~~java
final class AppConfig {

    private static AppConfig instance;

    private AppConfig() {
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }
}

public class SingletonDemo {
    public static void main(String[] args) {
        AppConfig c1 = AppConfig.getInstance();
        AppConfig c2 = AppConfig.getInstance();

        System.out.println(c1 == c2);
    }
}
~~~

Expected output for this sequential execution:

~~~text
true
~~~

Notice the three important parts.

| Part | Purpose |
| --- | --- |
| private constructor | Prevent normal construction by outside callers. |
| private static instance | Hold a reference shared by calls to the class. |
| public static getInstance() | Provide the controlled access point. |

The class is final so it cannot be subclassed. That alone is not enough to implement Singleton.

The first call enters getInstance(), finds the reference null, constructs an object and assigns the reference. The second call returns the existing reference instead of constructing another object.

The operator == compares object identity in this example. It proves that both variables refer to the same object in this particular sequential execution; it does not prove thread safety.

### 4. Memory and object identity

| Reference | Refers to |
| --- | --- |
| AppConfig.instance | Shared AppConfig object |
| c1 | Same object |
| c2 | Same object |

There are three reference variables but only one object in the normal sequential scenario. The instance is an ordinary heap object; static means the reference belongs to the class rather than to each instance. It does not mean the object is stored outside the heap.

Lazy initialization means the object is constructed only when the relevant access path is first used.

### 5. Why basic lazy Singleton is not thread-safe

The null check and construction are separate operations, not one atomic operation.

Consider this possible execution:

| Step | Thread A | Thread B | Shared instance |
| --- | --- | --- | --- |
| 1 | Reads null | — | null |
| 2 | Paused before constructing | Reads null | null |
| 3 | — | Creates B and returns it | Object B |
| 4 | Creates A and returns it | Already holds B | Object A |

Now two callers can hold different objects, even though the static variable contains only one reference at the end. This violates the Singleton intent.

There is also a memory visibility/publication problem: unsynchronized readers and writers of a shared reference do not establish the required happens-before relationship.

A demonstration may print true many times even if the implementation is broken. Race conditions depend on thread scheduling; absence of a failure in one run is not proof of correctness.

## Deep Dive

### Initialization choices

The following implementations are alternatives. Use each class independently with the same kind of two-call identity check shown above. They are Java 17 examples.

### 6. Eager initialization

~~~java
final class EagerConfig {

    private static final EagerConfig INSTANCE = new EagerConfig();

    private EagerConfig() {
    }

    public static EagerConfig getInstance() {
        return INSTANCE;
    }
}
~~~

The object is created when the class is initialized, not necessarily when the JVM starts or when the class is merely loaded.

The JVM coordinates class initialization so that one thread performs it and other threads requiring its completion wait. Once initialization succeeds, the reference is safely published to callers.

Advantages:

- Simple implementation.
- Thread-safe initialization under ordinary access.
- No explicit synchronization in the getter.

Disadvantages:

- Any operation that triggers initialization of this class also creates the instance, even if the application does not subsequently need it.
- Expensive initialization or a failure in a static initializer can be inconvenient. If class initialization fails, the class may remain erroneous for that class loader.

Use eager initialization when the object is inexpensive and normally needed.

### 7. Synchronized lazy initialization

~~~java
final class SynchronizedConfig {

    private static SynchronizedConfig instance;

    private SynchronizedConfig() {
    }

    public static synchronized SynchronizedConfig getInstance() {
        if (instance == null) {
            instance = new SynchronizedConfig();
        }
        return instance;
    }
}
~~~

A static synchronized method acquires the monitor associated with SynchronizedConfig.class.

Execution:

1. Thread A acquires the monitor.
2. A checks instance, creates the object and assigns it.
3. A exits the synchronized method and releases the monitor.
4. Thread B acquires the same monitor and sees the initialized reference.
5. B returns the existing object.

Lock release and subsequent acquisition of the same monitor establish a happens-before relationship. The lock protects both the check-and-create operation and publication through this method.

Every call uses the monitor, including calls after initialization. This may introduce contention, though the real cost depends on workload and JVM optimizations. Do not claim that it is always slow.

This is a straightforward choice when lazy creation is needed and access frequency is not a concern.

### 8. Double-checked locking (DCL)

Very important for Java interviews because it connects Singleton with multithreading and the Java Memory Model (JMM).

~~~java
final class DoubleCheckedConfig {

    private static volatile DoubleCheckedConfig instance;

    private DoubleCheckedConfig() {
    }

    public static DoubleCheckedConfig getInstance() {

        if (instance == null) {                 // First check
            synchronized (DoubleCheckedConfig.class) {
                if (instance == null) {          // Second check
                    instance = new DoubleCheckedConfig();
                }
            }
        }

        return instance;
    }
}
~~~

Why two checks?

- First check: when the object already exists, return it without acquiring the monitor.
- Second check: a different thread might have created the instance while the current thread was waiting to acquire the monitor.

If we remove the second check, both threads can observe null outside the lock and then each create an object sequentially inside it.

Why is volatile required?

Consider the conceptual actions involved in constructing and publishing an object:

1. Allocate memory.
2. Initialize the object.
3. Publish its reference to other threads.

Without an appropriate synchronization relationship, a reader that skips the lock may observe the reference before all initialization effects are visible to that reader. The often-used explanation of "reference assignment before constructor effects" illustrates this unsafe publication, not a claim that Java source statements literally execute in that order on every JVM.

The Java Memory Model guarantees that a write to a volatile field happens-before a subsequent read of that field. In this implementation, construction actions happen before the volatile assignment. A caller observing that published reference also gets the required visibility of the construction actions.

| Responsibility | Mechanism |
| --- | --- |
| Avoid unnecessary lock after initialization | First null check |
| Serialize competing creation attempts | synchronized block |
| Avoid duplicate creation after waiting | Second null check |
| Safely publish the initialized reference | volatile |

Volatile does not make the entire null-check-and-create sequence atomic. A volatile reference without the lock can still allow two threads to create different objects.

Similarly, the volatile reference does not make all later modifications to the object's fields atomic. Those operations need their own thread-safety design.

The formal rules are in [JLS 17.4.5, Happens-before Order](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.4.5).

### 9. Bill Pugh Singleton — initialization-on-demand holder

~~~java
final class HolderConfig {

    private HolderConfig() {
    }

    private static class Holder {
        private static final HolderConfig INSTANCE = new HolderConfig();
    }

    public static HolderConfig getInstance() {
        return Holder.INSTANCE;
    }
}
~~~

Holder is a static nested class. Initializing the outer class does not itself initialize the nested class.

When getInstance() first reads Holder.INSTANCE, Java initializes Holder; INSTANCE is not a compile-time constant. The JVM coordinates this initialization and safely publishes the created object. Later calls obtain the same reference.

Benefits:

- Lazy initialization.
- Thread-safe construction through class initialization.
- No explicit synchronized or volatile in the getter.
- Less code than double-checked locking.

The pattern does not supply a customizable retry after class initialization fails. It also does not protect mutable methods on HolderConfig.

See [JLS 12.4, Initialization of Classes and Interfaces](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html#jls-12.4).

### 10. Enum Singleton

~~~java
enum EnumConfig {
    INSTANCE;

    public String environment() {
        return "prod";
    }
}

class EnumDemo {
    public static void main(String[] args) {
        EnumConfig first = EnumConfig.INSTANCE;
        EnumConfig second = EnumConfig.INSTANCE;

        System.out.println(first == second);
        System.out.println(first.environment());
    }
}
~~~

Expected output:

~~~text
true
prod
~~~

Java creates enum constants during enum class initialization. With one declared constant there is one normal instance per defining class loader.

An enum is particularly convenient when the design needs one instance with a simple lifecycle:

- Initialization is thread-safe.
- Standard Java serialization restores the same enum constant by name.
- Constructor.newInstance() rejects reflective creation of enum instances.
- Enum cloning is prohibited by the standard Enum implementation.

This is not an absolute protection against arbitrary low-level runtime manipulation or multiple class loaders. An enum containing mutable shared fields still needs synchronization or another concurrency mechanism.

Enum creation occurs during enum class initialization, unlike the separate holder class that delays construction until Holder is initialized.

### 11. Compare all six implementations

| Implementation | Lazy? | Safe normal concurrent creation? | Main trade-off |
| --- | --- | --- | --- |
| Basic lazy | Yes | No | Race and unsafe publication |
| Eager static final | No, within class initialization | Yes | Object created at class initialization |
| Synchronized getter | Yes | Yes | Monitor acquired on every call |
| Double-checked locking | Yes | Yes, with volatile | More complex memory-model reasoning |
| Static holder / Bill Pugh | Yes | Yes | Relies on class initialization semantics |
| Enum | At enum initialization | Yes | Enum lifecycle; no ordinary reflective construction |

For plain Java, start with eager initialization if the instance is inexpensive, static holder if ordinary lazy initialization is needed, or enum if its lifecycle fits. DCL is worth understanding for interviews but is not necessarily the simplest implementation.

In a Spring application, prefer a container-managed component and dependency injection when that meets the requirement.

### 12. Serialization can create another ordinary Singleton

Serialization converts an object's state into a byte representation. Deserialization reconstructs an object from that representation. For an ordinary Serializable class, the usual private constructor is not sufficient protection against constructing another instance during deserialization.

This example uses only local bytes created by the program, not untrusted serialized input.

~~~java
import java.io.*;

final class SerializableConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final SerializableConfig INSTANCE =
        new SerializableConfig();

    private SerializableConfig() {
    }

    public static SerializableConfig getInstance() {
        return INSTANCE;
    }
}

class SerializationDemo {
    public static void main(String[] args) throws Exception {
        SerializableConfig original = SerializableConfig.getInstance();

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(original);
        }

        SerializableConfig restored;
        try (ObjectInputStream input = new ObjectInputStream(
                new ByteArrayInputStream(bytes.toByteArray()))) {
            restored = (SerializableConfig) input.readObject();
        }

        System.out.println(original == restored);
    }
}
~~~

Expected output: false.

To return the canonical instance, add this method inside SerializableConfig:

~~~java
private Object readResolve() {
    return INSTANCE;
}
~~~

With this change, the example is expected to print true because readResolve substitutes the shared instance for the deserialized object returned to the caller. It does not make the creation of a temporary deserialized object impossible or automatically restore its state into the shared instance.

For an enum, the special serialization rules already preserve constant identity. Avoid serializing a manager merely because it is a Singleton; serialize data or configuration values where appropriate. Never deserialize untrusted Java object streams without appropriate protections.

### 13. Reflection can bypass a classic private constructor

The following local example demonstrates the risk when reflective access is permitted.

~~~java
import java.lang.reflect.Constructor;

final class ReflectConfig {
    private static final ReflectConfig INSTANCE = new ReflectConfig();

    private ReflectConfig() {
    }

    public static ReflectConfig getInstance() {
        return INSTANCE;
    }
}

class ReflectionDemo {
    public static void main(String[] args) throws Exception {
        ReflectConfig first = ReflectConfig.getInstance();

        Constructor<ReflectConfig> constructor =
            ReflectConfig.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        ReflectConfig second = constructor.newInstance();

        System.out.println(first == second);
    }
}
~~~

Expected output: false in an ordinary accessible, unnamed-module demo.

In a modular application, access rules may prevent setAccessible(true) from succeeding. Do not interpret private as an absolute security boundary, or assume every private constructor is accessible across modules.

A constructor guard that rejects subsequent calls can help detect some misuse, but its correctness depends on initialization order and concurrency. It is not a universal security solution. For normal reflective construction and Java serialization, a single-constant enum has stronger built-in guarantees.

If a classic singleton implements Cloneable and exposes an accessible clone operation, cloning may also produce another object. Avoid providing such a mechanism on a class whose identity must be controlled. An enum does not permit normal cloning.

### 14. Class loaders, JVMs and microservices

A Java class is identified by its binary name and defining class loader. Separate defining loaders can load separate copies of the same class, each with independently initialized static fields.

A microservice deployment with three JVM processes also has three separate sets of objects. A synchronized method or Singleton reference in the first process does not coordinate the other processes.

| Scope | Meaning |
| --- | --- |
| Java Singleton | Controlled instance per defining class loader in ordinary use |
| Spring singleton | One shared instance per bean definition per IoC container |
| Multiple service replicas | Each process has its own objects and synchronization |
| Distributed uniqueness | Enforce using a suitable shared data or coordination mechanism |

For example, one scheduler object in each Task Service replica does not prevent multiple replicas from executing the same scheduled job. A production solution needs an appropriate coordination or ownership mechanism, such as a database-backed job claim with appropriate transaction and retry semantics.

### 15. Creation safety is different from operation safety

Consider a safely initialized counter:

~~~java
enum TaskCounter {
    INSTANCE;

    private int total;

    public void increment() {
        total++;
    }

    public int getTotal() {
        return total;
    }
}
~~~

The enum instance is initialized safely, but increment() is a read-modify-write operation. Two threads can read the same total and overwrite each other's increment. Unsynchronized reads also have visibility problems.

For an independent counter, use an atomic value:

~~~java
import java.util.concurrent.atomic.AtomicInteger;

enum SafeTaskCounter {
    INSTANCE;

    private final AtomicInteger total = new AtomicInteger();

    public int increment() {
        return total.incrementAndGet();
    }

    public int getTotal() {
        return total.get();
    }
}
~~~

This makes an individual increment atomic. It does not enforce multi-field business invariants or coordinate multiple JVMs. For an assignment involving a task and employee capacity, use a shared transaction or appropriate atomic store operation, not simply an AtomicInteger.

### 16. Practical example — environment configuration manager

A configuration object is a suitable learning example because configuration can be immutable.

~~~java
final class EnvironmentConfig {

    private static final EnvironmentConfig INSTANCE =
        new EnvironmentConfig();

    private final String apiBaseUrl;
    private final boolean prodMode;

    private EnvironmentConfig() {
        this.apiBaseUrl = "https://api.example.com";
        this.prodMode = true;
    }

    public static EnvironmentConfig getInstance() {
        return INSTANCE;
    }

    public String getApiBaseUrl() {
        return apiBaseUrl;
    }

    public boolean isProdMode() {
        return prodMode;
    }
}

class EnvironmentDemo {
    public static void main(String[] args) {
        EnvironmentConfig config = EnvironmentConfig.getInstance();

        System.out.println(config.getApiBaseUrl());
        System.out.println(config.isProdMode());
    }
}
~~~

Expected output:

~~~text
https://api.example.com
true
~~~

The fields are final, and the object has no setters. Once constructed, callers observe the same immutable values. This is an illustration, not a recommendation to hardcode production configuration or secret provider credentials.

Possible applications include API configuration in an Android network layer, environment settings used by an admin dashboard backend, and notification provider configuration. In real Spring Boot applications, prefer externalized configuration and injected configuration properties.

### 17. Practical example — shared notification manager

An automation system may send task notifications through email, WhatsApp or push providers. A shared manager can coordinate notification requests, but it does not need to contain every delivery implementation.

~~~java
final class NotificationManager {

    private static final NotificationManager INSTANCE =
        new NotificationManager();

    private NotificationManager() {
    }

    public static NotificationManager getInstance() {
        return INSTANCE;
    }

    public void send(String message) {
        System.out.println("Sending: " + message);
    }
}

class NotificationDemo {
    public static void main(String[] args) {
        NotificationManager manager = NotificationManager.getInstance();
        manager.send("Task assigned");
    }
}
~~~

Expected output: Sending: Task assigned.

This is a synchronous print-only demonstration. It does not deliver a message, enforce provider rate limits or implement retry. A production manager should collaborate with injected provider adapters and handle failures explicitly. A shared manager does not mean one connection, one provider or one notification worker.

### 18. Singleton-like APIs in Java

| API | Explanation |
| --- | --- |
| Runtime.getRuntime() | Returns the runtime object for the running Java application. |
| Desktop.getDesktop() | Returns a desktop integration object where supported; availability and context matter, so do not claim unconditional JVM-wide identity. |

Runtime.getRuntime() is the clearest interview example of a shared runtime instance. Many APIs cache or reuse objects, but reuse alone does not prove that they implement the strict GoF Singleton pattern.

### 19. Java Singleton versus Spring Singleton

In our Spring Boot Task Service, a shared InMemoryTaskStore bean is registered through an @Bean method in TaskConfiguration. The same store is injected into the assignment service and the reader capability through its interfaces. See the [complete SOLID application](../solid-principles/07-solid-in-spring-boot.md).

Spring manages shared objects with its singleton bean scope, which is the default. Unlike classic Singleton, a Spring component does not need a private constructor or a static getInstance() method.

A simple illustrative Spring Boot 4.1.0 configuration:

~~~java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class NotificationConfiguration {

    @Bean
    NotificationClient notificationClient() {
        return new NotificationClient();
    }
}

class NotificationClient {
    public void send(String message) {
        System.out.println(message);
    }
}
~~~

A Spring-managed service can receive this bean through its constructor instead of calling a static getter. The container reuses the shared singleton bean for injection.

| Aspect | Java Singleton | Spring singleton bean |
| --- | --- | --- |
| Instance management | Class controls construction/access | Container creates and manages bean |
| Scope | Defining class loader | Bean definition within an IoC container |
| Normal access | Static getter or enum | Dependency injection |
| Multiple instances | Restricted by implementation | Possible with multiple bean definitions or contexts |
| Testing | Hidden static dependency can be harder to replace | Constructor-injected collaborator can be replaced |
| Operation thread safety | Must be designed separately | Must be designed separately |

Default singleton beans are normally created eagerly during context initialization, unless laziness or another lifecycle condition changes this. The bean scope does not itself specify that a component is stateless, lazy or thread-safe.

This is especially important for a Spring service called by many HTTP request threads. Do not store request-specific details such as current employeeId in shared instance fields. Use method parameters and local variables for request-specific data.

### 20. Advantages, disadvantages and when to use

| Advantages | Disadvantages |
| --- | --- |
| Controlled shared instance and lifecycle. | Static global access hides dependencies. |
| Reuse expensive initialization or intentionally shared resources. | Global mutable state complicates tests and concurrency. |
| Consistent immutable configuration within the instance's scope. | May not support different environments, tenants or configurations easily. |
| Clear access point for an inherently unique object. | Cleanup, error recovery and initialization ordering can be difficult. |

Use Singleton when one instance is a meaningful constraint, its scope is understood, and its lifecycle and state are well-defined.

Avoid imposing it on ordinary business services, DTOs, entities, request-specific data or database connections. In a dependency-injected application, use a container-managed bean instead of a global static accessor where possible. A pool may be shared while individual connections are borrowed separately.

## Common Traps

- Private constructor alone does not prove Singleton.
- A static reference is not necessarily safely published.
- Basic lazy Singleton is not thread-safe, even if repeated sequential calls return true.
- Volatile alone does not make check-and-create atomic.
- Double-checked locking requires both checks and safe publication.
- Class loading and class initialization are different.
- readResolve substitutes a reference; it is not a universal guarantee against every serialization technique.
- Enum is not a security boundary or a cross-process singleton.
- Spring singleton is per bean definition per container, not per class or per entire JVM.
- Safe construction does not make mutable methods thread-safe.

## Interview Answer

**What is Singleton and when would you use it?**

Singleton is a creational pattern that controls the creation of one shared object within a defined scope. It is useful when an application needs a common configuration or manager. I prefer a Spring-managed singleton bean with constructor injection for business services, or an enum or static holder in plain Java when the class itself must control construction.

**Why is volatile necessary in double-checked locking?**

The synchronized block prevents multiple threads from creating the object at the same time. The volatile reference provides safe publication, so a thread that reads the initialized reference without acquiring the lock sees the construction effects.

**Is a Spring singleton thread-safe?**

Not automatically. The shared bean can be used by many request threads. Stateless services and immutable objects are usually easier to manage; mutable shared state needs its own concurrency control.

**How would you use Singleton in your project?**

A shared environment configuration can supply API settings consistently to multiple application components. In Spring Boot I would normally inject configuration and shared service beans rather than introduce a static Singleton. I would not use it to enforce uniqueness across microservice replicas.

## Quick Revision

- Creational pattern: controlled shared instance.
- Private constructor, static reference and controlled getter, or a single-constant enum.
- Basic lazy creation is unsafe.
- Eager, synchronized, DCL with volatile, static holder and enum are the main alternatives.
- DCL: first check avoids a lock; second prevents duplicate construction; volatile safely publishes.
- Static holder: JVM class initialization provides lazy, safe creation.
- Enum protects normal reflective construction, standard serialization identity and cloning.
- Spring singleton: per bean definition per container.
- Creation safety and operation safety are separate.

**Previous:** [Part 2.1 — Introduction to Design Patterns](index.md).

**Next:** [Part 2.3 — Factory Method and Simple Factory](02-factory-method-pattern.md).

### References

- [Java SE 17 JLS — Class initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html#jls-12.4.2) and [Java Memory Model happens-before](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.4.5).
- [Java SE 17 Constructor API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/reflect/Constructor.html), [serialization architecture](https://docs.oracle.com/en/java/javase/17/docs/specs/serialization/serial-arch.html), and [serialization input/readResolve](https://docs.oracle.com/en/java/javase/17/docs/specs/serialization/input.html).
- [Java Runtime API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Runtime.html), [Enum API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Enum.html), [Desktop API](https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/java/awt/Desktop.html).
- [Spring Framework 7.0 bean scopes](https://docs.spring.io/spring-framework/reference/7.0/core/beans/factory-scopes.html).

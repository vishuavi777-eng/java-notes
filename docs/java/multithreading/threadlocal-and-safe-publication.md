# ThreadLocal, Safe Publication and Immutability

## Thread confinement

State used by only one thread does not need shared-state synchronization. Local variables are confined, but their referenced objects can escape. Immutable objects are safe to share when constructed correctly; a final reference is not enough if reachable state remains mutable.

## ThreadLocal

ThreadLocal associates a value with the accessing thread, not the request. Useful for correlation IDs and thread-confined context, but pooled workers execute many requests over their lifetime.

```java
import java.util.concurrent.*;
class Example {
    private static final ThreadLocal<String> REQUEST = new ThreadLocal<>();
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            pool.submit(() -> {
                REQUEST.set("request-1");
                try { System.out.println(REQUEST.get()); }
                finally { REQUEST.remove(); }
            }).get();
            pool.submit(() -> System.out.println(REQUEST.get())).get();
        } finally { pool.shutdownNow(); }
    }
}
```

Output: request-1 then null. Without remove, the next task on the same worker can see stale request data. OpenJDK stores weak keys and strong values in thread-local maps; a collected key does not guarantee immediate value removal. A long-lived thread may retain values. Always remove in finally after request handling; if nesting contexts, restore the prior value when required.

InheritableThreadLocal copies parent values at thread creation, not at task submission to an existing pool. CompletableFuture and executor boundaries do not automatically propagate arbitrary ThreadLocal values. Prefer explicit immutable context parameters or framework-supported context propagation with cleanup; do not leak security identity across requests.

## Safe publication

Publishing an object means making it reachable by another thread. Construct it fully before sharing (avoid this escaping in constructors). Safe ways include static initialization, volatile reference assignment, matching locks, thread start, and concurrent collection/executor handoff with documented memory guarantees.

```java
class Config {
    final int timeout;
    Config(int timeout) { this.timeout = timeout; }
}
class Example {
    private static volatile Config config = new Config(100);
    public static void main(String[] args) throws InterruptedException {
        config = new Config(200);
        Thread reader = new Thread(() -> System.out.println(config.timeout));
        reader.start(); reader.join();
    }
}
```

Output: 200. Replace the whole immutable object rather than modifying partially shared state. Final fields have special initialization guarantees for correctly constructed objects, not a general guarantee about later mutations.

## Lazy singleton

Prefer class initialization (holder idiom) or enum singleton when appropriate. Double-checked locking works with volatile instance and synchronization around the second check; without volatile, publication is unsafe. A singleton is per class identity/class loader, not necessarily per distributed application.

```java
final class Service {
    private Service() {}
    private static class Holder {
        static final Service INSTANCE = new Service();
    }
    static Service getInstance() { return Holder.INSTANCE; }
}
class Example {
    public static void main(String[] args) {
        System.out.println(Service.getInstance() == Service.getInstance());
    }
}
```

Output: true. The JVM initializes Holder once on first active use. Singleton creation safety does not make mutable methods of the singleton thread-safe.

### Double-checked locking

```java
final class Singleton {
    private static volatile Singleton instance;
    private Singleton() {}
    static Singleton getInstance() {
        Singleton result = instance;
        if (result == null) {
            synchronized (Singleton.class) {
                result = instance;
                if (result == null) {
                    result = new Singleton();
                    instance = result;
                }
            }
        }
        return result;
    }
}
class Example {
    public static void main(String[] args) {
        System.out.println(Singleton.getInstance() == Singleton.getInstance());
    }
}
```

Output: true. First check avoids locking after initialization, second check prevents two creations, and volatile publishes the constructed instance safely. Prefer the simpler holder idiom when possible.

## Interview answer

ThreadLocal isolates state by thread, but pooled threads outlive requests, so I clean it in finally. Safe publication uses happens-before or class initialization. I prefer immutable snapshots and avoid leaking this during construction.

## References

[ThreadLocal](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ThreadLocal.html) · [JLS final fields](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.5) · [JLS class initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html#jls-12.4)

# Liskov Substitution Principle

**Part 1.4 — SOLID Principles**

[Previous: Open/Closed Principle](03-open-closed-principle.md) · [Next: Interface Segregation Principle](05-interface-segregation-principle.md)

## Definition

The Liskov Substitution Principle (LSP) is the third principle of SOLID.

A subtype must be usable wherever its supertype is expected, without breaking the behavior promised by that supertype.

In simple words, if a method works correctly with a parent type, it should continue to work correctly when we provide a valid child object instead.

This principle applies to both class inheritance and interface implementations. Barbara Liskov and Jeannette Wing describe behavioral subtyping in their 1994 paper, [A Behavioral Notion of Subtyping](https://www.cs.cmu.edu/~wing/publications/LiskovWing94.pdf).

### What does substitution mean?

Consider a method that accepts an Animal and calls its makeSound() method.

```java
abstract class Animal {
    abstract void makeSound();
}

class Dog extends Animal {
    @Override
    void makeSound() {
        System.out.println("Dog barks");
    }
}

class Cat extends Animal {
    @Override
    void makeSound() {
        System.out.println("Cat meows");
    }
}

public class AnimalDemo {
    static void playSound(Animal animal) {
        animal.makeSound();
    }

    public static void main(String[] args) {
        playSound(new Dog());
        playSound(new Cat());
    }
}
```

Output:

```text
Dog barks
Cat meows
```

Both Dog and Cat satisfy the expected behavior: each makes its own sound. They do not have to produce identical output.

The playSound() method does not need to know the concrete type. This is a useful combination of polymorphism and LSP.

### Type compatibility vs behavioral compatibility

| Type compatibility | Behavioral compatibility |
| --- | --- |
| Java allows an object to be assigned to the declared parent type. | The object satisfies the parent's documented behavior. |
| Checked mainly by the compiler. | Depends on implementation and the contract. |
| A method override has a legal signature. | Calling the override gives an acceptable result or permitted failure. |

Java may allow a subtype even when its behavior breaks the parent's promise. LSP is about this second level of correctness.

## Why It Matters

Without LSP, a caller may have to know the concrete implementation even though it accepts an abstraction.

This can lead to:

- Type checks and special-case logic in many client classes.
- Unexpected exceptions at runtime.
- Incorrect results even when no exception occurs.
- Difficult reuse, testing and future extension.

A valid substitution lets the caller rely on a contract instead of the concrete implementation.

## Core Example

<a id="counterexample-and-redesign"></a>

### Example 1 — Bird and Penguin

Suppose a developer creates a Bird class with a fly() method because many birds can fly.

Save this example as `BirdBefore.java`.

```java
class Bird {
    void fly() {
        System.out.println("Flying");
    }
}

class Penguin extends Bird {
    @Override
    void fly() {
        throw new UnsupportedOperationException(
                "Penguins cannot fly");
    }
}

public class BirdBefore {
    static void startFlight(Bird bird) {
        bird.fly();
    }

    public static void main(String[] args) {
        startFlight(new Bird());
        startFlight(new Penguin());
    }
}
```

The first call prints Flying. The second call throws UnsupportedOperationException with the message Penguins cannot fly.

Java accepts both objects because Penguin extends Bird. However, the second call cannot complete the operation that the Bird contract promises.

Even if Penguin did not override fly(), it would inherit the flying behavior, which would produce a misleading result in this model instead of an exception.

The problem is the abstraction: it assumes every Bird can fly.

### Correct design — Separate capabilities

Every penguin is a bird, but not every bird is a flying bird. Keep shared bird behavior in Bird, and model flying and swimming as separate capabilities.

Save as `BirdAfter.java` in a separate directory.

```java
abstract class Bird {
    void eat() {
        System.out.println("Eating");
    }
}

interface Flyable {
    void fly();
}

interface Swimmable {
    void swim();
}

class Sparrow extends Bird implements Flyable {
    public void fly() {
        System.out.println("Sparrow flying");
    }
}

class Penguin extends Bird implements Swimmable {
    public void swim() {
        System.out.println("Penguin swimming");
    }
}

public class BirdAfter {
    static void feed(Bird bird) {
        bird.eat();
    }

    static void startFlight(Flyable bird) {
        bird.fly();
    }

    public static void main(String[] args) {
        Sparrow sparrow = new Sparrow();
        Penguin penguin = new Penguin();

        feed(sparrow);
        feed(penguin);
        startFlight(sparrow);
        penguin.swim();
    }
}
```

Output:

```text
Eating
Eating
Sparrow flying
Penguin swimming
```

How the design works:

1. Sparrow and Penguin both extend Bird, so both can be passed to feed().
2. Only types that implement Flyable can be passed to startFlight().
3. Penguin is not forced to implement a flight operation that it cannot support.
4. The compiler rejects startFlight(penguin) because Penguin is not Flyable.

An alternative is a FlyingBird subclass of Bird that contains fly(), with Penguin directly extending Bird. Capability interfaces are useful when different bird types need different combinations of behaviors.

The goal is not to remove all inheritance. The goal is to make the hierarchy accurately represent its behavioral contracts.

## Deep Dive

### Understanding behavioral contracts

A contract describes what the caller must provide and what the implementation guarantees. Java interfaces declare operations, but method names and signatures alone cannot express every business rule.

| Contract term | Simple meaning | Example |
| --- | --- | --- |
| Precondition | What must be true before calling a method | Quantity must be positive |
| Postcondition | What must be true after a successful call | Reservation reduces available quantity by the requested amount |
| Invariant | A rule that must remain true in every valid object state | Available quantity cannot be negative |
| Permitted failure | How the operation may fail | Insufficient quantity is rejected without changing stock |
| History constraint | A rule that must hold across state changes | A completed task cannot silently return to OPEN if the lifecycle forbids it |

For a subtype to be substitutable, it must not require more from callers than the parent contract requires, promise less on successful completion, or break the parent's state guarantees.

### Rule 1 — Do not strengthen preconditions

Suppose a Reservation contract accepts any positive quantity up to the available stock.

If there are 10 items available, requesting 1 item is valid.

A BulkOnlyReservation implementation that accepts only quantities of 5 or more cannot replace a Reservation whose contract allows quantities of 1 to 4.

The caller has provided valid input but the new implementation rejects it for an additional reason. This strengthens the precondition.

If bulk ordering is genuinely a different use case, expose a separate contract that describes its minimum quantity.

A subtype may accept additional inputs beyond the parent contract, as long as it still handles the inputs required by the parent correctly.

### Rule 2 — Do not weaken postconditions

Suppose reserve(3) promises to reduce available stock by exactly 3 after a successful operation.

If an implementation reduces it by only 1 but still reports success, it breaks the guarantee.

Returning merely a success flag is not enough. The promised mutation must also take place.

A subtype may provide additional guarantees, as long as the existing guarantees are preserved.

### Rule 3 — Preserve invariants and history

If available stock must always remain non-negative, every implementation must preserve that rule.

If a Task contract says COMPLETED is a terminal state, adding a method in a subclass that reopens a completed task would break that history constraint, even if the inherited methods themselves were not overridden.

This shows why LSP is not limited to method overriding. Additional methods may also introduce invalid states visible to callers of the parent type.

### Rule 4 — Preserve permitted failure behavior

If an operation promises to support valid input, an implementation should not reject that input with an arbitrary UnsupportedOperationException.

However, exceptions are not automatically violations. A documented exception, such as an insufficient-stock error under its defined conditions, is part of the contract.

A subtype must preserve the expected meaning of both success and failure.

### Example 2 — Rectangle and Square problem

This classic example shows an LSP violation that does not need an exception.

Mathematically, a square is a rectangle. But that does not automatically mean a mutable Square Java class can extend every possible Rectangle software contract.

Suppose Rectangle guarantees that width and height can be changed independently.

Save as `RectangleBefore.java`.

```java
class Rectangle {
    private int width;
    private int height;

    void setWidth(int width) {
        this.width = width;
    }

    void setHeight(int height) {
        this.height = height;
    }

    int getWidth() {
        return width;
    }

    int getHeight() {
        return height;
    }

    int area() {
        return width * height;
    }
}

class Square extends Rectangle {
    @Override
    void setWidth(int width) {
        super.setWidth(width);
        super.setHeight(width);
    }

    @Override
    void setHeight(int height) {
        super.setWidth(height);
        super.setHeight(height);
    }
}

public class RectangleBefore {

    static void resize(Rectangle rectangle) {
        rectangle.setWidth(5);
        rectangle.setHeight(10);

        System.out.println("Width: " + rectangle.getWidth());
        System.out.println("Height: " + rectangle.getHeight());
        System.out.println("Area: " + rectangle.area());
    }

    public static void main(String[] args) {
        resize(new Rectangle());
        resize(new Square());
    }
}
```

Output:

```text
Width: 5
Height: 10
Area: 50
Width: 10
Height: 10
Area: 100
```

The same client code produces an unexpected result when a Square is substituted.

| Operation | Rectangle state (width, height) | Square state (width, height) |
| --- | --- | --- |
| Initial state | (0, 0) | (0, 0) |
| setWidth(5) | (5, 0) | (5, 5) |
| setHeight(10) | (5, 10) | (10, 10) |
| area() | 50 | 100 |

Square must keep both sides equal, but Rectangle promises that changing height leaves width unchanged. These two contracts conflict.

The violation is not that different objects have different areas. It is that Square changes the width when the client calls setHeight(), contrary to the Rectangle contract.

### Correct design — Use a shared Shape contract

If clients only need to calculate area, let Rectangle and Square implement a common Shape interface.

Save as `ShapeDemo.java` in a separate directory.

```java
interface Shape {
    long area();
}

final class Rectangle implements Shape {
    private final int width;
    private final int height;

    Rectangle(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid dimensions");
        }
        this.width = width;
        this.height = height;
    }

    public long area() {
        return (long) width * height;
    }
}

final class Square implements Shape {
    private final int side;

    Square(int side) {
        if (side <= 0) {
            throw new IllegalArgumentException("Invalid side");
        }
        this.side = side;
    }

    public long area() {
        return (long) side * side;
    }
}

public class ShapeDemo {
    static void printArea(Shape shape) {
        System.out.println("Area: " + shape.area());
    }

    public static void main(String[] args) {
        printArea(new Rectangle(5, 10));
        printArea(new Square(10));

        if (new Rectangle(5, 10).area() != 50
                || new Square(10).area() != 100) {
            throw new AssertionError("Incorrect area");
        }
    }
}
```

Output:

```text
Area: 50
Area: 100
```

Both objects satisfy Shape's contract: return the area of the shape. Neither is required to provide independent dimension setters.

The objects are immutable in this example: their dimensions cannot change after construction. This removes the incompatible resize operations. An immutable rectangle abstraction could also support a square subtype if its full contract permits it.

### Example 3 — Payment processing and free orders

Suppose a PaymentProcessor contract says that processing a valid positive payment successfully charges the requested amount.

A FreePaymentProcessor that always reports success without charging anything is not a valid substitute under that contract.

However, zero-cost orders can be legitimate. The correct approach depends on the business meaning:

- If a payment operation requires a positive charge, handle the free order in a separate use case.
- If a broader checkout contract explicitly supports both paid and free orders, distinguish their outcomes and define valid behavior for each.

The name PaymentProcessor alone does not define the contract. The business rules do.

This is important when applying the [Open/Closed Principle](03-open-closed-principle.md). Adding a class without touching the payment service is helpful only if the new implementation honors the expected behavior.

### Example 4 — Automation task execution

Consider an automation system that executes EmailTask, SmsTask, CallTask and ReportTask.

It is not a good idea to make SmsTask extend EmailTask only to reuse a few helper methods. An SMS task does not necessarily satisfy the behavior expected from an email task.

Use a Task interface if all task types share an execution contract.

```java
interface Task {
    void execute();
}

class EmailTask implements Task {
    public void execute() {
        System.out.println("Email task executed");
    }
}

class SmsTask implements Task {
    public void execute() {
        System.out.println("SMS task executed");
    }
}

class TaskRunner {
    void run(Task task) {
        task.execute();
    }
}
```

These methods simulate execution, not actual message delivery.

TaskRunner should not need to check whether a task is an email or SMS task. Each implementation must satisfy the execution contract, including the agreed meaning of completion and failure.

If only some tasks support rescheduling or cancellation, define a separate capability instead of forcing all task types to implement unsupported operations.

The common Task interface and scheduler extension were introduced in the OCP lesson. Here the focus is on preserving the contract when a new implementation is added.

### Example 5 — TaskReader and Redis cache failure

LSP also applies when there is no class inheritance, only interface implementations.

Suppose an Employee/Task service reads tasks using this contract:

- Input: a positive task ID.
- If the task exists, return Optional containing the task.
- If the authoritative data source confirms that it does not exist, return Optional.empty().
- If the authoritative data source cannot answer because of an outage, report a read failure. Do not report that the task is missing.

If a cached implementation returns Optional.empty() whenever Redis times out, the client might treat an existing task as not found.

These are different situations:

| Situation | Correct meaning |
| --- | --- |
| Cache hit with a valid entry | Task found, subject to the agreed freshness policy |
| Cache miss | Check the authoritative data source |
| Cache unavailable | Fall back if possible, or follow the agreed failure contract |
| Database confirms no task | Return Optional.empty() |
| Database unavailable and no acceptable cached result | Report a read failure |

The following complete program simulates a read-only, fixed dataset in memory. The cache and database are simulations; no external Redis or database server is required.

Save as `TaskReaderDemo.java`.

```java
import java.util.Map;
import java.util.Optional;

record Task(long id, String title) {}

class ReadFailure extends RuntimeException {
    ReadFailure(String message) {
        super(message);
    }
}

interface TaskReader {
    Optional<Task> find(long id);
}

class DatabaseReader implements TaskReader {
    private final Map<Long, Task> tasks;
    private final boolean available;

    DatabaseReader(Map<Long, Task> tasks, boolean available) {
        this.tasks = Map.copyOf(tasks);
        this.available = available;
    }

    public Optional<Task> find(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid task ID");
        }

        if (!available) {
            throw new ReadFailure("Database unavailable");
        }

        return Optional.ofNullable(tasks.get(id));
    }
}

class CachedReader implements TaskReader {
    private final TaskReader database;
    private final Map<Long, Task> cache;
    private final boolean cacheAvailable;

    CachedReader(TaskReader database, Map<Long, Task> cache,
                 boolean cacheAvailable) {
        this.database = database;
        this.cache = Map.copyOf(cache);
        this.cacheAvailable = cacheAvailable;
    }

    public Optional<Task> find(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid task ID");
        }

        if (cacheAvailable && cache.containsKey(id)) {
            return Optional.of(cache.get(id));
        }

        // Both miss and simulated cache outage fall back.
        return database.find(id);
    }
}

public class TaskReaderDemo {

    static void checkContract(TaskReader reader) {
        Task task = reader.find(1).orElseThrow();

        if (task.id() != 1 || !task.title().equals("Prepare report")) {
            throw new AssertionError("Wrong task");
        }

        if (reader.find(99).isPresent()) {
            throw new AssertionError("Unknown task should be empty");
        }

        try {
            reader.find(0);
            throw new AssertionError("Invalid ID was accepted");
        } catch (IllegalArgumentException expected) {
            // This is the documented failure for invalid input.
        }
    }

    public static void main(String[] args) {
        Task task = new Task(1, "Prepare report");
        Map<Long, Task> data = Map.of(1L, task);
        TaskReader database = new DatabaseReader(data, true);

        checkContract(database);
        System.out.println("Database contract passed");

        TaskReader cached = new CachedReader(database, data, true);
        checkContract(cached);
        System.out.println("Cached reader contract passed");

        TaskReader cacheMiss = new CachedReader(
                database, Map.of(), true);
        checkContract(cacheMiss);
        System.out.println("Cache miss fallback passed");

        TaskReader cacheDown = new CachedReader(
                database, Map.of(), false);

        checkContract(cacheDown);
        System.out.println("Cache outage fallback passed");

        TaskReader databaseDown = new DatabaseReader(data, false);
        TaskReader bothDown = new CachedReader(
                databaseDown, Map.of(), false);

        try {
            bothDown.find(1);
            throw new AssertionError("Read failure was hidden");
        } catch (ReadFailure expected) {
            System.out.println("Read failure preserved");
        }
    }
}
```

Output:

```text
Database contract passed
Cached reader contract passed
Cache miss fallback passed
Cache outage fallback passed
Read failure preserved
```

#### Step-by-step execution

1. The DatabaseReader checks the ID and returns a task or an empty Optional from its fixed dataset.
2. The CachedReader follows the same validation rule.
3. If a valid cache entry is available, it returns the entry.
4. If the cache is empty or unavailable, it delegates to the database reader.
5. If the database also fails, the read failure reaches the caller rather than being converted into a false not-found result.

The same checkContract() method works with both implementations. This is an example of a **contract test**.

A production cache needs an explicit consistency and freshness contract, invalidation and failure-handling policies. A stale cached value is not automatically equivalent to a current database result. This fixed-data simulation deliberately avoids that extra complexity. See [Redis and Caching](../redis-caching/index.md).

### LSP in Spring Boot and Java frameworks

In a Spring Boot application, services frequently depend on repository interfaces and injected implementations.

For example, Spring Data's [CrudRepository.findById()](https://docs.spring.io/spring-data/commons/docs/current/api/org/springframework/data/repository/CrudRepository.html) uses Optional.empty() when an entity is not found. A service or adapter must not convert every database exception into an empty Optional, because absence and failure have different meanings.

An implementation is not correct merely because Spring can inject it successfully.

Similarly, the employee allocation policies in the [OCP lesson](03-open-closed-principle.md) must return an eligible candidate and follow their documented selection rules. Returning an arbitrary inactive employee would break the contract even though the policy implements the correct Java interface.

### Java overriding rules vs LSP

Java already enforces some restrictions when overriding methods.

- An overriding method may use a compatible, more specific reference return type (covariant return type).
- An overriding method cannot declare additional or broader checked exceptions than the overridden method permits.
- A method cannot reduce the accessibility of the overridden method.

See [Java Language Specification, section 8.4.8.3](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html#jls-8.4.8.3).

These compiler rules are useful, but they do not guarantee LSP. The compiler cannot generally prove that a method returns the correct business result, preserves a balance or keeps a task state valid.

### Does UnsupportedOperationException always violate LSP?

No. The declared contract matters.

For example, Java's Collection interface explicitly allows some operations to be unsupported. An unmodifiable list can reject add() with UnsupportedOperationException without violating that optional-operation contract.

```java
import java.util.ArrayList;
import java.util.List;

public class CollectionDemo {
    public static void main(String[] args) {
        List<String> mutable = new ArrayList<>(List.of("A"));
        mutable.add("B");
        System.out.println(mutable);

        List<String> readOnly = List.of("A");
        try {
            readOnly.add("B");
        } catch (UnsupportedOperationException expected) {
            System.out.println("Modification not supported");
        }
    }
}
```

Output:

```text
[A, B]
Modification not supported
```

Both are valid List implementations because List permits optional modification operations. A client that specifically needs a mutable list must use a suitable implementation or document that requirement.

See the [Java 17 Collection API contract](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Collection.html).

By contrast, a repository interface that unconditionally promises save() should not be implemented by a read-only repository that always throws. In that case separate read and write capabilities, which connects directly to the [Interface Segregation Principle](05-interface-segregation-principle.md).

### How to detect and fix an LSP violation

| Warning sign | What to investigate |
| --- | --- |
| Frequent instanceof checks | Does the client need to work around a subtype that breaks a promised behavior? |
| Unexpected unsupported operations | Is the operation mandatory in the contract? |
| A subtype rejects valid parent inputs | Has it strengthened preconditions? |
| A subtype reports success but yields an incorrect result | Has it weakened postconditions? |
| State suddenly becomes invalid after calling a new method | Has it broken invariants or history rules? |

Not every type check is wrong. A type check can be useful at a well-defined boundary, for example to select an optional capability. The concern is a caller being forced to repair a broken abstraction.

A safe refactoring approach:

1. Write down the contract that existing callers rely on.
2. Add tests for valid inputs, boundary values, failures and state changes.
3. Run the same contract tests against each implementation.
4. Remove invalid inheritance or separate capabilities.
5. Use composition when you only need to reuse implementation details.
6. Verify that the new abstraction supports the use cases without requiring concrete-type workarounds.

Contract tests increase confidence, but they cover only the tested scenarios. They are not a mathematical proof of all behavior.

### Benefits and trade-offs

LSP makes inheritance predictable, supports reliable polymorphism and allows implementations to be replaced safely within their documented contracts. This also helps OCP: new implementations can be added without forcing callers to handle special cases.

It takes effort to define good contracts, design meaningful abstractions and maintain shared tests. Do not force different business concepts into a common interface simply because their method signatures appear similar.

### Running the examples

Use Java 17 or later. Save each complete example using its public class name as the filename. Compile and run each in its own directory because some examples reuse class names.

For example:

```bash
javac TaskReaderDemo.java
java TaskReaderDemo
```

BirdBefore intentionally fails on the second call to demonstrate the violation. RectangleBefore intentionally displays an incorrect result for the expected independent-resize contract. The other executable examples demonstrate correct behavior.

## Common Traps

| Misunderstanding | Correct understanding |
| --- | --- |
| A child class must have identical behavior to the parent. | It may implement behavior differently while preserving the contract. |
| An IS-A relationship guarantees LSP. | The relationship must be correct behaviorally, not just by name or classification. |
| A square can never be a rectangle in software. | The violation depends on the mutable rectangle contract described above. |
| A program that compiles satisfies LSP. | The compiler checks type rules, not every business guarantee. |
| Throwing an exception always violates LSP. | Permitted failures are part of the contract. |
| An interface automatically ensures LSP. | Every implementation must honor the promised behavior. |
| LSP only applies to inheritance. | It also applies to alternative interface implementations and decorators. |

## Interview Answer

**What is the Liskov Substitution Principle?**

> LSP means that a subtype should be usable wherever its supertype is expected without breaking the expected behavior. For example, if a Rectangle allows independent width and height changes, a Square that changes both dimensions together violates that contract. I would redesign the abstraction so each implementation supports the promised operations.

**What rules should a subtype follow?**

> It should accept the valid inputs supported by the parent, preserve the promised results and maintain the object's state rules. It must also follow the documented failure behavior.

**How do you use LSP in a Spring Boot project?**

> When I inject alternative implementations of a repository or business policy, they should provide the same expected contract. For example, a cached repository should not report that a task is missing simply because Redis is unavailable. I use shared contract tests to check that behavior.

## Quick Revision

- LSP = safe behavioral substitution.
- Compiler compatibility is not sufficient.
- Do not strengthen preconditions or weaken postconditions.
- Preserve invariants, valid state transitions and permitted failures.
- Different implementation details and valid results are allowed.
- Prefer meaningful abstractions and composition over incorrect inheritance.
- Contract tests help verify substitutability.

[Next: Part 1.5 — Interface Segregation Principle](05-interface-segregation-principle.md)

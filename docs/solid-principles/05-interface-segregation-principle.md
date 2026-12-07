# Interface Segregation Principle

**Part 1.5 — SOLID Principles**

[Previous: Liskov Substitution Principle](04-liskov-substitution-principle.md) · [Next: Dependency Inversion Principle](06-dependency-inversion-principle.md)

## Definition

The Interface Segregation Principle (ISP) is the fourth principle of SOLID.

Clients should not be forced to depend on methods that they do not need.

In simple words, design interfaces around the operations that a client actually uses. Instead of giving every client a large interface containing unrelated operations, provide focused interfaces that match their responsibilities.

### What is a client?

Here, a client is a class, module or function that uses another component. It does not necessarily mean a browser, a customer or an HTTP client.

For example, a ReportService needs to read task information from a repository. It does not need to create tasks, assign employees or delete records.

If ReportService receives a repository interface containing all those operations, it depends on a broader contract than it needs.

### What is a role-based interface?

A role-based interface describes a particular capability that a client needs.

| Client | Required capability |
| --- | --- |
| PrintService | Print documents |
| ScanService | Scan documents |
| ReportService | Read task data |
| AssignmentService | Update assignments |
| NotificationService | Send notifications |

An object may support several capabilities. Each client can still use the object through the interface relevant to its role.

This distinction is important: **ISP is about separating interfaces from the client's point of view, not necessarily splitting the implementation into separate classes.**

## Why It Matters

### Problems with large general-purpose interfaces

An interface with unrelated operations is sometimes called a fat interface.

It may cause:

- **Unnecessary dependencies:** A class that only reads data also depends on mutation and administration methods.
- **Forced implementation:** A class must implement abstract methods that do not make sense for its role.
- **Dummy methods:** Developers may write empty methods or throw UnsupportedOperationException just to satisfy the interface.
- **Change impact:** Changes to unrelated operations can force implementations and test doubles to be modified or rebuilt.
- **Testing complexity:** A manually written fake may need to implement many irrelevant methods.

For a simple, cohesive interface with several related operations, having more methods is not automatically a problem. The issue is the unnecessary dependency, not the method count.

## Core Example

### Example 1 — Worker and Robot without ISP

Suppose an automation application represents all workers using a common Worker interface:

```java
interface Worker {
    void work();
    void eat();
}

class Human implements Worker {

    public void work() {
        System.out.println("Human working");
    }

    public void eat() {
        System.out.println("Human eating");
    }
}

class Robot implements Worker {

    public void work() {
        System.out.println("Robot working");
    }

    public void eat() {
        // A robot does not eat.
    }
}

public class WorkerBefore {

    static void startWork(Worker worker) {
        worker.work();
    }

    static void lunchBreak(Worker worker) {
        worker.eat();
    }

    public static void main(String[] args) {
        Worker human = new Human();
        Worker robot = new Robot();

        startWork(human);
        startWork(robot);
        lunchBreak(human);
        lunchBreak(robot);
    }
}
```

Save as `WorkerBefore.java`.

Output:

```text
Human working
Robot working
Human eating
```

The last lunchBreak() call completes silently but does not perform the expected eating operation.

This design has two problems:

1. Robot is forced to implement an operation it cannot support.
2. startWork() depends on the complete Worker interface even though it only uses work(). Similarly, lunchBreak() needs only the eating capability.

Java accepts the empty method. The compiler cannot determine whether it performs the promised behavior.

If we replace the empty method with an exception, the underlying interface design is still wrong. This can also violate [LSP](04-liskov-substitution-principle.md) if Worker promises that eating is always supported.

### Correct design — Separate Workable and Eatable

#### Step 1 — Define focused interfaces

Workable describes the ability to work. Eatable describes the ability to eat.

#### Step 2 — Implement only the supported capabilities

Human implements both interfaces. Robot implements only Workable.

#### Step 3 — Give each client the correct dependency

The work scheduler uses Workable, while the lunch coordinator uses Eatable.

Save the following complete program as `WorkerAfter.java` in a separate directory.

```java
interface Workable {
    void work();
}

interface Eatable {
    void eat();
}

class Human implements Workable, Eatable {

    public void work() {
        System.out.println("Human working");
    }

    public void eat() {
        System.out.println("Human eating");
    }
}

class Robot implements Workable {

    public void work() {
        System.out.println("Robot working");
    }
}

class WorkScheduler {

    void startWork(Workable worker) {
        worker.work();
    }
}

class LunchCoordinator {

    void lunchBreak(Eatable worker) {
        worker.eat();
    }
}

public class WorkerAfter {

    public static void main(String[] args) {
        Human human = new Human();
        Robot robot = new Robot();

        WorkScheduler scheduler = new WorkScheduler();
        LunchCoordinator lunch = new LunchCoordinator();

        scheduler.startWork(human);
        scheduler.startWork(robot);
        lunch.lunchBreak(human);
    }
}
```

Output:

```text
Human working
Robot working
Human eating
```

Now:

- Human can be passed to both client classes.
- Robot can be passed to WorkScheduler.
- Robot cannot be passed to lunchBreak() because it does not implement Eatable.
- Neither client needs irrelevant methods.

The unsupported call is prevented at compile time instead of failing later or doing nothing.

| Before ISP | After ISP |
| --- | --- |
| One Worker interface | Workable and Eatable interfaces |
| Robot must implement eat() | Robot implements only work() |
| Lunch coordinator accepts every worker | Lunch coordinator accepts Eatable |
| Scheduler depends on unrelated eating behavior | Scheduler depends only on work behavior |

### What happens when requirements change?

Suppose the lunch coordinator now needs a different meal operation or extra meal information.

The eating interface and its clients may need to change. WorkScheduler and Robot still depend only on Workable, so they do not need changes to their source contracts.

This does not guarantee that an application never rebuilds or redeploys as a whole. It reduces unnecessary source-level dependency and change impact.

## Deep Dive

### Example 2 — Printer, scanner and fax machine

Suppose an application defines a single interface:

```java
interface Printer {
    void print(String document);
    void scan();
    void fax(String document);
}

class BasicPrinter implements Printer {

    public void print(String document) {
        System.out.println("Printing: " + document);
    }

    public void scan() {
        throw new UnsupportedOperationException("Cannot scan");
    }

    public void fax(String document) {
        throw new UnsupportedOperationException("Cannot fax");
    }
}
```

A basic printer is forced to implement operations that it does not support.

We can define three capabilities:

- Printable — print a document.
- Scannable — scan a document.
- Faxable — send a fax.

An all-in-one printer can implement all three interfaces. A basic printer implements only Printable.

Save as `PrinterDemo.java`.

```java
interface Printable {
    void print(String document);
}

interface Scannable {
    String scan();
}

interface Faxable {
    void fax(String document);
}

class BasicPrinter implements Printable {

    public void print(String document) {
        System.out.println("Printing: " + document);
    }
}

class MultiFunctionPrinter
        implements Printable, Scannable, Faxable {

    public void print(String document) {
        System.out.println("Printing: " + document);
    }

    public String scan() {
        return "Scanned document";
    }

    public void fax(String document) {
        System.out.println("Faxing: " + document);
    }
}

class PrintService {
    void printReport(Printable printer) {
        printer.print("Sales report");
    }
}

class ScanService {
    void scanDocument(Scannable scanner) {
        System.out.println(scanner.scan());
    }
}

public class PrinterDemo {

    public static void main(String[] args) {
        PrintService printService = new PrintService();
        ScanService scanService = new ScanService();

        BasicPrinter basic = new BasicPrinter();
        MultiFunctionPrinter multi = new MultiFunctionPrinter();

        printService.printReport(basic);
        printService.printReport(multi);
        scanService.scanDocument(multi);
        multi.fax("Invoice");
    }
}
```

Output:

```text
Printing: Sales report
Printing: Sales report
Scanned document
Faxing: Invoice
```

These examples simulate hardware operations; no real printer is connected.

Here, MultiFunctionPrinter supports all three operations. However, PrintService still depends only on Printable, and ScanService depends only on Scannable.

Even if every printer in a particular application supports scanning and faxing, a print-only client may still benefit from a focused interface. ISP is not only about avoiding unsupported methods in implementations.

### Can one interface extend multiple interfaces?

Yes. A client that needs all three capabilities can use a combined interface.

```java
interface OfficeMachine
        extends Printable, Scannable, Faxable {
}
```

This fragment uses the capability interfaces from the previous example. A machine can explicitly implement OfficeMachine when it supports all three capabilities.

A class implementing Printable, Scannable and Faxable separately is not automatically an OfficeMachine in Java. It must declare that combined interface or inherit an implementation of it.

Use the combined interface only where all those operations are required. A print-only client should continue to depend on Printable.

### Example 3 — Task automation system

In a customer-service automation system, tasks may have different operations.

A broad interface might look like this:

```java
interface Task {
    void execute();
    void schedule();
    void sendNotification();
    void generateReport();
}
```

An email task may not generate a report. A report task may not send a notification. Some operations may belong to independent scheduling or notification components rather than to the task itself.

First identify the real capabilities and responsibilities.

| Component or client | Required operation |
| --- | --- |
| Task executor | execute() |
| Scheduling component | schedule() |
| Notification component | sendNotification() |
| Reporting component | generateReport() |

The following example assumes that some task objects can supply their own scheduling behavior and that a report task owns its report generation behavior. Other architectures may keep scheduling and notification outside task objects entirely.

Save as `TaskCapabilitiesDemo.java`.

```java
interface ExecutableTask {
    void execute();
}

interface SchedulableTask {
    void schedule();
}

interface NotifiableTask {
    void sendNotification();
}

interface ReportableTask {
    void generateReport();
}

class EmailTask implements ExecutableTask, NotifiableTask {

    public void execute() {
        System.out.println("Preparing email task");
    }

    public void sendNotification() {
        System.out.println("Sending email notification");
    }
}

class ReportTask implements ExecutableTask,
        SchedulableTask, ReportableTask {

    public void execute() {
        generateReport();
    }

    public void schedule() {
        System.out.println("Scheduling report task");
    }

    public void generateReport() {
        System.out.println("Generating report");
    }
}

class TaskExecutor {
    void run(ExecutableTask task) {
        task.execute();
    }
}

class TaskScheduler {
    void plan(SchedulableTask task) {
        task.schedule();
    }
}

class NotificationDispatcher {
    void notify(NotifiableTask task) {
        task.sendNotification();
    }
}

public class TaskCapabilitiesDemo {

    public static void main(String[] args) {
        EmailTask email = new EmailTask();
        ReportTask report = new ReportTask();

        TaskExecutor executor = new TaskExecutor();
        TaskScheduler scheduler = new TaskScheduler();
        NotificationDispatcher dispatcher =
                new NotificationDispatcher();

        executor.run(email);
        dispatcher.notify(email);
        scheduler.plan(report);
        executor.run(report);
    }
}
```

Output:

```text
Preparing email task
Sending email notification
Scheduling report task
Generating report
```

The methods simulate operations in a sequential workflow. schedule() does not actually register a timer, and notify() does not send a real email.

Notice that a task can implement several interfaces. The executor accepts only ExecutableTask, so it works with both task types. Adding a new task does not require giving the executor notification or reporting methods.

When designing a real automation system, combine ISP with [SRP](02-single-responsibility-principle.md). If a task object starts implementing unrelated infrastructure details, extract those responsibilities into separate components.

<a id="when-to-split"></a>

### Example 4 — Employee/Task repository and reporting service

This is an important use case in Java backend and Spring Boot applications.

Suppose we have a repository interface:

```java
interface TaskRepository {
    Task findById(long id);
    Task save(Task task);
    void deleteById(long id);
}
```

A reporting service that only calls findById() could receive TaskRepository. But then its declared dependency also includes save() and deleteById().

There is no requirement that a reporting service implement TaskRepository itself. The problem is that it consumes a broader interface than needed.

Instead, provide narrow interfaces:

- TaskReader — operations needed to read tasks.
- TaskWriter — operations needed to save tasks.
- A separate administration capability if deletion is an independently required operation.

One repository can still implement both TaskReader and TaskWriter. This lets it keep related data and persistence logic together.

### Complete Java implementation

Save as `TaskRepositoryDemo.java`. This example uses an in-memory map and immutable task records. The save() operation inserts or replaces a task with the same ID; enforcing unique creation is outside this demo. It does not implement actual database transactions, authorization or concurrent assignment.

```java
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

record Task(long id, String title) {}

interface TaskReader {
    Optional<Task> find(long id);
}

interface TaskWriter {
    Task save(Task task);
}

interface TaskRepository extends TaskReader, TaskWriter {
}

class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new HashMap<>();

    public Optional<Task> find(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid task ID");
        }

        return Optional.ofNullable(tasks.get(id));
    }

    public Task save(Task task) {
        if (task.id() <= 0) {
            throw new IllegalArgumentException("Invalid task ID");
        }

        tasks.put(task.id(), task);
        return task;
    }
}

class ReportService {

    private final TaskReader reader;

    ReportService(TaskReader reader) {
        this.reader = reader;
    }

    String getTaskReport(long id) {
        return reader.find(id)
                .map(task -> task.id() + ": " + task.title())
                .orElse("Task not found");
    }
}

class TaskCreationService {

    private final TaskWriter writer;

    TaskCreationService(TaskWriter writer) {
        this.writer = writer;
    }

    Task createTask(long id, String title) {
        return writer.save(new Task(id, title));
    }
}

public class TaskRepositoryDemo {

    public static void main(String[] args) {
        InMemoryTaskRepository repository =
                new InMemoryTaskRepository();

        TaskCreationService creation =
                new TaskCreationService(repository);

        ReportService reports =
                new ReportService(repository);

        creation.createTask(101, "Prepare employee report");

        System.out.println(reports.getTaskReport(101));
        System.out.println(reports.getTaskReport(999));

        // Test the report service using only a read dependency.
        TaskReader fakeReader = id -> {
            if (id <= 0) {
                throw new IllegalArgumentException("Invalid task ID");
            }

            return id == 5
                    ? Optional.of(new Task(5, "Test task"))
                    : Optional.empty();
        };

        ReportService testReports =
                new ReportService(fakeReader);

        if (!testReports.getTaskReport(5).equals("5: Test task")
                || !testReports.getTaskReport(6).equals("Task not found")) {
            throw new AssertionError("Incorrect report");
        }

        System.out.println("Report tests passed");
    }
}
```

Output:

```text
101: Prepare employee report
Task not found
Report tests passed
```

### How does this design work?

1. The application creates one InMemoryTaskRepository object.
2. This object supports the combined TaskRepository interface, which extends TaskReader and TaskWriter.
3. TaskCreationService receives the object through the TaskWriter type.
4. ReportService receives the same object through the TaskReader type.
5. The creation service can call save(). The report service can call find().
6. Both operate on the same underlying data.

The variable's declared type determines the methods available to the client in normal Java code. ReportService cannot call reader.save() because TaskReader does not declare save().

The implementation does not have to duplicate the underlying data or create two repositories.

### Why is testing easier?

The fakeReader in the example implements only the read contract using a lambda.

We do not need to write empty save() or deleteById() methods to test ReportService. We can provide task data or a missing result directly.

A broader interface can sometimes be mocked easily by a mocking library, but the unnecessary dependency still exists. The benefit of ISP is a clearer contract, not just fewer lines of test setup.

In a production repository, an absence result and a failed database query must remain distinguishable, as explained in the [LSP lesson](04-liskov-substitution-principle.md).

### Keep business invariants together

Separating interfaces does not mean splitting an atomic operation into multiple exposed read/write calls.

For employee assignment, checking capacity, updating task ownership and recording necessary state must be consistent. A narrow AssignmentRepository can provide a single atomic assignment operation instead of exposing independent setters that clients must coordinate.

See [Employee Task LLD](../backend-system-design/employee-task-lld.md) for the full assignment design.

### ISP is not authorization

Giving ReportService only a TaskReader dependency prevents accidental writes through that interface. It does not prove that a user is authorized to read a particular task.

A malicious or unauthorized request still requires runtime access checks. Database accounts, API permissions and service authorization remain separate controls. Java type restrictions are a design boundary, not a security boundary.

### ISP in Spring Boot

Spring services can receive a focused application-owned interface even if their persistence adapter supports more capabilities.

For example, use TaskReader and TaskWriter from the previous program in the application package and register an implementation as a bean.

The following configuration fragment illustrates the wiring using the in-memory example. It requires Spring dependencies and the earlier classes. It is not a production JPA configuration.

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class TaskConfiguration {

    @Bean
    TaskRepository taskRepository() {
        return new InMemoryTaskRepository();
    }

    @Bean
    ReportService reportService(TaskReader reader) {
        return new ReportService(reader);
    }

    @Bean
    TaskCreationService creationService(TaskWriter writer) {
        return new TaskCreationService(writer);
    }
}
```

TaskRepository extends both interfaces. When it is the only matching bean for each type, Spring can inject that same repository bean into both service factory methods. If multiple suitable beans exist, their selection must be configured.

For actual persistence, Spring Data also allows selective exposure of repository operations. Instead of inheriting all CRUD methods, a repository may extend the basic Repository interface and declare only the supported methods with compatible signatures.

For example, a Spring Data JPA read repository might expose only findById():

```java
import java.util.Optional;
import org.springframework.data.repository.Repository;

interface TaskReadRepository extends Repository<TaskEntity, Long> {
    Optional<TaskEntity> findById(Long id);
}
```

TaskEntity here represents an existing mapped JPA entity, not the immutable record from the earlier simulation. This fragment assumes the configured JPA application and repository scanning. The entity and database setup are not included.

See [Spring Data — Defining Repository Interfaces](https://docs.spring.io/spring-data/commons/reference/repositories/definition.html) for selective exposure and shared base repository rules.

Using JpaRepository directly is also reasonable for a cohesive CRUD use case. Introduce a narrower application interface where it meaningfully reduces unrelated dependencies or separates a domain boundary.

### Another practical example — Notification clients

Consider a notification subsystem with sending, status lookup and provider administration.

| Interface | Client |
| --- | --- |
| NotificationSender | Task workflow that sends messages |
| NotificationStatusReader | Delivery-status dashboard |
| NotificationAdmin | Operations tool that manages provider settings |

A provider adapter can implement several of these interfaces. The task workflow does not need access to provider administration methods.

This is especially useful when the external provider supports different capabilities or when administration requirements change independently of message sending.

### ISP vs the other SOLID principles

| Principle | Main question |
| --- | --- |
| SRP | Why does this class change? |
| OCP | Can a new variant be added without repeatedly changing stable logic? |
| LSP | Does this implementation honor the contract? |
| ISP | Does this client depend on more operations than it needs? |
| DIP | Which direction do dependencies point? |

SRP and ISP are related but not identical. A repository might have one cohesive persistence responsibility and still expose separate interfaces for different clients. ISP can also help avoid LSP violations by preventing implementers from promising unsupported operations.

The next lesson, [Dependency Inversion Principle](06-dependency-inversion-principle.md), explains how high-level business logic should depend on abstractions such as these.

### Benefits of ISP

- Cleaner client contracts.
- Less coupling to unrelated methods.
- Fewer dummy implementations and unexpected unsupported operations.
- Easier focused tests and reusable capabilities.
- More flexibility when different implementations support different operations.

### When should we split an interface?

Use existing client needs to guide the design.

1. List the clients and which methods each actually needs.
2. Identify unrelated responsibilities, unsupported operations and distinct change patterns.
3. Group cohesive operations into capability interfaces.
4. Change each client's dependency to the narrowest useful contract.
5. Keep implementations together when they share important data or invariants.
6. Test client behavior and the changed contracts.

Do not create a separate interface for every method automatically. For example, a TaskReader with findById(), findByStatus() and countByStatus() may be a good cohesive interface for a reporting module that uses all three.

Adding default methods with empty or unsupported behavior to a fat interface is not a general solution. Default methods are appropriate when they provide meaningful behavior allowed by the contract. Optional operations are also valid if the documented contract explicitly allows them, as with some Java Collection methods.

### Running the Java examples

Use Java 17 or later. Save the complete programs using their public class names. Use separate directories to avoid conflicts between example types.

For example:

```bash
javac WorkerAfter.java
java WorkerAfter

# In another directory:
javac TaskRepositoryDemo.java
java TaskRepositoryDemo
```

WorkerBefore intentionally demonstrates the empty unsupported behavior. The printer-before, combined interface and Spring configuration snippets are fragments explained in their respective sections.

## Common Traps

| Misunderstanding | Correct understanding |
| --- | --- |
| ISP means every interface has one method. | Group related operations based on client needs. |
| A class should implement only one interface. | A class may support multiple capabilities. |
| A large interface always violates ISP. | A large cohesive interface may fit its clients. |
| A dummy method fixes the interface. | It hides the underlying contract problem. |
| ISP requires separate implementation objects or databases. | Different interfaces may expose one shared implementation. |
| Narrow interfaces enforce authorization. | Runtime permissions must still be checked. |

## Interview Answer

**What is the Interface Segregation Principle?**

> ISP says clients should not depend on methods they do not use. For example, a basic printer should implement only Printable, while a multifunction printer can also implement Scannable and Faxable. This avoids unnecessary dependencies and unsupported methods.

**How do you apply ISP in Spring Boot?**

> I give each service a focused dependency. A reporting service can depend on TaskReader, while a task creation service depends on TaskWriter. One repository can implement both interfaces, but each client sees only the operations it needs.

**What is the difference between ISP and SRP?**

> SRP focuses on the responsibility and reason to change of a class. ISP focuses on the operations a client depends on. One cohesive class can implement multiple focused interfaces.

## Quick Revision

- ISP = Interface Segregation Principle.
- Clients should depend only on useful operations.
- Design interfaces around roles and capabilities.
- Avoid forced dummy or unsupported methods.
- One implementation can implement multiple interfaces.
- Keep related operations and invariants together.
- ISP improves maintainability and testability; it is not runtime security.

**Reference:** [Robert C. Martin — The Interface Segregation Principle](https://d3s.mff.cuni.cz/f/teaching/nprg043/extras/martin96-interface_segregation_principle.pdf).

[Next: Part 1.6 — Dependency Inversion Principle](06-dependency-inversion-principle.md)

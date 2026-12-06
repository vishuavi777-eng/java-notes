# Single Responsibility Principle

**Part 1.2 — SOLID Principles**

[Previous: Introduction to SOLID](index.md) · [Next: Open/Closed Principle](03-open-closed-principle.md)

## Definition

The Single Responsibility Principle (SRP) is the first principle of SOLID.

> A class should have only one reason to change.

In simple words, a class should contain code that belongs to one clear responsibility. If different parts of a class change because of unrelated requirements, those parts may belong in different classes.

### What is a responsibility?

A responsibility is not the number of methods in a class. It is the purpose of the class and the type of requirements it is responsible for.

Consider a report application:

- The business team decides what information must appear in a report.
- The infrastructure team decides where the report should be stored.
- The communication team decides how the report should be delivered.

These are different sources of change. They may be the same people in a small project, but the requirements can still change independently.

Robert C. Martin explains SRP in terms of the people or groups that request changes to a module. Such a group is called an **actor**. Here, an actor means a stakeholder group with a common reason for requesting a change, not necessarily a user who directly calls a Java method.

**Main idea:** Keep code that changes for the same reason together. Separate code that changes for different reasons.

### Does SRP mean one method per class?

No. Consider a task domain object:

```java
class Task {
    private boolean completed;

    void complete() {
        completed = true;
    }

    void reopen() {
        completed = false;
    }

    boolean isCompleted() {
        return completed;
    }
}
```

There are three methods, but all manage the state of a task. They belong together in this simple example. Real task workflows may have additional state transition rules.

If we add SQL queries for inserting the task and code for sending email notifications directly to this class, the responsibilities become mixed.

## Why It Matters

<a id="before-and-after"></a>

### Example 1 — ReportManager without SRP

Suppose we have to generate a sales report, save it and send it to a manager.

A developer may put everything in one class because all three operations are related to a report.

Save the following program as `ReportBefore.java`.

```java
class ReportManager {

    String generateReport(int totalOrders) {
        return "Sales report: " + totalOrders + " orders";
    }

    void saveReport(String report) {
        System.out.println("Saving: " + report);
    }

    void sendEmailReport(String report) {
        System.out.println("Emailing: " + report);
    }

    void processReport(int totalOrders) {
        String report = generateReport(totalOrders);
        saveReport(report);
        sendEmailReport(report);
    }
}

public class ReportBefore {
    public static void main(String[] args) {
        ReportManager manager = new ReportManager();
        manager.processReport(25);
    }
}
```

Output:

```text
Saving: Sales report: 25 orders
Emailing: Sales report: 25 orders
```

The storage and email methods use console output to simulate those operations. They do not really write to a database or send an email. Imagine that production versions contain the actual storage and email-provider logic.

The program works. SRP is concerned with how easily we can change the program later, not whether the current output is correct.

### Why this class violates Single Responsibility Principle

| Method | Responsibility | Example reason to change |
| --- | --- | --- |
| `generateReport()` | Report content | Add total sales or change the representation |
| `saveReport()` | Persistence | Change from local file storage to a database or S3 |
| `sendEmailReport()` | Communication | Change the email provider or delivery rules |
| `processReport()` | Workflow | Change the order of operations |

#### Scenario 1 — Sales report requirements change

The business team wants a report that contains order count and revenue. We modify `ReportManager`.

#### Scenario 2 — Storage requirements change

The infrastructure team wants to store reports in a database instead of a file. We again modify `ReportManager`.

#### Scenario 3 — Email provider changes

We switch from an SMTP-based implementation to an email-provider API. We again modify `ReportManager`.

The important point is that the other report operations do not need to change just because one of these implementation details changes.

### Problem with this design

- **Maintenance:** The same class contains unrelated policies and infrastructure details.
- **Testing:** Once real storage and email code are added, testing the full workflow may involve external dependencies.
- **Reuse:** Another feature that only needs to generate a report must depend on a class that also handles storage and email.
- **Regression risk:** A change to report storage may accidentally affect the reporting workflow.
- **Team ownership:** Developers modifying independent requirements may repeatedly edit the same class.

This is a design problem even if the class has a small number of lines.

## Core Example

### Correct design using SRP

We can separate report generation, persistence and email delivery. A manager still controls the order of these operations.

Save this program as `ReportAfter.java` in a **different directory** from the previous example because both examples define a class named `ReportManager`.

```java
class ReportGenerator {

    String generateReport(int totalOrders) {
        return "Sales report: " + totalOrders + " orders";
    }
}

class ReportRepository {

    void saveReport(String report) {
        System.out.println("Saving: " + report);
    }
}

class EmailService {

    void sendReport(String report) {
        System.out.println("Emailing: " + report);
    }
}

class ReportManager {

    private final ReportGenerator generator;
    private final ReportRepository repository;
    private final EmailService emailService;

    ReportManager(ReportGenerator generator,
                  ReportRepository repository,
                  EmailService emailService) {
        this.generator = generator;
        this.repository = repository;
        this.emailService = emailService;
    }

    void processReport(int totalOrders) {
        String report = generator.generateReport(totalOrders);
        repository.saveReport(report);
        emailService.sendReport(report);
    }
}

public class ReportAfter {
    public static void main(String[] args) {
        ReportGenerator generator = new ReportGenerator();
        ReportRepository repository = new ReportRepository();
        EmailService emailService = new EmailService();

        ReportManager manager = new ReportManager(
                generator, repository, emailService);

        manager.processReport(25);
    }
}
```

Output:

```text
Saving: Sales report: 25 orders
Emailing: Sales report: 25 orders
```

The visible behavior is unchanged. We changed the internal design without changing the original requirement.

### How the code works

1. The application creates three objects: a generator, a repository and an email service.
2. It passes these objects to the `ReportManager` constructor.
3. The manager asks the generator to create the report.
4. The manager receives the generated report and passes it to the repository.
5. After saving succeeds, the manager passes the report to the email service.

The report data moves between classes. Each class knows only the part of the job that it performs.

| Class | What it knows | What it does not need to know |
| --- | --- | --- |
| ReportGenerator | How to create the report content | Where it is saved or sent |
| ReportRepository | How to store the report | How sales figures are calculated |
| EmailService | How to deliver a report | How the report was calculated or stored |
| ReportManager | The order of the workflow | SQL, report calculations or email-provider implementation |

### What happens when requirements change?

| New requirement | Main class to modify |
| --- | --- |
| Include revenue in the report | ReportGenerator |
| Save reports in a database | ReportRepository |
| Change the email provider | EmailService |
| Send the report only after approval | ReportManager (workflow) and any new approval component |

This assumes the existing contracts can remain unchanged. A shared data format or workflow contract may still require changes in more than one class. SRP reduces unnecessary changes; it does not guarantee that every change affects only one file.

### Why does ReportManager still call three methods?

It has one clear responsibility: **coordinate report processing**.

The manager decides when to generate, save and send a report, but it does not contain the internal implementation of those operations.

This difference is important:

- Performing several steps to complete one use case is allowed.
- Implementing unrelated technical details inside the same class is what creates the problem.

A service can coordinate many objects and still follow SRP.

### SRP and constructor injection

The example passes dependencies into the constructor rather than creating them inside the manager. This is called constructor injection.

Constructor injection is useful when testing the manager and when changing how objects are created. However, SRP is about separating reasons to change. Constructor injection alone does not ensure SRP.

The example still depends on concrete classes. If we later need interchangeable storage or delivery implementations, we can introduce interfaces. That connects with the [Dependency Inversion Principle](06-dependency-inversion-principle.md). We do not need to introduce an interface for every class just to follow SRP.

### What happens if saving or sending fails?

The manager runs its steps in sequence.

- If generating the report throws an exception, saving and sending will not start.
- If saving throws an exception, sending will not start.
- If email delivery throws an exception after saving succeeds, the report may already be stored.

Separating responsibilities does not make the workflow transactional. A database rollback cannot undo an email that has already been sent.

In a production system, decide whether email failure should fail the whole use case, be retried separately or be handled asynchronously. Reliable delivery may require an outbox and duplicate-safe processing. See [Employee Task LLD](../backend-system-design/employee-task-lld.md) for a more complete design.

### Run the examples

Use Java 17 or later. In each example's own directory, compile and run:

```bash
javac ReportBefore.java
java ReportBefore
```

```bash
javac ReportAfter.java
java ReportAfter
```

## Deep Dive

### Example 2 — User registration, authentication and notification

Consider these method names:

```java
class UserService {
    void registerUser() {}
    void loginUser() {}
    void sendWelcomeEmail() {}
}
```

The method bodies are empty because we are studying the design, not implementing an authentication system.

If registration, authentication and email implementation details all live in this class, we have independent reasons to change.

| Responsibility | Possible requirement change |
| --- | --- |
| Registration | Add a new registration rule |
| Authentication | Change login policy or authentication mechanism |
| Notification | Change welcome email template or delivery provider |

#### Applying SRP

```java
class UserRegistrationService {
    void registerUser() {
        System.out.println("Registering user");
    }
}

class AuthService {
    void loginUser() {
        System.out.println("User login");
    }
}

class EmailService {
    void sendWelcomeEmail() {
        System.out.println("Sending welcome email");
    }
}

class UserService {

    private final UserRegistrationService registrationService;
    private final AuthService authService;
    private final EmailService emailService;

    UserService(UserRegistrationService registrationService,
                AuthService authService,
                EmailService emailService) {
        this.registrationService = registrationService;
        this.authService = authService;
        this.emailService = emailService;
    }

    void registerAndNotify() {
        registrationService.registerUser();
        emailService.sendWelcomeEmail();
    }

    void login() {
        authService.loginUser();
    }
}
```

This is a standalone design sketch. The methods simulate operations; they do not register real users, authenticate credentials or send email.

The `UserService` acts as a facade for user-related use cases. It delegates implementation details to focused services. If registration and login workflows become independent and change for different reasons, the facade can be split as well.

It is not automatically an SRP violation for a small user-management service to contain both `registerUser()` and `loginUser()`. Method names alone are not enough to decide. Look at the actual code, ownership and change requirements. In a real Spring Security application, credential checking should use the configured security mechanism rather than custom placeholder logic.

### Example 3 — Invoice calculation, storage and printing

This is another common interview example. Consider a class with three functions:

```java
class InvoiceService {
    void calculateInvoice() {}
    void saveInvoiceToDatabase() {}
    void printInvoice() {}
}
```

Suppose `calculateInvoice()` contains business rules, the save method contains SQL, and the print method contains formatting logic.

The calculation changes when prices or discounts change. Storage changes when the schema changes. Printing changes when the invoice layout changes. These are separate reasons to change.

#### Complete Java implementation

Save as `InvoiceDemo.java`. This simplified example uses integer paise for money to avoid floating-point rounding in the demonstration. It assumes non-negative amounts and a fixed 10% discount, rounded down to whole paise. A production invoice policy must define currency, rounding, taxes, input validation and arithmetic limits.

```java
class InvoiceCalculator {

    long calculateInvoice(long unitPrice, int quantity) {
        long subtotal = unitPrice * quantity;
        long discount = subtotal / 10;
        return subtotal - discount;
    }
}

class InvoiceRepository {

    void saveInvoice(long total) {
        System.out.println("Saved total: " + total + " paise");
    }
}

class InvoicePrinter {

    void printInvoice(long total) {
        System.out.println("Invoice total: " + total + " paise");
    }
}

class InvoiceService {

    private final InvoiceCalculator calculator;
    private final InvoiceRepository repository;
    private final InvoicePrinter printer;

    InvoiceService(InvoiceCalculator calculator,
                   InvoiceRepository repository,
                   InvoicePrinter printer) {
        this.calculator = calculator;
        this.repository = repository;
        this.printer = printer;
    }

    void processInvoice(long unitPrice, int quantity) {
        long total = calculator.calculateInvoice(unitPrice, quantity);
        repository.saveInvoice(total);
        printer.printInvoice(total);
    }
}

public class InvoiceDemo {

    public static void main(String[] args) {
        InvoiceCalculator calculator = new InvoiceCalculator();

        // Test the business rule without a database or printer.
        if (calculator.calculateInvoice(10000, 2) != 18000) {
            throw new AssertionError("Discount calculation is wrong");
        }

        InvoiceService service = new InvoiceService(
                calculator,
                new InvoiceRepository(),
                new InvoicePrinter());

        service.processInvoice(10000, 2);
    }
}
```

Output:

```text
Saved total: 18000 paise
Invoice total: 18000 paise
```

Execution:

1. Two products at 10,000 paise each have a subtotal of 20,000 paise.
2. The calculator applies a discount of 2,000 paise.
3. The repository receives 18,000 paise (storage is simulated).
4. The printer displays the total.

Notice that the calculation test has no storage or printing dependency. If the discount policy changes, the test can directly check the new business rule.

In a real application, persistence and printing would usually receive a complete invoice object, not just the total.

Compile and run:

```bash
javac InvoiceDemo.java
java InvoiceDemo
```

### How to identify responsibilities in an existing class

| Question | What to look for |
| --- | --- |
| Why does this class exist? | A clear purpose that you can explain in one sentence |
| Who requests changes? | Business rules, database changes, communication rules, UI requirements |
| Which methods change together? | Related behavior that belongs in one class |
| Do unrelated changes affect the same class? | A possible reason to separate code |
| Do unit tests need unnecessary infrastructure? | A possible sign that business logic and technical details are mixed |

For example, if a service has 15 methods for the same domain lifecycle, it may be cohesive. A service with only three methods may still violate SRP if each method implements an unrelated policy.

Check actual change history and requirements instead of creating a new class for every method.

### How to refactor a large class safely

1. Identify the separate responsibilities and the existing public behavior.
2. Add tests for that behavior before changing the implementation.
3. Extract one independently changing responsibility into a focused class.
4. Delegate to the new class from the original service so its callers do not need to change immediately.
5. Run the tests and repeat for the next responsibility.
6. Introduce interfaces where they solve a real dependency or substitution problem.
7. Check failure handling and keep related invariants together.

This is a gradual refactoring, not a full rewrite of the application.

### Benefits of SRP

| Benefit | Practical explanation |
| --- | --- |
| Easier maintenance | A change to the email implementation is less likely to disturb report calculations. |
| Easier testing | Business rules can be tested without starting a database or calling a real email service. |
| Reusability | A report generator can also be used by a download endpoint. |
| Readability | Focused names make the purpose of each class clearer. |
| Reduced accidental coupling | Unrelated requirements no longer share all the same implementation details. |

SRP often leads to smaller classes, but size by itself is not the goal.

### Real example — Automation and Employee/Task projects

Imagine a customer-service automation system that schedules calls, selects employees, sends notifications, generates reports and stores assignments.

Without clear boundaries, a single `TaskManager` might contain all those methods and implementation details.

| Component | Responsibility | Example change |
| --- | --- | --- |
| TaskScheduler | Decide when tasks should be created | New call schedule |
| AllocationPolicy | Select an eligible employee | Change from least-loaded to skill-based selection |
| AssignmentService | Coordinate the task assignment use case | Change workflow |
| TaskRepository | Read and persist tasks | Change storage implementation |
| NotificationService | Deliver notifications | Change SMS or email provider |
| ReportService | Prepare operational reports | Add report metrics |
| Logging infrastructure | Record operational information | Change log output or collection |

Logging calls inside a service do not automatically violate SRP. Implementing a whole logging mechanism inside every service would mix concerns and duplicate work.

For assignment, the application service coordinates the workflow, a domain object enforces valid task state changes, and the allocation policy handles employee selection. The repository must ensure related writes are atomic where appropriate. A notification worker can deliver a recorded event after commitment.

Do not separate rules that must remain consistent just to make classes smaller. Task state and employee capacity must be protected together during assignment. If they are stored in separate services, coordination and failure recovery must be explicitly designed. See [Employee Task LLD](../backend-system-design/employee-task-lld.md).

### Another real-world example — Voter management

Consider a voter-management module that registers voter records, sends SMS, exports reports and prepares analytics.

| Poor design | Better separation |
| --- | --- |
| VoterService contains registration implementation | VoterService owns voter-management rules |
| VoterService directly calls SMS-provider APIs | SmsService owns delivery |
| VoterService creates export files | ReportService owns export formatting |
| VoterService calculates dashboard statistics | AnalyticsService owns aggregation |

These are suggested boundaries for a hypothetical application, not a claim that a particular project is implemented this way. Even when all operations use voter data, they may change for different reasons.

### SRP in Spring Boot applications

A common way to separate responsibilities is layered architecture.

| Layer/component | Responsibility |
| --- | --- |
| Controller | HTTP request/response handling, request validation and status mapping |
| Service | Business use case and workflow coordination |
| Repository | Data access and persistence |
| Domain class | State and related business rules |
| Notification component | Communication with external delivery systems |

For example, an Employee API receives an HTTP request to create an employee.

1. The controller accepts the request and delegates to the service.
2. The service checks business rules.
3. The repository saves the employee.
4. The service returns the result.
5. The controller maps the result to an HTTP response.

The controller does not need SQL; the repository does not need HTTP status codes.

There can still be SRP violations inside each layer. A single `EmployeeService` implementing salary calculation, attendance reporting, user authentication, PDF generation and external email-provider logic may need further separation.

In Spring, constructor injection allows the container to supply dependencies to a service. Having `@Service`, `@Repository` or `@RestController` annotations does not automatically make the design follow SRP.

See [SOLID overview](index.md) and the [Employee Task LLD lab](../backend-system-design/employee-task-lld.md) for the connection between these boundaries and the other principles.

### Disadvantages and trade-offs

Too much separation can create unnecessary complexity.

- More classes can make a small feature harder to navigate.
- More dependencies need to be configured and understood.
- Hiding a simple calculation behind several layers may make the code harder to read.
- Splitting related domain rules between many services may make it difficult to enforce valid state.

For instance, a calculator with methods to calculate subtotal, discount and total can keep those methods together if they all belong to the same invoice pricing responsibility.

Use SRP to improve cohesion and reduce independent change pressure. Avoid splitting code merely to reach a particular number of lines, methods or classes.

## Common Traps

| Misunderstanding | Correct understanding |
| --- | --- |
| SRP means one method per class. | Multiple related methods can belong together. |
| A service calling several components violates SRP. | It can coordinate one use case without implementing their internal logic. |
| Every method needs an interface and its own class. | Extract only meaningful independent responsibilities. |
| All methods using the same entity must be together. | Shared data does not imply shared reasons to change. |
| Layered architecture guarantees SRP. | Each component still needs a cohesive responsibility. |
| SRP means a change always touches exactly one class. | Changes spanning shared contracts or business workflows may affect several classes. |
| SRP means every class must be a separate microservice. | Class/module boundaries and network/deployment boundaries are different decisions. |

### Practical exercise — identify the change reasons

An invoice processing class calculates discounts, writes an invoice to the database and creates a PDF. Identify which code should change when the discount policy, database schema or PDF layout changes.

**Solution:** Separate the pricing policy, persistence and output formatting. Keep one application service to coordinate the invoice workflow. Do not split the pricing calculation into unnecessary classes if its rules need to change together.

## Interview Answer

**What is the Single Responsibility Principle?**

> SRP means a class should have one clear responsibility and one main reason to change. For example, in an invoice application, calculation, database persistence and printing can change independently, so I separate them into focused components. The service coordinates the workflow. This makes the code easier to maintain and test.

**Does SRP mean one method per class?**

> No. A class can have many methods if they belong to the same responsibility. The reason to change matters more than the number of methods.

**How would you apply SRP in a Spring Boot project?**

> I keep HTTP handling in the controller, business rules and use-case coordination in services, and data access in repositories. If an employee service also implements report formatting or notification delivery, I separate those responsibilities when they change independently.

## Quick Revision

- SRP = Single Responsibility Principle.
- One clear responsibility; one main source of change.
- Keep related behavior and business invariants together.
- Separate business rules, persistence and communication when they evolve independently.
- A coordinator can delegate several steps and still follow SRP.
- SRP improves cohesion, maintainability and testability.
- Avoid God classes and unnecessary fragmentation.
- SRP is not the same as dependency injection, layered architecture or microservices.

**Reference:** [Robert C. Martin — The Single Responsibility Principle](https://blog.cleancoder.com/uncle-bob/2014/05/08/SingleReponsibilityPrinciple.html).

[Next: Part 1.3 — Open/Closed Principle](03-open-closed-principle.md)

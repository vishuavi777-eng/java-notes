# SOLID Principles Roadmap

SOLID helps us design software that is easy to understand, change, extend and test.

Before we study all five principles, we need to understand why they exist. Otherwise, we may know the definitions but not know when to apply them in a real project.

## Definition

### 1. What is SOLID?

SOLID is a group of five object-oriented design principles. They help developers organize classes, define responsibilities and manage dependencies. Robert C. Martin (Uncle Bob) popularized these principles; Michael Feathers proposed the SOLID acronym. [Background reading](https://baerbak.cs.au.dk/book/ed2-part5.pdf#page=44).

For example, suppose we develop an Employee Task Management System. Initially, the application has only one task allocation rule. Later, the business needs automatic allocation based on employee workload, skill and availability. If we write all these rules inside one large service class, every new requirement may make that class harder to maintain.

SOLID helps us design the application so that changes are easier to manage.

### 2. What does SOLID stand for?

| Letter | Principle | Main idea |
| --- | --- | --- |
| S | Single Responsibility Principle (SRP) | Keep related responsibilities together; separate unrelated reasons to change. |
| O | Open/Closed Principle (OCP) | Design stable behavior so that new variations can be added through suitable extension points. |
| L | Liskov Substitution Principle (LSP) | An implementation must respect the behavior promised by its parent type or interface. |
| I | Interface Segregation Principle (ISP) | A client should not be forced to depend on operations it does not need. |
| D | Dependency Inversion Principle (DIP) | High-level business logic and implementation details should depend on suitable abstractions. |

Do not try to memorize every principle now. First understand the problems they solve. We will study each principle separately with Java code.

## Why It Matters

### 3. Why SOLID is important

Imagine we write a single class to manage all task-related operations:

```java
class TaskManager {

    void scheduleTask() {
        // Decide when a task should run.
    }

    void executeTask() {
        // Execute the task.
    }

    void logTask() {
        // Record execution details.
    }

    void notifyUser() {
        // Send a notification.
    }

    void saveToDatabase() {
        // Store the task in the database.
    }
}
```

This is a class structure for understanding the problem, not a complete application.

At first, this class may appear simple. However, notice how many different things it handles.

| Method | Responsibility | Example of a future change |
| --- | --- | --- |
| scheduleTask() | Scheduling | Change daily scheduling rules |
| executeTask() | Task execution | Add a new execution rule |
| logTask() | Logging | Change log format or logging library |
| notifyUser() | Communication | Add SMS alongside email |
| saveToDatabase() | Persistence | Change the database schema or storage implementation |

These requirements can come from different parts of the business. For example, the notification provider can change without changing the scheduling rule. The database implementation can change without changing the task execution rule.

When these independent details live inside the same class, we repeatedly modify that class. It becomes harder to understand which changes affect which behavior. Testing scheduling may also become difficult if it directly creates database or email components.

This is one example of poor separation of responsibilities. A class is not wrong simply because it has five methods. The problem is that it owns several unrelated reasons to change.

### 4. What SOLID solves

#### Low coupling

Coupling means the degree to which one component depends on another.

Suppose a scheduler directly creates an EmailService. EmailService directly creates an SMSService, which depends on a Logger and database implementation. This may create a chain of unnecessary concrete dependencies. Changing one implementation can affect components that should not need to know about it.

A better design is to give the scheduler a NotificationService interface, with an email or SMS implementation provided by the application.

The scheduler still depends on a notification capability. We have not removed the dependency completely. We have reduced its knowledge of implementation details. It no longer needs to know how SMTP works or which provider sends the message.

#### High cohesion

Cohesion describes how closely the responsibilities within a component are related.

Consider a UserService that authenticates users, sends email, generates sales reports and writes application logs. These are different kinds of work.

A possible design is:

| Component | Responsibility |
| --- | --- |
| UserService | User-related business operations |
| EmailService | Send email |
| ReportService | Generate business reports |
| LoggingService | Record operational information when a dedicated logging abstraction is justified |

This does not mean every method needs its own class. Methods such as createUser(), updateUser() and deactivateUser() can belong to the same service when they support one coherent responsibility.

#### Easy extensibility

Extensibility means adding new functionality without making unnecessary changes to stable code.

For example, a payment system may initially support card, UPI and net banking. Later, it needs wallet payments. If every payment-specific rule is inside PaymentService, the service must change for every new payment method.

An abstraction for payment behavior can help us add a new implementation without rewriting the existing payment workflow. We will implement this in the next example.

#### Better testability

Testability means that we can verify the behavior of a component without setting up unrelated parts of the application.

For example, an EmployeeService may use an EmployeeRepository and NotificationService. In a unit test, we can supply a fake repository and a mock notification service rather than connecting to a real database or email server.

This lets us test employee business rules separately. Integration tests are still needed to verify the real database and notification integrations.

## Core Example

### How SOLID connects with OOP

OOP provides features such as encapsulation, abstraction, inheritance and polymorphism. SOLID gives us guidance about how to use these features.

| OOP concept | How it helps |
| --- | --- |
| Encapsulation | Keeps internal data and rules inside the class that owns them. |
| Abstraction | Defines what collaborators need to know without exposing unnecessary details. |
| Polymorphism | Allows different implementations to provide behavior through the same contract. |
| Inheritance | Allows subtypes to share behavior, but their behavior must respect the parent contract. |

OOP gives us the tools. SOLID helps us make design decisions with those tools.

### 5. How SOLID connects with Design Patterns

Design principles tell us what kind of design problem to avoid. Design patterns describe common ways to solve recurring design problems.

Patterns can support SOLID principles, but they are not automatically correct implementations of SOLID.

| Design pattern | Related principle | Example |
| --- | --- | --- |
| [Strategy](../design-patterns/04-strategy-pattern.md) | OCP, DIP | Add another task allocation algorithm. |
| [Factory Method](../design-patterns/02-factory-method-pattern.md) | OCP, DIP | Separate object creation from the business operation. |
| [Observer](../design-patterns/05-observer-pattern.md) | OCP | Register another reaction to an event without changing the publisher. |
| [Decorator](../design-patterns/06-decorator-pattern.md) | OCP, LSP | Add behavior around an existing component while preserving its contract. |
| [Adapter](../design-patterns/07-adapter-pattern.md) | DIP | Connect a third-party API to an interface used by business logic. |


### 6. Real Example Without SOLID

Suppose we need a simple payment service that supports card, UPI and net banking.

For this learning example, payment processing is represented by a console message. No real payment is performed.

Save the following complete program as `PaymentBeforeDemo.java`.

```java
class PaymentService {

    void pay(String type) {
        if ("CARD".equals(type)) {
            System.out.println("Card payment");
        } else if ("UPI".equals(type)) {
            System.out.println("UPI payment");
        } else if ("NETBANKING".equals(type)) {
            System.out.println("Net banking payment");
        } else {
            throw new IllegalArgumentException("Unsupported payment type");
        }
    }
}

public class PaymentBeforeDemo {

    public static void main(String[] args) {
        PaymentService service = new PaymentService();

        service.pay("CARD");
        service.pay("UPI");
        service.pay("NETBANKING");
    }
}
```

**Output**

```text
Card payment
UPI payment
Net banking payment
```

**How the code works**

1. The caller creates a PaymentService.
2. It passes a payment type to the pay() method.
3. PaymentService checks the type using if-else conditions.
4. The matching block executes.
5. An unknown type is rejected instead of being silently ignored.

**Problem with this design**

Now imagine we need to add wallet or PayPal payment. We must edit the pay() method to add another branch for each new payment type.

With three simple cases, this design is understandable. It is not automatically a bad design. The problem appears when each payment method has its own validation rules, provider request, error handling and retry behavior. The conditional blocks become larger, and payment-specific details become mixed with the common workflow.

Changing a stable method repeatedly also increases the amount of existing behavior we need to check again.

### 7. Real Example With SOLID

We can use polymorphism to separate each payment behavior from the common payment service. This is a simple example of the Strategy design pattern.

Save the following complete program, separately from the previous example, as `PaymentAfterDemo.java`.

```java
import java.util.Objects;

interface PaymentStrategy {
    void pay();
}

class CardPayment implements PaymentStrategy {

    @Override
    public void pay() {
        System.out.println("Card payment");
    }
}

class UPIPayment implements PaymentStrategy {

    @Override
    public void pay() {
        System.out.println("UPI payment");
    }
}

class NetBankingPayment implements PaymentStrategy {

    @Override
    public void pay() {
        System.out.println("Net banking payment");
    }
}

class PaymentService {

    private final PaymentStrategy strategy;

    PaymentService(PaymentStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }

    void pay() {
        strategy.pay();
    }
}

// A new payment method, added after the original design.
class WalletPayment implements PaymentStrategy {

    @Override
    public void pay() {
        System.out.println("Wallet payment");
    }
}

public class PaymentAfterDemo {

    public static void main(String[] args) {
        PaymentService cardService =
                new PaymentService(new CardPayment());

        PaymentService upiService =
                new PaymentService(new UPIPayment());

        PaymentService bankingService =
                new PaymentService(new NetBankingPayment());

        cardService.pay();
        upiService.pay();
        bankingService.pay();

        PaymentService walletService =
                new PaymentService(new WalletPayment());

        walletService.pay();
    }
}
```

**Output**

```text
Card payment
UPI payment
Net banking payment
Wallet payment
```

#### Step 1 — Define an abstraction

PaymentStrategy is an interface. It specifies the operation that every supported payment method must provide. PaymentService does not need to know the concrete implementation.

#### Step 2 — Implement the payment strategies

CardPayment, UPIPayment and NetBankingPayment implement the same interface. Each class owns its payment-specific behavior. In the demo they only print messages; in a real application they may use different payment-provider APIs.

#### Step 3 — Provide the dependency

The caller passes a PaymentStrategy object to the PaymentService constructor. This is called constructor injection. The final field keeps the strategy reference fixed for the lifetime of that service instance. Objects.requireNonNull rejects a missing dependency at construction time.

We are using normal Java. Spring is not required for constructor injection.

#### Step 4 — Execute the payment

When cardService.pay() executes, it calls strategy.pay(). Because the actual object is CardPayment, Java calls the CardPayment implementation. This is runtime polymorphism. The same PaymentService code can work with other PaymentStrategy implementations.

#### Step 5 — Add a new payment type

WalletPayment implements PaymentStrategy. The application creates a PaymentService with that implementation. The existing PaymentService, CardPayment, UPIPayment and NetBankingPayment classes do not need to change.

The application still needs to select the correct implementation. The demo does this in main(). A real application may use a factory, a registry or Spring configuration. Adding a new registration or updating configuration is normal; OCP does not mean that no source file can ever change.

#### Try both examples

Compile and run the programs in separate directories because both declare a class named PaymentService.

```bash
# In the before-example directory:
javac PaymentBeforeDemo.java
java PaymentBeforeDemo

# In the after-example directory:
javac PaymentAfterDemo.java
java PaymentAfterDemo
```

#### What improved?

| Aspect | Before | After |
| --- | --- | --- |
| PaymentService | Knows each payment-specific branch | Delegates to PaymentStrategy |
| New payment behavior | Edit central method | Add another implementation and configure selection |
| Testing | Test branches through one service | Test each strategy and the service separately |
| Dependency | Direct knowledge of payment types | Depends on a shared abstraction |
| Code size | Fewer classes | More classes, but clearer boundaries when behavior varies |

The second design is useful when payment behavior actually changes or grows. For a fixed set of simple operations, the first design may be sufficient.

The example illustrates SRP (separate payment-specific behavior), OCP (add another strategy), DIP (the service depends on a useful abstraction) and constructor injection. LSP and ISP still require their own attention: each strategy must honor the agreed payment contract, and the interface should not expose operations its clients do not need.

## Deep Dive

### 8. SOLID helps large systems

SOLID is useful in Spring applications, Android applications, microservices and other large systems where different parts of the code change frequently.

It also applies within a single service or class design. You do not need microservices to use SOLID, and dividing an application into microservices does not automatically make its design good.

<span id="9-where-you-already-used-solid-unknowingly"></span>

### 9. Where these principles appear in real projects

#### Automation system / Employee Task Management

An automation system may have daily scheduling, employee allocation, notification, reporting and database operations. A sensible structure is:

| Component | Responsibility |
| --- | --- |
| TaskScheduler | Detect when tasks need to be created or assigned. |
| AssignmentService | Coordinate the task assignment use case. |
| AllocationPolicy | Choose an eligible employee based on the configured business rule. |
| TaskRepository | Read and save task data while protecting required data rules. |
| NotificationService | Deliver task notifications. |
| ReportService | Generate reports from task information. |

The AssignmentService should not contain every scheduling algorithm, SQL detail or email provider implementation. However, it can coordinate several collaborators as part of one business use case.

For a production application, the database must also enforce atomic assignment and capacity rules. If notification must survive a process crash after the transaction commits, an outbox and a separate delivery worker can be used. These are additional reliability requirements, not consequences automatically provided by SOLID. See [Employee Task LLD](../backend-system-design/employee-task-lld.md).

#### Android network layer

A network module may configure the HTTP client, a JWT interceptor may attach an access token to a request, and an error handler may convert failures into application-friendly errors. These are different responsibilities. Separating them makes it easier to change authentication or error handling without rewriting every API call.

#### Spring Boot layered architecture

In Spring Boot, a Controller receives HTTP requests, a Service coordinates business operations, and a Repository handles persistence. This layering can support SRP when the boundaries are meaningful.

Spring can also provide a service with dependencies through its constructor. For example, an interface used by a business service can have a database-backed implementation in production and an in-memory implementation during a unit test.

Dependency injection is a technique for supplying dependencies. Dependency inversion is a design principle about the direction of source-code dependencies. Injecting a concrete class does not automatically satisfy DIP. See [Spring dependency injection](../spring/core/dependency-injection.md) and the [Spring Framework reference](https://docs.spring.io/spring-framework/reference/7.0/core/beans/dependencies/factory-collaborators.html).

## Common Traps

- A large class does not automatically violate SRP; small classes can also have unrelated responsibilities.
- OCP does not prohibit fixing bugs, improving existing code or changing configuration.
- LSP is about correct behavior, not simply whether a subclass compiles.
- ISP does not mean creating a separate interface for every single method.
- Adding @Autowired, @Service or an interface does not automatically make a program SOLID.
- Do not introduce unnecessary patterns or abstractions when a simple design meets the requirement.
- A SOLID design does not automatically guarantee thread safety, correct transactions or high performance. Those require separate design and testing.

## Interview Answer

### 10. Important interview point

**What are SOLID principles, and why are they used?**

SOLID is a set of five object-oriented design principles. They help us keep responsibilities clear, reduce unnecessary coupling and make code easier to extend, understand and test.

For example, in a payment service, I can use different payment strategies instead of putting every payment method inside one large if-else block. This lets me introduce another payment method without changing the stable payment workflow. I apply SOLID according to the actual design problem, rather than creating interfaces and classes unnecessarily.

### Important interview tip

**Which SOLID principles can we see in Spring Boot?**

SRP can guide the separation of controller, service and repository responsibilities. DIP can guide dependencies between business logic and persistence or external APIs. Spring supports constructor injection, which helps provide these dependencies. There is no single universally most-used principle.

## Quick Revision

<span id="short-notes-for-your-separate-notes"></span>

### Full SOLID Summary

| Principle | Remember |
| --- | --- |
| SRP | One main reason to change. |
| OCP | Open for extension, closed for unnecessary modification of stable behavior. |
| LSP | Implementations respect the behavior promised by the abstraction. |
| ISP | Clients depend only on operations they need. |
| DIP | Depend on suitable abstractions rather than tying business logic to implementation details. |

[Separate interview revision notes](../quick-revision/design-patterns-solid.md)

### 11. Order we will study

1. [Single Responsibility Principle](02-single-responsibility-principle.md) — responsibility, reasons to change and before/after examples.
2. [Open/Closed Principle](03-open-closed-principle.md) — extension, polymorphism and strategy selection.
3. [Liskov Substitution Principle](04-liskov-substitution-principle.md) — contracts, subtype behavior and broken assumptions.
4. [Interface Segregation Principle](05-interface-segregation-principle.md) — focused interfaces and client needs.
5. [Dependency Inversion Principle](06-dependency-inversion-principle.md) — direction of dependencies, dependency injection and testability.
6. [SOLID in a Real Spring Boot Application](07-solid-in-spring-boot.md) — apply all five principles to a complete Task Assignment API with code and tests.

In each lesson, study the definition, problem without the principle, improved Java implementation, explanation of the execution flow, real-world project connection, common mistakes and practical trade-offs.

Continue to [Single Responsibility Principle](02-single-responsibility-principle.md) after understanding this introduction.

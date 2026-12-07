# Open Closed Principle

**Part 1.3 — SOLID Principles**

[Previous: Single Responsibility Principle](02-single-responsibility-principle.md) · [Next: Liskov Substitution Principle](04-liskov-substitution-principle.md)

## Definition

The Open/Closed Principle (OCP) is the second principle of SOLID.

> Software entities should be open for extension, but closed for modification.

A software entity can be a class, module or component.

**Open for extension:** We should be able to add new behavior to a component.

**Closed for modification:** We should not need to repeatedly change its stable logic when adding a new variant of behavior that it was designed to support.

For example, suppose a payment application supports card and UPI payments. If we want to add a new payment provider, we should ideally add a new implementation without changing the existing payment processing workflow.

### What is an extension point?

An extension point is a place in the design where we can provide different behavior through an agreed contract. In Java, an interface is a common way to define such a contract.

The component that uses the interface knows **what operation to perform**, while the concrete implementation knows **how to perform it**.

| Stable part | Variable part |
| --- | --- |
| Payment workflow | Payment method |
| Task execution workflow | Type of task |
| Logging service | Destination of logs |
| Employee assignment workflow | Employee selection algorithm |

OCP is always relative to a particular kind of change. A payment service can be closed against the addition of payment methods, but it may still need to change if the business changes the payment workflow itself.

## Why It Matters

### Example 1 — Payment processing without OCP

In the [SOLID introduction](index.md), we used a payment service to understand the principles together. Here we focus on what happens when a new payment method is requested and how the application can select it at runtime.

Save the following program as `PaymentBefore.java`.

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
            throw new IllegalArgumentException(
                    "Unsupported payment type: " + type);
        }
    }
}

public class PaymentBefore {

    public static void main(String[] args) {
        PaymentService service = new PaymentService();

        service.pay("CARD");
        service.pay("UPI");
        service.pay("NETBANKING");
    }
}
```

Output:

```text
Card payment
UPI payment
Net banking payment
```

All the examples on this page simulate payment or infrastructure operations with console messages. They do not transfer money, contact payment providers or deliver real messages.

### What happens when we add PayPal?

The application needs another condition in the existing method:

```java
else if ("PAYPAL".equals(type)) {
    System.out.println("PayPal payment");
}
```

This fragment must be inserted before the final `else` in the previous program.

Later, if wallet payments or another provider are introduced, the same method must change again.

This method has a changing responsibility: it knows both the common payment entry point and the internal behavior of every payment option.

### Problems with this design

- **Growing complexity:** Each payment provider may eventually require its own API call, validation and response handling.
- **Regression risk:** A modification to one payment branch can accidentally change an existing branch.
- **Testing:** Changes to this central method should be checked against all existing payment options.
- **Coupling:** The service has direct knowledge of every payment implementation.

With a few fixed, simple cases, this conditional is not necessarily a problem. The need for an extension point becomes clearer when payment-specific behavior grows or changes independently.

## Core Example

### Solution — Use abstraction and polymorphism

We can separate each payment method into its own class.

#### Step 1 — Define the common contract

```java
interface Payment {
    void pay();
}
```

Every implementation must provide the `pay()` operation. The caller does not need to know the implementation details.

This is a minimal learning contract. A real payment contract must also specify the request, amount, currency, result, failure behavior and idempotency requirements.

#### Step 2 — Create the implementations

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("Card payment");
    }
}

class UpiPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("UPI payment");
    }
}

class NetBankingPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("Net banking payment");
    }
}
```

Each class can provide its own implementation of the same operation.

#### Step 3 — Let PaymentService depend on the common contract

```java
class PaymentService {

    void processPayment(Payment payment) {
        payment.pay();
    }
}
```

Instead of checking a string and deciding which payment algorithm to execute, the service delegates to the supplied object.

#### Step 4 — Add new behavior

```java
class PaypalPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("PayPal payment");
    }
}
```

We did not change `PaymentService`, `CardPayment`, `UpiPayment` or `NetBankingPayment`. We added a new implementation of the existing contract.

#### Step 5 — Run the application

Combine the previous four code blocks and the following class in a file named `PaymentAfter.java`. Use a separate directory from `PaymentBefore.java` because both examples define `PaymentService`.

```java
public class PaymentAfter {

    public static void main(String[] args) {
        PaymentService service = new PaymentService();

        service.processPayment(new CardPayment());
        service.processPayment(new UpiPayment());
        service.processPayment(new NetBankingPayment());
        service.processPayment(new PaypalPayment());
    }
}
```

Output:

```text
Card payment
UPI payment
Net banking payment
PayPal payment
```

Compile and run each program in its own directory:

```bash
javac PaymentBefore.java
java PaymentBefore

# In the second directory:
javac PaymentAfter.java
java PaymentAfter
```

### How does Java know which pay() method to execute?

When we call `service.processPayment(new CardPayment())`:

1. Java creates a CardPayment object.
2. The object reference is passed to a parameter whose declared type is Payment.
3. The expression `payment.pay()` calls an instance method declared by the interface.
4. At runtime, Java invokes the implementation provided by the actual CardPayment object.

When we pass a PaypalPayment object, the same service code calls PaypalPayment.pay() instead.

This is **runtime polymorphism**. The service does not need to know the concrete class to execute its behavior.

| Before OCP | After applying OCP |
| --- | --- |
| Service selects and implements payment branches | Service delegates payment behavior |
| Add PayPal by editing the central method | Add PaypalPayment and supply it to the service |
| Existing implementations share a method | Each payment has its own implementation |
| Test each branch through the service | Test each implementation and delegation separately |

### Is adding a new line in main() a violation of OCP?

No. Some part of the application must know which concrete implementation to instantiate or select.

In our example, main() assembles the application. This is an example of a **composition root**: the part of the application where dependencies are created and connected.

OCP protects the stable service against the intended change. It does not promise that every other file remains unchanged.

## Deep Dive

<a id="practical-extension"></a>

### Practical extension — Runtime selection with a registry

In a web application, a client generally sends a payment method such as CARD or UPI, not a Java object. We still need selection logic.

One option is a factory containing a small switch. Another is a registry: a map from a payment identifier to an implementation.

The following example expands the earlier design. Each implementation declares its own identifier. The service receives the available implementations and builds the lookup map once.

Save it as `PaymentRegistryDemo.java` in a separate directory.

```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;

interface Payment {
    String type();
    void pay();
}

class CardPayment implements Payment {

    public String type() {
        return "CARD";
    }

    public void pay() {
        System.out.println("Card payment");
    }
}

class UpiPayment implements Payment {

    public String type() {
        return "UPI";
    }

    public void pay() {
        System.out.println("UPI payment");
    }
}

// A new implementation.
class PaypalPayment implements Payment {

    public String type() {
        return "PAYPAL";
    }

    public void pay() {
        System.out.println("PayPal payment");
    }
}

class PaymentService {

    private final Map<String, Payment> payments;

    PaymentService(List<Payment> implementations) {
        Map<String, Payment> registry = new HashMap<>();

        for (Payment payment : implementations) {
            String type = payment.type();

            if (type == null || type.isBlank()) {
                throw new IllegalArgumentException(
                        "Payment type must not be blank");
            }

            if (registry.putIfAbsent(type, payment) != null) {
                throw new IllegalArgumentException(
                        "Duplicate payment type: " + type);
            }
        }

        this.payments = Map.copyOf(registry);
    }

    void processPayment(String type) {
        Payment payment = type == null ? null : payments.get(type);

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Unsupported payment type: " + type);
        }

        payment.pay();
    }
}

public class PaymentRegistryDemo {

    public static void main(String[] args) {
        PaymentService service = new PaymentService(
                List.of(new CardPayment(),
                        new UpiPayment(),
                        new PaypalPayment()));

        service.processPayment("CARD");
        service.processPayment("UPI");
        service.processPayment("PAYPAL");

        try {
            service.processPayment("UNKNOWN");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        try {
            new PaymentService(
                    List.of(new CardPayment(), new CardPayment()));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
```

Output:

```text
Card payment
UPI payment
PayPal payment
Unsupported payment type: UNKNOWN
Duplicate payment type: CARD
```

#### Execution flow

1. The application creates the supported implementations.
2. Constructor injection supplies the list to PaymentService.
3. The constructor maps each type to its implementation.
4. The map is made unmodifiable so its registrations are not accidentally changed later.
5. When a request arrives, processPayment() finds the implementation by type.
6. The service delegates to it. An unsupported type is explicitly rejected.

The registry rejects duplicate identifiers during construction. Otherwise, one provider could silently replace another.

The example uses exact, case-sensitive identifiers. The API must define these identifiers consistently. If the API accepts different letter cases or extra spaces, define normalization and apply it to both registrations and lookup keys.

When adding a new payment type, we add the class and register the object in the list. The processing method still does not change.

Notice that this design still uses conditions. The checks validate the contract, not choose a hard-coded algorithm for every provider.

#### Does the registry have to be dynamic?

No. For most applications, building an immutable registry at startup is enough. Adding a new class normally still requires building and deploying a new application version. OCP does not require loading plugins into a running JVM.

A mutable runtime registry has additional concerns such as synchronization, provider lifecycle and safe removal. Use it only if runtime changes are an actual requirement.

### Factory vs registry vs direct injection

| Approach | When useful | What changes for a new implementation |
| --- | --- | --- |
| Direct constructor or method injection | A caller already knows which implementation it needs | Caller's dependency configuration |
| Factory with a switch | A small, known set of options | Factory selection branch |
| Registry keyed by type | Many independently added options | New implementation and registration |
| Dependency injection container | Managed application with discoverable components | New bean and any required configuration |

A factory can keep concrete creation logic out of the business service even if its own switch must change. That is useful separation, although the factory is not closed against new variants. The [Factory Method pattern](../design-patterns/02-factory-method-pattern.md) is different from a simple factory with a switch.

### Example 2 — Logging

Suppose applications need to log messages to files or databases.

This is a possible initial design:

```java
class Logger {

    void log(String type, String message) {
        if ("FILE".equals(type)) {
            System.out.println("Logging to file: " + message);
        } else if ("DATABASE".equals(type)) {
            System.out.println("Logging to database: " + message);
        } else {
            throw new IllegalArgumentException("Unknown logger");
        }
    }
}
```

Adding cloud logging, Kafka-based delivery or another destination would require another branch if this class owns that delivery logic.

Instead, separate the destinations behind a contract. Save the following as `LoggerDemo.java`.

```java
interface Logger {
    void log(String message);
}

class FileLogger implements Logger {

    public void log(String message) {
        System.out.println("Logging to file: " + message);
    }
}

class DatabaseLogger implements Logger {

    public void log(String message) {
        System.out.println("Logging to database: " + message);
    }
}

class CloudLogger implements Logger {

    public void log(String message) {
        System.out.println("Logging to cloud: " + message);
    }
}

class LogService {

    void process(Logger logger) {
        logger.log("Application started");
    }
}

public class LoggerDemo {

    public static void main(String[] args) {
        LogService service = new LogService();

        service.process(new FileLogger());
        service.process(new DatabaseLogger());
        service.process(new CloudLogger());
    }
}
```

Output:

```text
Logging to file: Application started
Logging to database: Application started
Logging to cloud: Application started
```

These are simulated destinations. Real logging applications can use established logging frameworks and configurable appenders instead of creating custom infrastructure.

If the application needs to send the same message to several destinations, a composite logger that delegates to multiple Logger objects can provide that new behavior. The LogService does not need a loop or another destination-specific conditional.

### Example 3 — Task automation system

Imagine an automation system that executes email, SMS, customer-service call and report tasks.

Without an extension point, the scheduler may implement each action using a long series of type checks. Every new task action requires another branch.

Use a common task contract if the execution workflow is stable.

Save as `SchedulerDemo.java`.

```java
import java.util.List;

interface Task {
    void execute();
}

class EmailTask implements Task {
    public void execute() {
        System.out.println("Sending email");
    }
}

class SmsTask implements Task {
    public void execute() {
        System.out.println("Sending SMS");
    }
}

class ReportTask implements Task {
    public void execute() {
        System.out.println("Generating report");
    }
}

// New type of task introduced later.
class CallTask implements Task {
    public void execute() {
        System.out.println("Creating call assignment");
    }
}

class Scheduler {

    void runTasks(List<Task> tasks) {
        for (Task task : tasks) {
            task.execute();
        }
    }
}

public class SchedulerDemo {
    public static void main(String[] args) {
        Scheduler scheduler = new Scheduler();

        scheduler.runTasks(List.of(
                new EmailTask(),
                new SmsTask(),
                new ReportTask(),
                new CallTask()));
    }
}
```

Output:

```text
Sending email
Sending SMS
Generating report
Creating call assignment
```

Scheduler only knows that it must execute each supplied task. Adding CallTask did not require changing Scheduler.

This example represents execution, not actual time-based scheduling. A production scheduler must also decide how tasks are scheduled, retried and recorded. Here an exception stops the loop; if the requirement is to continue with other tasks, define and implement that policy explicitly.

### Example 4 — Employee/Task allocation policies

In an Employee/Task system, changing the employee selection algorithm should not require rewriting the complete assignment workflow.

Possible algorithms:

- Least-loaded employee.
- Employee with the highest relevant skill.
- Another eligible selection rule defined later.

The stable contract must say what the selection algorithm guarantees.

In this example, the caller supplies a non-empty list of employees that have already passed eligibility checks. Each policy must return one employee from that list. Equal scores are resolved using the lowest employee ID. For an empty list, the service rejects the request.

Save as `AllocationDemo.java`.

```java
import java.util.Comparator;
import java.util.List;

record Employee(long id, int openTasks, int skill) {}

interface AllocationPolicy {

    // Select one employee from the non-empty eligible list.
    Employee choose(List<Employee> eligible);
}

class LeastLoadedPolicy implements AllocationPolicy {

    public Employee choose(List<Employee> eligible) {
        return eligible.stream()
                .min(Comparator.comparingInt(Employee::openTasks)
                        .thenComparingLong(Employee::id))
                .orElseThrow();
    }
}

class HighestSkillPolicy implements AllocationPolicy {

    public Employee choose(List<Employee> eligible) {
        return eligible.stream()
                .min(Comparator.comparingInt(Employee::skill)
                        .reversed()
                        .thenComparingLong(Employee::id))
                .orElseThrow();
    }
}

class AssignmentService {

    private final AllocationPolicy policy;

    AssignmentService(AllocationPolicy policy) {
        this.policy = policy;
    }

    Employee selectEmployee(List<Employee> eligible) {
        if (eligible.isEmpty()) {
            throw new IllegalArgumentException("No eligible employee");
        }

        Employee selected = policy.choose(List.copyOf(eligible));

        if (selected == null || !eligible.contains(selected)) {
            throw new IllegalStateException(
                    "Policy returned an ineligible employee");
        }

        return selected;
    }
}

public class AllocationDemo {

    public static void main(String[] args) {
        List<Employee> employees = List.of(
                new Employee(101, 1, 70),
                new Employee(102, 3, 95));

        AssignmentService leastLoaded = new AssignmentService(
                new LeastLoadedPolicy());

        AssignmentService highestSkill = new AssignmentService(
                new HighestSkillPolicy());

        if (leastLoaded.selectEmployee(employees).id() != 101
                || highestSkill.selectEmployee(employees).id() != 102) {
            throw new AssertionError("Wrong employee selected");
        }

        System.out.println("Least loaded: "
                + leastLoaded.selectEmployee(employees).id());

        System.out.println("Highest skill: "
                + highestSkill.selectEmployee(employees).id());
    }
}
```

Output:

```text
Least loaded: 101
Highest skill: 102
```

Employee is a Java record (supported in Java 17). The first policy finds the lowest number of open tasks, while the second policy orders by skill from highest to lowest. Both then use employee ID to resolve ties.

The assignment service delegates to the policy. It still protects the selection contract: a policy cannot successfully return a candidate outside the permitted list.

This demonstration selects an employee; it does not reserve capacity or persist an assignment. In a real concurrent system, the selected employee may become unavailable before the assignment is committed. The repository must validate current eligibility and capacity during the atomic write. See the [Employee Task LLD](../backend-system-design/employee-task-lld.md).

### Run the remaining examples

Save the registry, logger, scheduler and allocation examples in separate directories. Compile each complete program using Java 17 or later, for example:

```bash
javac AllocationDemo.java
java AllocationDemo
```

Use the corresponding file and public class names for the other programs.

### Connection with Design Patterns

OCP is a design principle: it describes a desirable property of a component. A design pattern is a reusable approach to a design problem. Several patterns help achieve OCP against particular changes.

| Pattern | Extension made possible | Example |
| --- | --- | --- |
| [Strategy](../design-patterns/04-strategy-pattern.md) | Add a different algorithm | New payment or allocation policy |
| [Decorator](../design-patterns/06-decorator-pattern.md) | Wrap an existing object with additional behavior | Add logging around a payment operation |
| [Observer](../design-patterns/05-observer-pattern.md) | Register another listener | Add a notification listener for task completion |
| [Factory Method](../design-patterns/02-factory-method-pattern.md) | Vary object creation through a creation hook | Create a different implementation in a subclass |

Strategy is a common way of applying OCP. It is not a synonym for OCP, and a pattern does not automatically ensure good extensibility. For example, a strategy interface is only useful when its implementations agree on the contract.

OCP can also be achieved with composition, functions, configuration or stable inheritance hooks. Inheritance alone is not necessary.

### OCP in Spring Boot

Spring can provide the registered implementations to an application service instead of requiring main() to construct the list.

For the PaymentRegistryDemo example, separate Payment, the implementation classes and PaymentService into files in the same application package. Keep the registry logic unchanged. Register the implementations as beans.

The following is a Spring configuration fragment, not a standalone application. It assumes the earlier registry types are in the same package and Spring Boot dependencies are already configured.

```java
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class PaymentConfiguration {

    @Bean
    Payment cardPayment() {
        return new CardPayment();
    }

    @Bean
    Payment upiPayment() {
        return new UpiPayment();
    }

    @Bean
    Payment paypalPayment() {
        return new PaypalPayment();
    }

    @Bean
    PaymentService paymentService(List<Payment> payments) {
        return new PaymentService(payments);
    }
}
```

Spring collects the eligible Payment beans and supplies them as a List to the factory method. PaymentService builds its registry using the business identifiers defined by type(), not Spring bean names.

When we add another implementation, we register another Payment bean. For applications using component scanning, the implementation can instead be registered with @Component in a scanned package. Do not register the same implementation twice by using both approaches.

Spring can also inject a Map with String keys and matching bean values, but those keys represent **bean names**, not necessarily the payment method identifiers in the API. That is why the example uses an explicit type() contract.

See the [Spring Framework documentation on collection injection](https://docs.spring.io/spring-framework/reference/7.0/core/beans/annotation-config/autowired.html).

#### How frameworks provide extension points

| Spring example | Extension mechanism |
| --- | --- |
| [AuthenticationProvider](https://docs.spring.io/spring-security/reference/7.0/servlet/authentication/architecture.html) | ProviderManager delegates authentication to configured providers with the appropriate support and authentication contract. |
| [HttpMessageConverter](https://docs.spring.io/spring/reference/7.0/web/webmvc/message-converters.html) | Registered converters handle supported HTTP body types and media types. |
| Payment integration | Application-defined interface and registered provider implementations. |

In the first two examples, applications can provide or configure compatible implementations without editing the framework's core classes. This does not mean configuration, ordering or compatibility rules can be ignored.

### OCP and the other SOLID principles

- **SRP:** Separates payment-specific implementations from the common workflow.
- **OCP:** Allows another payment variant to extend the supported behavior.
- **LSP:** Requires new implementations to honor the contract expected by clients.
- **DIP:** Allows stable business policy to depend on an abstraction rather than concrete infrastructure.

For example, adding a new payment implementation that claims to succeed but does not actually carry out the agreed operation breaks the contract. Not editing PaymentService is not enough to make the extension correct.

### When should we introduce an abstraction?

Do not start every feature with multiple interfaces, factories and registries.

A simple enum with a switch may be clearer when the set of options is small, fixed and well understood. If the options represent independent algorithms or providers which frequently change, extract them behind a stable contract.

Start with these questions:

1. Which part of this class changes frequently?
2. Are the expected changes additional variants of the same behavior?
3. Do the variants share a meaningful contract?
4. Can the common workflow delegate the variable part?
5. Is the cost of new abstraction justified by the expected changes?

### How to refactor safely

1. Protect the current behavior with tests.
2. Identify the repeated branches that represent independent behavior.
3. Define a contract for the variable operation, including failures.
4. Extract the existing behaviors into implementations.
5. Replace central branch logic with delegation and a suitable selection mechanism.
6. Verify the existing behavior, then add the new implementation.
7. Test the new implementation, its registration, unknown input and contract compliance.

OCP reduces the need to edit existing core logic. It does not remove regression testing.

### Advantages and limitations

| Advantages | Limitations |
| --- | --- |
| Easier addition of new variants | More classes and dependencies to understand |
| Less repeated editing of stable logic | A poorly designed contract can be difficult to extend |
| Better isolation of behavior for testing | Selection and configuration still need validation |
| More flexible application design | New business requirements can still require core changes |

A bug in the stable code should be fixed. A security update should be applied. A significant new business rule may require changing the abstraction itself.

**Closed for modification does not mean frozen forever.**

## Common Traps

| Misunderstanding | Correct understanding |
| --- | --- |
| Every if-else or switch violates OCP. | Conditional logic is useful; the problem is repeated changes for independently evolving variants. |
| We must never modify existing classes. | Fix defects and change contracts when required; protect stable logic from known variations. |
| An interface automatically guarantees OCP. | Clients must delegate and implementations must follow its contract. |
| Adding a new bean means OCP failed. | Registration is normal; the stable core can still remain unchanged. |
| OCP means runtime plugin loading. | New implementations may require a normal rebuild and deployment. |
| OCP and Strategy are the same thing. | OCP is a principle; Strategy is one implementation approach. |

### Solved practice example

Suppose a report application exports PDF and CSV files. Tomorrow it must support Excel.

A suitable design is an Exporter interface, with one implementation per format. The report service generates the report data and delegates export formatting to the selected exporter. Add an Excel implementation and register it without changing the report generation workflow.

If Excel needs information not present in the report data contract, that contract may also need to change. OCP only protects the workflow against the variation its contract supports.

## Interview Answer

**What is the Open/Closed Principle?**

> OCP means a component should be open for extension but closed for modification. For example, I can define a Payment interface and implement card, UPI and PayPal separately. The payment service delegates through the interface, so adding a new payment method does not require changing its existing workflow.

**Does OCP mean that we cannot modify existing code?**

> No. We can fix bugs and change business requirements. The goal is to avoid changing stable logic repeatedly for every new variation.

**How do you select the implementation in Spring Boot?**

> I can inject a list of implementations, build a map using their business identifiers and select the correct implementation from the request. New providers can be registered without adding another branch in the business service.

## Quick Revision

- Open for extension, closed for repeated modification of stable behavior.
- Identify what remains stable and what changes.
- Use an extension contract with polymorphism or composition.
- Add a new implementation; configure how it is selected.
- Keep the contract clear and test every implementation.
- Factory and registry are selection options; Strategy handles algorithm variation.
- Avoid unnecessary abstractions and do not treat all conditionals as violations.

[Next: Part 1.4 — Liskov Substitution Principle](04-liskov-substitution-principle.md)

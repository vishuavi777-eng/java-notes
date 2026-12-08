# Factory Method Pattern

## Definition

Factory Method is a creational design pattern in which a creator defines a method for obtaining a product, and subclasses decide which concrete product to supply.

**Simple Factory** is a related but different design idiom: one factory method selects or creates a product, usually according to an input value.

Both separate object creation from object usage, but their extension mechanisms differ.

| Approach | Who chooses the product? |
| --- | --- |
| Simple Factory | A centralized method, using a condition or registry. |
| GoF Factory Method | A concrete subclass overrides a creation hook. |
| Abstract Factory | An implementation supplies a family of related products. |

In everyday conversations developers often call all of these "Factory Pattern." In an interview, explain which arrangement you mean.

## Why It Matters

### 1. The problem before using a factory

Imagine a payment service that supports UPI, card and net banking.

~~~java
if ("UPI".equals(type)) {
    payment = new UpiPayment();
} else if ("CARD".equals(type)) {
    payment = new CardPayment();
} else if ("NETBANKING".equals(type)) {
    payment = new NetBankingPayment();
} else {
    throw new IllegalArgumentException("Unknown payment type");
}

payment.pay();
~~~

This fragment assumes that payment is a variable of type Payment. There is nothing inherently wrong with this code for a small, fixed set of choices. The problem grows when multiple controllers and services repeat this construction logic or when each payment provider requires different configuration and dependencies.

| Problem | Consequence |
| --- | --- |
| Scattered construction | Multiple callers must change when creation rules change. |
| Concrete dependencies | Each caller knows every implementation. |
| Repeated conditions | Selection rules can become inconsistent. |
| Setup mixed with business processing | A service must understand both creation details and the payment workflow. |
| Embedded construction | Replacing a real implementation with a fake becomes harder. |

Adding Wallet could require editing several callers. A factory centralizes the decision, so the callers can remain unchanged. This improves the Open/Closed Principle at the client boundary, although a switch-based factory itself still changes when a new choice is added.

### 2. Real-life analogy

In a restaurant, a customer requests a dish using its name. The kitchen selects the appropriate ingredients and preparation method. The customer does not need to construct the dish.

This illustrates a Simple Factory. A closer analogy for GoF Factory Method is a common restaurant workflow where each specialized kitchen overrides the step that creates its dish.

The pattern concerns construction or obtaining a product, not the business operation performed with it.

## Core Example

### 3. Simple Factory — payment example

The following complete Java 17 learning example uses print statements instead of performing real payments. Save as PaymentDemo.java.

~~~java
interface Payment {
    void pay();
}

class UpiPayment implements Payment {
    public void pay() {
        System.out.println("UPI Payment");
    }
}

class CardPayment implements Payment {
    public void pay() {
        System.out.println("Card Payment");
    }
}

class NetBankingPayment implements Payment {
    public void pay() {
        System.out.println("Net Banking Payment");
    }
}

final class PaymentFactory {
    private PaymentFactory() {
    }

    public static Payment getPayment(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Payment type required");
        }

        return switch (type) {
            case "UPI" -> new UpiPayment();
            case "CARD" -> new CardPayment();
            case "NETBANKING" -> new NetBankingPayment();
            default -> throw new IllegalArgumentException(
                "Unknown payment type: " + type);
        };
    }
}

public class PaymentDemo {
    public static void main(String[] args) {
        Payment payment = PaymentFactory.getPayment("UPI");
        payment.pay();

        PaymentFactory.getPayment("CARD").pay();
    }
}
~~~

Expected output:

~~~text
UPI Payment
Card Payment
~~~

### 4. How it works internally

1. The caller supplies the payment type.
2. PaymentFactory validates the input.
3. The switch selects the appropriate concrete class.
4. The factory creates that object and returns it through the Payment interface.
5. The caller invokes pay().
6. Java dynamic method dispatch selects the actual object's implementation.

The caller does not need to import or instantiate UpiPayment or CardPayment. It still knows the set of supported input identifiers.

Returning null for an unsupported type would move the error further into the workflow and could cause a NullPointerException. Reject invalid input at the factory boundary, and let an HTTP layer translate an invalid user choice into a suitable client error.

The factory currently creates a new object on every successful call. A factory can instead return cached or managed objects; creating a fresh instance is not a universal requirement.

### 5. Adding another payment method

Add an implementation:

~~~java
class WalletPayment implements Payment {
    public void pay() {
        System.out.println("Wallet Payment");
    }
}
~~~

Then add this branch to the existing switch:

~~~java
case "WALLET" -> new WalletPayment();
~~~

The existing caller workflow does not change. However, PaymentFactory changes. Simple Factory **centralizes** the conditional; it does not eliminate it.

This is often an appropriate trade-off. A short switch for a known set of choices is easier to read than a complex extension framework. Consider a registry or subclass creation hook when concrete choices change independently.

Real payment processing requires an amount, currency and transaction identity, provider integration, failure handling and safe retry semantics. A factory alone provides none of these guarantees.

## Deep Dive

### Simple factory vs Factory Method

### 6. GoF Factory Method — the creation hook

Suppose an automation job always follows a notification workflow:

1. Prepare a notification.
2. Obtain the sender.
3. Send the message.
4. Finish the workflow.

The workflow should remain common, but a particular job needs an email sender or an SMS sender. Instead of putting a switch in the parent workflow, define a creation method that subclasses override.

Save the following as FactoryMethodDemo.java.

~~~java
interface Sender {
    void send(String message);
}

class EmailSender implements Sender {
    public void send(String message) {
        System.out.println("Email: " + message);
    }
}

class SmsSender implements Sender {
    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

abstract class NotificationJob {

    protected abstract Sender createSender();

    public final void run(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message required");
        }

        Sender sender = createSender();
        sender.send(message);
    }
}

class EmailJob extends NotificationJob {
    @Override
    protected Sender createSender() {
        return new EmailSender();
    }
}

class SmsJob extends NotificationJob {
    @Override
    protected Sender createSender() {
        return new SmsSender();
    }
}

public class FactoryMethodDemo {
    public static void main(String[] args) {
        NotificationJob job = new EmailJob();
        job.run("Task assigned");

        NotificationJob smsJob = new SmsJob();
        smsJob.run("Follow-up reminder");
    }
}
~~~

Expected output:

~~~text
Email: Task assigned
SMS: Follow-up reminder
~~~

| GoF participant | Example | Responsibility |
| --- | --- | --- |
| Product | Sender | Common contract |
| Concrete Product | EmailSender, SmsSender | Actual sender implementation |
| Creator | NotificationJob | Common workflow and creation hook |
| Concrete Creator | EmailJob, SmsJob | Override the creation hook |

### 7. Execution flow

The caller selects EmailJob and calls run(). NotificationJob.run() validates the message and invokes createSender(). Because createSender() is overridden, Java executes EmailJob.createSender(). The resulting EmailSender is used through Sender.

To add WhatsApp, introduce WhatsAppSender and WhatsAppJob. NotificationJob.run() does not need to change. Some assembly code must still select or instantiate the appropriate creator.

The protected creation hook allows subclasses to customize the product without exposing that hook as a public client operation. The final run() method prevents subclasses from replacing the common workflow.

If send() throws an exception, run() propagates it; it does not report success or automatically retry. The print-only implementations demonstrate collaboration, not actual message delivery.

This example also resembles Template Method because the parent defines a workflow with a customizable step. Factory Method focuses specifically on the creation step; Template Method focuses on the overall algorithm.

### 8. Simple Factory versus GoF Factory Method

| Aspect | Simple Factory | Factory Method |
| --- | --- | --- |
| Main idea | Centralize selection | Delegate product choice to subclass |
| Extension | Add branch or registry entry | Add concrete creator subclass |
| Structure | Factory and products | Creator hierarchy and products |
| Inheritance required? | No | Typically uses overriding/polymorphic creator |
| Best fit | Straightforward runtime selection | Common creator workflow with varying product creation |
| Cost | Factory may grow | Additional creator classes and inheritance coupling |

A method named create(), getInstance() or getPayment() is not automatically a GoF Factory Method. The design relationship determines the pattern.

### 9. Practical notification factory

For an automation system supporting multiple channels, a simple factory may be sufficient. Reuse Sender, EmailSender and SmsSender from the previous example; add the following classes.

~~~java
class WhatsAppSender implements Sender {
    public void send(String message) {
        System.out.println("WhatsApp: " + message);
    }
}

class PushSender implements Sender {
    public void send(String message) {
        System.out.println("Push: " + message);
    }
}

final class NotificationFactory {
    public Sender getNotification(String channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Channel required");
        }

        return switch (channel) {
            case "EMAIL" -> new EmailSender();
            case "SMS" -> new SmsSender();
            case "WHATSAPP" -> new WhatsAppSender();
            case "PUSH" -> new PushSender();
            default -> throw new IllegalArgumentException(
                "Unsupported channel: " + channel);
        };
    }
}

class NotificationDemo {
    public static void main(String[] args) {
        NotificationFactory factory = new NotificationFactory();
        Sender sender = factory.getNotification("WHATSAPP");
        sender.send("Task assigned");
    }
}
~~~

Expected output: WhatsApp: Task assigned.

The factory selects the implementation; the sender handles delivery behavior. A real provider adapter must handle authentication, provider errors and acceptance versus final delivery. Keep those responsibilities outside the factory.

### 10. Practical role-based dashboard example

In a role-based admin dashboard, Admin, Candidate and Volunteer may require different dashboard services. The factory provides a common access point without mixing all workflows into the controller.

~~~java
interface DashboardService {
    void loadDashboard();
}

class AdminDashboardService implements DashboardService {
    public void loadDashboard() {
        System.out.println("Admin Dashboard");
    }
}

class CandidateDashboardService implements DashboardService {
    public void loadDashboard() {
        System.out.println("Candidate Dashboard");
    }
}

class VolunteerDashboardService implements DashboardService {
    public void loadDashboard() {
        System.out.println("Volunteer Dashboard");
    }
}

final class DashboardServiceFactory {
    public static DashboardService getService(String role) {
        if (role == null) {
            throw new IllegalArgumentException("Role required");
        }

        return switch (role) {
            case "ADMIN" -> new AdminDashboardService();
            case "CANDIDATE" -> new CandidateDashboardService();
            case "VOLUNTEER" -> new VolunteerDashboardService();
            default -> throw new IllegalArgumentException("Invalid role");
        };
    }
}

class DashboardDemo {
    public static void main(String[] args) {
        DashboardService service =
            DashboardServiceFactory.getService("ADMIN");
        service.loadDashboard();
    }
}
~~~

Expected output: Admin Dashboard.

**Important:** service selection is not authorization. A real controller must use an authenticated identity and verified permissions. It must not grant admin access merely because a request contains the string ADMIN. Each service must also enforce the relevant resource-access rules.

Other useful project scenarios include report generator selection, API client construction and meal-plan generator selection. These are proposed design options, not claims that existing systems already use these exact implementations.

### 11. Registry-based factory — extending without a growing switch

When many products are independently registered, a map can separate registration from lookup. A Supplier represents a no-argument operation that obtains a product.

This example reuses Payment and its implementations from section 3. Save the registry and its imports in a separate PaymentRegistry.java file in the same directory.

~~~java
import java.util.Map;
import java.util.function.Supplier;

final class PaymentRegistry {
    private final Map<String, Supplier<Payment>> creators;

    PaymentRegistry(Map<String, Supplier<Payment>> creators) {
        this.creators = Map.copyOf(creators);
    }

    public Payment create(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Payment type required");
        }

        Supplier<Payment> creator = creators.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Unsupported payment: " + type);
        }

        return java.util.Objects.requireNonNull(creator.get(),
            "Creator returned null");
    }
}

class RegistryDemo {
    public static void main(String[] args) {
        PaymentRegistry registry = new PaymentRegistry(Map.of(
            "UPI", UpiPayment::new,
            "CARD", CardPayment::new,
            "NETBANKING", NetBankingPayment::new
        ));

        registry.create("CARD").pay();
    }
}
~~~

Expected output: Card Payment.

A new implementation needs a new registration, not another branch in create(). The calling code is the assembly point. Map.copyOf makes the mapping immutable after construction, but it does not guarantee that arbitrary suppliers or products are thread-safe.

A Supplier can create a fresh product or return a previously managed one. Make the lifecycle explicit in the contract. When constructing a registry from a list, reject duplicate identifiers before inserting them; otherwise one provider may silently replace another.

### 12. Spring Boot — let the container manage dependencies

In Spring Boot, manually constructing a service with new can bypass its injected dependencies, lifecycle management and proxy-based features. Prefer to inject Spring-managed implementations and select a reference when the implementation is already created by the container.

The following is an illustrative Spring Boot 4.1.0 example (requires framework dependencies).

~~~java
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

interface NotificationChannel {
    String id();
    void send(String message);
}

@Component
class EmailChannel implements NotificationChannel {
    public String id() { return "EMAIL"; }

    public void send(String message) {
        System.out.println("Email: " + message);
    }
}

@Component
class SmsChannel implements NotificationChannel {
    public String id() { return "SMS"; }

    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

@Component
class ChannelRegistry {
    private final Map<String, NotificationChannel> channels;

    ChannelRegistry(List<NotificationChannel> available) {
        Map<String, NotificationChannel> registry = new HashMap<>();

        for (NotificationChannel channel : available) {
            String id = channel.id();
            if (id == null || id.isBlank()
                    || registry.putIfAbsent(id, channel) != null) {
                throw new IllegalArgumentException(
                    "Invalid or duplicate channel: " + id);
            }
        }

        if (registry.isEmpty()) {
            throw new IllegalArgumentException("No channels configured");
        }

        channels = Map.copyOf(registry);
    }

    NotificationChannel get(String id) {
        if (id == null || !channels.containsKey(id)) {
            throw new IllegalArgumentException("Unknown channel: " + id);
        }
        return channels.get(id);
    }
}
~~~

Spring discovers the components within its scan scope and supplies the matching channel beans to the registry constructor. A service can then inject ChannelRegistry, call get("EMAIL"), and invoke send().

This is a registry of managed implementations, not GoF Factory Method and not necessarily a factory creating new objects. Adding a component with a unique ID extends the available choices without modifying the registry's lookup method.

Our [SOLID Task Service](../solid-principles/07-solid-in-spring-boot.md) already follows this principle: AssignmentService receives a list of AllocationPolicy beans, validates identifiers and selects a policy. It selects behavior (Strategy); it does not construct policy objects on each request.

The configuration class is the assembly point. Explicitly declared @Bean methods are another way to assemble collaborators. See Spring's [collection injection documentation](https://docs.spring.io/spring-framework/reference/7.0/core/beans/annotation-config/autowired.html).

### 13. Factory-like APIs in Java and frameworks

| API | What it does |
| --- | --- |
| Calendar.getInstance() | Obtains a Calendar appropriate to default or supplied locale/time zone. |
| DriverManager.getConnection(url) | Attempts to obtain a JDBC connection using suitable registered drivers. |
| LoggerFactory.getLogger(MyClass.class) | Obtains an SLF4J logger through its logging provider. |
| Spring BeanFactory.getBean(...) | Obtains a container-managed bean according to its definition and scope. |

These are factory-like APIs, not necessarily GoF Factory Method implementations. A caller does not need to know all construction details. Some may return an existing object rather than a new one.

In an application, prefer a managed DataSource/connection pool instead of opening a new physical database connection directly for every operation. The factory abstraction does not provide pooling on its own.

### 14. Factory versus related patterns

| Pattern | Main intention |
| --- | --- |
| Simple Factory | Centralized product selection or creation |
| Factory Method | Subclass decides product through creation hook |
| [Abstract Factory](14-abstract-factory-pattern.md) | Create related families of products |
| [Builder](03-builder-pattern.md) | Construct a complex product through configurable steps |
| [Strategy](04-strategy-pattern.md) | Select interchangeable business behavior |
| [Singleton](01-singleton-pattern.md) | Control instance count within a scope |

A factory may create a strategy; Strategy explains how that object is used. A factory may also return a shared singleton. These patterns can collaborate rather than compete.

### 15. Advantages, disadvantages and selection guidance

| Advantages | Disadvantages |
| --- | --- |
| Centralizes construction and selection. | Can add unnecessary indirection for simple construction. |
| Client depends on product contract. | Concrete dependencies still exist at the creation boundary. |
| Allows a common workflow to use varying products. | GoF creator hierarchy can increase class count and inheritance coupling. |
| Provides a place to validate supported types. | Registration, lifecycle, configuration and errors require design. |

Use a normal constructor when the client legitimately knows the concrete type and creation is simple. Use Simple Factory for a stable collection of runtime choices. Use a registry for independent registrations. Use GoF Factory Method when a creator's workflow owns a specific overridable product creation step.

A static factory does not automatically improve testability. For business code that needs substitutable creation, inject a factory interface or the product itself. Verify the common product contract and handle creation failure separately from business operation failure.

## Common Traps

- Simple Factory is not the same as GoF Factory Method.
- A switch is not automatically bad design.
- Returning an interface does not make unrelated products behaviorally substitutable.
- Do not return null for an unsupported product unless absence is an explicit contract.
- Do not construct Spring-managed dependencies manually just to introduce a factory.
- Factory does not automatically provide thread safety, authorization or reliable delivery.
- Do not use a factory solely to hide every new expression.

## Interview Answer

**What is Factory Method?**

Factory Method is a creational pattern where a creator defines a product creation method and lets subclasses choose the concrete product. The common workflow works with a product interface, so its business behavior can remain independent of construction details.

**What is the difference between Simple Factory and Factory Method?**

Simple Factory centralizes product selection in a method, often using a switch. GoF Factory Method defines an overridable creation hook. I use a simple factory for small runtime choices and a registry or creator hierarchy when the requirements justify it.

**How would you apply this in your project?**

For a dashboard with Admin, Candidate and Volunteer workflows, I can select the appropriate dashboard service through a common factory or an injected registry. The controller depends on the service contract. Authorization is enforced separately using verified roles and permissions.

## Quick Revision

- Factory concerns obtaining an object; Strategy concerns executing varying behavior.
- Simple Factory centralizes selection; GoF Factory Method delegates a creation hook to subclasses.
- Product interface, concrete product, creator and concrete creator are the main GoF roles.
- A registry makes lookup independent of concrete registration choices.
- Avoid unnecessary factories, null returns and unmanaged Spring objects.
- Calendar, JDBC and LoggerFactory illustrate factory-like APIs.
- Explain the problem, creation boundary, extension mechanism and trade-off.

**Previous:** [Part 2.2 — Singleton Pattern](01-singleton-pattern.md).

**Next:** [Part 2.4 — Builder Pattern](03-builder-pattern.md).

### References

- [Java 17 Calendar](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Calendar.html)
- [Java 17 DriverManager](https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/DriverManager.html)
- [SLF4J LoggerFactory](https://www.slf4j.org/api/org/slf4j/LoggerFactory.html)
- [Spring Framework 7.0 collection injection](https://docs.spring.io/spring-framework/reference/7.0/core/beans/annotation-config/autowired.html)

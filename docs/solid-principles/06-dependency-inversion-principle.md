# Dependency Inversion Principle

**Part 1.6 — SOLID Principles**

[Previous: Interface Segregation Principle](05-interface-segregation-principle.md) · [SOLID overview](index.md)

## Definition

The Dependency Inversion Principle (DIP) is the fifth principle of SOLID.

It has two parts:

- High-level policy and low-level implementation should both depend on abstractions.
- The abstraction should be independent of implementation details; implementations should conform to the abstraction.

In simple technical English, important business logic should not be directly tied to a particular technology or provider. Define a contract for what the business needs, and let the infrastructure implement that contract.

### What are high-level and low-level modules?

| High-level module | Low-level module |
| --- | --- |
| OrderService decides how an order is placed. | A MySQL adapter stores orders. |
| TaskAssignmentService decides whether a task can be assigned. | An HTTP client retrieves employee information. |
| Notification workflow decides when to notify someone. | An email or SMS adapter communicates with a provider. |

High-level means business policy in this context, not necessarily a class higher in an inheritance hierarchy.

Low-level means the concrete technical mechanism that performs the required operation.

### What is a dependency?

A class depends on another type when its code refers to that type, for example through a field, constructor parameter or method call.

There are two different concerns:

- **Source-code dependency:** Which type must a class know about to compile?
- **Runtime collaboration:** Which object actually performs work when the program runs?

DIP changes the direction of source-code dependency. The application may still call the infrastructure at runtime.

## Why It Matters

### Example 1 — OrderService directly depends on MySQL

Suppose an order application saves orders to MySQL.

Save this program as `OrderBefore.java`.

```java
class MySQLDatabase {

    void save(String orderId) {
        System.out.println("MySQL: saved " + orderId);
    }
}

class OrderService {

    private final MySQLDatabase database =
            new MySQLDatabase();

    void saveOrder(String orderId) {
        database.save(orderId);
    }
}

public class OrderBefore {

    public static void main(String[] args) {
        OrderService service = new OrderService();
        service.saveOrder("ORD-101");
    }
}
```

Output:

```text
MySQL: saved ORD-101
```

This is a simulation using console output; it does not connect to a database.

The code works, but OrderService makes two decisions that may belong outside its business logic:

1. It decides which implementation must be used.
2. It creates that implementation itself.

### Problems with this design

| Problem | Explanation |
| --- | --- |
| Tight coupling | The service refers directly to MySQLDatabase. |
| Difficult replacement | Replacing MySQL with another storage adapter requires changing OrderService. |
| Difficult isolated testing | The service controls creation of its own dependency; a test cannot normally supply a fake database. |
| Technical change impact | Provider configuration or construction changes can affect business code. |

If PostgreSQL becomes the required storage technology, the business operation of saving an order may not change. Yet the service must be edited because it knows the concrete implementation.

This is the dependency problem that DIP addresses.

## Core Example

### Correct design using DIP

#### Step 1 — Define a contract

Use an interface that expresses the required operation without defining a storage technology.

```java
interface Database {
    void save(String orderId);
}
```

This minimal Database interface preserves the original learning example. We will improve the naming and domain boundary later.

#### Step 2 — Implement the contract

```java
class MySQLDatabase implements Database {

    public void save(String orderId) {
        System.out.println("MySQL: saved " + orderId);
    }
}

class PostgreSQLDatabase implements Database {

    public void save(String orderId) {
        System.out.println("PostgreSQL: saved " + orderId);
    }
}
```

Both classes support the same operation. Their simulated storage behavior is different.

#### Step 3 — Depend on the abstraction

```java
class OrderService {

    private final Database database;

    OrderService(Database database) {
        this.database = database;
    }

    void saveOrder(String orderId) {
        database.save(orderId);
    }
}
```

OrderService receives the dependency from outside through its constructor. This is constructor injection.

The field has type Database, not MySQLDatabase. The service no longer creates its own storage adapter.

#### Step 4 — Connect the components

Combine the three previous code blocks and the following class in a file named `OrderAfter.java`. Use a different directory from OrderBefore.java because the example types overlap.

```java
public class OrderAfter {

    public static void main(String[] args) {
        Database mysql = new MySQLDatabase();
        OrderService mysqlService = new OrderService(mysql);
        mysqlService.saveOrder("ORD-101");

        Database postgres = new PostgreSQLDatabase();
        OrderService postgresService = new OrderService(postgres);
        postgresService.saveOrder("ORD-102");
    }
}
```

Output:

```text
MySQL: saved ORD-101
PostgreSQL: saved ORD-102
```

The OrderService source code remains the same for both implementations.

### How the code executes

1. main() creates a concrete storage adapter.
2. The adapter is passed into the OrderService constructor.
3. The service stores the reference as a Database.
4. saveOrder() calls database.save().
5. Runtime polymorphism selects the implementation belonging to the actual object.

The service depends on a contract at compile time but uses a concrete object at runtime.

No Spring framework is required for this design.

### Where should new be used?

DIP does not mean we should never use the new keyword.

Concrete objects still need to be constructed. Create and connect infrastructure dependencies in the **composition root**, such as main(), a factory responsible for wiring, or a Spring configuration class.

Using new to create a simple value object inside business logic is usually fine. The concern is directly constructing a replaceable technical dependency that the business logic should not control.

### Real-life analogy — Charger and connector

Think of a device designed to receive power through a compatible USB connector and charging standard.

The device can work with different compatible chargers rather than being designed around one specific wall adapter.

Similarly, a business service uses a stable contract, and different compatible infrastructure implementations can provide the required behavior.

The analogy has limits: compatible connectors do not guarantee identical charging capabilities. In software, the full behavioral contract must also match.

## Deep Dive

### Dependency direction

The important word in DIP is **inversion**.

In the traditional direct-dependency design, the application service depends on the implementation of a lower-level module.

After inversion, the application defines the contract it needs. The infrastructure module depends on and implements that contract.

![Dependency direction](../assets/diagrams/solid-dependency-direction.svg)

Both arrows point toward EmployeeDirectory, the abstraction owned by the business/application layer.

At runtime, AssignmentService still delegates work to the database or HTTP adapter supplied to it. We have not reversed the runtime method call; we have reversed the infrastructure's source-code dependency.

### Why abstraction ownership matters

Simply adding an interface is not always enough.

For example, an interface called MySQLQueryExecutor may still require the service to construct SQL strings, understand database rows or import database-specific classes.

The business logic remains tied to storage technology even though the dependency is technically an interface.

A better contract expresses what the use case needs. For example, OrderRepository could provide save(Order order), while the adapter decides how to persist that order.

| Technology-oriented contract | Business-oriented contract |
| --- | --- |
| executeSql(String sql) | save(Order order) |
| fetchEmployeeHttpResponse(long id) | findEmployee(long id) |
| publishToKafkaTopic(String topic, byte[] value) | publishAssignmentEvent(AssignmentEvent event) |

The same idea applies to payments: OrderService can depend on an application-owned PaymentGateway contract, while RazorpayPaymentGateway or another provider adapter implements it. The payment request and result should express the agreed business meaning, not expose provider SDK types.

A technology-oriented API can be useful inside infrastructure. The concern is exposing its implementation details directly to business policy.

### Example 2 — Business-owned OrderRepository and unit testing

Save as `OrderRepositoryDemo.java`. This example uses in-memory storage to demonstrate the contract; it does not configure actual MySQL/PostgreSQL databases.

```java
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

record Order(String id, String item) {}

interface OrderRepository {
    void save(Order order);
}

class OrderService {

    private final OrderRepository repository;

    OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    void placeOrder(String id, String item) {
        if (id == null || id.isBlank()
                || item == null || item.isBlank()) {
            throw new IllegalArgumentException("Invalid order");
        }

        repository.save(new Order(id, item));
    }
}

class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> orders = new HashMap<>();

    public void save(Order order) {
        orders.put(order.id(), order);
    }

    Optional<Order> find(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    int size() {
        return orders.size();
    }
}

public class OrderRepositoryDemo {

    public static void main(String[] args) {
        InMemoryOrderRepository fake =
                new InMemoryOrderRepository();

        OrderService service = new OrderService(fake);
        service.placeOrder("ORD-101", "Keyboard");

        Order saved = fake.find("ORD-101").orElseThrow();

        if (!saved.item().equals("Keyboard")) {
            throw new AssertionError("Order was not saved correctly");
        }

        System.out.println("Valid order saved");

        try {
            service.placeOrder("ORD-102", "");
            throw new AssertionError("Invalid order accepted");
        } catch (IllegalArgumentException expected) {
            if (fake.size() != 1) {
                throw new AssertionError("Invalid order was saved");
            }
            System.out.println("Invalid order rejected");
        }
    }
}
```

Output:

```text
Valid order saved
Invalid order rejected
```

The service owns order validation. OrderRepository describes the storage operation that the service needs. The fake adapter supplies a simple implementation for isolated testing.

We can test the business rule without starting Spring, opening a database connection or running SQL.

The demo replaces an existing record if the same ID is saved again. Unique creation, idempotency, transactions and concurrent updates require an explicit production contract.

A real SQL adapter must satisfy that contract. Moving from MySQL to PostgreSQL may still involve schema migration, SQL differences, operational work and integration tests. MongoDB or Redis may not provide the same durability, data model or transaction guarantees. DIP isolates the service from unnecessary implementation knowledge; it does not make every storage engine interchangeable.

### Example 3 — Notification system

In a task automation application, a task service may need to notify a user.

Without DIP, the service could construct an SmsService directly. A switch to email or WhatsApp would then change the service's technical dependency.

Instead define a NotificationService contract.

Save as `NotificationDemo.java`.

```java
interface NotificationService {
    void send(String recipient, String message);
}

class SmsNotificationService implements NotificationService {

    public void send(String recipient, String message) {
        System.out.println("SMS to " + recipient + ": " + message);
    }
}

class EmailNotificationService implements NotificationService {

    public void send(String recipient, String message) {
        System.out.println("Email to " + recipient + ": " + message);
    }
}

class WhatsappNotificationService implements NotificationService {

    public void send(String recipient, String message) {
        System.out.println("WhatsApp to " + recipient + ": " + message);
    }
}

class TaskService {

    private final NotificationService notification;

    TaskService(NotificationService notification) {
        this.notification = notification;
    }

    void notifyAssignment(String recipient, long taskId) {
        notification.send(recipient, "Assigned task " + taskId);
    }
}

public class NotificationDemo {

    public static void main(String[] args) {
        TaskService sms = new TaskService(new SmsNotificationService());
        TaskService email = new TaskService(new EmailNotificationService());
        TaskService whatsapp =
                new TaskService(new WhatsappNotificationService());

        sms.notifyAssignment("demo-phone", 101);
        email.notifyAssignment("demo-email", 101);
        whatsapp.notifyAssignment("demo-phone", 101);
    }
}
```

Output:

```text
SMS to demo-phone: Assigned task 101
Email to demo-email: Assigned task 101
WhatsApp to demo-phone: Assigned task 101
```

All delivery operations are simulations. The recipient strings are placeholders, not valid addresses.

A real notification contract must specify valid recipient types, supported message content, success semantics and failure handling. For example, a provider accepting a message is not necessarily proof that the message was delivered. If channels cannot satisfy the same meaningful contract, use separate interfaces or a validated channel-specific request.

This shows how DIP works with LSP and ISP: the abstraction must be appropriate and implementations must honor it.

### Example 4 — Dashboard services

Consider an application with Admin, Candidate and Volunteer dashboards. Different roles may have different data and business requirements.

When their behavior shares a meaningful contract, a controller or dispatching component can depend on DashboardService instead of directly constructing every concrete dashboard class.

Save as `DashboardDemo.java`.

```java
interface DashboardService {
    String getSummary();
}

class AdminDashboardService implements DashboardService {
    public String getSummary() {
        return "Admin dashboard";
    }
}

class CandidateDashboardService implements DashboardService {
    public String getSummary() {
        return "Candidate dashboard";
    }
}

class VolunteerDashboardService implements DashboardService {
    public String getSummary() {
        return "Volunteer dashboard";
    }
}

class DashboardController {
    private final DashboardService service;

    DashboardController(DashboardService service) {
        this.service = service;
    }

    String showDashboard() {
        return service.getSummary();
    }
}

public class DashboardDemo {

    public static void main(String[] args) {
        System.out.println(new DashboardController(
                new AdminDashboardService()).showDashboard());
        System.out.println(new DashboardController(
                new CandidateDashboardService()).showDashboard());
        System.out.println(new DashboardController(
                new VolunteerDashboardService()).showDashboard());
    }
}
```

Output:

```text
Admin dashboard
Candidate dashboard
Volunteer dashboard
```

These are only illustrative dashboard summaries. The example does not implement authentication, permissions or actual role-based data access.

In a real application, the correct service might be selected by a factory or registry after authorization. Never allow an untrusted role parameter to choose a privileged dashboard without access checks.

If each dashboard has very different operations, a common interface may be too artificial. Split the contracts rather than forcing unrelated roles into one broad service.

### Example 5 — Employee/Task microservices

Suppose Task Service needs to check whether an employee is eligible for assignment.

The assignment policy should not depend on Feign, HTTP response objects or the structure of Employee Service's database.

Define an EmployeeDirectory port owned by the Task Service application.

A **port** is an application-defined interface through which the application requests or exposes a capability. An **adapter** connects that contract to a technical implementation.

Save as `EmployeeDirectoryDemo.java`.

```java
import java.util.Set;

class DirectoryUnavailableException extends RuntimeException {
    DirectoryUnavailableException(String message) {
        super(message);
    }
}

interface EmployeeDirectory {
    // Positive ID required. False means not eligible or not found.
    // An unavailable directory must report failure, not false.
    boolean isEligible(long employeeId);
}

class LocalDirectory implements EmployeeDirectory {

    private final Set<Long> eligibleIds;

    LocalDirectory(Set<Long> eligibleIds) {
        this.eligibleIds = Set.copyOf(eligibleIds);
    }

    public boolean isEligible(long employeeId) {
        if (employeeId <= 0) {
            throw new IllegalArgumentException("Invalid employee ID");
        }
        return eligibleIds.contains(employeeId);
    }
}

// Simulated transport client: not a real Feign integration.
class EmployeeHttpClient {

    private final boolean available;

    EmployeeHttpClient(boolean available) {
        this.available = available;
    }

    boolean fetchEligibility(long id) {
        if (!available) {
            throw new DirectoryUnavailableException(
                    "Employee directory unavailable");
        }
        return id == 101;
    }
}

class HttpDirectoryAdapter implements EmployeeDirectory {

    private final EmployeeHttpClient client;

    HttpDirectoryAdapter(EmployeeHttpClient client) {
        this.client = client;
    }

    public boolean isEligible(long employeeId) {
        if (employeeId <= 0) {
            throw new IllegalArgumentException("Invalid employee ID");
        }
        return client.fetchEligibility(employeeId);
    }
}

class TaskAssignment {

    private final EmployeeDirectory employees;

    TaskAssignment(EmployeeDirectory employees) {
        this.employees = employees;
    }

    boolean canAssign(long employeeId) {
        return employees.isEligible(employeeId);
    }
}

public class EmployeeDirectoryDemo {

    static void checkContract(EmployeeDirectory directory) {
        TaskAssignment assignment = new TaskAssignment(directory);

        if (!assignment.canAssign(101) || assignment.canAssign(999)) {
            throw new AssertionError("Unexpected eligibility result");
        }

        try {
            assignment.canAssign(0);
            throw new AssertionError("Invalid ID accepted");
        } catch (IllegalArgumentException expected) {
            // Expected invalid-input behavior.
        }
    }

    public static void main(String[] args) {
        checkContract(new LocalDirectory(Set.of(101L)));
        System.out.println("Local directory contract passed");

        checkContract(new HttpDirectoryAdapter(
                new EmployeeHttpClient(true)));
        System.out.println("HTTP adapter contract passed");

        TaskAssignment unavailable = new TaskAssignment(
                new HttpDirectoryAdapter(new EmployeeHttpClient(false)));

        try {
            unavailable.canAssign(101);
            throw new AssertionError("Outage was hidden");
        } catch (DirectoryUnavailableException expected) {
            System.out.println("Directory failure preserved");
        }
    }
}
```

Output:

```text
Local directory contract passed
HTTP adapter contract passed
Directory failure preserved
```

##### How the application is separated

- TaskAssignment knows only the EmployeeDirectory abstraction.
- LocalDirectory implements the contract using local data.
- HttpDirectoryAdapter implements the same contract using a simulated HTTP client.
- main() chooses and supplies the implementation.

A real Feign adapter would translate remote request/response DTOs and transport failures into the business contract.

A timeout or unavailable Employee Service does not prove that an employee is ineligible. Returning false for every exception would break the stated contract. The shared contract tests and outage test demonstrate this distinction.

Eligibility is also a point-in-time observation, not an atomic reservation. A different request could consume the employee's capacity before assignment is committed. The actual assignment operation needs a consistency mechanism and a failure-aware workflow, as described in [Employee Task LLD](../backend-system-design/employee-task-lld.md).

### Package structure using DIP

A possible package layout for Task Service:

| Package under `com.vishwambhar.microservices.task_service` | Types |
| --- | --- |
| application | TaskAssignment |
| application.port | EmployeeDirectory |
| infrastructure.employee | HttpDirectoryAdapter, EmployeeHttpClient |
| configuration | Bean configuration and wiring |
| web | REST controller and request/response mapping |

The application package does not import the infrastructure package. Infrastructure imports the application port and implements it. Configuration can depend on both to assemble the application.

This pattern is common in ports-and-adapters architecture. It is one possible design, not a requirement to introduce a separate package or interface for every class.

### DIP vs Dependency Injection vs Inversion of Control

These three concepts are related but different.

| Concept | Meaning |
| --- | --- |
| DIP | Design principle that determines the direction of dependencies. |
| Dependency Injection (DI) | Technique for supplying collaborators to an object from outside. |
| Inversion of Control (IoC) | Broader idea of transferring control, such as object creation or lifecycle, to an external mechanism. |

For example, the following class receives a dependency through its constructor:

```java
class ConcreteOrderService {
    private final MySQLDatabase database;

    ConcreteOrderService(MySQLDatabase database) {
        this.database = database;
    }
}
```

This is constructor injection, but ConcreteOrderService still depends directly on MySQLDatabase. It uses DI without applying DIP to the storage boundary.

DIP can be applied even if there is no DI framework. All our executable examples use ordinary Java to connect objects.

Spring's IoC container manages registered beans and supplies dependencies through DI. This helps implement DIP, but does not automatically guarantee good abstractions or business-owned contracts.

### DIP in Spring Boot

A Spring Boot application can manage the assembly of the EmployeeDirectory example.

The following configuration fragment uses the plain Java types from EmployeeDirectoryDemo. It requires Spring dependencies and the earlier classes in the same accessible package; it is not a live HTTP integration.

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class AssignmentConfiguration {

    @Bean
    EmployeeDirectory employeeDirectory() {
        return new HttpDirectoryAdapter(
                new EmployeeHttpClient(true));
    }

    @Bean
    TaskAssignment taskAssignment(EmployeeDirectory directory) {
        return new TaskAssignment(directory);
    }
}
```

Spring resolves the EmployeeDirectory dependency for the TaskAssignment bean. The application service and port need no Spring annotations in this example.

Alternatively, Spring can discover annotated components and inject collaborators into a single constructor. A single constructor does not require @Autowired.

If both local and HTTP adapters are registered as suitable EmployeeDirectory beans, the container must resolve which candidate is required. Use @Qualifier for a particular eligible candidate or @Primary for a preferred single-valued candidate where appropriate. Configuration profiles can also select environment-specific beans. Do not assume Spring chooses one at random.

For the complete lifecycle, constructor/setter/field injection, collection injection and ambiguity diagnostics, see [Spring DI](../spring/core/dependency-injection.md).

### Dependency Inversion vs Open/Closed Principle

Both principles often appear in the same refactoring.

| DIP | OCP |
| --- | --- |
| Focuses on the direction of dependency. | Focuses on extending stable behavior. |
| OrderService depends on OrderRepository rather than a database class. | A new compatible database adapter can be added without changing OrderService. |
| Abstractions describe business needs. | Extension points accommodate expected variations. |

DIP can help achieve OCP, but they are not identical. See [OCP](03-open-closed-principle.md).

DIP also connects with [Adapter](../design-patterns/07-adapter-pattern.md) and [Strategy](../design-patterns/04-strategy-pattern.md). An adapter translates a technical API into a required contract; a strategy implements an interchangeable algorithm.

### Benefits and limitations

| Benefit | Trade-off |
| --- | --- |
| Less coupling to infrastructure | More types and wiring to understand |
| Easier isolated testing | Fakes alone cannot validate real integrations |
| Technology replacement can be isolated | Schema, migration and operational work may remain |
| Explicit business contracts | Poorly chosen contracts can leak technical details |

Do not create an interface for every concrete class. Stable value objects, simple calculations and ordinary data structures often do not need a separate abstraction. Focus on meaningful boundaries where business policy must be protected from infrastructure changes.

### How to apply DIP safely

1. Find the business logic that depends directly on a replaceable technical implementation.
2. Identify what the business actually needs from that dependency.
3. Define a narrow contract using business terms.
4. Move provider-specific behavior and error translation into an adapter.
5. Supply the adapter through a constructor or configuration.
6. Test valid inputs, expected failures and the business behavior with a fake.
7. Test the real adapter separately against the same contract and its actual external system.

### Running the Java examples

Use Java 17 or later. Save each complete program under its public class name, using separate directories when types overlap.

For example:

```bash
javac OrderRepositoryDemo.java
java OrderRepositoryDemo

# In another directory:
javac EmployeeDirectoryDemo.java
java EmployeeDirectoryDemo
```

OrderAfter is assembled from four code blocks as explained earlier. The concrete-injection and Spring configuration examples are fragments, not standalone programs.

## Common Traps

| Misunderstanding | Correct understanding |
| --- | --- |
| DIP means inject every dependency. | DIP is about dependency direction, not just object creation. |
| Constructor injection automatically guarantees DIP. | A constructor can still require concrete infrastructure. |
| DIP requires Spring. | Ordinary Java can apply both DIP and DI. |
| Never use new. | Construct objects where appropriate; separate the assembly of replaceable dependencies from business logic. |
| Any interface is enough. | The abstraction must describe the business capability without leaking technical details. |
| Changing databases becomes free. | Compatible behavior, migration and integration testing still matter. |
| Every class needs an interface. | Introduce abstractions where they protect a meaningful boundary. |

## Interview Answer

**What is the Dependency Inversion Principle?**

> DIP says high-level business logic and low-level implementations should depend on abstractions. For example, OrderService depends on OrderRepository, and a MySQL adapter implements that interface. This keeps the business service independent of the database technology and makes it easier to test.

**What is the difference between DIP and DI?**

> DIP is a design principle that defines dependency direction. DI is a technique for providing dependencies from outside. I can inject a concrete class and still violate DIP at a business boundary.

**How do you use DIP in microservices?**

> I define a business-owned interface for the capability needed from another service. An HTTP or Feign adapter implements that contract and handles transport-specific details. The business service uses the interface and can be tested with a fake. I also preserve the difference between a business rejection and an unavailable downstream service.

## Quick Revision

- DIP = Dependency Inversion Principle.
- High-level policy and technical details depend on a useful abstraction.
- Own the contract at the application boundary.
- Runtime calls and source dependencies are different.
- DI supplies dependencies; IoC is broader.
- Use focused adapters and meaningful contracts.
- Test both business behavior and infrastructure integration.

**References:** [Robert C. Martin — Design Principles and Design Patterns](https://wnmurphy.com/assets/pdf/Robert_C._Martin_-_2000_-_Principles_and_Patterns.pdf) · [Spring Framework — Dependency Injection](https://docs.spring.io/spring-framework/reference/7.0/core/beans/dependencies/factory-collaborators.html) · [Spring Framework — Qualifiers](https://docs.spring.io/spring/reference/7.0/core/beans/annotation-config/autowired-qualifiers.html).

Continue to [SOLID in a Real Spring Boot Application](07-solid-in-spring-boot.md) to apply all five principles together.

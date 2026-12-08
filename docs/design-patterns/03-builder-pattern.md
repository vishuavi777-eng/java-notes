# Builder Pattern

## Definition

Builder is a creational design pattern that separates the construction of a complex object from its representation. The same construction process can produce different representations when different builders implement the construction steps.

In everyday Java, a common variation uses a nested, mutable Builder class to collect required and optional settings, then creates the finished object through build(). This is often called a fluent builder. It does not require a separate director class.

## Why It Matters

### 1. The problem: telescoping constructors

Consider a User with name, age, email, phone and address.

~~~java
User user = new User("Alex", 30, "alex@example.com", null, "Pune");
~~~

This is an illustrative call to a five-parameter constructor. The reader must remember what each argument means. Accidentally passing the address in the email position may still compile because both have type String.

If email, phone and address are optional, overloaded constructors might look like this:

~~~java
User(String name, int age)
User(String name, int age, String email)
User(String name, int age, String email, String phone)
User(String name, int age, String email, String phone, String address)
~~~

These are illustrative signatures, not complete Java declarations. This increasing sequence is called telescoping constructors.

The overloads may not support every combination conveniently. For example, a caller who wants an address but no email or phone must pass placeholders. Overloads with the same parameter types cannot be distinguished merely by different parameter names.

### 2. Alternatives

| Approach | Benefit | Limitation |
| --- | --- | --- |
| Constructor | Simple, immediate validation | Positional parameters become unclear as complexity increases |
| Overloaded constructors | Convenient for a few common combinations | Many overloads may become difficult to maintain |
| JavaBean setters | Named, flexible operations | Product may exist in an incomplete state |
| Builder | Named steps, defaults and one finished product | Additional class and methods |

JavaBean setters are not inherently wrong; frameworks and mutable DTOs often need them. The important distinction is whether consumers should be able to observe or modify an incomplete object.

Builder is useful when a product should become available only after its required data has been supplied and validated.

### 3. Real-life analogy

When ordering a customized computer, you select its processor, memory, storage and optional accessories. Once the required choices are complete, the computer is assembled.

The configuration choices are similar to the builder state. The assembled computer is the product. Changing the configuration for the next order must not silently change the previously assembled computer.

## Core Example

### 4. Implementing User Builder in Java 17

Save this complete program as User.java.

~~~java
public final class User {
    private final String name;
    private final int age;
    private final String email;
    private final String phone;
    private final String address;

    private User(Builder builder) {
        if (builder.name == null || builder.name.isBlank()) {
            throw new IllegalArgumentException("Name required");
        }
        if (builder.age < 0) {
            throw new IllegalArgumentException("Invalid age");
        }

        this.name = builder.name;
        this.age = builder.age;
        this.email = builder.email;
        this.phone = builder.phone;
        this.address = builder.address;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }

    public static class Builder {
        private final String name;
        private final int age;
        private String email;
        private String phone;
        private String address;

        public Builder(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public User build() {
            return new User(this);
        }
    }

    public static void main(String[] args) {
        User user = new User.Builder("Alex", 30)
            .email("alex@example.com")
            .address("Pune")
            .build();

        System.out.println(user.getName());
        System.out.println(user.getAddress());
        System.out.println(user.getPhone());
    }
}
~~~

Expected output:

~~~text
Alex
Pune
null
~~~

The phone is optional and has not been supplied. Here null is the documented absence of optional contact information. A real user model may impose additional business rules.

### 5. Internal working step by step

| Step | What happens |
| --- | --- |
| new User.Builder("Alex", 30) | A mutable builder object is created with required inputs. |
| email(...) | Updates the builder's email and returns the same builder. |
| address(...) | Updates another property and returns the same builder. |
| build() | Invokes the private User constructor with the builder reference. |
| new User(this) | Validates the configuration and copies fields into a new User. |

The builder and product are separate objects. Returning this from a builder method enables method chaining; it does not create a new User.

The nested Builder is static so it can be created without an existing User instance. Nested classes can access private members of their enclosing class, allowing build() to use the private constructor.

Required parameters are supplied through the builder constructor. This prevents accidentally omitting them syntactically, but callers can still pass null or invalid values. Validation is therefore performed when constructing the product.

The product has final fields, no mutation methods and immutable field values. This makes the example immutable under ordinary access. The builder intentionally remains mutable.

## Deep Dive

### Fluent construction and reuse

### 6. Validation and defaults

A builder does not automatically guarantee a valid product. Define required fields, optional fields, sensible defaults and cross-field constraints explicitly.

For example, a task request may contain a title, priority and tags. The following record uses a canonical constructor so validation applies whether the caller uses the builder or directly invokes the record constructor.

~~~java
import java.util.ArrayList;
import java.util.List;

record TaskRequest(String title, int priority, List<String> tags) {

    TaskRequest {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title required");
        }
        if (priority < 0 || priority > 3) {
            throw new IllegalArgumentException("Priority must be 0 to 3");
        }
        tags = List.copyOf(tags);
    }

    static final class Builder {
        private final String title;
        private int priority = 0;
        private final List<String> tags = new ArrayList<>();

        Builder(String title) {
            this.title = title;
        }

        Builder priority(int value) {
            this.priority = value;
            return this;
        }

        Builder tag(String value) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException("Tag required");
            }
            tags.add(value);
            return this;
        }

        TaskRequest build() {
            return new TaskRequest(title, priority, tags);
        }
    }
}

class TaskRequestDemo {
    public static void main(String[] args) {
        TaskRequest.Builder builder =
            new TaskRequest.Builder("Review ticket")
                .priority(2)
                .tag("customer");

        TaskRequest first = builder.build();
        TaskRequest second = builder.tag("urgent").build();

        System.out.println(first.tags());
        System.out.println(second.tags());
    }
}
~~~

Expected output:

~~~text
[customer]
[customer, urgent]
~~~

This is an illustrative request model, not a replacement for the existing Task Service API contract.

### 7. Defensive copying and immutability

The important line is:

~~~java
tags = List.copyOf(tags);
~~~

In a compact record constructor, the reassigned parameter becomes the value assigned to the corresponding record component when the constructor completes.

Without a defensive copy, both the builder and product could reference the same mutable list. Adding a tag to the builder would then change a previously built product. A final reference does not prevent mutation of the referenced object.

List.copyOf produces an unmodifiable list of the elements and rejects null elements. Because String is immutable, the resulting tag list is safe from modification through its elements too. If elements were mutable objects, copying only the list would not provide deep immutability.

Do not confuse an unmodifiable view of a mutable list with an independent snapshot. A view can still reflect mutations to its backing collection.

### 8. Builder lifecycle and thread safety

Calling build() twice may create two different product objects. The pattern does not require reuse or identity; that would be a separate design decision.

The builder shown above can be reused sequentially, but previous optional settings remain present. For a different request, start a fresh builder unless reuse is intentional.

Builders are usually mutable and not thread-safe. Do not store a shared builder in a Spring singleton service and mutate it from multiple requests. Create a local builder per operation.

Validation errors should be explicit. In an HTTP application, invalid client input may be mapped to 400 Bad Request through the application's validation and exception-handling layer. A builder is not a substitute for authorization, database constraints or transaction logic.

### 9. GoF Builder with a director

The classic pattern becomes useful when the same sequence of steps creates different representations.

Imagine producing a task report as plain text or CSV. The director controls the order of construction. Each concrete builder understands its own representation.

~~~java
interface ReportBuilder {
    void title(String title);
    void task(String task);
    String build();
}

class TextReportBuilder implements ReportBuilder {
    private final StringBuilder text = new StringBuilder();

    public void title(String title) {
        text.append("Report: ").append(title).append("\n");
    }

    public void task(String task) {
        text.append("- ").append(task).append("\n");
    }

    public String build() {
        return text.toString();
    }
}

class CsvReportBuilder implements ReportBuilder {
    private final StringBuilder text = new StringBuilder();

    private String escape(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public void title(String title) {
        text.append("title,").append(escape(title)).append("\n");
    }

    public void task(String task) {
        text.append("task,").append(escape(task)).append("\n");
    }

    public String build() {
        return text.toString();
    }
}

class ReportDirector {
    String create(ReportBuilder builder) {
        builder.title("Daily tasks");
        builder.task("Review ticket");
        builder.task("Send reminder");
        return builder.build();
    }
}

class ReportDemo {
    public static void main(String[] args) {
        ReportDirector director = new ReportDirector();
        System.out.print(director.create(new TextReportBuilder()));
        System.out.print(director.create(new CsvReportBuilder()));
    }
}
~~~

Expected output:

~~~text
Report: Daily tasks
- Review ticket
- Send reminder
title,"Daily tasks"
task,"Review ticket"
task,"Send reminder"
~~~

| Role | Example |
| --- | --- |
| Director | ReportDirector, defines the construction sequence |
| Builder | ReportBuilder, declares construction steps |
| Concrete Builder | TextReportBuilder or CsvReportBuilder |
| Product | Finished report text in the selected representation |

The same director can construct different representations. These builders accumulate state; the example creates a fresh one for each report. A production CSV exporter also needs an explicit encoding, line-ending and spreadsheet formula-injection policy when exporting untrusted values.

A fluent User.Builder is simpler because only one representation is needed. Do not add a director just to match the classic diagram.

### 10. Practical project example — notification message

A notification request may have receiver, message, title, priority, retry preferences and attachment metadata. A builder can make optional settings clear.

~~~java
record Notification(String receiver, String message,
                    String title, String priority) {
    Notification {
        if (receiver == null || receiver.isBlank()
                || message == null || message.isBlank()) {
            throw new IllegalArgumentException("Receiver and message required");
        }
        if (!"NORMAL".equals(priority) && !"HIGH".equals(priority)) {
            throw new IllegalArgumentException("Invalid priority");
        }
    }

    static class Builder {
        private final String receiver;
        private final String message;
        private String title;
        private String priority = "NORMAL";

        Builder(String receiver, String message) {
            this.receiver = receiver;
            this.message = message;
        }

        Builder title(String title) {
            this.title = title;
            return this;
        }

        Builder priority(String priority) {
            this.priority = priority;
            return this;
        }

        Notification build() {
            return new Notification(receiver, message, title, priority);
        }
    }
}

class NotificationDemo {
    public static void main(String[] args) {
        Notification message = new Notification.Builder(
            "user123", "Task assigned")
            .title("New task")
            .priority("HIGH")
            .build();

        System.out.println(message.priority());
    }
}
~~~

Expected output: HIGH.

The builder constructs the data, not the delivery service. The Factory lesson selects a sender; the sender uses the message. Retries, attachment storage and provider limits belong to the delivery workflow.

The same approach can model a nutrition application's plan configuration, with fields representing menu preferences, dietary restrictions, meal schedule and optional nutrient targets. The builder collects data; a separate validated business policy determines suitable plans. Building a configuration object is not a nutritional recommendation.

Other useful applications include report filters, dashboard search criteria and API request construction.

### 11. Java API request builder

Java's HttpRequest.Builder is a clear standard-library example.

~~~java
import java.net.URI;
import java.net.http.HttpRequest;
import java.time.Duration;

class HttpRequestDemo {
    public static void main(String[] args) {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://api.example.com/tasks"))
            .timeout(Duration.ofSeconds(5))
            .header("Accept", "application/json")
            .GET()
            .build();

        System.out.println(request.method());
        System.out.println(request.uri());
    }
}
~~~

Expected output:

~~~text
GET
https://api.example.com/tasks
~~~

This constructs a request but performs no network operation. Sending it requires an HTTP client. Credentials, when needed, should come from the application's credential mechanism rather than hardcoded example tokens.

StringBuilder is another familiar fluent accumulation API:

~~~java
String result = new StringBuilder()
    .append("Hello")
    .append(" ")
    .append("World")
    .toString();
~~~

It accumulates characters and returns a String representation. It is builder-like, but not the same structured immutable-product creation idiom as User.Builder.

### 12. Lombok @Builder

Lombok generates builder boilerplate at compile time when the dependency and annotation processing are configured.

~~~java
import lombok.Builder;
import lombok.Value;

@Value
@Builder
class UserProfile {
    String name;
    int age;
    @Builder.Default
    String role = "MEMBER";
}
~~~

Example usage:

~~~java
UserProfile profile = UserProfile.builder()
    .name("Alex")
    .age(30)
    .build();
~~~

This is a dependency-requiring snippet, not a standalone JDK program.

@Builder generates the construction API, while @Value supports an immutable-style class. Neither annotation automatically enforces all business invariants or deep immutability. Validate required inputs in an appropriate constructor or explicit build path. @Builder.Default supplies a default when the generated builder field is not set. An ordinary field initializer alone is not a reliable builder default.

For collections, Lombok's @Singular can generate element-adding methods and immutable collection construction; mutable elements still require their own handling.

See the [official Lombok Builder documentation](https://projectlombok.org/features/Builder).

### 13. Spring Boot usage

Spring Framework provides builder APIs for constructing configured clients. For example, a RestClient can be assembled at the configuration boundary:

~~~java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
class EmployeeClientConfiguration {
    @Bean
    RestClient employeeClient() {
        return RestClient.builder()
            .baseUrl("http://localhost:8081")
            .defaultHeader("Accept", "application/json")
            .build();
    }
}
~~~

This is an illustrative Spring Boot 4.1.0 configuration, not a change to our existing Task Service. The base URL is an example and should be externalized in a deployed application. Building the client does not execute an HTTP request. Spring manages the returned bean; callers can receive it by constructor injection. Do not confuse the builder with the bean lifecycle or service discovery.

### 14. Builder versus other creational patterns

| Pattern | Question it answers |
| --- | --- |
| [Simple Factory / Factory Method](02-factory-method-pattern.md) | Which product should we obtain? |
| Builder | Which settings and steps construct the product? |
| [Abstract Factory](14-abstract-factory-pattern.md) | Which compatible family of products should we create? |
| [Prototype](15-prototype-pattern.md) | How can we create a copy of an existing object? |
| [Singleton](01-singleton-pattern.md) | How do we control the instance count? |

Patterns can work together: a factory can select a report builder, and a director can use it to construct the report.

### 15. Advantages, disadvantages and when to use

| Advantages | Disadvantages |
| --- | --- |
| Named methods improve readability. | More implementation code than a small constructor. |
| Supports optional settings and defaults. | Required fields may be omitted unless explicitly enforced. |
| Can keep incomplete state out of the finished object. | Mutable builder lifecycle needs attention. |
| Supports immutable products and different representations. | Copying and validation require deliberate design. |

For a small object with two clear, required fields, a constructor or record is usually enough. Introduce a builder when optional combinations, validation or construction steps justify it.

## Common Traps

- Returning this enables chaining; it does not create the product.
- Builder does not automatically produce immutable or valid objects.
- final collections still need appropriate defensive copies.
- Validate product invariants at the creation boundary.
- Avoid sharing mutable builders across request threads.
- Do not confuse building a request with sending it.
- A fluent API is not necessarily the classic GoF Builder pattern.

## Interview Answer

**What is Builder Pattern?**

Builder is a creational pattern that constructs complex objects step by step. In Java I use it when many optional parameters make constructors difficult to read. I keep required fields explicit, validate the final configuration and defensively copy mutable data when an immutable product is needed.

**How does it differ from Factory Method?**

Factory Method lets subclasses decide which product to supply through a creation hook. Builder focuses on the construction steps and options of a product. They can be used together.

**Is a Builder thread-safe?**

Not automatically. It is usually mutable. I create a new builder per request and make the final object immutable when appropriate.

## Quick Revision

- Avoid telescoping constructors and ambiguous positional arguments.
- Builder state is separate from product state.
- Named methods return this; build() creates the product.
- Validate required fields, defaults and cross-field invariants.
- Copy mutable collections; distinguish shallow and deep immutability.
- Classic GoF Builder supports different representations through shared construction steps.
- HttpRequest.Builder, Lombok and Spring client builders are practical examples.

**Previous:** [Part 2.3 — Factory Method and Simple Factory](02-factory-method-pattern.md).

**Next:** [Part 2.5 — Strategy Pattern](04-strategy-pattern.md).

### References

- [Java 17 HttpRequest.Builder](https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpRequest.Builder.html)
- [Lombok Builder](https://projectlombok.org/features/Builder)
- [Spring Framework 7.0 REST clients](https://docs.spring.io/spring-framework/reference/7.0/integration/rest-clients.html)

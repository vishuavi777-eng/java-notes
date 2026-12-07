# Design Patterns Roadmap

## Definition

A design pattern is a named, reusable approach to a problem that occurs repeatedly when designing software.

A pattern explains how classes and objects can be organized, what responsibility each part has, how the parts collaborate, and what trade-offs the design introduces. It is not ready-made source code that must be copied into every project.

For example, many backend applications need to execute different business algorithms without tightly coupling the service to a particular algorithm. Strategy describes an arrangement in which the service delegates the algorithm to an interchangeable object. The details of the algorithm are still your responsibility.

The book *Design Patterns: Elements of Reusable Object-Oriented Software* by Erich Gamma, Richard Helm, Ralph Johnson and John Vlissides presents 23 classic object-oriented patterns. The authors are commonly called the Gang of Four (GoF). These patterns are grouped into creational, structural and behavioral patterns. Not every useful software pattern belongs to this catalog.

### What a pattern contains

| Element | Meaning | Example: Strategy |
| --- | --- | --- |
| Name | Shared vocabulary for describing the design. | Strategy |
| Problem | A recurring design difficulty and its context. | Different allocation algorithms must coexist. |
| Solution | Arrangement of collaborating objects and their responsibilities. | Service holds an allocation interface; concrete policies implement it. |
| Consequences | Benefits, costs and limitations. | Independent algorithm changes, but additional objects and policy selection. |

A pattern is useful because two developers can discuss the design using the same vocabulary rather than explaining all of its implementation details from the beginning.

## Why It Matters

### 1. The problem is usually change

A small application may begin with one implementation of a business operation. Over time, new requirements appear: another payment provider, a new reporting format, a different task-allocation rule, or a new notification channel.

If these changes are mixed into existing code without clear boundaries, one change may affect unrelated behavior. Tests become difficult to write, and developers may hesitate to modify the code.

Patterns help organize real variation:

| Requirement | Useful design question |
| --- | --- |
| Create different report objects. | How can the creation details remain separate from their use? |
| Add WhatsApp and email integrations. | How can different provider APIs implement a stable application contract? |
| Execute several independent task actions. | How can the scheduler execute them without knowing their details? |
| Notify interested modules when an assignment completes. | How can the publisher avoid knowing every interested consumer? |
| Protect a service call with access checks or transactions. | How can an intermediary control access to the target? |

Patterns are most valuable when a real design problem exists. More classes or interfaces do not automatically make the code better.

### 2. Before learning patterns, understand the object-oriented tools

| OOP concept | How it supports patterns |
| --- | --- |
| Encapsulation | Hide implementation details and protect invariants. |
| Abstraction | Define the capability clients need rather than exposing its implementation. |
| Polymorphism | Execute different implementations through a common type. |
| Inheritance | Reuse or customize behavior through a parent type, where the subtype contract is valid. |
| Composition | Build a component using collaborating objects instead of inheriting every behavior. |

Many patterns favor composition because collaborators can vary independently. That does not mean inheritance is always wrong: Factory Method and Template Method often use it deliberately.

A reference such as Runnable action can hold different implementations. Calling action.run() executes the implementation associated with that actual object. This is ordinary polymorphism, not a special design-pattern API.

### 3. Patterns and SOLID

SOLID principles guide design decisions; patterns describe reusable arrangements of objects that address particular problems.

| SOLID principle | Possible relationship to patterns |
| --- | --- |
| SRP | Separate an algorithm, adapter or creation mechanism from unrelated responsibilities. |
| OCP | Strategy or Decorator can provide a useful extension point. |
| LSP | Each substitute must honor the common behavioral contract, including error behavior. |
| ISP | Keep the interface of a strategy, command or adapter focused on what its client uses. |
| DIP | Business components depend on meaningful abstractions, while an assembly boundary supplies implementations. |

Using Strategy does not automatically enforce all five principles. The policy could still violate its contract, or a service could still have unrelated responsibilities. Review the actual design.

We already applied these principles in a [Spring Boot Task Assignment application](../solid-principles/07-solid-in-spring-boot.md). The service selects an allocation policy and an atomic store protects assignment and capacity. That is also a useful starting point for studying patterns.

## Core Example

### 4. An automation scheduler before patterns

Imagine a customer-service automation module that schedules birthday calls, weight-check calls, pre-diet calls and feedback calls. It may also send notifications and generate reports.

The scheduler needs to decide **when to execute an action**. The details of each action are a different concern.

Start with two actions. This is a complete Java 17 example. Save it as SchedulerBefore.java.

~~~java
public class SchedulerBefore {

    static void execute(String actionType) {
        switch (actionType) {
            case "NOTIFY":
                System.out.println("Send task notification");
                break;
            case "REPORT":
                System.out.println("Generate daily report");
                break;
            default:
                throw new IllegalArgumentException("Unknown action");
        }
    }

    public static void main(String[] args) {
        execute("NOTIFY");
        execute("REPORT");
    }
}
~~~

Output:

~~~text
Send task notification
Generate daily report
~~~

For two fixed actions, this is readable. There is nothing inherently wrong with a switch. Problems become more significant when each branch grows, contains provider-specific dependencies, or the same switch is repeated in other services.

Suppose we introduce a reminder action. In this design we edit the scheduler. A different module cannot easily supply a new action without changing the dispatch method.

### 5. An automation scheduler after introducing an abstraction

We can represent each action as an object. Runnable is a standard Java interface with a run() method; it is sufficient here because these demo actions return no result and do not declare checked exceptions.

Save this complete example as SchedulerAfter.java.

~~~java
import java.util.List;

public class SchedulerAfter {

    static class NotifyAction implements Runnable {
        @Override
        public void run() {
            System.out.println("Send task notification");
        }
    }

    static class ReportAction implements Runnable {
        @Override
        public void run() {
            System.out.println("Generate daily report");
        }
    }

    static class ReminderAction implements Runnable {
        @Override
        public void run() {
            System.out.println("Create follow-up reminder");
        }
    }

    static class Scheduler {
        public void execute(List<Runnable> actions) {
            for (Runnable action : actions) {
                action.run();
            }
        }
    }

    public static void main(String[] args) {
        List<Runnable> actions = List.of(
            new NotifyAction(),
            new ReportAction(),
            new ReminderAction()
        );

        Scheduler scheduler = new Scheduler();
        scheduler.execute(actions);
    }
}
~~~

Output:

~~~text
Send task notification
Generate daily report
Create follow-up reminder
~~~

How it works:

1. The calling code constructs the individual action objects.
2. Each object implements the same Runnable contract.
3. The caller supplies a list to Scheduler.
4. Scheduler calls run() on each object.
5. Java dispatches the call to the corresponding implementation.
6. ReminderAction demonstrates an extension without editing Scheduler.execute().

The objects represent executable requests, so this is a small Command-like design. Scheduler acts as the invoker. In a fuller Command implementation, the request may contain input parameters and delegate to a separate receiver object containing the business logic.

The example deliberately uses print statements rather than sending actual messages or modifying data. It executes synchronously on the calling thread. Runnable does not automatically start a new thread. Calling run() directly is different from submitting it to an Executor or starting a Thread.

If an action throws an exception, the loop stops and later actions are not executed. In a production scheduler, decide explicitly whether to stop, retry, record failure and continue, or compensate for a previous action. Actions that can be retried need a safe way to prevent duplicate effects.

Notice that creation and selection have not disappeared. They are now located in the calling/assembly code. For external action identifiers, a simple factory or registry could select the correct object, while the scheduler remains unchanged.

### 6. What improved, and what did not?

| Concern | Before | After |
| --- | --- | --- |
| Adding an action | Modify the switch. | Supply another implementation to the scheduler. |
| Scheduler dependency | Named action types are embedded in the scheduler. | Scheduler depends on Runnable. |
| Testing | Exercise each switch branch. | Test actions individually and test invocation with a fake action. |
| Complexity for two trivial actions | Very small. | Additional types and assembly. |
| Scheduling, retries and delivery | Not implemented. | Still not implemented. |

For a fixed set of simple branches, the first design may be preferable. The second becomes attractive when the actions change independently, have distinct dependencies or need to be reused by other callers. A pattern solves a specific change pressure, not every engineering problem.

Run these examples from the directory containing both files:

~~~bash
javac SchedulerBefore.java SchedulerAfter.java
java SchedulerBefore
java SchedulerAfter
~~~

The detailed [Command pattern](12-command-pattern.md) lesson will examine receivers, invocation and execution semantics. The introduction uses only the minimum structure needed to recognize the idea.

## Deep Dive

### 7. The three types of design patterns

| Category | Main concern | Think of the question |
| --- | --- | --- |
| Creational (5) | Object creation | How should objects be created and supplied? |
| Structural (7) | Object or class composition | How should existing parts be connected? |
| Behavioral (11) | Communication and behavior | How should objects coordinate or choose behavior? |

A single application can use several categories. For example, a factory builds a notification sender (creation), an adapter translates the vendor interface (structure), and a command represents sending a particular message (behavior).

### 8. Creational patterns — controlling creation

These patterns address how an object is constructed or obtained.

| Pattern | Purpose | Practical scenario |
| --- | --- | --- |
| [Singleton](01-singleton-pattern.md) | Control the instance and access within a scope. | Shared configuration instance; consider DI and concurrency. |
| [Factory Method](02-factory-method-pattern.md) | Let subclasses customize a creation step. | A report workflow creates a particular report writer. |
| [Abstract Factory](14-abstract-factory-pattern.md) | Create related families of objects. | A provider supplies compatible message formatter and sender objects. |
| [Builder](03-builder-pattern.md) | Build a complex object in stages. | Construct a request containing required fields and optional filters. |
| [Prototype](15-prototype-pattern.md) | Create an object by copying an existing configuration. | Copy a reusable report template with an explicit copy policy. |

A static switch-based factory that selects an implementation is often called a simple factory; it is a useful idiom, but it is not necessarily the GoF Factory Method pattern. We will distinguish both in the Factory Method lesson.

### 9. Structural patterns — combining objects

These patterns organize objects so existing parts can cooperate or provide additional behavior.

| Pattern | Purpose | Practical scenario |
| --- | --- | --- |
| [Adapter](07-adapter-pattern.md) | Translate one interface into another expected by a client. | Wrap an external email or WhatsApp provider. |
| [Decorator](06-decorator-pattern.md) | Add behavior by wrapping a component. | Wrap a sender with metrics or logging. |
| [Facade](08-facade-pattern.md) | Expose a simpler interface to a subsystem. | One entry point for a multi-step dashboard operation. |
| [Proxy](09-proxy-pattern.md) | Control access to a target object. | Intercept calls for access checking or transaction advice. |
| [Composite](16-composite-pattern.md) | Treat a leaf and a group of objects uniformly. | A menu item or menu group within a nested dashboard. |
| [Bridge](17-bridge-pattern.md) | Separate two independently varying dimensions. | Different report types used with different output mechanisms. |
| [Flyweight](additional-patterns.md#flyweight) | Share suitable common state across many objects. | Reuse immutable formatting metadata rather than copying it repeatedly. |

### 10. Behavioral patterns — organizing collaboration

| Pattern | Purpose | Practical scenario |
| --- | --- | --- |
| [Strategy](04-strategy-pattern.md) | Choose among interchangeable algorithms. | Least-loaded or highest-skill employee allocation. |
| [Observer](05-observer-pattern.md) | Notify subscribers when an event occurs. | Publish a task-assigned event to interested modules. |
| [Command](12-command-pattern.md) | Represent an executable request as an object. | Execute a scheduled task or follow-up action. |
| [State](13-state-pattern.md) | Vary behavior according to an object's current state. | Permit different task operations when OPEN or COMPLETED. |
| [Template Method](10-template-method-pattern.md) | Define an overall algorithm with customizable steps. | Common report generation workflow with format-specific steps. |
| [Iterator](18-iterator-pattern.md) | Traverse a collection through a standard access mechanism. | Process items without exposing internal storage. |
| [Chain of Responsibility](11-chain-of-responsibility-pattern.md) | Pass a request through an ordered chain of handlers. | Request validation, authentication and processing. |
| [Mediator](additional-patterns.md#mediator) | Centralize collaboration among components. | Coordinate related dashboard components. |
| [Visitor](additional-patterns.md#visitor) | Add operations to a stable element hierarchy through visitor dispatch. | Apply different analyses to a report's element types. |
| [Memento](additional-patterns.md#memento) | Capture and restore state without exposing internals unnecessarily. | Undo changes to a draft configuration. |
| [Interpreter](additional-patterns.md#interpreter) | Represent and evaluate expressions in a small language. | Evaluate a restricted set of business-rule expressions. |

These tables provide navigation and intent, not full implementations. Each pattern has its own detailed lesson.

### 11. Recognizing similar-looking patterns

A wrapper or interface alone does not establish which pattern is being used. Look at the reason for the design.

| Situation | Pattern likely to fit | Important distinction |
| --- | --- | --- |
| Need an object of the correct implementation. | Factory | Creation, not execution of the algorithm. |
| Need a different allocation algorithm. | Strategy | Select behavior, not object lifecycle. |
| Need behavior to change as the task progresses. | State | Current state determines allowed behavior. |
| Need to execute an action later. | Command | Represents the request; does not itself provide durable scheduling. |
| Need an incompatible API to match our interface. | Adapter | Changes the interface presented to clients. |
| Need optional additional behavior. | Decorator | Preserves the component contract while wrapping it. |
| Need controlled access to a target. | Proxy | Access mediation is the main intent. |
| Need one simple entry point to several subsystems. | Facade | Simplifies access without requiring the subsystem interfaces to match. |
| Need a fixed sequence with customizable steps. | Template Method | Overall skeleton, often defined by a parent class. |

The same class can participate in multiple patterns. Classification is useful only when it helps explain the design.

### 12. Where these patterns appear in Java

You do not need a library named after a pattern. Java APIs often demonstrate the relevant object collaboration.

| Java API | Pattern connection | Explanation |
| --- | --- | --- |
| Comparator and Collections.sort(list, comparator) | Strategy | The comparator supplies the ordering rule; the sorting API uses it. |
| Runnable and an Executor | Command-like | An executable action can be passed to the component that executes it. |
| BufferedInputStream wrapping InputStream | Decorator | Adds buffering while retaining the input stream contract. |
| Iterator | Iterator | Clients traverse elements without knowing the collection's representation. |
| HttpRequest.Builder | Builder | An object is configured in steps and built into an HTTP request. |
| Runtime.getRuntime() | Singleton-like | A shared runtime object is obtained through a static access method. |

Consider these two ordering rules for an employee ID list. The algorithm that compares two IDs changes; the sorting API remains the same.

Save as OrderingDemo.java.

~~~java
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class OrderingDemo {
    public static void main(String[] args) {
        List<Integer> ids = new ArrayList<>(List.of(30, 10, 20));

        Comparator<Integer> ascending = (a, b) -> Integer.compare(a, b);
        Comparator<Integer> descending = (a, b) -> Integer.compare(b, a);

        Collections.sort(ids, ascending);
        System.out.println(ids);

        Collections.sort(ids, descending);
        System.out.println(ids);
    }
}
~~~

Output:

~~~text
[10, 20, 30]
[30, 20, 10]
~~~

Comparator supplies the ordering strategy, not the sorting implementation itself. Integer.compare avoids subtraction-based comparison, which can overflow for large positive and negative values.

### 13. Where patterns appear in Spring

| Spring mechanism | Pattern connection | Important detail |
| --- | --- | --- |
| Singleton-scoped bean | Singleton-like scope | One shared instance per bean definition per container, not a global JVM singleton. |
| BeanFactory | Factory concept | Provides access to managed beans and abstracts their assembly; not every factory API is GoF Factory Method. |
| Transaction managers, injected allocation policies | Strategy-like | A stable interface permits different implementations for the same responsibility. |
| ApplicationEventPublisher and listeners | Observer-like | Listeners react to published events; local events are not automatically asynchronous or durable. |
| AOP proxies | Proxy | In proxy-based advice, calls through the proxy can be intercepted; self-invocation normally bypasses advice. |
| JdbcTemplate | Template/callback approach | Handles the recurring JDBC workflow and lets callers supply variable operations; not necessarily classic inheritance-based Template Method. |

Servlet filters also illustrate chain-style processing: a filter may continue the chain or terminate handling of the request. This is a servlet mechanism, rather than a feature unique to Spring.

A framework using a pattern does not mean every application component must reproduce that pattern. For example, prefer a constructor-injected service bean over manually adding a static getInstance() method to every service.

### 14. Real-world project applications

These are proposed design options for familiar project domains, not claims that the original applications necessarily implemented them this way.

| Domain | Requirement | Candidate pattern |
| --- | --- | --- |
| Nutrition / diet platform | Select a meal-planning algorithm according to business constraints. | Strategy |
| Admin dashboard | Build complex filters and report requests. | Builder |
| Admin / Candidate / Volunteer modules | Provide appropriate entry points for each workflow. | Facade; use separate authorization as well. |
| Customer-service automation | Execute birthday calls, weight checks and feedback actions through a shared scheduler. | Command |
| Notification / messaging integrations | Translate different provider APIs into a common sending capability. | Adapter |
| Reporting | Reuse a reporting workflow across PDF or CSV output. | Template Method, or composition if variation is independent. |
| API / service separation | Simplify access to a subsystem with several calls. | Facade |
| Employee Task Service | Choose an eligible employee using the selected allocation policy. | Strategy |
| Task lifecycle | Reject actions that are invalid for the current status. | State or a simple explicit transition table. |

The Employee Task Service is an example of multiple design concerns working together. Choosing the least-loaded employee is a policy decision; updating both task and employee capacity must be an atomic business operation. Neither the Strategy nor State pattern guarantees the atomic update.

If a notification should survive a process crash, use a durable messaging/outbox design with appropriate retry and idempotency behavior. An in-memory Observer is not a substitute. See the [Task LLD lab](../backend-system-design/employee-task-lld.md) for the integrated design and failure semantics.

### 15. How to choose a pattern in a real project

1. Identify the problem and what is changing.
2. Keep stable behavior separate from the part that varies.
3. Decide whether a simple constructor, method, switch or composition already solves the problem.
4. If additional structure is warranted, choose an arrangement based on its intent.
5. Define the contract for the collaborators, including failures.
6. Implement it, test the variations and protect business invariants.
7. Revisit the design if complexity grows without delivering value.

For example, an automation system with two fixed operations can use a switch. Once independent teams add actions that carry different dependencies, Command-like objects and a registry may make the scheduler less coupled. Do not predict every possible variation before there is evidence that it matters.

### 16. Advantages and disadvantages

| Benefits | Costs or limitations |
| --- | --- |
| Gives developers a shared design vocabulary. | Names can be misused or become jargon. |
| Can isolate changes and simplify testing. | More types or indirection can increase navigation and debugging effort. |
| Encourages reuse of proven design approaches. | A solution still needs adaptation to its actual context. |
| Makes collaborations easier to explain in a design review. | Some patterns require careful lifecycle and concurrency handling. |

## Common Traps

- Do not introduce a pattern merely to use its name in an interview.
- Do not classify every factory as Factory Method or every wrapper as Decorator.
- Do not assume one Spring bean means one instance across all applications, replicas or containers.
- Avoid claiming that a Command is automatically asynchronous, retry-safe or persisted.
- Avoid claiming that Observer provides reliable event delivery.
- Avoid claiming that SOLID, design patterns or synchronized alone guarantee production thread safety and consistency.
- Understand when plain Java code is simpler than a pattern.
- Do not memorize all 23 implementations before understanding the thirteen priority patterns.

## Interview Answer

**What is a design pattern, and why do we use it?**

A design pattern is a reusable design approach to a recurring software problem. It describes how objects collaborate to solve that problem. I use patterns to isolate changing behavior, improve maintainability and make the design easier to discuss and test. I choose a pattern based on the requirement rather than forcing it into every class.

**Can you give an example from a real project?**

In a task automation system, a scheduler needs to execute different operations such as notifications and report generation. Instead of putting all operation details inside the scheduler, I can represent each action as an executable object. The scheduler invokes a common interface, and each object performs its own action. This is a Command-like approach; I would still design retries and duplicate handling separately.

Use this explanation structure:

**Problem → Design decision → Pattern → Implementation → Trade-off.**

Explain a design you actually used when discussing your experience. If describing an improvement you would make, state that clearly.

## Quick Revision

- Creational patterns focus on creation (5).
- Structural patterns focus on composition and connection (7).
- Behavioral patterns focus on collaboration and behavior (11).
- SOLID provides design principles; patterns address specific recurring design problems.
- Pattern selection requires knowledge of the change pressure, contracts and trade-offs.
- Prefer simple code when it satisfies the requirement.

### 17. Learning order for Phase 2

The original thirteen high-priority patterns remain the first group for senior Java backend preparation. The rest of the GoF catalog is available for completeness. Priority is study guidance, not a guarantee of what any particular interview will ask.

| Part | Lesson |
| --- | --- |
| 2.1 | Introduction (this lesson) |
| 2.2 | [Singleton](01-singleton-pattern.md) |
| 2.3 | [Factory Method and simple factory](02-factory-method-pattern.md) |
| 2.4 | [Builder](03-builder-pattern.md) |
| 2.5 | [Strategy](04-strategy-pattern.md) |
| 2.6 | [Observer](05-observer-pattern.md) |
| 2.7 | [Decorator](06-decorator-pattern.md) |
| 2.8 | [Adapter](07-adapter-pattern.md) |
| 2.9 | [Facade](08-facade-pattern.md) |
| 2.10 | [Proxy](09-proxy-pattern.md) |
| 2.11 | [Template Method](10-template-method-pattern.md) |
| 2.12 | [Chain of Responsibility](11-chain-of-responsibility-pattern.md) |
| 2.13 | [Command](12-command-pattern.md) |
| 2.14 | [State](13-state-pattern.md) |

Then review Abstract Factory, Prototype, Composite, Bridge, Iterator and the five additional patterns listed above. This order follows existing navigation so the previous lesson URLs remain stable.

For each pattern we will study definition, the problem before using the pattern, relevant analogy, Java implementation and execution flow, practical project scenario, Java and Spring usage where relevant, benefits, disadvantages, common mistakes and fast interview revision. Examples will be tested where possible.

**Next:** [Part 2.2 — Singleton Pattern](01-singleton-pattern.md).

Related: [Pattern quick revision](../quick-revision/design-patterns-solid.md) · [SOLID](../solid-principles/index.md) · [LLD lab](../backend-system-design/employee-task-lld.md).

### References

- [GoF book — publisher catalog](https://www.informit.com/store/design-patterns-elements-of-reusable-object-oriented-9780201633610)
- Java 17: [Runnable](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Runnable.html), [Comparator](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Comparator.html), [BufferedInputStream](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/BufferedInputStream.html), [Runtime](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Runtime.html), [HttpRequest.Builder](https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpRequest.Builder.html).
- Spring Framework: [Bean scopes](https://docs.spring.io/spring-framework/reference/7.0/core/beans/factory-scopes.html), [AOP proxying](https://docs.spring.io/spring-framework/reference/7.0/core/aop/proxying.html), [ApplicationContext events](https://docs.spring.io/spring-framework/reference/7.0/core/beans/context-introduction.html), [BeanFactory](https://docs.spring.io/spring-framework/docs/7.0.x/javadoc-api/org/springframework/beans/factory/BeanFactory.html), [JdbcTemplate](https://docs.spring.io/spring-framework/docs/7.0.x/javadoc-api/org/springframework/jdbc/core/JdbcTemplate.html), [PlatformTransactionManager](https://docs.spring.io/spring-framework/docs/7.0.x/javadoc-api/org/springframework/transaction/PlatformTransactionManager.html).

# SOLID Principles in a Real Spring Boot Application

## 1. What we are going to build

We have learned the five principles separately. In an actual project, they work together. In this lesson we will design a small Task Assignment API using Java 17 and Spring Boot 4.1.0, matching the existing Employee API lab.

The goal is not to create five different examples or to add as many interfaces as possible. The goal is to understand **why each class exists, which class depends on which other class, and what happens when a new requirement arrives**.

The project contains a real Spring MVC controller, Spring bean configuration, plain Java business classes, an in-memory repository, Java-only checks and a JUnit HTTP integration test. A real HTTP layer does not mean all production infrastructure is present: we deliberately keep data in memory to focus on design. No database or running Employee Service is needed.

**Full project:** [spring-task-solid source and run instructions](https://github.com/vishuavi777-eng/java-notes/tree/docs/deep-refactoring/examples/spring-task-solid).

### Requirements

A manager assigns a task to an employee. The manager can select an allocation policy:

- Least loaded: prefer the employee with the lowest number of open tasks.
- Highest skill: prefer the employee with the highest skill score.
- If scores are equal, prefer the lowest employee ID so the result is deterministic.

Only active employees with spare capacity can receive a task. A task must be OPEN before it can be assigned. Each successful assignment consumes one unit of capacity. A failed assignment must not consume capacity or change the task.

For this learning lab only, we seed four tasks and three employees. We do not implement task creation, completion or capacity release, authentication, retries with idempotency keys, or distributed employee reservation. We discuss those extensions later.

| Employee | Active | Capacity | Open tasks initially | Skill |
| --- | --- | --- | --- | --- |
| 1 | Yes | 1 | 0 | 4 |
| 2 | Yes | 2 | 0 | 9 |
| 3 | No | 5 | 0 | 10 |

Even though employee 3 has the highest skill, that employee is inactive and cannot be selected. Eligibility is a business rule; ranking is a variable business policy.

## 2. Before SOLID: why the design becomes difficult

Imagine the first implementation looked like this (illustrative bad design, not a runnable controller):

~~~java
class TaskService {
    public void assign(long taskId, String policy) {
        // 1. Load task using direct SQL.
        // 2. Query employees and check capacity.
        if ("least-loaded".equals(policy)) {
            // 3. Rank by open task count.
        } else if ("highest-skill".equals(policy)) {
            // 3. Rank by skill.
        }
        // 4. Update task row and employee capacity.
        // 5. Construct SMTP client and send email.
        // 6. Generate report and return HTTP response.
    }
}
~~~

At first, everything appears easy. Then the requirements change.

| New requirement | Problem with the original design |
| --- | --- |
| Add a round-robin policy | Modify the existing assignment method and risk breaking current policies. |
| Replace SQL with another storage mechanism | Change code that also contains business rules. |
| Read a task for reporting | The reporting client might depend on an unnecessarily large service. |
| Use a fake employee list during testing | Direct SQL and email calls make unit testing difficult. |
| Use a different ranking implementation | It might choose an inactive or nonexistent employee if the contract is unclear. |
| Two tasks compete for the same remaining slot | A separate read followed by an update can over-allocate capacity. |

The first five problems relate to SOLID. The last one is an atomicity problem. A good class design must still protect data correctness.

## 3. Proposed architecture and source dependencies

The application layer defines the task assignment use case and the abstractions it requires. The adapter implements storage using those abstractions. The web layer translates HTTP requests into application calls.

| File or package | Work |
| --- | --- |
| application/Models.java | Immutable Task and Employee records, state rules and domain errors. |
| application/AllocationPolicy.java | Contract for selecting an eligible employee. |
| application/Policies.java | Least-loaded and highest-skill implementations. |
| application/TaskReader.java | Read-only task lookup. |
| application/AssignmentStore.java | Atomic assignment and capacity reservation. |
| application/AssignmentService.java | Validate command, select strategy by ID, invoke the atomic operation. |
| adapter/InMemoryTaskStore.java | Store records and protect the shared critical section. |
| web/TaskController.java | Map HTTP requests and responses. |
| web/ApiErrors.java | Convert application failures into HTTP statuses. |
| TaskConfiguration.java | Assemble concrete objects and register Spring beans. |
| TaskApplication.java | Start Spring Boot. |

All packages are under com.vishwambhar.microservices.task_service.

![SOLID task service dependency direction](../assets/diagrams/solid-spring-task-dependencies.svg)

Arrows represent source dependencies. The application service refers to AssignmentStore, not InMemoryTaskStore. At runtime the actual storage object executes the assignment. Configuration knows both sides because it assembles the application.

Why not draw an arrow from the service directly to the repository class? Because then a low-level storage detail becomes a compile-time dependency of the business workflow.

## 4. Step 1 — Model the business rules (SRP)

SRP means one coherent responsibility or reason to change, not one method per class.

A task represents its own identity and state. An employee represents capacity and eligibility. These responsibilities are different from accepting an HTTP request or running a database query.

The essential methods from Models.java are:

~~~java
public Task assign(long employee) {
    if (status != Status.OPEN) {
        throw new Conflict("Task already assigned");
    }
    return new Task(id, title, Status.ASSIGNED, employee);
}
~~~

~~~java
public boolean eligible() {
    return active && openTasks < capacity;
}

public Employee reserve() {
    if (!eligible()) throw new Conflict("Employee unavailable");
    return new Employee(id, active, capacity, openTasks + 1, skill);
}
~~~

These are excerpts; the full records include constructor validation. Returning new immutable values means a caller cannot mutate the existing Task or Employee after reading it. The store swaps the old values for the new ones when it commits the assignment.

Observe the difference in responsibility:

- Task answers: can this task move from OPEN to ASSIGNED?
- Employee answers: can I accept one more task?
- AllocationPolicy answers: which of the eligible employees is preferred?
- AssignmentService coordinates the operation.
- AssignmentStore guarantees the combined update happens atomically.
- Controller handles the transport contract.

Changing an HTTP endpoint does not require rewriting the ranking algorithm. Changing the business rule for valid task states does not require changing JSON parsing.

**Is an assignment service calling several collaborators a violation of SRP?** No. Coordinating one use case is a coherent responsibility. SRP does not require every individual action to become its own service.

## 5. Step 2 — Define focused interfaces (ISP and DIP)

The application owns the following contracts. Each is a separate Java file; package and import statements are omitted in these snippets.

~~~java
public interface TaskReader {
    Optional<Task> find(long taskId);
}
~~~

~~~java
public interface AssignmentStore {
    Task assign(long taskId, AllocationPolicy policy);
}
~~~

~~~java
public interface AllocationPolicy {
    String id();

    // The input is a non-empty immutable list of eligible employees.
    // The result must be the ID of a member of that list.
    // No external I/O, mutation, or other side effects.
    long choose(List<Employee> eligible);
}
~~~

### ISP: why separate reading from assignment?

A reporting service only needs to read tasks. It does not need a method that reserves employee capacity.

~~~java
class TaskReportService {
    private final TaskReader tasks;

    TaskReportService(TaskReader tasks) {
        this.tasks = tasks;
    }

    String report(long id) {
        return tasks.find(id)
            .map(task -> task.title() + ": " + task.status())
            .orElse("Task not found");
    }
}
~~~

This optional extension can be tested by passing just a lambda implementing TaskReader. The compiler does not expose assign() through the TaskReader reference. The same database adapter may implement both interfaces. ISP is about what a client needs, not how many implementations we create.

This is not authorization. A real application must still check whether a caller has permission to see or assign a task.

### DIP: why define an application-owned store?

The service needs the ability to assign a task atomically. It does not need SQL, HashMap, JDBC or JPA details.

A bad abstraction would expose something like executeSql(String) and require the service to construct SQL. Although it is an interface, the technical detail leaks into business logic.

AssignmentStore exposes an application-level operation rather than an arbitrary storage command. Its contract is important:

- If the task is missing, report NotFound.
- If the task is already assigned or no capacity exists, report Conflict.
- If the supplied policy violates its contract, reject the result before mutating anything.
- When successful, both the task assignment and employee capacity change together.

An adapter must preserve these semantics to be substitutable. An interface alone does not guarantee that.

## 6. Step 3 — Implement policies (OCP and LSP)

Here are the two actual policy implementations (nested static classes in Policies.java).

~~~java
public static final class LeastLoaded implements AllocationPolicy {
    public String id() { return "least-loaded"; }

    public long choose(List<Employee> eligible) {
        return eligible.stream()
            .min(Comparator.comparingInt(Employee::openTasks)
                .thenComparingLong(Employee::id))
            .orElseThrow().id();
    }
}
~~~

~~~java
public static final class HighestSkill implements AllocationPolicy {
    public String id() { return "highest-skill"; }

    public long choose(List<Employee> eligible) {
        return eligible.stream()
            .min(Comparator.comparingInt(Employee::skill).reversed()
                .thenComparingLong(Employee::id))
            .orElseThrow().id();
    }
}
~~~

How does the comparator work? LeastLoaded sorts conceptually by open task count ascending and then by ID ascending. The stream min operation finds one best employee without sorting the whole list. HighestSkill reverses only the skill comparison, so a higher score is preferred, but the tie-break remains the lowest ID.

### OCP: isolate the part that changes

The ranking algorithm is the known extension point. If a new ranking requirement arrives, we can write another AllocationPolicy and register it. We do not need another branch in the assignment workflow.

This is the [Strategy pattern](../design-patterns/04-strategy-pattern.md). OCP is the principle; Strategy is one possible implementation technique.

### LSP: agree on behavior, not just method signatures

All implementations must accept the same valid inputs and return a valid candidate. They are allowed to select different employees because that is the purpose of the abstraction.

| Contract | Valid policy behavior | Violation |
| --- | --- | --- |
| Input | Any non-empty list of eligible employees, including just one | Requires at least three employees. |
| Output | ID from the supplied list | Returns employee ID 999 when absent. |
| Side effects | Pure ranking | Updates the task or calls a remote provider. |
| Errors | Handles all inputs meeting the contract | Throws UnsupportedOperationException for a valid singleton list. |

There is no requirement for the policy to handle an empty list; AssignmentStore detects it first. Adding that precondition to the shared interface is valid. Introducing a stronger undocumented precondition in only one subtype is not.

A policy that always returns employee 3 would compile, but it is wrong if employee 3 is not in the eligible list. The store checks the result before writing. A caller can therefore detect a broken implementation without corrupting the state.

This illustrates [LSP](04-liskov-substitution-principle.md) in a real extension mechanism instead of relying only on inheritance examples.

## 7. Step 4 — Build the stable assignment workflow (OCP and DIP)

The following is the actual AssignmentService body, with imports and package declaration omitted.

~~~java
public final class AssignmentService {
    private final AssignmentStore store;
    private final Map<String, AllocationPolicy> policies;

    public AssignmentService(AssignmentStore store,
                             List<AllocationPolicy> available) {
        this.store = Objects.requireNonNull(store);
        Map<String, AllocationPolicy> registry = new HashMap<>();

        for (AllocationPolicy policy : available) {
            String id = policy.id();
            if (id == null || id.isBlank()
                    || registry.putIfAbsent(id, policy) != null) {
                throw new IllegalArgumentException(
                    "Invalid or duplicate policy: " + id);
            }
        }
        if (registry.isEmpty()) {
            throw new IllegalArgumentException("No policies configured");
        }
        this.policies = Map.copyOf(registry);
    }

    public Task assign(long taskId, String policyId) {
        if (taskId <= 0 || policyId == null || policyId.isBlank()) {
            throw new IllegalArgumentException(
                "Positive task ID and policy required");
        }
        AllocationPolicy policy = policies.get(policyId);
        if (policy == null) {
            throw new IllegalArgumentException("Unknown policy: " + policyId);
        }
        return store.assign(taskId, policy);
    }
}
~~~

### Execution flow inside the service

1. A caller sends task ID 101 and policy ID least-loaded.
2. The service validates the inputs.
3. The registry locates the implementation for least-loaded.
4. The service calls AssignmentStore with the chosen policy.
5. The store applies the policy to eligible candidates and saves the result atomically.
6. The service returns the updated task.

The registry uses stable business IDs, independent of Spring bean names. Duplicate policy IDs fail during startup rather than silently replacing another policy. Map.copyOf prevents future modification of the registry; it does not make arbitrary mutable policy objects thread-safe. Our policy instances are stateless.

Notice there is no Spring annotation in the business service. It can be created normally in a unit test. Spring is used to assemble it, not to define its business behavior.

## 8. Step 5 — Implement atomic storage

InMemoryTaskStore implements both TaskReader and AssignmentStore. The complete source includes constructor validation, a synchronized find method, and the following assignment method.

~~~java
@Override
public synchronized Task assign(long taskId, AllocationPolicy policy) {
    Task task = tasks.get(taskId);
    if (task == null) throw new NotFound("Task not found");
    if (task.status() != Status.OPEN) {
        throw new Conflict("Task already assigned");
    }

    List<Employee> eligible = employees.values().stream()
        .filter(Employee::eligible).toList();

    if (eligible.isEmpty()) throw new Conflict("No eligible employee");

    long chosenId = policy.choose(eligible);
    Employee chosen = eligible.stream()
        .filter(e -> e.id() == chosenId)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("Invalid policy result"));

    Employee reserved = chosen.reserve();
    Task assigned = task.assign(chosenId);

    employees.put(chosenId, reserved);
    tasks.put(taskId, assigned);
    return assigned;
}
~~~

Why do we put the eligibility check inside the atomic operation rather than in the controller?

Suppose capacity = 1 and two requests arrive at the same moment. Both requests may see zero open tasks if they read outside a shared lock. Both then assign different tasks to the same employee. The capacity rule is broken.

Here synchronized uses the monitor of this storage instance. Both assignment and read methods acquire the same monitor. Only one assignment can execute at a time. The second request sees the updated employee state. The immutable values are constructed before the maps are updated so ordinary business-validation failures leave both maps unchanged.

This is a deliberate learning implementation. It does not guarantee crash durability or atomicity across JVMs. It also holds a coarse lock while ranking candidates, so policies must be fast and local. Do not call another microservice while holding this lock. For production, use the persistence/transaction design discussed in section 13.

## 9. Step 6 — Wire the application using Spring Boot (DI)

The full Maven project uses Spring Boot 4.1.0, Java 17, spring-boot-starter-webmvc and spring-boot-starter-test. The main class has @SpringBootApplication and is in the root package so components under web are discovered.

Spring configuration explicitly provides the core classes. The important bean methods, from TaskConfiguration.java, are:

~~~java
@Bean
InMemoryTaskStore taskStore() {
    return new InMemoryTaskStore(
        LongStream.rangeClosed(101, 104)
            .mapToObj(id -> new Task(
                id, "Task " + id, Status.OPEN, null)).toList(),
        List.of(new Employee(1, true, 1, 0, 4),
                new Employee(2, true, 2, 0, 9),
                new Employee(3, false, 5, 0, 10)));
}

@Bean
AllocationPolicy leastLoaded() {
    return new Policies.LeastLoaded();
}

@Bean
AllocationPolicy highestSkill() {
    return new Policies.HighestSkill();
}

@Bean
AssignmentService assignmentService(
        AssignmentStore store, List<AllocationPolicy> policies) {
    return new AssignmentService(store, policies);
}
~~~

The class is annotated with @Configuration(proxyBeanMethods = false). No method calls another @Bean method directly; collaborators are supplied as method parameters.

### What happens when Spring starts?

1. Spring discovers the configuration class and the controller.
2. It determines the bean types from the factory methods.
3. It creates a shared InMemoryTaskStore bean (default singleton scope per container).
4. It creates both AllocationPolicy beans.
5. When creating AssignmentService, Spring resolves AssignmentStore to the storage bean and supplies the matching policies as a typed List.
6. The service builds its registry. A duplicate ID prevents successful initialization.
7. Spring resolves TaskReader to the same storage instance and injects it with AssignmentService into the controller constructor.

This describes dependency resolution, not an exact global startup ordering of unrelated beans.

The same bean can be used through TaskReader and AssignmentStore because it implements both interfaces. Do not register two independent storage instances: they would have different maps and reads would not see writes. Returning the concrete store type from the bean method also exposes both implemented interfaces for type matching.

If we asked Spring to inject a single AllocationPolicy, two candidates would be ambiguous without selection such as @Qualifier or @Primary. Here we intentionally request all policies and select one at runtime based on the API request.

**DI vs DIP:** Spring resolves and supplies the concrete object (dependency injection). The service's dependency on an application-owned AssignmentStore rather than a concrete storage class is dependency inversion. Merely using @Autowired is not enough.

See [Spring DI](../spring/core/dependency-injection.md) for the framework mechanism.

## 10. Step 7 — Expose the REST API (SRP)

The actual controller logic is small.

~~~java
@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskReader reader;
    private final AssignmentService assignments;

    public TaskController(TaskReader reader, AssignmentService assignments) {
        this.reader = reader;
        this.assignments = assignments;
    }

    @GetMapping("/{id}")
    public Task find(@PathVariable("id") long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Positive task ID required");
        }
        return reader.find(id)
            .orElseThrow(() -> new NotFound("Task not found"));
    }

    public record AssignmentRequest(String policy) {}

    @PostMapping("/{id}/assignment")
    public Task assign(@PathVariable("id") long id,
                       @RequestBody AssignmentRequest request) {
        return assignments.assign(id, request == null ? null : request.policy());
    }
}
~~~

The controller interprets the request, calls the correct application capability, and returns a value that Spring MVC serializes to JSON. It does not know how employees are ranked or how maps are updated. Returning the immutable task record directly is acceptable in this small lab; separate response DTOs are useful when the public API must evolve independently of the domain.

ApiErrors is a separate @RestControllerAdvice. It maps expected exceptions to HTTP statuses; for example:

~~~java
@ExceptionHandler(Conflict.class)
ResponseEntity<ErrorResponse> conflict(Conflict error) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(new ErrorResponse(error.getMessage()));
}
~~~

| Condition | HTTP status | Meaning |
| --- | --- | --- |
| Successful lookup or assignment | 200 | Return the task representation. |
| Unknown or missing policy, invalid ID | 400 | Correct the request. |
| Missing task | 404 | No task exists for this ID. |
| Task already assigned or no eligible employee | 409 | Current business state prevents assignment. |
| Policy returns an invalid candidate | 500 | Internal implementation defect, not a client error. |

Malformed JSON also receives Spring MVC's normal bad-request handling. The lab maps its known errors, not every possible exception. In production, use a consistent error schema, avoid exposing sensitive internal details, and log unexpected errors.

## 11. Run the application and follow the request

From the cloned deep-refactoring branch, with JDK 17+ and Maven:

~~~bash
cd examples/spring-task-solid
mvn test
mvn spring-boot:run
~~~

Use another terminal. Start with a fresh server so its seeded state is predictable.

~~~bash
curl -i http://localhost:8080/tasks/101
~~~

Expected JSON (formatting may vary):

~~~json
{"id":101,"title":"Task 101","status":"OPEN","employeeId":null}
~~~

~~~bash
curl -i -X POST http://localhost:8080/tasks/101/assignment \
  -H 'Content-Type: application/json' \
  -d '{"policy":"least-loaded"}'
~~~

Expected HTTP 200 and body:

~~~json
{"id":101,"title":"Task 101","status":"ASSIGNED","employeeId":1}
~~~

Follow the actual state change:

| Step | Employee 1 open tasks | Employee 2 open tasks | Task 101 |
| --- | --- | --- | --- |
| Before request | 0 | 0 | OPEN |
| Eligibility filter | 0 | 0 | OPEN |
| Least-loaded selects employee 1 (ID tie-break) | 0 | 0 | OPEN |
| Commit both immutable values | 1 | 0 | ASSIGNED |

Employee 3 is filtered out. Repeat the same POST and expect 409. Then assign tasks 102 and 103 with highest-skill, and each receives employee 2. Try task 104 and expect 409: all active employee capacity is taken. GET /tasks/104 still returns OPEN.

~~~bash
curl -i -X POST http://localhost:8080/tasks/102/assignment \
  -H 'Content-Type: application/json' -d '{"policy":"highest-skill"}'
curl -i -X POST http://localhost:8080/tasks/103/assignment \
  -H 'Content-Type: application/json' -d '{"policy":"highest-skill"}'
curl -i -X POST http://localhost:8080/tasks/104/assignment \
  -H 'Content-Type: application/json' -d '{"policy":"highest-skill"}'
~~~

Restarting the app resets all data. This API prevents duplicate reservation of the same task, but a repeated request receives 409 rather than replaying the original response. It does not implement an idempotency-key protocol.

## 12. Extend and test the design

### Change request: prefer the lowest employee ID

Create a new implementation in the application package:

~~~java
public final class LowestId implements AllocationPolicy {
    public String id() { return "lowest-id"; }

    public long choose(List<Employee> eligible) {
        return eligible.stream()
            .mapToLong(Employee::id)
            .min()
            .orElseThrow();
    }
}
~~~

Register it in TaskConfiguration (optional extension, not included in the baseline):

~~~java
@Bean
AllocationPolicy lowestId() {
    return new LowestId();
}
~~~

After recompiling and restarting, we can send {"policy":"lowest-id"}. The controller, assignment service and storage algorithm do not change. We did modify configuration, which is the correct assembly boundary; OCP is not a ban on changing any file. Add a contract test for the new strategy.

### Unit testing without Spring

DIP helps us test the workflow without starting an HTTP server or connecting to a database. In SolidChecks.java we use a focused fake:

~~~java
AssignmentStore fake = (taskId, selected) -> {
    if (!selected.id().equals("least-loaded")) {
        throw new AssertionError("Wrong policy");
    }
    return new Task(taskId, "Fake result", Status.ASSIGNED, 7L);
};

AssignmentService service = new AssignmentService(
    fake, List.of(new Policies.LeastLoaded()));

if (service.assign(15, "least-loaded").employeeId() != 7) {
    throw new AssertionError("Unexpected result");
}
~~~

The fake checks that the service chooses the intended strategy and returns the store's result. It does not prove actual storage correctness. The actual storage is tested separately.

The Java-only checks cover both policies and their tie-breaks, missing and invalid requests, duplicate registrations, no capacity, a broken policy, a third implementation and competing requests. Run them without Maven:

~~~bash
mkdir -p target/plain-checks
javac --release 17 -d target/plain-checks \
  $(find src/main/java -path '*/application/*.java' -o -path '*/adapter/*.java') \
  checks/SolidChecks.java
java -cp target/plain-checks SolidChecks
~~~

Expected: SOLID checks passed: 27.

### Spring integration testing

TaskHttpTest starts the application with @SpringBootTest(webEnvironment = RANDOM_PORT) and uses Java HttpClient for requests to a real embedded web server. @LocalServerPort supplies the selected port. It verifies 200, 400, 404 and 409 responses, the selected employee IDs, and the unchanged state of a rejected task.

Run with mvn test. The test uses one fresh context and performs the requests in one scenario because the store intentionally keeps state. In a bigger suite, isolate mutable test data and do not rely on test order.

Why have both kinds of test?

| Test | Proves | Does not prove |
| --- | --- | --- |
| Pure Java policy checks | Expected ranking and contract on supplied candidates | MVC routing or transactions |
| Service with fake store | Validation, registry and collaboration | Real storage semantics |
| In-memory adapter checks | State transitions, capacity and shared lock behavior | Database isolation or cross-process safety |
| Spring HTTP test | Bean resolution, routing, serialization, status and end-to-end in-memory behavior | Real MySQL or downstream reliability |

When adding a JDBC or JPA adapter, repeat the relevant store contract checks against the actual database, including rollback and concurrent capacity reservation.

## 13. How would we evolve this into a production microservice?

### Replace in-memory storage with MySQL

A database implementation of AssignmentStore can execute one transaction containing task validation, employee selection, capacity reservation, task update and commit. A separate TaskReader adapter may use queries optimized for reading. If both capabilities share the same database, the application workflow remains unchanged as long as their contracts remain compatible.

One possible capacity guard is:

~~~sql
UPDATE employees
SET open_tasks = open_tasks + 1
WHERE id = ?
  AND active = true
  AND open_tasks < capacity;
~~~

Check affected rows. Zero means the employee is no longer available. Update the task only if it is still OPEN; check that update too. Both writes must be in the same database transaction when they use one database, with rollback on failure. Use a consistent locking strategy or optimistic version/conditional updates and explicitly decide when to retry candidate selection. The SQL fragment alone is not a complete implementation.

See [transaction management](../spring/data-jpa/transactional.md) and [Employee Task LLD](../backend-system-design/employee-task-lld.md) for the fuller lifecycle, version and idempotency design.

### Employee Service and Task Service are separate

If Employee Service owns employee capacity in its own database, Task Service must not pretend its local @Transactional method covers both databases. It can depend on an EmployeeReservation port whose adapter communicates with Employee Service. Define reservation, confirmation and compensation, safe operation IDs, timeout handling and reconciliation. A read-only eligibility endpoint by itself cannot prevent concurrent overbooking.

### Notification and reporting

Adding an email sender directly inside the atomic operation would mix external delivery with assignment correctness. A reliable approach is to write an outbox event in the same local transaction as the task update, and deliver it separately with retry/deduplication. A notification adapter can implement a focused sender interface. Failure to deliver alerts must not silently undo a committed task assignment. See [transactional outbox](../messaging/task-notification-lab.md).

### Avoid over-engineering

This lab intentionally has one storage adapter and two policies. For a simple CRUD screen with no meaningful variation, a direct service/repository design may be enough. Add an interface when a client-specific contract, test boundary or real variation justifies it. Do not create an interface for every class merely to count SOLID principles.

There is also a performance cost: a single lock serializes all assignments and the policy scans a candidate list. A database implementation may require indexed queries, bounded candidate sets, and a different consistency strategy. Design decisions must preserve both business correctness and appropriate operational behavior.

## 14. Complete SOLID mapping

| Principle | Where it appears | What new change it helps |
| --- | --- | --- |
| [SRP](02-single-responsibility-principle.md) | Task, Employee, Controller, Service, Policy, Store, API advice | Change HTTP mapping, ranking or storage separately. |
| [OCP](03-open-closed-principle.md) | AllocationPolicy registry and implementations | Register a third policy without editing the stable assignment method. |
| [LSP](04-liskov-substitution-principle.md) | Policy contract and storage contract | Substitute another valid implementation without violating caller expectations. |
| [ISP](05-interface-segregation-principle.md) | TaskReader and AssignmentStore | Read-only client does not depend on mutation methods. |
| [DIP](06-dependency-inversion-principle.md) | AssignmentService depends on application abstractions; configuration supplies adapters | Replace storage and test using a fake without changing the workflow. |

These principles support one another, but they are not interchangeable. An implementation may be easy to extend and still violate LSP. An interface can be small but leak infrastructure details. Constructor injection can supply a concrete dependency and still fail to invert a meaningful dependency.

## 15. Common mistakes and interview discussion

| Common mistake | Better approach |
| --- | --- |
| Add @Service to every class and call it SOLID. | Identify actual responsibilities and dependency direction. |
| Inject every policy into one giant service using if-else. | Isolate ranking using an agreed contract and registry. |
| Return a dummy employee for an unsupported case. | Preserve the contract and distinguish business conflicts from defects. |
| Let a read-only client depend on full CRUD operations. | Expose just the needed read capability. |
| Assume synchronized protects multiple replicas. | Use a database transaction or distributed reservation design. |
| Use mock tests only. | Test contracts, infrastructure and HTTP integration at appropriate levels. |
| Call a remote notification provider in a database transaction and assume atomic delivery. | Use a reliable post-commit/outbox workflow as required. |

**How did you apply SOLID in your Spring Boot project?**

> In a Task Service, I separated HTTP handling, assignment coordination, ranking policy and storage. I used the Strategy pattern for allocation policies, with a common contract requiring a valid eligible employee. I kept read and assignment interfaces separate. The service depends on the assignment abstraction and Spring provides the concrete implementation. This lets me add policies and test the business workflow independently. I also protect capacity and task state atomically, because SOLID alone does not solve concurrency.

**Why not put @Transactional on the assignment service and consider it solved?**

> A transaction boundary helps only when the participating persistence operations support that transaction. It does not automatically prevent every lost update or protect capacity across independent services. I still need appropriate locking or conditional updates, and distributed reservation if another service owns capacity.

**Is Spring DI the same as DIP?**

> No. DI provides objects to a class. DIP is about making business policy depend on a suitable abstraction instead of a technical implementation. I can use DI while still injecting an unnecessarily concrete dependency.

## Quick Revision

- Use SOLID to solve actual change and testing problems.
- Maintain one clear responsibility per component.
- Separate variable ranking from stable assignment rules.
- Define valid input, output, error and side-effect contracts.
- Inject narrow application-owned abstractions.
- Let configuration assemble the actual objects.
- Protect business invariants separately using appropriate consistency mechanisms.
- Test pure business behavior, the adapter and the HTTP boundary.

You have now studied all five SOLID principles and applied them together. Continue with [Design Patterns](../design-patterns/index.md) to learn reusable implementations of common design ideas.

**References:** [Spring Boot 4.1 system requirements](https://docs.spring.io/spring-boot/4.1/system-requirements.html) · [Spring Boot build systems](https://docs.spring.io/spring-boot/4.1/reference/using/build-systems.html) · [Spring Framework dependency injection](https://docs.spring.io/spring-framework/reference/7.0/core/beans/dependencies/factory-collaborators.html) · [Spring typed collection injection](https://docs.spring.io/spring-framework/reference/7.0/core/beans/annotation-config/autowired.html) · [Spring Boot application testing](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html) · [Spring Boot embedded server and local port](https://docs.spring.io/spring-boot/4.1/how-to/webserver.html).

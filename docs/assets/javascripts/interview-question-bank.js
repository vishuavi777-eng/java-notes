/*
  Add new questions by copying one object and changing:
  id, skill, topic, level, question, answer, keyPoints, followUps, source.
*/
window.INTERVIEW_PRACTICE_QUESTIONS = [
  {
    id: "java-core-variables-001",
    skill: "Java",
    topic: "Core Java",
    level: "Junior",
    question: "What is the difference between primitive and non-primitive data types in Java?",
    answer: [
      "Primitive data types store simple values like int, double, boolean, and char. Non-primitive types are objects, such as String, ArrayList, or custom classes.",
      "Primitive values are stored directly, while object variables store a reference to an object."
    ],
    keyPoints: ["Primitive types have fixed size.", "Objects can have methods and fields.", "String is not primitive."],
    followUps: ["Is String primitive in Java?", "What is autoboxing?"],
    source: "java/01-variables-and-data-types/"
  },
  {
    id: "java-core-casting-001",
    skill: "Java",
    topic: "Core Java",
    level: "Junior",
    question: "What is type casting in Java?",
    answer: [
      "Type casting means converting one data type into another. Widening casting is automatic when we convert a smaller type to a larger type. Narrowing casting is manual because data can be lost."
    ],
    keyPoints: ["int to long is widening.", "double to int is narrowing.", "Narrowing can lose decimal data."],
    followUps: ["What happens when double is converted to int?", "What is implicit casting?"],
    source: "java/02-type-conversion-and-casting/"
  },
  {
    id: "java-core-overload-override-001",
    skill: "Java",
    topic: "OOP",
    level: "Junior",
    question: "What is the difference between method overloading and overriding?",
    answer: [
      "Overloading means same method name with different parameters in the same class. Overriding means child class provides its own implementation of a parent class method.",
      "Overloading is decided at compile time. Overriding is decided at runtime."
    ],
    keyPoints: ["Overloading changes parameters.", "Overriding keeps compatible method signature.", "Overriding supports runtime polymorphism."],
    followUps: ["Can we override static methods?", "Can return type change in overriding?"],
    source: "java/07-method-overloading-and-overriding/"
  },
  {
    id: "java-core-final-001",
    skill: "Java",
    topic: "Core Java",
    level: "Junior",
    question: "What is the use of final keyword in Java?",
    answer: [
      "final can be used with variables, methods, and classes. A final variable cannot be reassigned. A final method cannot be overridden. A final class cannot be inherited."
    ],
    keyPoints: ["final variable means no reassignment.", "final method means no override.", "final class means no subclass."],
    followUps: ["Is final object immutable?", "Can constructor be final?"],
    source: "java/10-final-keyword/"
  },
  {
    id: "java-oop-interface-001",
    skill: "Java",
    topic: "OOP",
    level: "Junior",
    question: "What is the difference between abstract class and interface?",
    answer: [
      "An abstract class is useful when classes share common state and behavior. An interface is useful to define a contract that different classes can implement.",
      "A class can extend only one abstract class, but it can implement multiple interfaces."
    ],
    keyPoints: ["Abstract class can have state.", "Interface defines capability.", "Use interface for loose coupling."],
    followUps: ["Can interface have default methods?", "When would you choose abstract class?"],
    source: "java/12-abstract-class-vs-interface/"
  },
  {
    id: "java-string-001",
    skill: "Java",
    topic: "Core Java",
    level: "Junior",
    question: "Why is String immutable in Java?",
    answer: [
      "String is immutable for security, thread safety, caching, and reliable use as a key in maps. Once created, its value cannot be changed."
    ],
    keyPoints: ["String pool depends on immutability.", "Safe for sharing between threads.", "Good for HashMap keys."],
    followUps: ["What is String pool?", "StringBuilder vs StringBuffer?"],
    source: "java/13-string-stringbuilder-stringbuffer/"
  },
  {
    id: "java-collections-arraylist-001",
    skill: "Java",
    topic: "Collections",
    level: "Mid",
    question: "How does ArrayList work internally?",
    answer: [
      "ArrayList uses an internal array. When the array becomes full, it creates a bigger array and copies old elements into it.",
      "It is fast for random access but can be slow for insert or delete in the middle because elements may need shifting."
    ],
    keyPoints: ["Backed by array.", "Random access is O(1).", "Middle insert/delete can be O(n)."],
    followUps: ["ArrayList vs LinkedList?", "What is initial capacity?"],
    source: "java/collections-framework/arraylist-internals/"
  },
  {
    id: "java-collections-hashmap-001",
    skill: "Java",
    topic: "Collections",
    level: "Mid",
    question: "How does HashMap work internally?",
    answer: [
      "HashMap stores key-value pairs using hashing. It calculates hash for the key, finds a bucket, and stores the entry there.",
      "If multiple keys go to the same bucket, collision handling is used. In modern Java, long collision chains can become trees."
    ],
    keyPoints: ["Uses hashCode and equals.", "Average get/put is O(1).", "Bad hash can reduce performance."],
    followUps: ["Why override equals and hashCode together?", "What is collision?"],
    source: "java/collections-framework/hashmap-internals/"
  },
  {
    id: "java-jvm-memory-001",
    skill: "Java",
    topic: "JVM",
    level: "Mid",
    question: "Explain JVM memory areas in simple words.",
    answer: [
      "JVM memory mainly includes heap, stack, method area, program counter, and native method stack. Objects are stored in heap. Method calls and local variables are stored in stack frames."
    ],
    keyPoints: ["Heap stores objects.", "Stack stores method calls.", "Each thread has its own stack."],
    followUps: ["What causes StackOverflowError?", "What causes OutOfMemoryError?"],
    source: "java/jvm/memory-structure/"
  },
  {
    id: "java-jvm-gc-001",
    skill: "Java",
    topic: "JVM",
    level: "Mid",
    question: "What is garbage collection in Java?",
    answer: [
      "Garbage collection automatically removes objects that are no longer reachable. It helps manage memory, but it does not remove the need to write memory-conscious code."
    ],
    keyPoints: ["GC works on unreachable objects.", "It runs automatically.", "Memory leaks can still happen through unwanted references."],
    followUps: ["Can we force GC?", "What is memory leak in Java?"],
    source: "java/jvm/garbage-collection/"
  },
  {
    id: "java-thread-race-001",
    skill: "Java",
    topic: "Multithreading",
    level: "Mid",
    question: "What is a race condition?",
    answer: [
      "A race condition happens when multiple threads access shared data at the same time and the final result depends on timing. It can produce wrong or inconsistent output."
    ],
    keyPoints: ["Shared mutable state is risky.", "Use synchronization or locks.", "Atomic classes can help for simple counters."],
    followUps: ["How do you fix race condition?", "What is thread safety?"],
    source: "java/multithreading/race-condition-sleep-wait/"
  },
  {
    id: "java-thread-pool-admission-001",
    skill: "Java",
    topic: "Multithreading",
    level: "Mid",
    question: "A busy thread pool has one core worker, at most two workers, and one queue slot. What happens to the first four tasks?",
    answer: [
      "The first starts the core worker. If it stays busy, the second queues. With the queue full, the third task can start the second worker.",
      "If both workers remain busy and the queue is still full, the fourth task goes to the rejection policy."
    ],
    keyPoints: ["Core workers first, then the queue, then extra workers.", "Rejection behavior comes from the configured policy."],
    followUps: ["What changes with an unbounded queue?", "What does CallerRunsPolicy do?"],
    source: "technical-interview-prep/java-multithreading/tutorial/"
  },
  {
    id: "java-thread-future-timeout-001",
    skill: "Java",
    topic: "Multithreading",
    level: "Senior",
    question: "A timed Future.get throws TimeoutException. Has the underlying task stopped?",
    answer: [
      "The timeout ends the wait for a result. The underlying task can keep running.",
      "A regular Future can request cancellation with interruption. The task needs to cooperate. For I/O I would also configure a timeout on the operation itself."
    ],
    keyPoints: ["A wait timeout and task cancellation are separate.", "The worker must cooperate with interruption."],
    followUps: ["How does CompletableFuture cancellation differ?", "When would you restore the interrupt flag?"],
    source: "technical-interview-prep/java-multithreading/deep/"
  },
  {
    id: "java-thread-volatile-001",
    skill: "Java",
    topic: "Multithreading",
    level: "Senior",
    question: "What does volatile do in Java?",
    answer: [
      "volatile makes changes to a variable visible across threads. It is useful for simple flags. It does not make compound operations like count++ atomic."
    ],
    keyPoints: ["Visibility, not full atomicity.", "Good for flags.", "Use AtomicInteger or locks for increments."],
    followUps: ["volatile vs synchronized?", "Why is count++ not atomic?"],
    source: "java/multithreading/volatile-atomic-and-happens-before/"
  },
  {
    id: "java-exception-checked-001",
    skill: "Java",
    topic: "Exception Handling",
    level: "Junior",
    question: "What is the difference between checked and unchecked exceptions?",
    answer: [
      "Checked exceptions are checked at compile time and must be handled or declared. Unchecked exceptions happen at runtime and usually represent programming mistakes or invalid state."
    ],
    keyPoints: ["IOException is checked.", "NullPointerException is unchecked.", "Do not catch exceptions blindly."],
    followUps: ["When would you create custom exception?", "throw vs throws?"],
    source: "java/exception-handling/"
  },
  {
    id: "spring-core-application-001",
    skill: "Spring Boot",
    topic: "Core",
    level: "Junior",
    question: "What does @SpringBootApplication do?",
    answer: [
      "@SpringBootApplication is a convenience annotation. It combines configuration, component scanning, and auto-configuration for a Spring Boot application."
    ],
    keyPoints: ["Includes @Configuration.", "Includes @EnableAutoConfiguration.", "Includes @ComponentScan."],
    followUps: ["Where should main class be placed?", "What is auto-configuration?"],
    source: "spring/core/springbootapplication/"
  },
  {
    id: "spring-core-di-001",
    skill: "Spring Boot",
    topic: "Core",
    level: "Junior",
    question: "What is dependency injection?",
    answer: [
      "Dependency injection means objects receive their dependencies from outside instead of creating them directly. In Spring, the container creates and injects beans."
    ],
    keyPoints: ["Improves loose coupling.", "Makes testing easier.", "Constructor injection is usually preferred."],
    followUps: ["Constructor vs field injection?", "What is a bean?"],
    source: "spring/core/dependency-injection/"
  },
  {
    id: "spring-core-conditions-001",
    skill: "Spring Boot",
    topic: "Core",
    level: "Mid",
    question: "You expected Spring Boot to create a default bean, but it did not. How would you check why?",
    answer: [
      "I'd start the app with --debug and read the conditions report for that auto-configuration.",
      "I'd check whether the required library is present, whether the property values match, and whether the application already supplies a bean of that type."
    ],
    keyPoints: ["Read the conditions report.", "Check dependencies, properties, and existing beans."],
    followUps: ["What can happen if you define your own DataSource bean?"],
    source: "technical-interview-prep/spring-boot-foundations/deep/"
  },
  {
    id: "spring-core-missing-component-001",
    skill: "Spring Boot",
    topic: "Core",
    level: "Mid",
    question: "You added @Service, but Spring says the bean is missing. What would you check first?",
    answer: [
      "I'd check the service's package. By default, component scanning starts in the package of the application class and includes its subpackages.",
      "If the service is outside those packages, I'd move the application class to the root package or register the service through an explicit scan or import."
    ],
    keyPoints: ["Check the scan root.", "Check how the service is registered."],
    followUps: ["How would you check whether a profile prevented the bean from being registered?"],
    source: "technical-interview-prep/spring-boot-foundations/compact/"
  },
  {
    id: "spring-rest-controller-001",
    skill: "Spring Boot",
    topic: "REST API",
    level: "Junior",
    question: "What is the difference between @Controller and @RestController?",
    answer: [
      "@Controller is mainly used for web pages. @RestController is used for REST APIs and returns data directly in the response body."
    ],
    keyPoints: ["@RestController includes @ResponseBody.", "Use it for JSON APIs.", "Use @Controller for MVC views."],
    followUps: ["What is @ResponseBody?", "How does JSON conversion happen?"],
    source: "spring/rest-api/controller-restcontroller/"
  },
  {
    id: "spring-rest-layered-001",
    skill: "Spring Boot",
    topic: "REST API",
    level: "Mid",
    question: "Explain layered architecture in a Spring Boot REST API.",
    answer: [
      "A common Spring Boot API has controller, service, repository, DTO, and entity layers. Controller handles HTTP request. Service contains business logic. Repository handles database access."
    ],
    keyPoints: ["Controller should stay thin.", "Service owns business rules.", "Repository talks to database."],
    followUps: ["Why not put business logic in controller?", "DTO vs entity?"],
    source: "spring/rest-api/layered-architecture/"
  },
  {
    id: "spring-rest-conversion-validation-001",
    skill: "Spring Boot",
    topic: "REST API",
    level: "Mid",
    question: "An Employee API returns 400 for broken JSON and for a blank name. Where does each request fail?",
    answer: [
      "Broken JSON fails in the message converter before Spring can create the request DTO.",
      "A blank name can be read into the DTO. Bean Validation then rejects it before the controller method runs."
    ],
    keyPoints: ["Conversion runs before DTO validation.", "Both requests can return 400.", "Field errors help clients fix validation failures."],
    followUps: ["When could the API return 415 instead?", "Where would you check for a duplicate email?"],
    source: "technical-interview-prep/spring-mvc-rest/deep/"
  },
  {
    id: "spring-rest-update-idempotency-001",
    skill: "Spring Boot",
    topic: "REST API",
    level: "Mid",
    question: "What does idempotent mean, and can a second DELETE return 404?",
    answer: [
      "An idempotent request has the same intended effect when repeated. After one DELETE or the same DELETE sent twice, the employee is gone.",
      "The status can change. The first call can return 204 and the second can return 404."
    ],
    keyPoints: ["Focus on the intended effect.", "The response status can differ."],
    followUps: ["What does PUT replace?", "How can the operation in a PATCH affect whether it is idempotent?"],
    source: "technical-interview-prep/spring-mvc-rest/compact/"
  },
  {
    id: "spring-validation-001",
    skill: "Spring Boot",
    topic: "Validation",
    level: "Mid",
    question: "How do you validate request data in Spring Boot?",
    answer: [
      "I create a request DTO, add validation annotations like @NotBlank or @NotNull, and use @Valid in the controller method. Validation errors can be handled using a global exception handler."
    ],
    keyPoints: ["Validate DTO, not entity.", "Use @Valid.", "Return clear error response."],
    followUps: ["How do you handle MethodArgumentNotValidException?", "Why use DTO?"],
    source: "spring/validation-exception/validation-dto/"
  },
  {
    id: "spring-exception-global-001",
    skill: "Spring Boot",
    topic: "Exception Handling",
    level: "Mid",
    question: "What is a global exception handler in Spring Boot?",
    answer: [
      "A global exception handler is a central place to handle exceptions for the application. We usually create it with @RestControllerAdvice and methods with @ExceptionHandler."
    ],
    keyPoints: ["Keeps controller clean.", "Returns consistent error response.", "Maps exception to proper HTTP status."],
    followUps: ["What status for not found?", "How to handle validation errors?"],
    source: "spring/validation-exception/global-exception-handler/"
  },
  {
    id: "spring-jpa-repository-001",
    skill: "Spring Boot",
    topic: "JPA",
    level: "Junior",
    question: "What is Spring Data JPA repository?",
    answer: [
      "A repository is an interface used to perform database operations. Spring Data JPA provides common CRUD methods and can create queries from method names."
    ],
    keyPoints: ["Reduces boilerplate.", "JpaRepository gives CRUD and pagination support.", "Repository should not contain business logic."],
    followUps: ["CrudRepository vs JpaRepository?", "What are query methods?"],
    source: "spring/data-jpa/entity-and-repository/"
  },
  {
    id: "spring-jpa-transactional-001",
    skill: "Spring Boot",
    topic: "JPA",
    level: "Mid",
    question: "What is the use of @Transactional?",
    answer: [
      "@Transactional makes a method run inside a database transaction. If something fails, changes can be rolled back so data remains consistent."
    ],
    keyPoints: ["Used mostly in service layer.", "Rollback protects consistency.", "Read-only can help for read operations."],
    followUps: ["What is transaction rollback?", "Where should @Transactional be placed?"],
    source: "spring/data-jpa/transactional/"
  },
  {
    id: "spring-jpa-flush-rollback-001",
    skill: "Spring Boot",
    topic: "JPA",
    level: "Mid",
    question: "Hibernate already logged an UPDATE. A runtime exception then leaves the transactional service method. What happens to that update?",
    answer: [
      "Flush can send the UPDATE while the transaction is still open. With the default rollback rule for a runtime exception, Spring rolls back that transaction.",
      "A later transaction can read the old value. Check it with a fresh read after rollback."
    ],
    keyPoints: ["Flush sends SQL.", "Commit makes the change permanent.", "Rollback can discard a flushed update."],
    followUps: ["What happens if the method returns normally after flushing?", "Where would you catch the exception to let Spring see it first?"],
    source: "technical-interview-prep/spring-data-jpa/tutorial/"
  },
  {
    id: "spring-jpa-managed-detached-001",
    skill: "Spring Boot",
    topic: "JPA",
    level: "Mid",
    question: "You load an employee, detach it, and change its name. Will Hibernate write the change automatically?",
    answer: [
      "Dirty checking tracks managed entities. After detaching the employee, a setter changes only the Java object in memory.",
      "To write the change, I'd load the employee inside a write transaction and update that managed instance, or merge the detached state and use the returned managed object."
    ],
    keyPoints: ["Know whether the object is managed.", "Merge returns the managed instance."],
    followUps: ["When can findById avoid a second SELECT for the same ID?", "Why can calling save twice be unnecessary for a managed update?"],
    source: "technical-interview-prep/spring-data-jpa/compact/"
  },
  {
    id: "spring-jpa-nplusone-001",
    skill: "Spring Boot",
    topic: "JPA",
    level: "Senior",
    question: "What is the N+1 query problem?",
    answer: [
      "N+1 happens when one query loads parent records and then one extra query runs for each related child record. It can make APIs slow when data grows."
    ],
    keyPoints: ["Common with lazy relations.", "Fix with fetch join, entity graph, or DTO query.", "Always check SQL logs for hidden queries."],
    followUps: ["How do you detect N+1?", "Fetch join vs entity graph?"],
    source: "spring/data-jpa/n-plus-one-problem/"
  },
  {
    id: "spring-security-jwt-001",
    skill: "Spring Boot",
    topic: "Security",
    level: "Senior",
    question: "Explain JWT authentication flow.",
    answer: [
      "User logs in with credentials. Server validates user and returns a signed token. Client sends the token in Authorization header. Server validates token on each protected request."
    ],
    keyPoints: ["JWT is signed.", "Do not store password in token.", "Validate token on each request."],
    followUps: ["Where should JWT be stored?", "Authentication vs authorization?"],
    source: "spring/security/jwt-flow/"
  },
  {
    id: "spring-security-jwt-status-001",
    skill: "Spring Boot",
    topic: "Security",
    level: "Mid",
    question: "A user has a valid JWT but gets 403 on an admin route. What would you check?",
    answer: [
      "The API has verified the user's identity, so I'd check the authorization rule and the authorities Spring created from the token.",
      "For hasRole(\"ADMIN\"), the usual authority is ROLE_ADMIN. I'd check that the converter reads the issuer's roles claim and gives it the expected prefix."
    ],
    keyPoints: ["A valid token can still lack permission.", "Check the claim-to-authority mapping."],
    followUps: ["What would the API return if the token were missing?", "Would the controller run if Spring Security denies the request?"],
    source: "technical-interview-prep/spring-security-jwt/tutorial/"
  },
  {
    id: "spring-security-jwt-logout-001",
    skill: "Spring Boot",
    topic: "Security",
    level: "Senior",
    question: "Why can a JWT keep working after logout, and how would you stop it immediately?",
    answer: [
      "An API that validates a JWT locally can accept it until expiry while its signature and claims are valid. Revoking the refresh token prevents new tokens for that session.",
      "For immediate revocation, the API can check a shared denylist using the issuer and token ID. Keep the entry until the token can no longer be accepted."
    ],
    keyPoints: ["Distinguish refresh revocation from access-token revocation.", "Set the entry lifetime to cover the remaining accepted lifetime."],
    followUps: ["What state does a denylist add?", "What is refresh token rotation?"],
    source: "technical-interview-prep/spring-security-jwt/deep/"
  },
  {
    id: "spring-testing-mockmvc-001",
    skill: "Spring Boot",
    topic: "Testing",
    level: "Mid",
    question: "What is MockMvc used for?",
    answer: [
      "MockMvc is used to test Spring MVC controllers without starting a real server. We can test request mapping, status codes, validation, and response body."
    ],
    keyPoints: ["Good for controller tests.", "Service can be mocked.", "Tests API behavior."],
    followUps: ["@WebMvcTest vs @SpringBootTest?", "What should controller tests verify?"],
    source: "spring/testing/mockmvc-controller-test/"
  },
  {
    id: "spring-testing-mock-or-bean-001",
    skill: "Spring Boot",
    topic: "Testing",
    level: "Mid",
    question: "A @WebMvcTest controller needs an EmployeeService. Why does a field annotated with plain @Mock fail to supply it?",
    answer: [
      "@Mock can create a Mockito object for the test class. Spring still needs a bean to inject when it creates the controller.",
      "I can use @MockitoBean to supply a service mock inside the test's Spring context."
    ],
    keyPoints: ["A Mockito object and a Spring test bean serve different purposes.", "Keep MVC conversion and validation real."],
    followUps: ["How would you prove an invalid request never reaches the service?"],
    source: "technical-interview-prep/spring-testing/tutorial/"
  },
  {
    id: "spring-testing-random-port-transaction-001",
    skill: "Spring Boot",
    topic: "Testing",
    level: "Senior",
    question: "Why can rows remain after a @Transactional test calls a Spring Boot app on a random port?",
    answer: [
      "The server handles the HTTP request on a different thread and uses its own transaction. The transaction on the test method only controls work done inside the test transaction.",
      "I use a dedicated test database or explicitly clean up the writes made by the server."
    ],
    keyPoints: ["Real HTTP requests run on server threads.", "Plan how to isolate or clean up test data."],
    followUps: ["What does @DataJpaTest roll back by default?", "When would you use a container for the database?"],
    source: "technical-interview-prep/spring-testing/deep/"
  },
  {
    id: "spring-resilience-execution-order-001",
    skill: "Spring Boot",
    topic: "Resilience4j",
    level: "Senior",
    question: "A Feign lookup fails once and then succeeds on retry. How many outcomes does the circuit breaker record?",
    answer: [
      "If CircuitBreaker wraps Retry, it records one successful logical call. The time spent on both attempts and backoff can also make that call slow.",
      "If Retry wraps CircuitBreaker, the breaker records one failure and one success when both attempts are permitted and the first exception counts as a failure."
    ],
    keyPoints: ["Identify the outer wrapper.", "Separate requests from downstream attempts.", "Verify the order using downstream invocations and breaker events."],
    followUps: ["What happens if the breaker opens after the first attempt?", "How does a bulkhead outside Retry affect concurrency during backoff?"],
    source: "technical-interview-prep/resilience4j/deep/"
  },
  {
    id: "spring-resilience-required-lookup-001",
    skill: "Spring Boot",
    topic: "Resilience4j",
    level: "Mid",
    question: "Employee Service times out during task assignment. How should Task Service handle the dependency failure?",
    answer: [
      "I'd enforce Feign client timeouts and allow a bounded retry of the employee lookup for transient failures, provided the caller's deadline allows it.",
      "If validation is still unavailable, I'd return a dependency error such as HTTP 503 before persisting the assignment. I'd use a circuit breaker and bulkhead to protect Task Service during sustained failures."
    ],
    keyPoints: ["Retry the read-only lookup within the request budget.", "Require validation before saving.", "Differentiate dependency failures from business outcomes."],
    followUps: ["How would you handle a confirmed missing employee?", "What would change if the dependency call were a write?"],
    source: "technical-interview-prep/resilience4j/compact/"
  },
  {
    id: "rest-stateless-001",
    skill: "REST API",
    topic: "REST Concepts",
    level: "Junior",
    question: "What does stateless mean in REST API?",
    answer: [
      "Stateless means each request contains all information needed to process it. The server does not depend on previous request state."
    ],
    keyPoints: ["Improves scalability.", "Token or request data carries context.", "Server should not depend on session for API state."],
    followUps: ["Is JWT stateless?", "Why stateless APIs scale better?"],
    source: "rest-api/rest-fundamentals/"
  },
  {
    id: "rest-methods-001",
    skill: "REST API",
    topic: "HTTP Methods",
    level: "Junior",
    question: "What is the difference between GET, POST, PUT, PATCH, and DELETE?",
    answer: [
      "GET reads data. POST creates data or triggers an action. PUT replaces a resource. PATCH updates part of a resource. DELETE removes a resource."
    ],
    keyPoints: ["GET should not change data.", "PUT is usually full update.", "PATCH is partial update."],
    followUps: ["PUT vs PATCH?", "Which methods are idempotent?"],
    source: "rest-api/http-methods/"
  },
  {
    id: "rest-status-001",
    skill: "REST API",
    topic: "Status Codes",
    level: "Junior",
    question: "Which HTTP status codes do you commonly use in REST APIs?",
    answer: [
      "Common codes are 200 for success, 201 for created, 204 for success without body, 400 for bad request, 401 for unauthenticated, 403 for forbidden, 404 for not found, and 500 for server error."
    ],
    keyPoints: ["Use correct status for clear API contract.", "Do not return 200 for errors.", "Validation errors often use 400."],
    followUps: ["401 vs 403?", "When use 409 Conflict?"],
    source: "rest-api/status-codes/"
  },
  {
    id: "rest-idempotency-001",
    skill: "REST API",
    topic: "REST Concepts",
    level: "Mid",
    question: "What is idempotency?",
    answer: [
      "Idempotency means making the same request multiple times has the same final effect on the server. GET, PUT, and DELETE are usually idempotent. POST is usually not."
    ],
    keyPoints: ["Same final state matters.", "Response can still differ.", "Important for retries."],
    followUps: ["Is DELETE idempotent?", "Why is POST not idempotent?"],
    source: "rest-api/idempotency/"
  },
  {
    id: "rest-error-response-001",
    skill: "REST API",
    topic: "API Design",
    level: "Mid",
    question: "What should a good REST error response contain?",
    answer: [
      "A good error response should contain proper HTTP status, error code, clear message, timestamp or trace id if needed, and field errors for validation problems."
    ],
    keyPoints: ["Consistent format.", "Clear message.", "No sensitive internal details."],
    followUps: ["How do you handle validation errors?", "Why avoid stack trace in response?"],
    source: "rest-api/error-response-design/"
  },
  {
    id: "sql-joins-001",
    skill: "SQL / MySQL",
    topic: "Joins",
    level: "Junior",
    question: "What is the difference between INNER JOIN and LEFT JOIN?",
    answer: [
      "INNER JOIN returns only matching rows from both tables. LEFT JOIN returns all rows from the left table and matching rows from the right table. If there is no match, right table columns are null."
    ],
    keyPoints: ["INNER means matching only.", "LEFT keeps all left rows.", "Useful for optional relationships."],
    followUps: ["When would you use LEFT JOIN?", "How to find records without match?"],
    source: "sql-mysql/joins/"
  },
  {
    id: "sql-left-join-empty-count-001",
    skill: "SQL / MySQL",
    topic: "Joins",
    level: "Mid",
    question: "How do you count active employees and still include departments with zero active employees?",
    answer: [
      "Start from Department and LEFT JOIN Employee. Add the active condition to the ON clause so the left side is preserved even when no active employee matches.",
      "Group by department and count the employee ID. The null employee ID for an empty department is skipped by COUNT."
    ],
    keyPoints: ["Preserve departments with a LEFT JOIN.", "Use ON for the active filter.", "Count a non-null key from the matched side."],
    followUps: ["What would COUNT(*) return for an empty department?", "What changes if the active filter moves to WHERE?"],
    source: "technical-interview-prep/mysql/tutorial/"
  },
  {
    id: "sql-plan-estimate-actual-001",
    skill: "SQL / MySQL",
    topic: "Query Optimization",
    level: "Mid",
    question: "What is the difference between EXPLAIN and EXPLAIN ANALYZE in MySQL?",
    answer: [
      "EXPLAIN gives a plan with estimates, such as the chosen index and the estimated rows it will examine.",
      "EXPLAIN ANALYZE runs the query and reports actual row counts, timing, and loops. I compare those results to the estimates on a SELECT I can safely run."
    ],
    keyPoints: ["Distinguish plan estimates from execution measurements.", "Check which index was chosen and the access method."],
    followUps: ["What is possible_keys compared with key?", "When can a table scan be a reasonable choice?"],
    source: "technical-interview-prep/mysql/deep/"
  },
  {
    id: "sql-index-001",
    skill: "SQL / MySQL",
    topic: "Indexes",
    level: "Mid",
    question: "What is an index in MySQL?",
    answer: [
      "An index is a data structure that helps the database find rows faster. It improves read queries but adds cost to insert, update, and delete operations."
    ],
    keyPoints: ["Speeds up search/filter/sort.", "Too many indexes slow writes.", "Useful on columns used in WHERE and JOIN."],
    followUps: ["What is composite index?", "Why not index every column?"],
    source: "sql-mysql/indexes/"
  },
  {
    id: "sql-transaction-001",
    skill: "SQL / MySQL",
    topic: "Transactions",
    level: "Mid",
    question: "What are ACID properties?",
    answer: [
      "ACID stands for Atomicity, Consistency, Isolation, and Durability. These properties help ensure database transactions are reliable and keep data correct."
    ],
    keyPoints: ["Atomicity means all or nothing.", "Isolation handles concurrent transactions.", "Durability means committed data survives."],
    followUps: ["What is rollback?", "What are isolation levels?"],
    source: "sql-mysql/transactions-acid/"
  },
  {
    id: "sql-optimization-001",
    skill: "SQL / MySQL",
    topic: "Optimization",
    level: "Senior",
    question: "How do you improve a slow SQL query?",
    answer: [
      "First I check the query, indexes, joins, filters, and execution plan. Then I reduce unnecessary columns, add or improve indexes, avoid functions on indexed columns, and paginate large results."
    ],
    keyPoints: ["Use EXPLAIN.", "Check indexes.", "Avoid SELECT * for large data."],
    followUps: ["What is EXPLAIN?", "How can indexes hurt performance?"],
    source: "sql-mysql/query-optimization/"
  },
  {
    id: "dsa-complexity-001",
    skill: "DSA",
    topic: "Complexity",
    level: "Junior",
    question: "What is time complexity?",
    answer: [
      "Time complexity describes how the number of operations grows when input size grows. Big O is used to express this growth."
    ],
    keyPoints: ["O(1), O(log n), O(n), O(n log n), O(n^2).", "Focus on growth, not exact time.", "Drop constants."],
    followUps: ["What is space complexity?", "Why ignore constants?"],
    source: "dsa/01-complexity-analysis/"
  },
  {
    id: "dsa-hashing-001",
    skill: "DSA",
    topic: "Hashing",
    level: "Junior",
    question: "When do you use HashMap in DSA problems?",
    answer: [
      "I use HashMap when I need fast lookup, frequency counting, grouping, or checking if a value was seen before."
    ],
    keyPoints: ["Average lookup O(1).", "Useful for two sum.", "Uses extra memory."],
    followUps: ["HashMap vs HashSet?", "What is frequency map?"],
    source: "dsa/05-hashing-and-sets/"
  },
  {
    id: "dsa-two-pointers-001",
    skill: "DSA",
    topic: "Patterns",
    level: "Mid",
    question: "What is the two pointers pattern?",
    answer: [
      "Two pointers means using two indexes to scan data efficiently. It is common in arrays, strings, sorted data, and linked list problems."
    ],
    keyPoints: ["Can reduce nested loops.", "Common for sorted arrays.", "Useful for palindrome and pair problems."],
    followUps: ["When use fast and slow pointers?", "Two pointers vs sliding window?"],
    source: "dsa/12-interview-patterns/"
  },
  {
    id: "dsa-sliding-window-001",
    skill: "DSA",
    topic: "Patterns",
    level: "Mid",
    question: "What is sliding window?",
    answer: [
      "Sliding window is used for subarray or substring problems where we maintain a moving range instead of recalculating from scratch."
    ],
    keyPoints: ["Useful for contiguous data.", "Can be fixed or variable size.", "Often improves O(n^2) to O(n)."],
    followUps: ["Fixed vs variable window?", "When not to use sliding window?"],
    source: "dsa/12-interview-patterns/"
  },
  {
    id: "dsa-dp-001",
    skill: "DSA",
    topic: "Dynamic Programming",
    level: "Senior",
    question: "How do you identify a dynamic programming problem?",
    answer: [
      "A problem may need dynamic programming when it has overlapping subproblems and optimal substructure. That means smaller results can be reused to build the final answer."
    ],
    keyPoints: ["Overlapping subproblems.", "Optimal substructure.", "Use memoization or tabulation."],
    followUps: ["Memoization vs tabulation?", "What is state in DP?"],
    source: "dsa/10-dynamic-programming/"
  },
  {
    id: "coding-two-sum-001",
    skill: "Java Coding Problems",
    topic: "Arrays",
    level: "Junior",
    question: "How do you solve Two Sum?",
    answer: [
      "Use a HashMap to store numbers and their indexes. For each number, calculate target minus current number and check if that value already exists in the map."
    ],
    keyPoints: ["One pass solution.", "Time O(n).", "Space O(n)."],
    followUps: ["Can it be solved without extra space?", "What if array is sorted?"],
    source: "java-coding-problems/two-sum/"
  },
  {
    id: "coding-max-subarray-001",
    skill: "Java Coding Problems",
    topic: "Arrays",
    level: "Mid",
    question: "Explain Kadane's algorithm for maximum subarray.",
    answer: [
      "Kadane's algorithm keeps current sum and best sum. If current sum becomes worse than starting fresh, we restart from current element."
    ],
    keyPoints: ["Time O(n).", "Handles continuous subarray.", "Track current and best."],
    followUps: ["How handle all negative numbers?", "Can you print the subarray too?"],
    source: "java-coding-problems/maximum-subarray/"
  },
  {
    id: "system-scale-001",
    skill: "Backend System Design",
    topic: "Scalability",
    level: "Mid",
    question: "What does scalability mean in backend systems?",
    answer: [
      "Scalability means the system can handle increased load by adding resources or improving design. We can scale vertically by using a bigger server or horizontally by adding more servers."
    ],
    keyPoints: ["Vertical scaling means bigger machine.", "Horizontal scaling means more machines.", "Stateless services are easier to scale."],
    followUps: ["What is load balancing?", "Why stateless helps scaling?"],
    source: "backend-system-design/scalability-basics/"
  },
  {
    id: "system-microservices-discovery-001",
    skill: "Backend System Design",
    topic: "Microservices",
    level: "Mid",
    question: "How do Eureka, a load balancer, and a gateway fit into a request to Task Service?",
    answer: [
      "The gateway routes the client request to Task Service. Eureka provides registered service addresses, and a load balancer chooses an instance when an application calls by service name.",
      "Task Service can use the same discovery setup to call Employee Service directly for the assignee check."
    ],
    keyPoints: ["Discovery finds instances.", "Load balancing selects an instance.", "The gateway handles client-facing routing."],
    followUps: ["Why can a registered instance still fail a call?", "How does a configured URL change the Feign lookup?"],
    source: "technical-interview-prep/microservices-architecture/deep/"
  },
  {
    id: "system-microservices-task-failure-001",
    skill: "Backend System Design",
    topic: "Microservices",
    level: "Senior",
    question: "What changes if an employee lookup fails before Task Service saves, compared with a task response lost after the save?",
    answer: [
      "If the required lookup fails first, Task Service can return a dependency error without saving the task.",
      "If the save already committed, a retry can create a duplicate. The API can store an idempotency key with the write and return the earlier result when the client repeats the key."
    ],
    keyPoints: ["Identify whether the write committed.", "Make retries safe at the service that owns the write."],
    followUps: ["How would you avoid losing an event after the task commits?", "Which Task Service read could stay available during the lookup outage?"],
    source: "technical-interview-prep/microservices-architecture/deep/"
  },
  {
    id: "system-cache-001",
    skill: "Backend System Design",
    topic: "Caching",
    level: "Mid",
    question: "Why do we use caching?",
    answer: [
      "Caching stores frequently used data in a faster place so the system can respond quickly and reduce database load."
    ],
    keyPoints: ["Improves speed.", "Reduces repeated database queries.", "Need invalidation strategy."],
    followUps: ["What can go wrong with cache?", "What is cache invalidation?"],
    source: "backend-system-design/caching/"
  },
  {
    id: "system-redis-cache-stale-001",
    skill: "Backend System Design",
    topic: "Caching",
    level: "Senior",
    question: "How can Redis contain an old value even when you evict after the database commits?",
    answer: [
      "A reader can miss the cache and read the old row before the write commits. If it fills Redis after the writer evicts the key, the old value is cached again.",
      "A TTL limits the lifetime of that copy. When stale reads could break a business rule, use a version check or read from the source."
    ],
    keyPoints: ["Evict after commit.", "A concurrent fill can restore old data.", "Choose a freshness guarantee for the business rule."],
    followUps: ["How can an outbox help after a failed eviction?", "What race can happen when eviction happens before commit?"],
    source: "technical-interview-prep/redis-caching/deep/"
  },
  {
    id: "system-redis-ttl-eviction-001",
    skill: "Backend System Design",
    topic: "Caching",
    level: "Mid",
    question: "Why might an entry with a 30-second TTL be missing after five seconds?",
    answer: [
      "An update may have invalidated the entry. Redis may also have evicted it under memory pressure if the policy allows it.",
      "I would check for source updates, evicted key counts, and memory use. The next cache-aside miss can load the value again from the source."
    ],
    keyPoints: ["TTL sets when a key expires.", "Invalidation or eviction can remove a key sooner.", "A cache hit does not reset this TTL."],
    followUps: ["What do TTL values -1 and -2 mean?", "What happens if Redis reaches its memory limit with noeviction?"],
    source: "technical-interview-prep/redis-caching/tutorial/"
  },
  {
    id: "system-rabbitmq-confirm-return-001",
    skill: "Backend System Design",
    topic: "Messaging",
    level: "Mid",
    question: "How can RabbitMQ confirm a publish that no queue receives?",
    answer: [
      "A positive publisher confirm says the broker handled the publish. The exchange can handle the publish without finding a matching queue.",
      "With mandatory publishing, the broker returns the unroutable message. Track the return and the confirm together. The consumer sends a separate acknowledgement after processing a delivery."
    ],
    keyPoints: ["Confirm reports broker handling.", "A mandatory unroutable publish is returned.", "Consumer acknowledgement records processing."],
    followUps: ["What happens if the producer loses the confirm?", "How would you test a missing binding?"],
    source: "technical-interview-prep/rabbitmq-kafka/tutorial/"
  },
  {
    id: "system-kafka-group-offset-001",
    skill: "Backend System Design",
    topic: "Messaging",
    level: "Senior",
    question: "A Kafka consumer writes to the database and crashes before committing. What happens after restart?",
    answer: [
      "The group resumes from its committed offset. It can read the record again even though the first database write succeeded.",
      "Store a unique processed event ID with the business write in one database transaction. A retry can then acknowledge the repeated event without applying a second change."
    ],
    keyPoints: ["A commit records where the group resumes.", "A crash before the commit can repeat work.", "Make the business effect idempotent."],
    followUps: ["What if the consumer commits before the database write?", "Can a different group still read that record?"],
    source: "technical-interview-prep/rabbitmq-kafka/deep/"
  },
  {
    id: "system-docker-compose-redis-001",
    skill: "Backend System Design",
    topic: "Deployment",
    level: "Mid",
    question: "The Spring Boot app works on the host but cannot reach Redis at localhost in Compose. What would you check?",
    answer: [
      "Inside the app container, localhost points to the app itself. I would use the Redis Compose service name and container port, such as redis:6379.",
      "I would check that both containers share a network, Redis is healthy, and the app got the expected host and port settings."
    ],
    keyPoints: ["Use a service name on the Compose network.", "Use the container port for service calls.", "Check the dependency's health and app settings."],
    followUps: ["Does Redis need a published host port?", "Would a startup health check prevent a later Redis outage?"],
    source: "technical-interview-prep/docker-ci-cd/tutorial/"
  },
  {
    id: "system-cicd-promote-rollback-001",
    skill: "Backend System Design",
    topic: "Deployment",
    level: "Senior",
    question: "How would you promote a tested Spring Boot image and recover from a failed rollout?",
    answer: [
      "I would publish the verified image, record its digest, and deploy the same digest to staging and production with runtime settings for each environment.",
      "If the release fails its health or business checks, I can restore the previous image digest when the current schema and settings still support that version."
    ],
    keyPoints: ["Build once and promote the image digest.", "Verify health and a business request.", "Check data compatibility before rollback."],
    followUps: ["Why can a tag be unreliable for rollback?", "How can an expand-and-contract migration help?"],
    source: "technical-interview-prep/docker-ci-cd/deep/"
  },
  {
    id: "system-rate-limit-001",
    skill: "Backend System Design",
    topic: "Reliability",
    level: "Senior",
    question: "What is rate limiting?",
    answer: [
      "Rate limiting controls how many requests a user or client can make in a given time. It protects the system from abuse, overload, and accidental traffic spikes."
    ],
    keyPoints: ["Protects APIs.", "Can be per user, IP, or token.", "Return 429 when limit is crossed."],
    followUps: ["Token bucket vs fixed window?", "Where do you apply rate limiting?"],
    source: "backend-system-design/rate-limiting/"
  },
  {
    id: "project-diet-engine-001",
    skill: "Project",
    topic: "Diet Engine",
    level: "Mid",
    question: "Explain your Diet Engine project in interview language.",
    answer: [
      "I worked on a Diet Engine system in the nutrition and healthcare domain. The system generated personalized diet and meal plans based on user goals, food preferences, restrictions, eating pattern, and history.",
      "My work included backend APIs, business logic, database design, admin dashboard modules, mobile app integration, and automation logic."
    ],
    keyPoints: ["Mention business problem.", "Mention automation and backend logic.", "Mention real impact: reduced manual work."],
    followUps: ["What challenges did you face?", "How did you handle dynamic diet rules?"],
    source: "interview-preparation/explain-current-previous-project/"
  },
  {
    id: "project-call-allocation-001",
    skill: "Project",
    topic: "Automation",
    level: "Mid",
    question: "How did your customer support call automation work?",
    answer: [
      "The system automatically scheduled and allocated calls to employees based on call type and conditions. It handled calls like weight check, motivation, birthday, feedback, and pre/post diet calls."
    ],
    keyPoints: ["Avoid duplicate assignment.", "Manage priorities.", "Reduce manual team work."],
    followUps: ["How did you avoid duplicate calls?", "How did it improve productivity?"],
    source: "interview-preparation/project-challenges/"
  },
  {
    id: "project-spring-employee-001",
    skill: "Project",
    topic: "Spring Boot Project",
    level: "Junior",
    question: "Explain your Employee Task / Call Allocation System.",
    answer: [
      "It is a Spring Boot backend project for managing employees, tasks, and call assignments. Admin can create employees, create tasks, assign tasks, and track status using REST APIs.",
      "I used controller, service, and repository layers, DTOs, entities, Spring Data JPA, MySQL, and global exception handling."
    ],
    keyPoints: ["Mention layered architecture.", "Mention REST APIs.", "Mention JPA and MySQL."],
    followUps: ["What APIs did you create?", "How did you design the database?"],
    source: "interview-preparation/spring-boot-project/"
  },
  {
    id: "behavior-self-intro-001",
    skill: "Behavioral",
    topic: "Personal",
    level: "Junior",
    question: "Tell me about yourself.",
    answer: [
      "My name is Vishwambhar Patil. I have around 9 years of experience as a Software Developer, mainly in nutrition and healthcare-related applications.",
      "I have worked on Android apps, backend APIs, admin panels, automation systems, databases, and mobile apps. Recently I am focusing more on Java backend, Spring Boot, REST APIs, and DSA."
    ],
    keyPoints: ["Keep it 1.5 to 2 minutes.", "Focus on backend direction.", "Mention real experience."],
    followUps: ["Why Java backend now?", "What was your strongest project?"],
    source: "interview-preparation/tell-me-about-yourself/"
  },
  {
    id: "behavior-job-change-001",
    skill: "Behavioral",
    topic: "Career",
    level: "Junior",
    question: "Why are you looking for a job change?",
    answer: [
      "I am looking for a job change because I want to work more in Java backend and modern backend technologies like Spring Boot. I already have practical experience in backend logic, APIs, databases, and automation systems."
    ],
    keyPoints: ["Do not speak negatively.", "Focus on growth.", "Connect to Java/Spring Boot direction."],
    followUps: ["Why should we hire you?", "What role are you looking for?"],
    source: "interview-preparation/job-change/"
  },
  {
    id: "behavior-hire-001",
    skill: "Behavioral",
    topic: "Hiring",
    level: "Mid",
    question: "Why should we hire you?",
    answer: [
      "You should hire me because I have practical experience working on real business systems and solving real problems through software. I have worked on backend systems, APIs, databases, automation tools, mobile apps, and admin dashboards."
    ],
    keyPoints: ["Mention practical experience.", "Mention automation thinking.", "Mention willingness to learn Java backend."],
    followUps: ["What value can you add?", "What is your strongest skill?"],
    source: "interview-preparation/why-should-we-hire-you/"
  },
  {"id": "audit-microservices-boundaries-001", "skill": "Microservices and Resilience4j", "topic": "Service boundaries", "level": "Mid", "question": "How do you choose microservice boundaries?", "answer": ["Split by business capability and data ownership, not by controller or table. Keep contracts explicit and avoid shared database writes."], "keyPoints": ["Independent deployment and ownership"], "followUps": ["When is a modular monolith better?"], "source": "microservices/service-boundaries/"},
  {"id": "audit-microservices-saga-001", "skill": "Microservices and Resilience4j", "topic": "Consistency", "level": "Senior", "question": "How do you maintain consistency across services?", "answer": ["Use local transactions with outbox and idempotent consumers. A saga coordinates steps and compensation; it is not a global ACID transaction."], "keyPoints": ["Compensation can itself fail"], "followUps": ["What does outbox guarantee?"], "source": "microservices/distributed-consistency/"},
  {"id": "audit-microservices-breaker-001", "skill": "Microservices and Resilience4j", "topic": "Resilience", "level": "Senior", "question": "How does a circuit breaker work?", "answer": ["Closed observes failures, open rejects calls, half-open admits limited probes. State changes depend on configured thresholds and windows."], "keyPoints": ["A breaker is not a timeout"], "followUps": ["What happens in half-open?"], "source": "microservices/circuit-breaker/"},
  {"id": "audit-microservices-retry-001", "skill": "Microservices and Resilience4j", "topic": "Resilience", "level": "Senior", "question": "When is retry unsafe?", "answer": ["Retry only suitable transient failures within the deadline, with bounded backoff and jitter. Writes need idempotency or outcome reconciliation."], "keyPoints": ["Avoid retrying permanent errors"], "followUps": ["How does retry amplify load?"], "source": "microservices/retry/"},
  {"id": "audit-microservices-bulkhead-001", "skill": "Microservices and Resilience4j", "topic": "Resilience", "level": "Senior", "question": "How do bulkhead and rate limiter differ?", "answer": ["Bulkhead limits concurrent work and isolates resources; rate limiter limits permitted arrival rate. Neither guarantees a downstream deadline."], "keyPoints": ["Bound queues and timeouts"], "followUps": ["How would you combine them?"], "source": "microservices/policy-composition/"},
  {"id": "audit-microservices-observe-001", "skill": "Microservices and Resilience4j", "topic": "Operations", "level": "Senior", "question": "How do you debug a slow request across services?", "answer": ["Use correlation IDs and distributed traces, inspect dependency spans, p95/p99, errors and saturation. Confirm bottleneck before changing resilience settings."], "keyPoints": ["Avoid sensitive data in logs"], "followUps": ["What is a latency budget?"], "source": "microservices/observability/"},
  {"id": "audit-redis-caching-aside-001", "skill": "Redis and Caching", "topic": "Cache patterns", "level": "Mid", "question": "How does cache-aside work?", "answer": ["Read cache; on miss read database and populate with TTL. Update database and invalidate affected keys after commit. Cache and database can still diverge."], "keyPoints": ["Database remains source of truth"], "followUps": ["What happens with concurrent misses?"], "source": "redis-caching/cache-patterns/"},
  {"id": "audit-redis-caching-ttl-001", "skill": "Redis and Caching", "topic": "Expiration", "level": "Mid", "question": "What is TTL versus eviction?", "answer": ["TTL expires a key according to its lifetime. Eviction removes keys under memory pressure according to configured policy; not all policies choose the same keys."], "keyPoints": ["TTL is not a memory budget"], "followUps": ["What is a volatile policy?"], "source": "redis-caching/memory-eviction/"},
  {"id": "audit-redis-caching-stampede-001", "skill": "Redis and Caching", "topic": "Load management", "level": "Mid", "question": "What is a cache stampede?", "answer": ["Many requests miss the same expired key and overload the source. Coalesce loads, use jittered TTLs and bounded fallback."], "keyPoints": ["Protect the database when Redis is down"], "followUps": ["How does avalanche differ?"], "source": "redis-caching/load-problems/"},
  {"id": "audit-redis-caching-lock-001", "skill": "Redis and Caching", "topic": "Distributed locks", "level": "Senior", "question": "Why must Redis lock release verify ownership?", "answer": ["A lease can expire while the holder still thinks it owns the lock. Delete only if token matches atomically; fencing may be needed for downstream writes."], "keyPoints": ["Lease expiry is not proof of exclusive work"], "followUps": ["What if the owner pauses?"], "source": "redis-caching/distributed-locking/"},
  {"id": "audit-redis-caching-failover-001", "skill": "Redis and Caching", "topic": "Availability", "level": "Mid", "question": "How do Sentinel and Cluster differ?", "answer": ["Sentinel monitors and coordinates primary failover for non-clustered Redis. Cluster shards keys into slots and provides failover per shard."], "keyPoints": ["Replication is not backup"], "followUps": ["What is a hash slot?"], "source": "redis-caching/availability/"},
  {"id": "audit-messaging-compare-001", "skill": "RabbitMQ and Kafka", "topic": "Broker selection", "level": "Mid", "question": "When choose RabbitMQ versus Kafka?", "answer": ["RabbitMQ is useful for routing individual messages and work queues. Kafka retains ordered partition logs with independent consumer offsets and replay."], "keyPoints": ["Choose by semantics and workload"], "followUps": ["Can Kafka act like a work queue?"], "source": "messaging/broker-comparison/"},
  {"id": "audit-messaging-ack-001", "skill": "RabbitMQ and Kafka", "topic": "RabbitMQ", "level": "Mid", "question": "Publisher confirm versus consumer ACK?", "answer": ["Confirm is broker response to publish; consumer ACK declares delivery handled. Neither proves all downstream business side effects succeeded."], "keyPoints": ["Return handling matters for unroutable publish"], "followUps": ["When should consumer ACK?"], "source": "messaging/rabbitmq-reliability/"},
  {"id": "audit-messaging-retry-001", "skill": "RabbitMQ and Kafka", "topic": "RabbitMQ", "level": "Mid", "question": "How do you prevent infinite redelivery?", "answer": ["Use bounded retry with delay and DLQ after exhaustion. ACK only after required side effects, make consumers idempotent and investigate poison messages."], "keyPoints": ["Avoid immediate requeue loops"], "followUps": ["How do you replay a DLQ safely?"], "source": "messaging/rabbitmq-retries/"},
  {"id": "audit-messaging-partition-001", "skill": "RabbitMQ and Kafka", "topic": "Kafka", "level": "Senior", "question": "How does Kafka guarantee order?", "answer": ["Ordering is within a partition, not a whole topic. Choose a stable key for entity ordering; parallel processing and retry must preserve required ordering."], "keyPoints": ["Partition choice affects scaling"], "followUps": ["What happens when partitions increase?"], "source": "messaging/kafka-storage/"},
  {"id": "audit-messaging-offset-001", "skill": "RabbitMQ and Kafka", "topic": "Kafka", "level": "Senior", "question": "When should Kafka offsets be committed?", "answer": ["Commit offsets after processing according to delivery policy. A crash after side effect and before commit can replay, so use durable idempotency."], "keyPoints": ["Offset specifies next record to consume"], "followUps": ["What causes a rebalance?"], "source": "messaging/kafka-consumers/"},
  {"id": "audit-messaging-eos-001", "skill": "RabbitMQ and Kafka", "topic": "Kafka", "level": "Senior", "question": "Does exactly-once mean a database update happens once?", "answer": ["Kafka transactions can provide atomic Kafka consume-process-produce semantics. External DB or HTTP effects are outside that transaction unless coordinated by a suitable design."], "keyPoints": ["Use outbox/inbox and idempotency"], "followUps": ["What does read_committed do?"], "source": "messaging/kafka-transactions/"},
  {"id": "audit-solid-principles-srp-001", "skill": "Design Patterns and SOLID", "topic": "SOLID", "level": "Mid", "question": "What does single responsibility mean?", "answer": ["A module should have one reason to change, usually tied to one actor or responsibility. It does not mean one method per class."], "keyPoints": ["Separate business rules from transport/storage"], "followUps": ["How can over-splitting hurt?"], "source": "solid-principles/02-single-responsibility-principle/"},
  {"id": "audit-solid-principles-ocp-001", "skill": "Design Patterns and SOLID", "topic": "SOLID", "level": "Mid", "question": "How do you apply open-closed principle?", "answer": ["Use stable abstractions and interchangeable implementations for expected variation. Avoid excessive abstraction before a real extension point exists."], "keyPoints": ["Strategy is one practical approach"], "followUps": ["When is a direct conditional better?"], "source": "solid-principles/03-open-closed-principle/"},
  {"id": "audit-solid-principles-dip-001", "skill": "Design Patterns and SOLID", "topic": "SOLID", "level": "Mid", "question": "Dependency inversion versus dependency injection?", "answer": ["DIP says high-level and low-level code depend on abstractions. DI is a construction technique for supplying dependencies; it can support DIP."], "keyPoints": ["Interfaces alone do not guarantee DIP"], "followUps": ["Why prefer constructor injection?"], "source": "solid-principles/06-dependency-inversion-principle/"},
  {"id": "audit-design-patterns-strategy-001", "skill": "Design Patterns and SOLID", "topic": "Behavioral patterns", "level": "Mid", "question": "When use Strategy rather than a large if-else?", "answer": ["When algorithms vary independently, represent each as a common interface and choose the appropriate implementation. Keep selection simple."], "keyPoints": ["Composition rather than inheritance"], "followUps": ["When would Strategy be overengineering?"], "source": "design-patterns/04-strategy-pattern/"},
  {"id": "audit-design-patterns-factory-001", "skill": "Design Patterns and SOLID", "topic": "Creational patterns", "level": "Mid", "question": "Factory Method versus Abstract Factory?", "answer": ["Factory Method delegates object construction; Abstract Factory creates families of related compatible products. Both hide concrete creation choices."], "keyPoints": ["Do not confuse simple factory with GoF Factory Method"], "followUps": ["Give a Spring-oriented example."], "source": "design-patterns/14-abstract-factory-pattern/"},
  {"id": "audit-design-patterns-proxy-001", "skill": "Design Patterns and SOLID", "topic": "Structural patterns", "level": "Mid", "question": "How do proxies help Spring transactions?", "answer": ["A proxy intercepts external calls and invokes transaction advice around the target. Calls that bypass the proxy may bypass advice."], "keyPoints": ["Self-invocation is a common trap"], "followUps": ["How do JDK and class proxies differ?"], "source": "design-patterns/09-proxy-pattern/"},
  {"id": "audit-genai-transformer-001", "skill": "GenAI, LLM, RAG and Agentic AI", "topic": "LLM internals", "level": "Mid", "question": "How does an autoregressive Transformer generate text?", "answer": ["Tokenize content, contextualize vectors with causal attention and feed-forward layers, compute next-token logits, select a token and repeat. KV caching reuses attention state."], "keyPoints": ["Token probability is not factual confidence"], "followUps": ["What does temperature change?"], "source": "genai/transformer-inference/"},
  {"id": "audit-genai-adapt-001", "skill": "GenAI, LLM, RAG and Agentic AI", "topic": "LLM applications", "level": "Mid", "question": "RAG versus fine-tuning versus tools?", "answer": ["RAG retrieves evidence at inference, fine-tuning changes weights or adapters, and tools execute typed operations or retrieve live data. Choose based on knowledge, behavior or action."], "keyPoints": ["Fine-tuning is not a freshness strategy"], "followUps": ["When would you choose RAG?"], "source": "genai/training-prompting/"},
  {"id": "audit-genai-retrieval-001", "skill": "GenAI, LLM, RAG and Agentic AI", "topic": "RAG", "level": "Mid", "question": "How does a typical RAG system work?", "answer": ["Extract, chunk, embed and index trusted documents. At query time filter by authorization, retrieve and rerank evidence, generate an answer with cited sources."], "keyPoints": ["Validate claim support and abstain if needed"], "followUps": ["How do you evaluate retrieval quality?"], "source": "genai/rag-pipeline/"},
  {"id": "audit-genai-embeddings-001", "skill": "GenAI, LLM, RAG and Agentic AI", "topic": "RAG", "level": "Mid", "question": "What does a vector database store?", "answer": ["It stores document vectors and metadata for similarity retrieval. Approximate indexes trade recall for latency; compatible embedding models and ACLs matter."], "keyPoints": ["Similarity is not factual equivalence"], "followUps": ["Why combine lexical and semantic search?"], "source": "genai/embeddings-vector-search/"},
  {"id": "audit-genai-agent-001", "skill": "GenAI, LLM, RAG and Agentic AI", "topic": "Agents", "level": "Senior", "question": "How does an AI agent execute tools?", "answer": ["The model proposes structured actions. A bounded orchestrator validates, authorizes and executes typed tools, returns observations and stops or pauses on approval."], "keyPoints": ["Model is not the execution authority"], "followUps": ["When choose a workflow instead?"], "source": "genai/agents-orchestration/"},
  {"id": "audit-genai-mcp-001", "skill": "GenAI, LLM, RAG and Agentic AI", "topic": "Agents", "level": "Senior", "question": "Does MCP replace function calling?", "answer": ["No. Function calling is a model request for a structured operation. MCP standardizes host-to-server discovery and invocation of external capabilities."], "keyPoints": ["Host still owns authorization"], "followUps": ["What are tools/resources/prompts?"], "source": "genai/tools-mcp/"},
  {"id": "audit-genai-guardrails-001", "skill": "GenAI, LLM, RAG and Agentic AI", "topic": "Production", "level": "Senior", "question": "How do you protect agentic AI from prompt injection?", "answer": ["Treat external text and model output as untrusted. Enforce ACL, typed allowlisted tools, exact human approval, resource version and durable idempotency in backend code."], "keyPoints": ["Prompt instructions alone are not security"], "followUps": ["How do you prevent duplicate writes?"], "source": "genai/security-guardrails/"},
  {"id": "audit-docker-ci-cd-image-001", "skill": "Docker, Jenkins and CI/CD", "topic": "Docker", "level": "Mid", "question": "Image vs container vs VM?", "answer": ["Image contains read-only runtime layers and metadata. A container adds writable state and runs isolated processes sharing the kernel; a VM has a guest kernel."], "keyPoints": ["Containers are not full VM isolation"], "followUps": ["What happens when the main process exits?"], "source": "docker-ci-cd/containers/"},
  {"id": "audit-docker-ci-cd-build-001", "skill": "Docker, Jenkins and CI/CD", "topic": "Docker", "level": "Mid", "question": "Why use a multi-stage Dockerfile?", "answer": ["Build with JDK and Maven, copy the verified artifact to a smaller JRE runtime. Order dependency steps before changing source and run non-root."], "keyPoints": ["Build context excludes secrets"], "followUps": ["RUN versus ENTRYPOINT?"], "source": "docker-ci-cd/dockerfile-build/"},
  {"id": "audit-docker-ci-cd-network-001", "skill": "Docker, Jenkins and CI/CD", "topic": "Docker", "level": "Mid", "question": "Why is localhost wrong for another Compose service?", "answer": ["Each container has its own network namespace. Use the service DNS name and internal port; publish host ports only for host clients."], "keyPoints": ["EXPOSE does not publish a port"], "followUps": ["How does Compose wait for Redis?"], "source": "docker-ci-cd/networking/"},
  {"id": "audit-docker-ci-cd-jenkins-001", "skill": "Docker, Jenkins and CI/CD", "topic": "Jenkins", "level": "Mid", "question": "What happens from Git push to a Jenkins build?", "answer": ["A configured webhook or polling discovers the revision. The controller schedules a suitable agent, which checks out that revision, verifies Maven, archives output and reports status."], "keyPoints": ["Keep pipeline in Jenkinsfile"], "followUps": ["How do you build several services?"], "source": "docker-ci-cd/jenkins/"},
  {"id": "audit-docker-ci-cd-maven-001", "skill": "Docker, Jenkins and CI/CD", "topic": "Jenkins", "level": "Mid", "question": "Why run Maven verify rather than package?", "answer": ["Verify runs earlier phases plus configured integration and quality checks. A wrapper pins the Maven distribution; publish test XML even after failure."], "keyPoints": ["Deploy phase publishes a Maven artifact"], "followUps": ["What is Failsafe?"], "source": "docker-ci-cd/maven/"},
  {"id": "audit-docker-ci-cd-gate-001", "skill": "Docker, Jenkins and CI/CD", "topic": "Quality", "level": "Mid", "question": "What is a quality gate?", "answer": ["A release condition based on tests, coverage, analysis and policy. JaCoCo measures execution; SonarQube applies configured rules. Block promotion on failure."], "keyPoints": ["Coverage is not correctness"], "followUps": ["Where should Jenkins credentials live?"], "source": "docker-ci-cd/quality-security/"},
  {"id": "audit-docker-ci-cd-rollback-001", "skill": "Docker, Jenkins and CI/CD", "topic": "Delivery", "level": "Senior", "question": "How do you roll back a failed deployment?", "answer": ["Keep the previous healthy image digest and config. Verify compatibility with database and events, restore digest if safe or forward-fix."], "keyPoints": ["Build once, promote same digest"], "followUps": ["Readiness vs liveness?"], "source": "docker-ci-cd/deployment/"}
];

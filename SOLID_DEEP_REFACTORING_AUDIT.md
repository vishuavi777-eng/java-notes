# Phase 1 — SOLID deep refactoring

## Quality standard

Teach in simple technical English; preserve meaningful explanations and examples from main, correct errors, add missing steps and use the prior refactoring branch for its useful corrections, navigation and progress improvements. Do not condense a learning lesson into a revision sheet. Review one lesson before progressing.

## Part 1.1 — SOLID introduction (pilot)

Original source: main, docs/solid-principles/index.md, blob 47d90bde17c707b853c644afbcb25e84297b56f2.
Previous refactor: docs/technical-refactoring, same path, blob 4fa1cb10d4c8403f6b549620fdd515661d0e3fb0.

| Original concept | Previous version | Pilot treatment |
| --- | --- | --- |
| Definition, history, acronym | Definition and summary retained | Restored explanation and corrected historical attribution |
| TaskManager with five responsibilities | Replaced with short summary | Restored and mapped methods to independent changes |
| Coupling, cohesion, extension and testing | Condensed | Restored independent plain-English explanations and examples |
| OOP and patterns | Partial | OOP concepts and explicit pattern relationships; no automatic equivalence |
| Payment before/after | Removed | Both complete Java programs, outputs, steps, extension, comparison and limits |
| Automation and Android network layer | Removed | Restored generalized examples without claiming personal implementation |
| Employee/Task architecture and reliability | Added previously | Retained with business/service boundaries and distinction from transactions/outbox |
| Spring / DI-DIP distinction | Partial | Expanded and linked Spring official documentation |
| Common traps, revision, interview answers and detailed learning order | Condensed | Retained compact recap after the detailed lesson, explicit progression |

No separate dedicated SOLID conversation was present in the available transcript inventory; the original main page supplies the learning content.

Verification: both full payment programs extracted, compiled targeting Java 17, executed on JRE 21, and matched expected output (including wallet extension). Strict JDK 17 verification pending; compiler environment lacks javac/ct.sym. Repository source audit passed (441 pages, 1,794 relative links and 68 SVGs). Strict MkDocs unavailable. No change to navigation, dashboard, trackers or other lessons.

Status: Part 1.1 proposed for learning-quality review. Parts 1.2–1.7 (SRP, OCP, LSP, ISP, DIP and Spring Boot application) pending; no merge or deployment.

## Part 1.2 — Single Responsibility Principle (SRP)

Original source: main, docs/solid-principles/02-single-responsibility-principle.md, blob 15121637a38b885039a0b433bb494b7a03499403.
Previous refactor: docs/deep-refactoring at 99b469225590425d5aac60af35d03115f9c0d873, same path, blob 1e6d70056c424962027e1c5042d3f034b6b41722.

| Original / previous concept | Previous depth | New treatment |
| --- | --- | --- |
| Definition, reason to change, one-method trap | Retained briefly | Expanded with actor, change pressure and cohesive task-state example; primary reference |
| ReportManager with generation, saving and email | Missing | Restored as two complete Java programs with matching output; dependency wiring and execution steps |
| Change scenarios: report content, storage and provider | Missing | Restored and mapped to changed component, with shared-contract caveat |
| Orchestrator despite multiple operations | Partial | Explicit distinction between delegation and implementing independent concerns |
| UserService, registration, authentication, notification | Missing | Restored before/after design sketch; clarified that method names alone cannot prove violation |
| Invoice calculation, storage and printing | Missing | Restored with runnable Java program, integer-paise calculation, focused assertion and expected output |
| Benefits and exercises | Partial | Restored maintenance, reuse, testing, regression risks and solved identification exercise |
| Automation and voter-management examples | Partial / missing | Restored practical proposed component boundaries without asserting actual project implementation |
| Task allocation, atomic writes, outbox | Present | Retained and explained consistency/failure boundaries; links to existing Employee Task LLD |
| Spring controller/service/repository | Missing | Restored request flow, layer responsibilities and cautions about annotations |
| Over-fragmentation, interview and quick revision | Present briefly | Expanded practical refactoring checklist, trade-offs, traps and spoken answers |

Source: Robert C. Martin, [The Single Responsibility Principle](https://blog.cleancoder.com/uncle-bob/2014/05/08/SingleReponsibilityPrinciple.html). Original repeated questions/answers and personal implementation claims replaced with clear examples. The previous section anchor before-and-after is retained. Lesson URL, major headings, navigation and tracker remain unchanged.

Validation: all seven Java code blocks compiled separately with the JRE 21 compiler module using Java 17 source/target options. Three executable programs (ReportBefore, ReportAfter and InvoiceDemo) ran and matched documented output; the focused invoice calculation assertion passed. Stub storage/delivery and authentication examples are clearly labeled simulations. Strict JDK 17 compilation and strict MkDocs build remain unverified in this environment. Repository source audit passed: 441 Markdown pages, 1,801 internal relative links, 68 SVGs and all 325 non-index curriculum/answer pages tracked.

Status: Parts 1.1 and 1.2 refactored; Parts 1.3–1.7 pending. No dashboard/navigation changes, merge or deployment.

## Part 1.3 — Open/Closed Principle (OCP)

Original source: main, docs/solid-principles/03-open-closed-principle.md, blob 51fcd36269c8898044114606ad75c80d44a7bc88.
Previous refactor: docs/deep-refactoring at 0319d8502da4790dc58b430901e1b4f6575a8e20, same path, blob 5e14da94f153199df73304f2e84c086d504ac81b.

| Original / previous concept | Previous depth | New treatment |
| --- | --- | --- |
| Definition and meaning | Brief | Explain extension points, stable core, known directions of change and limits |
| Payment if-else, Card/UPI/NetBanking, PayPal extension | Missing | Restore complete before/after programs, step-by-step interface, polymorphism and extension |
| Logging and new destinations | Missing | Restore before/after examples with File/Database/Cloud implementations and runnable demo |
| Email, SMS, CALL and REPORT scheduler | Missing | Restore all four task types and runnable scheduler; distinguish execution from scheduling and explain failure behavior |
| Employee allocation policy | Present briefly | Complete least-loaded/highest-skill Java example with deterministic tie handling, contract and concurrent reservation caveat |
| Runtime implementation selection | Partial | Working registry with unsupported/duplicate identifier checks, immutable registrations, composition root and selection trade-offs |
| Strategy, Decorator, Observer, Factory | Partial | Restore all four pattern connections while distinguishing principle from pattern and simple factory from Factory Method |
| Framework examples | Missing | Restore Spring Security providers, message converters and application payment interfaces; explain Spring collection injection with configuration example |
| Benefits, traps, interviews, exercises | Brief | Restore advantages, limitations, solved exercise, safe refactoring steps and concise spoken answers |
| LSP and contract tests | Present briefly | Retain and expand; extensibility alone does not establish correctness |

References verified against Spring Framework 7.0 collection injection (https://docs.spring.io/spring-framework/reference/7.0/core/beans/annotation-config/autowired.html), Spring Security 7.0 servlet authentication architecture (https://docs.spring.io/spring-security/reference/7.0/servlet/authentication/architecture.html) and Spring Framework 7.0 message conversion (https://docs.spring.io/spring/reference/7.0/web/webmvc/message-converters.html). The prior lesson URL, major headings and practical-extension anchor remain unchanged. No navigation or dashboard changes.

Validation: six documented Java programs (PaymentBefore, PaymentAfter, PaymentRegistryDemo, LoggerDemo, SchedulerDemo and AllocationDemo) and an additional check of the PayPal insertion in the original conditional compiled and ran with expected output using the JRE 21 compiler module with Java 17 source/target options. The logger-before sketch also compiled. Invalid and duplicate registration paths produced expected messages; allocation assertions passed. Spring configuration is a dependency-requiring fragment and was not executed. Strict JDK 17 and MkDocs build remain unverified. Repository source audit passed: 441 Markdown pages, 1,809 relative links, 68 SVGs and all 325 non-index curriculum/answer pages tracked.

Status: Parts 1.1–1.3 refactored; Parts 1.4–1.7 pending. No merge or deployment.

## Part 1.4 — Liskov Substitution Principle (LSP)

Original source: main, docs/solid-principles/04-liskov-substitution-principle.md, blob d9a1d59ff46cfe8f73e8c8f56e8b9a3839314392.
Previous refactor: docs/deep-refactoring at 663b702b656d7dc6ba3a5e4ce1673f60e7eaa1aa, same path, blob 2a31a4c87f196de13244faf244e0fa36fafa1c5a.

| Original / previous concept | Previous depth | New treatment |
| --- | --- | --- |
| Definition and substitution | Brief | Explain behavioral vs compiler compatibility using runnable Animal/Dog/Cat example |
| Bird and Penguin | Missing | Restore example, intentional unsupported failure, inherited misleading behavior, corrected Bird/Flyable/Swimmable hierarchy and compile-time rejection |
| Rectangle and Square | Condensed | Restore exact 5 x 10 versus 10 x 10 counterexample, state table and immutable Shape redesign; qualify mathematical relationship |
| Behavior, return values, exceptions, logic | Partial | Explain preconditions, postconditions, invariants, history constraints and permitted failures with practical rules |
| Payment processor and free orders | Missing | Restore positive-charge contract example; distinguish legitimate zero-cost checkout |
| Task automation inheritance | Missing | Restore task capability and reuse example; connect to OCP scheduler |
| DatabaseReader/CachedReader | Stub | Complete runnable fixed-data simulation with found/missing/invalid-ID tests, cache miss, outage fallback and preserved read failure |
| Optional collection operations | Partial | Restore clear distinction with runnable mutable/unmodifiable list example and Java API reference |
| Framework and Java overriding rules | Partial | Explain Spring Data findById contract, compiler rules and their limits |
| Benefits, interview and traps | Condensed | Expanded detection/refactoring steps, trade-offs, contract testing and spoken answers |

References verified: primary Liskov/Wing paper (https://www.cs.cmu.edu/~wing/publications/LiskovWing94.pdf), Java 17 Language Specification section 8.4.8.3 (https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html#jls-8.4.8.3), Java 17 Collection API (https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Collection.html), Spring Data Commons CrudRepository API (https://docs.spring.io/spring-data/commons/docs/current/api/org/springframework/data/repository/CrudRepository.html). Previous section anchor counterexample-and-redesign retained. No navigation or dashboard changes.

Validation: all eight Java blocks compiled separately with JRE 21 compiler module using Java 17 source/target options. Seven executable programs checked: six exited successfully with expected output, including RectangleBefore's intentionally incorrect area; BirdBefore failed with the documented exception. An additional compile-negative test confirmed that Penguin cannot be passed to startFlight(Flyable). TaskReader shared contract checks, cache miss and cache outage fallback, and read-failure preservation passed. Cache/database and notification examples are explicitly simulated, not live Spring integrations. Strict JDK 17 and MkDocs build remain unverified. Repository source audit passed (441 Markdown pages, 1,815 internal relative links, 68 SVGs and all 325 non-index curriculum/answer pages tracked).

Status: Parts 1.1–1.4 refactored; Parts 1.5–1.7 pending. No merge or deployment.

## Part 1.5 — Interface Segregation Principle (ISP)

Original source: main, docs/solid-principles/05-interface-segregation-principle.md, blob 55c207d60220494fe9dd654314b59db49158b6c2.
Previous refactor: docs/deep-refactoring at e6beaca1ac3e981946fedd8125bc38fe448485df, same path, blob 8bbe089eb92b1cdc07d381ae10a6c0f2013b8e0b.

| Original / previous concept | Previous depth | New treatment |
| --- | --- | --- |
| Definition and role-based interfaces | Brief | Define client, capability, unnecessary dependencies and impact of changes |
| Worker/Human/Robot, work/eat | Missing | Restore runnable before/after examples, dummy behavior and client separation; verify compile-time prevention |
| Printer, scan, fax | Missing | Restore broad interface and focused capabilities with basic/multifunction device and distinct clients |
| Task automation capabilities | Missing | Restore executable, schedulable, notifiable and reportable interfaces; qualify where independent services are more appropriate |
| TaskReader, TaskWriter and ReportService | Stub | Complete shared in-memory implementation, narrow client types, found/missing output and focused fake-reader tests |
| One class implementing multiple interfaces | Brief | Explain combined-interface inheritance, assignability and shared state |
| Notification sender/status/admin roles | Brief | Retain client capability mapping |
| Runtime authorization and invariants | Brief | Expand compile-time boundaries vs authorization; preserve atomic assignment requirements |
| Spring framework application | Missing | Explain one shared bean injected through narrow interfaces and selective Spring Data repository methods |
| Granularity, benefits and interview answer | Condensed | Expand change scenario, safe refactoring steps, trade-offs, default method and optional-operation caveats, spoken answers |

References verified: Robert C. Martin, The Interface Segregation Principle (https://d3s.mff.cuni.cz/f/teaching/nprg043/extras/martin96-interface_segregation_principle.pdf), Spring Data defining repository interfaces (https://docs.spring.io/spring-data/commons/reference/repositories/definition.html). Existing lesson path, major headings, and when-to-split anchor retained. No navigation or dashboard changes.

Validation: five complete Java programs (WorkerBefore, WorkerAfter, PrinterDemo, TaskCapabilitiesDemo and TaskRepositoryDemo) and four plain-Java fragments compiled with JRE 21 compiler module using Java 17 source/target options. All five programs produced expected output, including WorkerBefore's intentionally empty behavior and the focused report test. Three compile-negative tests confirmed that Robot cannot be passed to Eatable, BasicPrinter cannot be passed to Scannable, and TaskReader does not expose save(). The Spring configuration and repository fragments were not compiled or executed because they require framework dependencies and project setup. Strict JDK 17 and MkDocs verification remain pending. Repository source audit passed (441 Markdown pages, 1,822 internal relative links, 68 SVGs, all 325 non-index curriculum/answer pages tracked).

Status: Parts 1.1–1.5 refactored; Parts 1.6–1.7 pending. No merge or deployment.

## Part 1.6 — Dependency Inversion Principle (DIP)

Original source: main, docs/solid-principles/06-dependency-inversion-principle.md, blob a4eb936011d3abfaf30d0bcd928f2294df484632.
Previous refactor: docs/deep-refactoring at f01b7f99089df46b591356ec9c047d6c58d29406, same path, blob ca104e938d376353240e90c882512d6c35d4610f.

| Original / previous concept | Previous depth | New treatment |
| --- | --- | --- |
| Two-part DIP definition | Brief | Explain high-level policy, infrastructure details, source dependencies vs runtime collaboration |
| MySQL OrderService, PostgreSQL replacement | Missing | Restore complete before/after programs, construction in composition root and step-by-step execution |
| Database replacement and testability | Condensed | Add meaningful business-owned OrderRepository, in-memory fake, valid/invalid order checks and migration caveats |
| PaymentGateway example | Missing | Restore order/payment provider boundary and business request/result contract |
| Charger analogy | Missing | Restore with compatibility caveat |
| SMS, email, WhatsApp notification adapters | Missing | Restore runnable example and recipient, provider acceptance and delivery semantics |
| Admin/Candidate/Volunteer dashboard services | Missing | Restore runnable demo, distinguish interface selection from authorization |
| EmployeeDirectory port and Feign adapter | Stub | Complete local and simulated HTTP implementations, shared contract tests, outage semantics and atomicity caveat |
| Dependency direction diagram | Present | Retain and explain diagram and application-owned port, provide Task Service package layout |
| DIP vs DI, IoC and OCP | Partial | Explain differences, show DI without DIP, manual composition and Spring configuration |
| Benefits, limitations and interview answers | Condensed | Expand safe refactoring steps, trade-offs, traps and spoken answers |

References verified: Robert C. Martin, Design Principles and Design Patterns (https://wnmurphy.com/assets/pdf/Robert_C._Martin_-_2000_-_Principles_and_Patterns.pdf); Spring Framework 7.0 dependency injection (https://docs.spring.io/spring-framework/reference/7.0/core/beans/dependencies/factory-collaborators.html) and qualifier selection (https://docs.spring.io/spring/reference/7.0/core/beans/annotation-config/autowired-qualifiers.html). Existing lesson path, major headings, dependency-direction anchor and diagram retained. No navigation or dashboard changes.

Validation: six complete Java programs (OrderBefore, OrderAfter, OrderRepositoryDemo, NotificationDemo, DashboardDemo, EmployeeDirectoryDemo) and the concrete-injection fragment compiled with JRE 21 compiler module using Java 17 source/target options. All six produced expected output. Valid/invalid order tests, local/HTTP eligibility contract checks and outage preservation passed. Database, notification and HTTP adapters are explicitly simulations; Spring configuration fragment was not compiled or executed with framework dependencies. Strict JDK 17 and MkDocs verification remain pending. Repository source audit passed (441 Markdown pages, 1,827 internal relative links, 68 SVGs, all 325 non-index curriculum/answer pages tracked).

Status: Parts 1.1–1.6 refactored; Part 1.7 pending. No merge or deployment.

## Part 1.7 — SOLID Principles in a Real Spring Boot Application

New canonical lesson: docs/solid-principles/07-solid-in-spring-boot.md, based on the five deep-refactored lessons and existing Employee Task LLD and Spring Employee API labs. No existing standalone page is replaced.

| Learning requirement | Treatment |
| --- | --- |
| Real change pressures and before design | One Task Assignment API, before-design sketch, change table, eligibility and capacity rules |
| SRP | Separate immutable domain models, ranker, service, atomic store, HTTP controller and advice |
| OCP | ID-based strategy registry with duplicate detection; third policy extension and configuration example |
| LSP | Non-empty candidate contract, selection validity, no side effects, tie handling, invalid implementation rejection |
| ISP | TaskReader and AssignmentStore; same storage bean, read-only reporting client |
| DIP and DI | Business-owned interfaces, explicit composition root, typed list injection and same bean identity |
| REST behavior | Two real endpoints, seeded data, request/response steps, error table, curl commands |
| Correctness | Atomic capacity and task update, concurrency check, in-memory limitations, no misleading distributed transaction claim |
| Testing | 27 executable Java checks; separate JUnit random-port HTTP scenario; database contract-testing guidance |
| Production and interview | MySQL conditional writes, cross-service reservation, outbox, authorization, idempotency and trade-offs, spoken answers |

Added a Maven lab at examples/spring-task-solid (Java 17, Spring Boot 4.1.0, same baseline as existing Employee API lab) and a source dependency SVG. New page linked from SOLID overview, DIP, quick revision, MkDocs navigation and study tracker. Existing paths and dashboard scripts preserved. Official Spring Boot 4.1 system requirements, build systems, testing and embedded server docs and Spring Framework 7.0 DI and typed collection injection referenced in lesson.

Validation: Java-only application and storage source compiled and 27 checks passed using JRE 21 compiler module with Java 17 source/target options; includes two competing tasks for one slot. Strict JDK 17 verification unavailable (no javac/ct.sym), Maven and dependencies are unavailable so Spring Boot compilation and HTTP integration test are not executed here. Strict MkDocs build unavailable. Repository source audit passed: 442 Markdown files, 443 nav entries (1 conditional), 1,844 relative links, 69 SVGs, all 326 non-index curriculum/answer pages tracked.

Status: Phase 1 (Parts 1.1–1.7) content refactoring finished. Remaining release checks: strict JDK 17/Maven tests, strict MkDocs build and rendered-site validation, user learning-quality review. No merge or deployment.

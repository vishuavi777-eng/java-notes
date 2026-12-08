# Phase 2 — Design Patterns deep refactoring

## Part 2.1 — Introduction to Design Patterns, Their Purpose, Types and Real-World Applications

Canonical page: docs/design-patterns/index.md. Original source: main, blob 11484c8c0993141ea857031c7579f3a1a26dd632. Previous refactor: docs/deep-refactoring at a5544a8ef4c935a7e9d693d6f6232e6286de3cef, blob 3e415c340fccc31d41154c14fd161c28751cbde6. No separate source conversation was found in the previous milestone inventory; the main page supplies the original roadmap and project examples.

| Concept | Previous depth | New treatment |
| --- | --- | --- |
| Definition, motivation and reusable approach | Brief | Problem, solution, collaborations, consequences and change pressure; GoF attribution |
| OOP and SOLID preparation | Brief | Explain abstraction, polymorphism, encapsulation, inheritance/composition and relationship to all five principles |
| Automation scheduler and Command | Missing from previous rewrite | Two complete runnable before/after examples, extension, output, fail-fast behavior, selection and retry trade-offs |
| Three categories and full 23-pattern catalog | Adequate list | Preserve every link; add intent and realistic scenario for each pattern |
| Java library examples | Missing | Restore Runnable/Command-like, comparator/Strategy, I/O Decorator, Iterator, Builder and Runtime; runnable comparator example |
| Spring examples | Missing from previous rewrite | Restore BeanFactory, bean scope, proxy, local events, transaction strategy and template/callback, with correct scope and reliable-delivery distinctions |
| Practical nutrition, automation, dashboard, roles, API and messaging examples | Missing | Restore as proposed design options, not invented implementation claims; connect to existing real Task Service lab |
| Pattern selection and trade-offs | Condensed | Decision process, distinguishing similar patterns, advantages, disadvantages; no claims that pattern alone guarantees SOLID, transactions or concurrency |
| Interview and roadmap | Brief | Spoken answers, thirteen priority patterns and additional coverage, explicit sequence and per-pattern teaching structure |

Official sources verified: GoF publisher catalog; Java 17 Runnable, Comparator, FilterInputStream/BufferedInputStream, Runtime and HttpRequest.Builder APIs; Spring Framework 7.0 bean scopes, AOP proxy mechanisms, ApplicationContext, BeanFactory, JdbcTemplate and PlatformTransactionManager. Links are included in the canonical page.

Validation: three Java code examples compiled with JRE 21 compiler module, Java 17 source/target; all outputs matched. Three additional executable checks passed for unknown-action rejection, invoking supplied fake actions and stopping after a failure. Strict JDK 17 runtime/API validation pending. Source audit passed: 442 Markdown pages, 443 nav entries (1 conditional), 1,857 relative links, 69 SVGs, all 326 non-index curriculum/answer pages tracked. Strict MkDocs build attempted but the module is absent.

Existing introduction URL and all previous level-1/level-2 headings preserved. Navigation, dashboard, trackers and other lessons unchanged; introduction remains the existing overview. No merge or deployment.

Status: Part 2.1 written and checked for review; next Part 2.2 — Singleton Pattern. The remaining priority and additional patterns are pending deep refactoring.

## Part 2.2 — Singleton Design Pattern

Canonical page: docs/design-patterns/01-singleton-pattern.md. Original main blob fbdb7423684a8286c59f43cfa2e73c65a0401753; previous deep-refactoring blob 4f9c390f0f86e86a458dab3a9509e1367474953d at 0491b41bd27ffd1bb479abbbe8a8fc1e9efc682a.

| Concept | Previous depth | New treatment |
| --- | --- | --- |
| Definition, motivation, analogy and reference identity | Brief | Scope, shared manager use cases, printer spooler, complete sequential example and object/reference explanation |
| Basic lazy Singleton and race | Partial | Explicit interleaving showing two returned objects and unsafe publication |
| Eager, synchronized, DCL, holder and enum | Condensed | Restore all six alternative implementations with initialization, mechanism and comparison |
| Double-checked locking and JMM | Partial | Explain both checks, monitor and volatile happens-before; distinguish atomic creation from publication |
| Serialization, reflection, cloning | Partial | Restore local demonstrations and readResolve; contrast enum guarantees, module access and limitations |
| Environment and notification examples | Missing | Restore immutable configuration and print-only manager examples, production caveats |
| Java APIs, Spring scopes and project connection | Partial | Runtime, Desktop qualification, actual Task Store bean and illustrative configuration, per-bean/per-container distinction |
| Mutable state, distributed uniqueness, trade-offs | Partial | Atomic counter example, process scope, pool versus single connection and practical interview answers |

Official Java 17 JLS, reflection, Enum, serialization and Java API references plus Spring Framework 7.0 scope documentation reviewed. Existing URL, level-1/level-2 headings and initialization-choices anchor preserved. No navigation or tracker changes.

Validation: executable examples and strict site build intentionally not run at user's request to avoid unnecessary testing/token expenditure. Code and expected outputs are explanatory, not claimed executed; lightweight source/link audit only. No merge or deployment.

Status: Part 2.2 written for review; next Part 2.3 — Factory Method and Simple Factory.

## Part 2.3 — Factory Method and Simple Factory

Canonical page: docs/design-patterns/02-factory-method-pattern.md. Original main blob df2bb7d98fc97f56da26bc1ebdcfce658cf8345c; previous deep-refactoring blob eceebbc240fa3877c08abfaa52798846e5af0d47.

| Concept | Previous depth | New treatment |
| --- | --- | --- |
| Creation coupling and payment | Condensed/missing | Restore before design, complete payment example, invalid input and Wallet extension |
| Simple Factory vs GoF | Partial | Complete subclass hook example, roles, dispatch, trade-offs and extension |
| Notification and role dashboards | Missing | Restore original channels and role services; distinguish authorization |
| Registry and Spring | Brief | Supplier registry, managed bean selection, duplicate IDs, Task Service connection |
| Java and framework APIs | Partial | Restore Calendar, JDBC, SLF4J and BeanFactory distinctions |
| Advantages, traps, interview | Brief | Practical comparison, lifecycle, decisions and concise revision |

Official Java 17, SLF4J and Spring collection injection documentation reviewed. Existing URL and major headings retained. No executable tests or strict site build run, as requested; source/link audit only. No merge or deployment.

Status: Part 2.3 written for review; next Part 2.4 — Builder Pattern.

## Part 2.4 — Builder Pattern

Canonical page: docs/design-patterns/03-builder-pattern.md. Original main blob 98a883bcf09abbc57baa1dc888500929da67c673; previous deep-refactoring blob e20dcc7db7dfe02951a1c716fd6326c06a2fb64d.

| Concept | Previous depth | New treatment |
| --- | --- | --- |
| Telescoping constructors and optional parameters | Partial | Restore User example, named parameters and alternatives |
| Fluent builder | Brief | Complete User implementation, construction trace, validation |
| Immutable request and collection copying | Partial | Retain TaskRequest, demonstrate builder reuse and snapshot isolation |
| Classic GoF director | Brief | Complete text and CSV report construction example |
| Notification, API and nutrition configuration | Missing | Restore practical examples and responsibilities, no nutrition recommendations |
| JDK, Lombok and Spring | Brief | HTTP request, StringBuilder, defaults, validation, client configuration |
| Trade-offs and interview | Brief | Thread safety, comparison and concise spoken answers |

Official Java 17 HTTP, Lombok and Spring 7.0 REST client documentation reviewed. Existing path, major headings and fluent-construction-and-reuse anchor retained. Executable tests and strict site build skipped per user preference; source audit only. No merge or deployment.

Status: Part 2.4 written for review; next Part 2.5 — Strategy Pattern.

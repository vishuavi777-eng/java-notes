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

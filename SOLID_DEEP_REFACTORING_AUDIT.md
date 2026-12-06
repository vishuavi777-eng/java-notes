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

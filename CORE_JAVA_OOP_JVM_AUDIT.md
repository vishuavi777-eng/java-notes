# Milestone 2 — Core Java, OOP and JVM audit

Date: 2026-12-06. Base: Collections milestone commit 2620de0840834b614786d63d809bba3afb0bce95.

## Scope and method

Reviewed 30 existing pages (13 language, 5 OOP, 5 exception handling, 7 JVM), the baseline coverage ledger, quick revision, tracker and MkDocs navigation. The supplied source archives were inspected; dedicated original conversations for these topics were not available separately. Existing embedded conversations provided historical topic evidence. Repeated quiz dialogue and boilerplate were consolidated into canonical explanations, not copied verbatim. Java 17 is the default; later releases are labeled. Existing page paths are retained; headings were reorganized. External bookmarks to old headings may change.

| Concept | Before | Refactoring / canonical target under docs/java |
|---|---|---|
| Primitive/reference values, scope, defaults | Partial; conversational duplication | 01-variables-and-data-types.md — sizes, ranges, initialization, scope, constants |
| Conversion and promotion | Partial | 02-type-conversion-and-casting.md — widening precision, narrowing, promotions, casting, unboxing |
| Evaluation and operators | Partial | 03-operators.md — precedence, dry runs, shifts, short circuit, remainder |
| Control flow | Partial | 04-control-flow.md — branch and loop rules, nested loops, labels |
| Switch versions | Partial | 05-modern-switch.md — fallthrough, expressions, yield, exhaustive cases, Java 17 vs 21 |
| Stack frames, recursion, pass-by-value | Duplicate | 06-methods-and-stack-frames.md — argument and object mutation traces |
| Overloading and overriding | Duplicate | 07-method-overloading-and-overriding.md — selection phases, null ambiguity, hiding, runtime dispatch |
| Constructors / initialization | Duplicate | 08-constructors.md and oop/initialization-and-constructor-traps.md — constructor chain, order, virtual-call hazard |
| Static vs instance | Partial | 09-static-vs-instance.md — shared state, fields, hiding, class identity |
| Final and immutability | Partial | 10-final-keyword.md — blank finals, reference vs value, defensive copies |
| Access control | Partial | 11-access-modifiers.md — cross-package protected receiver, module access |
| Abstract classes/interfaces | Partial | 12-abstract-class-vs-interface.md — default conflicts, modern interface methods, design choices |
| String, builders, pool | Duplicate | 13-string-stringbuilder-stringbuffer.md and jvm/string-pool-and-object-creation.md — interning, concatenation, builder usage, object creation |
| Arrays and boxing | Missing dedicated lesson | 14-arrays-and-wrapper-classes.md — covariance, copying, wrapper cache, unboxing |
| Records, sealed types, version awareness | Missing dedicated lesson | modern-java-features.md — Java 8–21 matrix, records, patterns, enums, var |
| Functional interfaces / lambdas | Missing dedicated Core Java lesson | functional-interfaces-and-lambdas.md — capture, references, target typing, built-in interfaces |
| Annotations/reflection/serialization | Missing dedicated lesson | annotations-reflection-and-serialization.md — retention, access, safe serialization guidance |
| OOP principles / SOLID | Partial | oop/index.md — invariants, composition, dependency inversion and substitutions |
| Dynamic dispatch | Duplicate | oop/overriding-dispatch-super-and-constructors.md — output trace and overriding rules |
| Equality and Object methods | Partial | oop/equals-hashcode-and-identity.md, oop/object-methods-tostring-getclass-clone.md — contract, map keys, copying |
| Exception hierarchy, throw/throws | Partial | exception-handling/index.md and throw-throws-and-propagation.md — propagation, checked contract and causes |
| Catch/finally and suppression | Partial | exception-handling/catch-finally-and-interview-traps.md and try-with-resources.md — return override, reverse closing, suppression |
| Domain exception design | Partial | exception-handling/custom-exceptions.md — checked vs unchecked, boundary handling |
| JVM overview and memory | Inaccurate/partial — JRE, location oversimplifications | jvm/index.md and memory-structure.md — specification vs HotSpot, runtime areas and process memory |
| Loader taxonomy and lifecycle | Inaccurate/partial — extension loader terminology | jvm/classloader-and-class-lifecycle.md — platform loader, class identity, initialization triggers |
| Intern pool and allocation | Partial | jvm/string-pool-and-object-creation.md — avoid fixed object-count and layout claims |
| GC | Partial | jvm/garbage-collection.md — reachability, cycles, collector tradeoffs, finalization |
| JIT/escape analysis | Partial | jvm/execution-engine-and-jit.md and escape-analysis.md — tiering, deoptimization, scalar replacement, no guaranteed stack allocation |
| Memory leaks and diagnosis | Missing dedicated lesson | jvm/memory-leaks-and-diagnostics.md — reference strengths, heap/native diagnosis, JFR, jcmd |
| Generics and collections | Reviewed in previous milestone | collections-framework/generics.md and other Collections lessons; unchanged |

## Validation and scope boundaries

- Existing URLs, theme, deployment and scripts unchanged; 5 new pages, 2 JVM SVGs, navigation and appended tracker entries. Quick revision updated without modifying Collections content.
- All 69 Java fenced examples compiled (statement fragments wrapped in main), including 62 executable examples run successfully; seven are declarations-only. Java 21 compiler/runtime with source/target 17 — not a native Java 17 runtime or full release-17 API check. Outputs inspected; code examples marked text or intentionally invalid are excluded. Official Java 17 JLS/JVMS/API links included in lessons.
- Full MkDocs strict build and diff whitespace validation. No browser or live deployment validation; repo checkout lacks separate transcript assets.
- Separate source conversations and exhaustive external bookmark validation remain unavailable. Java I/O/NIO, date/time, modules, deeper annotation processing, and performance benchmarking are candidates for later focused expansion; streams and concurrency are separate milestones. No claim of comprehensive Java coverage beyond the audited scope.

# Milestone 13 — Design Patterns, SOLID, HLD and LLD

## Scope and evidence

Owner reordered remaining milestones: 13 Design Patterns/SOLID/HLD/LLD, 14 GenAI/LLM/RAG/Agentic AI, 15 Docker/Jenkins/CI/CD. Reviewed existing 13 long design-pattern pages, five principle pages, their roadmaps, all backend-system-design pages, quick revision, trackers, original baseline copies and earlier source-derived architecture, Redis and messaging lessons. No separately extracted dedicated design-pattern/HLD/LLD masterclass transcript exists in the available gpt-notes inventory; the long existing pages contain the prior teaching material. Extract meaningful concepts while removing conversational prompts, repeated examples/answers, unnecessary dialogue and misleading shortcuts. Do not invent a transcript.

Existing page paths and major section headings retained; obsolete granular dialogue/repeated subheadings removed. No internal Markdown references to removed pattern/SOLID subheadings found. The lower-priority GoF patterns supplement existing high-value catalog, not a mandatory study order.

| Topic | Baseline review | Canonical treatment |
| --- | --- | --- |
| Singleton lazy/eager/synchronized/volatile/holder/enum, reflection and serialization, Spring scope | Adequate but repeated and overbroad singleton scope claims | 01-singleton, scope vs construction/operation safety |
| Factory Method / simple factory vs abstract factory | Conflated static/switch factory with GoF hook | 02-factory-method, 14-abstract-factory |
| Builder, mutable state and validation, prototype | Adequate repeated | 03-builder, 15-prototype |
| Strategy, Observer, Decorator | Adequate repetitive; distinguish algorithm/notification/wrapping, reliability | 04–06, actual pattern checks |
| Adapter, Facade, Proxy | Adequate repeated; vendor boundary, Spring proxy and self-invocation | 07–09 |
| Template Method, chain, command, state | Adequate verbose; workflow/handler semantics and concurrency | 10–13 and LLD state flow |
| Other GoF patterns | Missing | 14–18, additional-patterns (total catalog 23) |
| SRP, OCP, LSP, ISP, DIP | Long duplicated notes; simplistic one-method, no-modification and DI=DIP shortcuts | Rewrite five canonical principles and overview; concrete contracts and tests |
| HLD vs LLD and design methodology | Partial, not separate | hld-vs-lld, lld-method |
| Requirements, QPS/storage, latency and RPO/RTO | Missing quantitative guidance | requirements-capacity |
| Consistency/CAP, availability, fault and retry trade-offs | Scattered prior lessons | distributed-design-tradeoffs; crosslinks |
| Existing system design fundamentals, LB, DB scaling, rate limiting | Introductory | Focused senior additions, rate-limiter-lld plus references to prior canonical modules |
| Employee/Task HLD, file upload and notification | Partial; no explicit atomic mutation and outbox, upload lifecycle or delivery ambiguity | Expand three existing designs, employee-task-lld |
| Other design cases | Missing | URL shortener HLD, parking lot LLD, token bucket LLD |
| Practical Java design examples | Many inline examples, no executable integrated lab | examples/employee-task-lld, 3 models and executable priority-pattern examples |

## Sources and scope

- [Java 17 JLS initialization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-12.html), [Runtime](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Runtime.html), [Spring bean scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html) and [AOP proxies](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html): Java/Spring instance scope and proxy semantics.
- [Gilbert and Lynch CAP paper](https://cs.nyu.edu/~apanda/classes/sp25/papers/gilbert02brewers.pdf): consistency/availability during network partition.
- HLD numbers are illustrative assumptions, not measured workload; no production data, credentials or deployment. The lab is intentionally process-local, in-memory and plain Java, not an actual MySQL/Spring/broker integration or crash-durable implementation.

## Validation

- 18 actual Java executable design checks passed: policy selection/contract, version conflict, operation scope, duplicate handling, lifecycle, capacity release, concurrent last-slot assignment, immutable outbox, rate limiter and parking concurrency.
- 13 actual Java pattern checks passed: original priority patterns including Factory Method subclass hook, builder defensive copy, observer, wrapper order and state transition.
- Compiler module available via java on JRE 21; no javac launcher or ct.sym. Attempted --release 17 and received unsupported release. Compiled all lab sources with -source 17 -target 17, ran both test mains on JRE 21. Java 17 source/classfile level checked, strict Java 17 API/runtime verification pending on a full JDK 17.
- Static validation passed: all 15 new documentation pages in navigation (405 targets total), changed relative links, all original level-1/level-2 headings on 20 rewritten pattern/SOLID pages, SVG XML, YAML and tracker JavaScript syntax. The 20 rewritten pages reduced approximately 24,627 words of existing content to 5,060 words of focused notes; additional patterns/designs and executable code are separate pages/files. New design tracker and HLD/LLD entries added without modifying unrelated tracker behavior.
- Strict MkDocs build attempted but unavailable (Python MkDocs module absent). Rendering validation still pending on a machine with project dependencies.

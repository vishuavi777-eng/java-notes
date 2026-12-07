# Technical Notes — baseline audit
Date: 2026-12-06
Scope: supplied docs.zip and gpt-notes.zip; GitHub mkdocs.yml inspected. This is an inventory and review backlog, not a complete semantic or technical validation.
## Module coverage backlog
### Java language, OOP and JVM
- [ ] Generics/PECS/type erasure
- [ ] immutability
- [ ] records/sealed classes
- [ ] functional interfaces
- [ ] annotations/reflection
- [ ] JVM runtime regions, class loading, GC, JIT, escape analysis

### Collections
- [ ] List/Set/Map/Queue/Deque
- [ ] complexity
- [ ] hashing, resizing and collision handling
- [ ] Comparable/Comparator
- [ ] TreeMap
- [ ] views and immutable collections
- [ ] ConcurrentHashMap
- [ ] access-order LinkedHashMap and LRU

### Streams
- [ ] Laziness, pipelines, short circuit, map/flatMap, reduction, collectors, grouping, Optional, spliterators, parallelism, side effects

### Concurrency
- [ ] Java Memory Model
- [ ] happens-before
- [ ] volatile
- [ ] atomic operations/CAS
- [ ] locks
- [ ] deadlock
- [ ] interrupts
- [ ] executors
- [ ] rejection
- [ ] ThreadLocal cleanup
- [ ] CompletableFuture
- [ ] virtual threads (21+)

### Spring foundations/MVC
- [ ] IoC/DI, bean lifecycle/scopes, auto-configuration, conditions, proxies/AOP, configuration/profiles, DispatcherServlet, validation, exception handling

### JPA/Hibernate
- [ ] Persistence context, states, flush/dirty checking, propagation/isolation, rollback-only, UnexpectedRollbackException, locking, relationships/cascade, N+1, fetch strategies, pagination, batching

### Security
- [ ] Security filter chain, authentication providers, password hashing, JWT validation, refresh rotation/reuse, revocation, roles/authorities, CSRF/CORS, OAuth2/OIDC

### Testing
- [ ] JUnit lifecycle, assertions, parameterization, Mockito stub/verify/captor, slices, integration tests, Testcontainers, transaction rollback, test coverage

### MySQL/SQL
- [ ] Joins, grouping, correlated queries, CTE/window functions, InnoDB indexes, covering and leftmost prefix, EXPLAIN ANALYZE, locks/MVCC, pagination, normalization

### Microservices/resilience
- [ ] Boundaries, discovery, gateway, sync/async, time budgets, circuit breaker, retry/bulkhead/rate limit, Saga/outbox/idempotency, observability, failure recovery

### Redis
- [ ] Data types/commands, TTL, eviction, serialization, Spring cache proxies, transaction consistency, stampede/penetration/avalanche, distributed locks and fencing, persistence/replication/cluster

### Kafka/RabbitMQ
- [ ] Independent architectures
- [ ] routing, confirms, acknowledgements, prefetch, partitioning, offsets, rebalances, replication, idempotence, delivery guarantees, DLQ, lag, ordering and retry

### Docker/CI-CD
- [ ] Images/layers, Dockerfile, networking/storage, Compose, Jenkins agents/credentials, triggers, quality gates, promotion, deployment and rollback

### Design patterns/system design
- [ ] SOLID, pattern trade-offs, LRU/rate limiter, HLD/LLD, scalability, consistency, storage/partitioning, capacity estimates, failure recovery

### GenAI
- [ ] LLM internals, tokens, embeddings, vector search, RAG ingestion/retrieval/evaluation, tool calling, agents, state, security and prompt injection

## Confirmed review findings
- The collections part 2 page contains raw conversation excerpts and Java 21 ArrayList methods without an explicit version label; HashMap worst-case and LinkedHashMap ordering need qualification.
- Spring and Technical Interview Prep overlap. Maintain canonical explanations and linked compact notes.
- Keyword scan: UnexpectedRollbackException absent; consumer lag and refresh token rotation appear only in compact notes; cache stampede appears in one deep page. These are investigation targets, not proof of semantic gaps.
- 43 pages contain fewer than 200 whitespace-delimited words; short tracker/index pages may be intentional.
## Complete page inventory
| File | Words | Status |
|---|---:|---|
| backend-system-design/async-processing-queues.md | 258 | Pending semantic review |
| backend-system-design/caching.md | 259 | Pending semantic review |
| backend-system-design/client-server-architecture.md | 271 | Pending semantic review |
| backend-system-design/database-scaling.md | 247 | Pending semantic review |
| backend-system-design/employee-task-system-design.md | 523 | Pending semantic review |
| backend-system-design/file-upload-design.md | 249 | Pending semantic review |
| backend-system-design/index.md | 391 | Pending semantic review |
| backend-system-design/load-balancing.md | 242 | Pending semantic review |
| backend-system-design/monolith-vs-microservices.md | 276 | Pending semantic review |
| backend-system-design/notification-system-design.md | 275 | Pending semantic review |
| backend-system-design/rate-limiting.md | 248 | Pending semantic review |
| backend-system-design/scalability-basics.md | 251 | Pending semantic review |
| behavioral-interview/conflict-with-team.md | 218 | Pending semantic review |
| behavioral-interview/handled-production-issue.md | 257 | Pending semantic review |
| behavioral-interview/index.md | 163 | Pending semantic review |
| behavioral-interview/leadership-and-ownership.md | 207 | Pending semantic review |
| behavioral-interview/learning-new-technology.md | 219 | Pending semantic review |
| behavioral-interview/mistake-and-learning.md | 221 | Pending semantic review |
| behavioral-interview/notice-period.md | 128 | Pending semantic review |
| behavioral-interview/salary-expectation.md | 161 | Pending semantic review |
| behavioral-interview/strengths-and-weaknesses.md | 263 | Pending semantic review |
| behavioral-interview/tight-deadline.md | 245 | Pending semantic review |
| design-patterns/01-singleton-pattern.md | 2044 | Pending semantic review |
| design-patterns/02-factory-method-pattern.md | 1406 | Pending semantic review |
| design-patterns/03-builder-pattern.md | 1376 | Pending semantic review |
| design-patterns/04-strategy-pattern.md | 1256 | Pending semantic review |
| design-patterns/05-observer-pattern.md | 1430 | Pending semantic review |
| design-patterns/06-decorator-pattern.md | 924 | Pending semantic review |
| design-patterns/07-adapter-pattern.md | 876 | Pending semantic review |
| design-patterns/08-facade-pattern.md | 887 | Pending semantic review |
| design-patterns/09-proxy-pattern.md | 1707 | Pending semantic review |
| design-patterns/10-template-method-pattern.md | 1546 | Pending semantic review |
| design-patterns/11-chain-of-responsibility-pattern.md | 1752 | Pending semantic review |
| design-patterns/12-command-pattern.md | 962 | Pending semantic review |
| design-patterns/13-state-pattern.md | 1792 | Pending semantic review |
| design-patterns/index.md | 748 | Pending semantic review |
| dsa/01-complexity-analysis.md | 415 | Pending semantic review |
| dsa/02-arrays-and-strings.md | 447 | Pending semantic review |
| dsa/03-linked-lists.md | 358 | Pending semantic review |
| dsa/04-stacks-and-queues.md | 373 | Pending semantic review |
| dsa/05-hashing-and-sets.md | 341 | Pending semantic review |
| dsa/06-trees-and-bst.md | 378 | Pending semantic review |
| dsa/07-heaps-and-priority-queues.md | 306 | Pending semantic review |
| dsa/08-graphs.md | 357 | Pending semantic review |
| dsa/09-recursion-and-backtracking.md | 307 | Pending semantic review |
| dsa/10-dynamic-programming.md | 341 | Pending semantic review |
| dsa/11-sorting-and-searching.md | 352 | Pending semantic review |
| dsa/12-interview-patterns.md | 417 | Pending semantic review |
| dsa/index.md | 334 | Pending semantic review |
| help.md | 64 | Pending semantic review |
| index.md | 643 | Pending semantic review |
| interview-practice/index.md | 103 | Pending semantic review |
| interview-preparation/deloitte-interview-questions.md | 1949 | Pending semantic review |
| interview-preparation/explain-current-previous-project.md | 807 | Pending semantic review |
| interview-preparation/index.md | 207 | Pending semantic review |
| interview-preparation/job-change.md | 212 | Pending semantic review |
| interview-preparation/project-challenges.md | 475 | Pending semantic review |
| interview-preparation/roles-and-responsibilities.md | 326 | Pending semantic review |
| interview-preparation/spring-boot-project.md | 389 | Pending semantic review |
| interview-preparation/strongest-technical-skill.md | 301 | Pending semantic review |
| interview-preparation/tell-me-about-yourself.md | 443 | Pending semantic review |
| interview-preparation/why-should-we-hire-you.md | 311 | Pending semantic review |
| java/01-variables-and-data-types.md | 3130 | Pending semantic review |
| java/02-type-conversion-and-casting.md | 1481 | Pending semantic review |
| java/03-operators.md | 2788 | Pending semantic review |
| java/04-control-flow.md | 1842 | Pending semantic review |
| java/05-modern-switch.md | 852 | Pending semantic review |
| java/06-methods-and-stack-frames.md | 1494 | Pending semantic review |
| java/07-method-overloading-and-overriding.md | 1685 | Pending semantic review |
| java/08-constructors.md | 1520 | Pending semantic review |
| java/09-static-vs-instance.md | 1263 | Pending semantic review |
| java/10-final-keyword.md | 1238 | Pending semantic review |
| java/11-access-modifiers.md | 1172 | Pending semantic review |
| java/12-abstract-class-vs-interface.md | 1398 | Pending semantic review |
| java/13-string-stringbuilder-stringbuffer.md | 3379 | Pending semantic review |
| java/15-collections-framework-part-2.md | 5078 | Pending semantic review |
| java/collections-framework/arraylist-internals.md | 1478 | Pending semantic review |
| java/collections-framework/fail-fast-treemap-comparable-comparator.md | 1768 | Pending semantic review |
| java/collections-framework/hashmap-internals.md | 1959 | Pending semantic review |
| java/collections-framework/hashset-internals.md | 1116 | Pending semantic review |
| java/collections-framework/index.md | 842 | Pending semantic review |
| java/collections-framework/linkedlist-internals.md | 1061 | Pending semantic review |
| java/exception-handling/catch-finally-and-interview-traps.md | 889 | Pending semantic review |
| java/exception-handling/custom-exceptions.md | 717 | Pending semantic review |
| java/exception-handling/index.md | 849 | Pending semantic review |
| java/exception-handling/throw-throws-and-propagation.md | 1443 | Pending semantic review |
| java/exception-handling/try-with-resources.md | 773 | Pending semantic review |
| java/jvm/classloader-and-class-lifecycle.md | 2315 | Pending semantic review |
| java/jvm/escape-analysis.md | 819 | Pending semantic review |
| java/jvm/execution-engine-and-jit.md | 1492 | Pending semantic review |
| java/jvm/garbage-collection.md | 1485 | Pending semantic review |
| java/jvm/index.md | 872 | Pending semantic review |
| java/jvm/memory-structure.md | 1519 | Pending semantic review |
| java/jvm/string-pool-and-object-creation.md | 2980 | Pending semantic review |
| java/multithreading/async-completablefuture-forkjoin.md | 1488 | Pending semantic review |
| java/multithreading/concurrent-collections.md | 1672 | Pending semantic review |
| java/multithreading/countdownlatch-cyclicbarrier-semaphore.md | 1855 | Pending semantic review |
| java/multithreading/executorservice-future-callable.md | 1189 | Pending semantic review |
| java/multithreading/index.md | 741 | Pending semantic review |
| java/multithreading/race-condition-sleep-wait.md | 1168 | Pending semantic review |
| java/multithreading/reentrantlock-and-readwritelock.md | 1608 | Pending semantic review |
| java/multithreading/shutdown-interrupts-and-thread-safety.md | 1039 | Pending semantic review |
| java/multithreading/synchronized-locks-and-deadlock.md | 1465 | Pending semantic review |
| java/multithreading/threadpoolexecutor-and-queues.md | 1469 | Pending semantic review |
| java/multithreading/volatile-atomic-and-happens-before.md | 3514 | Pending semantic review |
| java/multithreading/wait-notify-producer-consumer-blockingqueue.md | 1976 | Pending semantic review |
| java/oop/equals-hashcode-and-identity.md | 1614 | Pending semantic review |
| java/oop/index.md | 1090 | Pending semantic review |
| java/oop/initialization-and-constructor-traps.md | 1866 | Pending semantic review |
| java/oop/object-methods-tostring-getclass-clone.md | 828 | Pending semantic review |
| java/oop/overriding-dispatch-super-and-constructors.md | 902 | Pending semantic review |
| java/stream-api/collectors-and-grouping.md | 299 | Pending semantic review |
| java/stream-api/index.md | 374 | Pending semantic review |
| java/stream-api/intermediate-operations.md | 322 | Pending semantic review |
| java/stream-api/interview-traps-and-best-practices.md | 377 | Pending semantic review |
| java/stream-api/optional-and-null-handling.md | 312 | Pending semantic review |
| java/stream-api/parallel-streams.md | 314 | Pending semantic review |
| java/stream-api/terminal-operations.md | 319 | Pending semantic review |
| java-coding-problems/binary-search.md | 248 | Pending semantic review |
| java-coding-problems/detect-cycle.md | 206 | Pending semantic review |
| java-coding-problems/duplicate-elements.md | 171 | Pending semantic review |
| java-coding-problems/first-non-repeating-character.md | 201 | Pending semantic review |
| java-coding-problems/frequency-count.md | 155 | Pending semantic review |
| java-coding-problems/group-anagrams.md | 199 | Pending semantic review |
| java-coding-problems/index.md | 369 | Pending semantic review |
| java-coding-problems/lowest-common-ancestor.md | 237 | Pending semantic review |
| java-coding-problems/maximum-depth.md | 186 | Pending semantic review |
| java-coding-problems/maximum-subarray.md | 203 | Pending semantic review |
| java-coding-problems/middle-of-linked-list.md | 198 | Pending semantic review |
| java-coding-problems/move-zeroes.md | 185 | Pending semantic review |
| java-coding-problems/next-greater-element.md | 206 | Pending semantic review |
| java-coding-problems/palindrome-string.md | 184 | Pending semantic review |
| java-coding-problems/recursion-backtracking.md | 210 | Pending semantic review |
| java-coding-problems/reverse-linked-list.md | 222 | Pending semantic review |
| java-coding-problems/reverse-string.md | 169 | Pending semantic review |
| java-coding-problems/rotate-array.md | 204 | Pending semantic review |
| java-coding-problems/sliding-window.md | 197 | Pending semantic review |
| java-coding-problems/tree-traversals.md | 209 | Pending semantic review |
| java-coding-problems/two-pointers.md | 165 | Pending semantic review |
| java-coding-problems/two-sum.md | 254 | Pending semantic review |
| java-coding-problems/valid-anagram.md | 221 | Pending semantic review |
| java-coding-problems/valid-parentheses.md | 246 | Pending semantic review |
| quick-revision/backend-system-design.md | 141 | Pending semantic review |
| quick-revision/behavioral-interview.md | 151 | Pending semantic review |
| quick-revision/design-patterns-solid.md | 156 | Pending semantic review |
| quick-revision/dsa.md | 145 | Pending semantic review |
| quick-revision/index.md | 125 | Pending semantic review |
| quick-revision/interview-preparation.md | 189 | Pending semantic review |
| quick-revision/java-coding-problems.md | 124 | Pending semantic review |
| quick-revision/java-core.md | 166 | Pending semantic review |
| quick-revision/rest-api.md | 138 | Pending semantic review |
| quick-revision/spring-boot.md | 190 | Pending semantic review |
| quick-revision/sql-mysql.md | 142 | Pending semantic review |
| rest-api/api-versioning.md | 239 | Pending semantic review |
| rest-api/authentication.md | 247 | Pending semantic review |
| rest-api/employee-task-api-design.md | 366 | Pending semantic review |
| rest-api/error-response-design.md | 251 | Pending semantic review |
| rest-api/http-methods.md | 264 | Pending semantic review |
| rest-api/idempotency.md | 304 | Pending semantic review |
| rest-api/index.md | 336 | Pending semantic review |
| rest-api/pagination-sorting-filtering.md | 233 | Pending semantic review |
| rest-api/request-response-design.md | 269 | Pending semantic review |
| rest-api/rest-fundamentals.md | 269 | Pending semantic review |
| rest-api/rest-vs-soap-vs-graphql.md | 323 | Pending semantic review |
| rest-api/status-codes.md | 363 | Pending semantic review |
| solid-principles/02-single-responsibility-principle.md | 1348 | Pending semantic review |
| solid-principles/03-open-closed-principle.md | 1169 | Pending semantic review |
| solid-principles/04-liskov-substitution-principle.md | 774 | Pending semantic review |
| solid-principles/05-interface-segregation-principle.md | 647 | Pending semantic review |
| solid-principles/06-dependency-inversion-principle.md | 905 | Pending semantic review |
| solid-principles/index.md | 1078 | Pending semantic review |
| spring/core/beans-and-application-context.md | 301 | Pending semantic review |
| spring/core/configuration-properties.md | 237 | Pending semantic review |
| spring/core/dependency-injection.md | 288 | Pending semantic review |
| spring/core/index.md | 288 | Pending semantic review |
| spring/core/springbootapplication.md | 278 | Pending semantic review |
| spring/data-jpa/crudrepository-vs-jparepository.md | 195 | Pending semantic review |
| spring/data-jpa/entity-and-repository.md | 236 | Pending semantic review |
| spring/data-jpa/index.md | 238 | Pending semantic review |
| spring/data-jpa/lazy-vs-eager-loading.md | 237 | Pending semantic review |
| spring/data-jpa/n-plus-one-problem.md | 276 | Pending semantic review |
| spring/data-jpa/transactional.md | 272 | Pending semantic review |
| spring/index.md | 537 | Pending semantic review |
| spring/interview-system-design/common-spring-boot-interview-questions.md | 411 | Pending semantic review |
| spring/interview-system-design/design-principles-in-spring.md | 278 | Pending semantic review |
| spring/interview-system-design/employee-task-project-explanation.md | 476 | Pending semantic review |
| spring/interview-system-design/index.md | 289 | Pending semantic review |
| spring/interview-system-design/layered-architecture-review.md | 296 | Pending semantic review |
| spring/interview-system-design/request-flow.md | 316 | Pending semantic review |
| spring/production/actuator.md | 244 | Pending semantic review |
| spring/production/common-production-traps.md | 273 | Pending semantic review |
| spring/production/external-calls-timeouts.md | 263 | Pending semantic review |
| spring/production/external-configuration.md | 236 | Pending semantic review |
| spring/production/index.md | 273 | Pending semantic review |
| spring/production/logging.md | 247 | Pending semantic review |
| spring/production/profiles.md | 213 | Pending semantic review |
| spring/rest-api/controller-restcontroller.md | 254 | Pending semantic review |
| spring/rest-api/index.md | 269 | Pending semantic review |
| spring/rest-api/layered-architecture.md | 246 | Pending semantic review |
| spring/rest-api/request-mapping.md | 244 | Pending semantic review |
| spring/rest-api/request-response-dto.md | 271 | Pending semantic review |
| spring/security/authentication-vs-authorization.md | 247 | Pending semantic review |
| spring/security/common-security-traps.md | 272 | Pending semantic review |
| spring/security/index.md | 260 | Pending semantic review |
| spring/security/jwt-flow.md | 305 | Pending semantic review |
| spring/security/password-hashing.md | 230 | Pending semantic review |
| spring/security/role-based-access.md | 258 | Pending semantic review |
| spring/security/security-filter-chain.md | 280 | Pending semantic review |
| spring/testing/common-testing-traps.md | 307 | Pending semantic review |
| spring/testing/index.md | 287 | Pending semantic review |
| spring/testing/integration-test.md | 252 | Pending semantic review |
| spring/testing/mockmvc-controller-test.md | 225 | Pending semantic review |
| spring/testing/repository-test.md | 221 | Pending semantic review |
| spring/testing/service-unit-test.md | 266 | Pending semantic review |
| spring/validation-exception/common-traps.md | 312 | Pending semantic review |
| spring/validation-exception/custom-error-response.md | 279 | Pending semantic review |
| spring/validation-exception/global-exception-handler.md | 288 | Pending semantic review |
| spring/validation-exception/http-status-codes.md | 339 | Pending semantic review |
| spring/validation-exception/index.md | 296 | Pending semantic review |
| spring/validation-exception/validation-dto.md | 298 | Pending semantic review |
| sql-mysql/employee-task-database-design.md | 426 | Pending semantic review |
| sql-mysql/group-by-having.md | 239 | Pending semantic review |
| sql-mysql/index.md | 318 | Pending semantic review |
| sql-mysql/indexes.md | 274 | Pending semantic review |
| sql-mysql/isolation-levels.md | 300 | Pending semantic review |
| sql-mysql/joins.md | 302 | Pending semantic review |
| sql-mysql/normalization.md | 237 | Pending semantic review |
| sql-mysql/pagination-queries.md | 280 | Pending semantic review |
| sql-mysql/primary-key-foreign-key.md | 252 | Pending semantic review |
| sql-mysql/query-optimization.md | 264 | Pending semantic review |
| sql-mysql/sql-basics.md | 243 | Pending semantic review |
| sql-mysql/transactions-acid.md | 272 | Pending semantic review |
| study-tracker/backend-system-design-progress.md | 76 | Pending semantic review |
| study-tracker/dsa-progress.md | 152 | Pending semantic review |
| study-tracker/index.md | 239 | Pending semantic review |
| study-tracker/interview-answers-progress.md | 224 | Pending semantic review |
| study-tracker/java-coding-problems-progress.md | 200 | Pending semantic review |
| study-tracker/java-progress.md | 351 | Pending semantic review |
| study-tracker/rest-api-progress.md | 163 | Pending semantic review |
| study-tracker/spring-boot-progress.md | 308 | Pending semantic review |
| study-tracker/sql-mysql-progress.md | 154 | Pending semantic review |
| technical-interview-prep/custom-ai-agent-development.md | 2869 | Pending semantic review |
| technical-interview-prep/docker-ci-cd/compact.md | 1343 | Pending semantic review |
| technical-interview-prep/docker-ci-cd/deep.md | 2017 | Pending semantic review |
| technical-interview-prep/docker-ci-cd/diagrams.md | 142 | Pending semantic review |
| technical-interview-prep/docker-ci-cd/tutorial.md | 1387 | Pending semantic review |
| technical-interview-prep/index.md | 745 | Pending semantic review |
| technical-interview-prep/java-multithreading/compact.md | 1691 | Pending semantic review |
| technical-interview-prep/java-multithreading/deep.md | 2534 | Pending semantic review |
| technical-interview-prep/java-multithreading/diagrams.md | 148 | Pending semantic review |
| technical-interview-prep/java-multithreading/tutorial.md | 1282 | Pending semantic review |
| technical-interview-prep/microservices-architecture/compact.md | 1453 | Pending semantic review |
| technical-interview-prep/microservices-architecture/deep.md | 2258 | Pending semantic review |
| technical-interview-prep/microservices-architecture/diagrams.md | 166 | Pending semantic review |
| technical-interview-prep/microservices-architecture/tutorial.md | 1246 | Pending semantic review |
| technical-interview-prep/mysql/compact.md | 1617 | Pending semantic review |
| technical-interview-prep/mysql/deep.md | 2313 | Pending semantic review |
| technical-interview-prep/mysql/diagrams.md | 123 | Pending semantic review |
| technical-interview-prep/mysql/tutorial.md | 1693 | Pending semantic review |
| technical-interview-prep/rabbitmq-kafka/compact.md | 1750 | Pending semantic review |
| technical-interview-prep/rabbitmq-kafka/deep.md | 2367 | Pending semantic review |
| technical-interview-prep/rabbitmq-kafka/diagrams.md | 156 | Pending semantic review |
| technical-interview-prep/rabbitmq-kafka/tutorial.md | 1533 | Pending semantic review |
| technical-interview-prep/redis-caching/compact.md | 1750 | Pending semantic review |
| technical-interview-prep/redis-caching/deep.md | 2539 | Pending semantic review |
| technical-interview-prep/redis-caching/diagrams.md | 140 | Pending semantic review |
| technical-interview-prep/redis-caching/tutorial.md | 1085 | Pending semantic review |
| technical-interview-prep/resilience4j/compact.md | 1644 | Pending semantic review |
| technical-interview-prep/resilience4j/deep.md | 1779 | Pending semantic review |
| technical-interview-prep/resilience4j/diagrams.md | 172 | Pending semantic review |
| technical-interview-prep/spring-boot-foundations/compact.md | 1220 | Pending semantic review |
| technical-interview-prep/spring-boot-foundations/deep.md | 1540 | Pending semantic review |
| technical-interview-prep/spring-boot-foundations/diagrams.md | 124 | Pending semantic review |
| technical-interview-prep/spring-data-jpa/compact.md | 1758 | Pending semantic review |
| technical-interview-prep/spring-data-jpa/deep.md | 2734 | Pending semantic review |
| technical-interview-prep/spring-data-jpa/diagrams.md | 123 | Pending semantic review |
| technical-interview-prep/spring-data-jpa/tutorial.md | 1141 | Pending semantic review |
| technical-interview-prep/spring-mvc-rest/compact.md | 1388 | Pending semantic review |
| technical-interview-prep/spring-mvc-rest/deep.md | 1933 | Pending semantic review |
| technical-interview-prep/spring-mvc-rest/diagrams.md | 138 | Pending semantic review |
| technical-interview-prep/spring-security-jwt/compact.md | 1379 | Pending semantic review |
| technical-interview-prep/spring-security-jwt/deep.md | 1964 | Pending semantic review |
| technical-interview-prep/spring-security-jwt/diagrams.md | 146 | Pending semantic review |
| technical-interview-prep/spring-security-jwt/tutorial.md | 1035 | Pending semantic review |
| technical-interview-prep/spring-testing/compact.md | 1239 | Pending semantic review |
| technical-interview-prep/spring-testing/deep.md | 1662 | Pending semantic review |
| technical-interview-prep/spring-testing/diagrams.md | 150 | Pending semantic review |
| technical-interview-prep/spring-testing/tutorial.md | 1289 | Pending semantic review |

## Source conversation inventory
| Conversation | Words |
|---|---:|
| Microservices Masterclass | 44650 |
| Microservices Masterclass Implementation | 52299 |
| Redis Caching Masterclass | 67971 |
| Kafka vs RabbitMQ Usage | 38687 |
| Java Security JWT Focus | 12765 |
| Branch · JUnit Mockito Masterclass Roadmap | 13019 |
| Docker Basics Roadmap | 17761 |
| CI CD Masterclass Roadmap | 22929 |
| Branch · Spring Boot Interview Prep | 33081 |
| SQL Interview Preparation | 22101 |
| SQL Query Practice Plan | 27670 |
| Multithreading | 43143 |
| Custom AI Agent Development | 2867 |

## Milestone 1 — Collections pilot

See [COLLECTIONS_PILOT_AUDIT.md](COLLECTIONS_PILOT_AUDIT.md) for the detailed concept-level audit, revised canonical pages and validation limitations. Collections pilot ready for owner review; baseline page inventory above is retained for historical comparison.

## Milestone 2 — Core Java, OOP and JVM

See [CORE_JAVA_OOP_JVM_AUDIT.md](CORE_JAVA_OOP_JVM_AUDIT.md) for the concept-by-concept coverage audit, 30 rewritten pages, 5 additional lessons, and validation limitations. Baseline inventory and backlog above remain historical.

## Milestone 3 — Java Multithreading and Concurrency

See [CONCURRENCY_AUDIT.md](CONCURRENCY_AUDIT.md) for the concept-level audit against existing pages and original learning conversation, 12 rewritten pages, 4 new lessons, and validation limitations. Baseline inventory above remains historical.

## Milestone 4 — Stream API and Functional Programming

See [STREAM_API_AUDIT.md](STREAM_API_AUDIT.md) for the concept-level audit, 7 rewritten Stream API pages, expanded functional interfaces lesson, 3 new lessons and 27 worked interview problems. Baseline inventory above remains historical.

## Milestone 5 — Spring Framework and Spring Boot

See [SPRING_FOUNDATIONS_MVC_AUDIT.md](SPRING_FOUNDATIONS_MVC_AUDIT.md) for the concept-level audit, 16 rewritten lessons, 4 new lessons, 4 diagrams, separate Employee API example and verification limitations. JPA, transactions, security and testing remain separate milestones. Baseline inventory above remains historical.

## Milestone 6 — Spring Data JPA, Hibernate and Transaction Management

See [JPA_TRANSACTIONS_AUDIT.md](JPA_TRANSACTIONS_AUDIT.md) for the concept-level audit, six rewritten lessons, seven new lessons, five diagrams and checked-in Employee JPA lab with assertions. Runtime limitations are recorded. Baseline inventory above remains historical.

## Milestone 7 — Spring Security and JWT

See [SECURITY_JWT_AUDIT.md](SECURITY_JWT_AUDIT.md) for the concept-level audit, seven rewritten lessons, seven new lessons, five diagrams and separate Employee security lab with refresh rotation checks. Full Spring HTTP runtime and Redis integration limitations are recorded. Baseline inventory above remains historical.

## Milestone 8 — JUnit, Mockito and Spring Boot Testing

See [SPRING_TESTING_AUDIT.md](SPRING_TESTING_AUDIT.md) for the concept-level audit, six rewritten lessons, eight added lessons, three diagrams and separate Employee test project. Dependency-free checks passed; full Maven/JUnit and Docker runtime limitations recorded.

## Milestone 9 — MySQL and Advanced SQL

See [MYSQL_SQL_AUDIT.md](MYSQL_SQL_AUDIT.md) for the concept-level audit, twelve rewritten lessons, seven new lessons, four diagrams and a checked-in Employee/Sales SQL lab with 30 expected-result exercises. SQLite common-subset checks passed; MySQL engine runtime and strict MkDocs verification limitations recorded.

## Milestone 10 — Microservices and Resilience4j

See [MICROSERVICES_RESILIENCE_AUDIT.md](MICROSERVICES_RESILIENCE_AUDIT.md) for the concept-by-concept audit, canonical lessons, three new diagrams, dedicated quick revision/tracker, four-module Employee/Task lab, and validation limitations. No existing interview note URLs removed.

## Milestone 11 — Redis and Caching

See [REDIS_CACHING_AUDIT.md](REDIS_CACHING_AUDIT.md) for the source concept audit, dedicated lessons and four new diagrams, quick revision/tracker, JDBC-backed Spring Redis cache example, eleven passing reference checks and actual Redis/Spring runtime limitations. Existing interview note URLs retained.

## Milestone 12 — RabbitMQ and Kafka

See [RABBITMQ_KAFKA_AUDIT.md](RABBITMQ_KAFKA_AUDIT.md) for the original conversation concept audit, canonical lessons, five new diagrams, quick revision and tracker, Spring Task/Notification outbox and idempotent-consumer lab with RabbitMQ/Kafka profiles, twelve passing reference checks and broker/runtime verification limitations. Existing interview note URLs preserved.

## Milestone 13 — Design Patterns, SOLID, HLD and LLD

See [DESIGN_SOLID_HLD_LLD_AUDIT.md](DESIGN_SOLID_HLD_LLD_AUDIT.md) for semantic coverage of the rewritten pattern/SOLID pages, full 23-pattern catalog, HLD and LLD cases, four diagrams, revision and tracker integration and Java design/pattern lab with 31 executable checks. Updated sequence: Milestone 14 GenAI, LLM, RAG and Agentic AI; Milestone 15 Docker, Jenkins and CI/CD.

## Milestone 14 — GenAI, LLM, RAG and Agentic AI

See [GENAI_LLM_RAG_AGENTIC_AI_AUDIT.md](GENAI_LLM_RAG_AGENTIC_AI_AUDIT.md) for the source coverage audit, 13 canonical pages, four diagrams, quick revision and tracker, Spring AI 2.0 compatibility notes and offline Employee/Task agent control-flow lab (23 checks). Actual model/vector-store/production runtime and strict site build remain unverified. Milestone 15 is Docker, Jenkins and CI/CD.

## Milestone 15 — Docker, Jenkins and CI/CD

See [DOCKER_JENKINS_CI_CD_AUDIT.md](DOCKER_JENKINS_CI_CD_AUDIT.md) for source coverage, 14 canonical pages, four new diagrams, 28-question quick revision and tracker, Java 17 / Spring Boot 4.1.0 Employee delivery lab with Docker/Compose/Jenkinsfile and 13 passing mocked smoke-script checks. Real Maven/Docker/Jenkins integration and strict MkDocs validation remain pending.

**Refactoring series:** All 15 planned milestones have now been documented, audited and delivered on the dedicated refactoring branch. Runtime limitations in the individual audits remain open verification items; publication/merge is a distinct step requiring approval.

## Final quality audit and navigation reorganization

See [FINAL_QUALITY_AUDIT.md](FINAL_QUALITY_AUDIT.md) for the consolidated source audit, six learning paths, dashboard consolidation, unique-topic tracking, expanded interview practice, offline regression checks and outstanding release gates. All historic document paths and confidence keys retained; no production release performed.

## Phase 1 — SOLID deep refactoring

The seven-part teaching sequence is written, with original concept mapping and validation details in [SOLID_DEEP_REFACTORING_AUDIT.md](SOLID_DEEP_REFACTORING_AUDIT.md). The new practical Spring Boot lesson is docs/solid-principles/07-solid-in-spring-boot.md and its lab is examples/spring-task-solid. Content is complete for review; full Spring/MkDocs runtime validation remains pending.

## Phase 2 — Design Patterns deep refactoring

Part 2.1 (introduction, purpose, categories and applications) is written. See [DESIGN_PATTERNS_DEEP_REFACTORING_AUDIT.md](DESIGN_PATTERNS_DEEP_REFACTORING_AUDIT.md) for original coverage, Java example tests and validation limits. Individual patterns remain pending deep refactoring.

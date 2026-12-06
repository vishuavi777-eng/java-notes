# Employee/Task AI control-flow lab

Java 17, no dependencies or credentials.

```sh
javac --release 17 EmployeeTaskAi.java EmployeeTaskAiTest.java
java EmployeeTaskAi
java EmployeeTaskAiTest
```

The lexical vector retriever and scripted model are deterministic teaching substitutes, not an embedding model or actual LLM. The lab uses in-memory synchronized state to demonstrate authorization, exact-argument approval, optimistic version checks, replay and concurrency. It is not a production API. Replace memory with durable transactional storage, authenticate the approval endpoint, validate target employee existence/tenant, add real deadlines/provider and tool timeouts and implement policy evaluation before using real data. The illustrative final model answer is not independently verified; a production RAG validator must verify claim support as well as citations.

The tests cover retrieval ranking/abstention, isolation, allowlisting, limits, approval expiry, denial, revoked access, tampering, stale data, idempotency and concurrent replay.

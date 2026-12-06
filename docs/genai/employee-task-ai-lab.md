# Employee/Task AI hands-on lab

The repository's `examples/employee-task-ai` directory contains a dependency-free Java 17 control-flow lab. It uses lexical term-frequency cosine similarity and a scripted model substitute; it is not a live RAG or LLM implementation.

## Run locally

From repository root:

```sh
cd examples/employee-task-ai
javac --release 17 EmployeeTaskAi.java EmployeeTaskAiTest.java
java EmployeeTaskAi
java EmployeeTaskAiTest
```

## Follow the execution

1. Alice belongs to org-a. Retrieval scores only her tenant's passages and returns evidence IDs. Query "task assignment" matches P1, not another tenant's passage.
2. Scripted model requests getTask(42). The tool service checks tenant access and returns the current task.
3. Based on observation availability, the script requests proposeAssignment(42,7).
4. Service stores an approval containing exact arguments, actor, version and expiry. Run pauses; no write yet.
5. Simulated authenticated approval checks payload equality, authorization, expiry and task version, then updates assignee.
6. Repeating approval before expiry returns the same receipt. A separate proposal against stale version fails.

Expected main output includes P1, WAITING_APPROVAL and an assignment receipt with assignee 7 and version 1.

## Exercises

- Add a tenant-b actor and attempt to read task 42; it must be rejected.
- Search a term absent from the corpus; the retriever abstains.
- Change approved employee ID, replay concurrently and attempt an expired or revoked approval.
- Replace the model stub with one that always reads; maxCalls stops the loop.
- Design a real integration by replacing the retriever/model gateway only; retain explicit backend authorization and approval handling.

## Limits

The lab demonstrates 23 deterministic checks. Synced in-memory maps are not durable/distributed transactions; replace them with a transactional approval/idempotency ledger. The mock service does not validate target employee existence or enforce actual wall-clock model timeouts. A real model and vector store need integration testing and a labeled evaluation corpus. See [Spring AI integration](spring-ai.md) and [production architecture](production-architecture.md).

# Production architecture and observability

## HLD: Employee/Task assistant

Requirements: answer authorized policy questions with citations, read live task status, propose assignments, and execute assignments only after explicit approval. Nonfunctional requirements: tenant isolation, predictable cost, auditability, bounded latency and recoverable failures.

![Employee task AI architecture](../assets/diagrams/genai-architecture.svg)

- API gateway authenticates and rate-limits; assistant service derives actor identity.
- Orchestrator calls model gateway, authorized retriever and typed Task API. A provider-neutral interface allows substitution.
- Ingestion worker indexes approved document versions; MySQL remains the task source of truth.
- Durable run/approval ledger stores pending operations and receipts. Optional Redis caches read-only data with scoped keys. Use messaging for asynchronous ingestion and outbox notifications.
- Application streams partial answers where appropriate, but writes occur only through the verified approval path.

## LLD boundaries

```java
interface Retriever { List<Passage> search(Actor actor, String query); }
interface ModelGateway { Decision next(RunContext context); }
interface ToolExecutor { Observation execute(Actor actor, ToolRequest request); }
interface ApprovalStore { PendingApproval find(String runId); }
```

These are contract sketches, not complete classes. Inject implementations via dependency inversion. A policy service owns permission checks. The model gateway should not possess database mutation credentials. A bounded state machine uses RUNNING, WAITING_APPROVAL, SUCCEEDED, FAILED, CANCELLED; transitions are versioned. Keep model state distinct from business data.

## Capacity and cost example

Suppose 10 requests/sec, each averages 3 model calls, 2,000 input and 400 output tokens per call. Planning estimates: 30 calls/sec, 60,000 input tokens/sec and 12,000 output tokens/sec. At 2 sec average per model call, Little's Law gives roughly 60 concurrent model calls under stable conditions (not a p99 target). Check provider quotas and load-test with expected prompt and output distributions.

Cost = input tokens × input unit rate + output tokens × output unit rate + embeddings, storage and tools. Rates vary by provider. Bound calls, context and output. Stream for perceived latency, parallelize independent reads, cache only when identity/permissions/data version/model/prompt version match. Semantic caches can leak or serve outdated answers if scoped incorrectly.

## Observability and recovery

Instrument run ID, model/version, prompt template/version, index revision, token usage, time to first token, total time, retrieval score/citation IDs, tool latency/errors, approvals and mutation receipt. Trace each model and tool round trip. Do not log raw sensitive prompts by default.

Use separate deadlines and bulkheads for model provider, retrieval and tools; circuit-break external dependencies. If retrieval unavailable, distinguish missing evidence from actual negative answer. If write times out, surface unknown outcome and reconcile. Monitor task success, unsafe-action attempts, permission violations, p95/p99 latency and cost per successful task.

**Interview answer:** I design the model as an external dependency, keep transactional truth in backend services and separate retrieval, orchestration and approval state. I use trace IDs, evaluation, budgets and idempotency to make the system diagnosable and reliable.

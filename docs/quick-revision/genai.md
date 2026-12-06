# GenAI, LLM, RAG and Agentic AI — Quick Revision

Read each answer aloud, then dive into the linked lesson.

| Question | Short interview answer |
|---|---|
| GenAI vs LLM? | GenAI generates content; LLM is a language-model category. [Foundations](../genai/foundations.md) |
| Token vs embedding? | Token is a model input unit; embedding is a numeric representation. |
| How does Transformer work? | Attention mixes token context, feed-forward layers transform representations, decoder predicts next tokens. [Internals](../genai/transformer-inference.md) |
| What is KV cache? | Cached attention keys/values avoid repeating previous decode computations. |
| Temperature vs top-p? | Temperature scales logits; top-p limits cumulative probability candidates. Neither ensures truth. |
| Training vs inference? | Training adjusts weights; inference uses weights to generate outputs. |
| Fine-tuning vs RAG? | Fine-tuning adapts weights/behavior; RAG adds retrieved context at inference. [Adaptation](../genai/training-prompting.md) |
| Why vector DB? | Efficient similarity retrieval with source metadata and filtering. [Embeddings](../genai/embeddings-vector-search.md) |
| Cosine vs dot product? | Cosine normalizes by magnitudes; dot product retains magnitude effects unless normalized. |
| How does RAG work? | Ingest, chunk, embed, index; at query time filter, retrieve, rerank and generate with evidence. [RAG](../genai/rag-pipeline.md) |
| RAG vs live tools? | RAG supplies document evidence; tools read exact current data or execute operations. |
| How evaluate RAG? | Recall/precision/rank for retrieval; faithfulness, correctness and citations for generation. [Evaluation](../genai/rag-evaluation.md) |
| What is an agent? | A model-guided loop choosing bounded actions from observations. [Agents](../genai/agents-orchestration.md) |
| Workflow vs agent? | Workflow has predefined paths; agent dynamically chooses next steps. Use simplest adequate design. |
| Is RAG necessary for agents? | No; tools, retrieval and memory are optional based on objective. |
| What is tool calling? | Model requests structured operation; host validates and executes it. [Tools and MCP](../genai/tools-mcp.md) |
| What is MCP? | Protocol for connecting hosts to external capabilities; not a model or permission system. |
| How prevent unsafe writes? | Allowlist, auth, validate, exact approval, current version and idempotency. [Guardrails](../genai/security-guardrails.md) |
| How prevent infinite loops? | Max rounds, deadlines, token/cost budgets and explicit stop states. |
| How scale an agent? | Rate limits, separate model/retrieval/tool bulkheads, telemetry, durable run state and scoped caching. [HLD](../genai/production-architecture.md) |
| Java integration? | Spring AI ChatClient for chat/tools/advisors; controlled orchestration for approval. [Spring AI](../genai/spring-ai.md) |

## Managerial interview: describe how you would build one

I would first define the business objective, then select a model using an evaluation set. I would expose existing backend functionality as typed tools, use retrieval for document knowledge, and maintain run state in an orchestrator. For critical actions I enforce authorization, approval, version checks and idempotency outside the model. I test quality, tool decisions, security, latency and cost.

Do not claim production LLM-agent experience if your actual project used deterministic algorithms. Distinguish what you implemented, what you prototyped and what you would build.

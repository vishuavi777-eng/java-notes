# GenAI, LLM, RAG and Agentic AI

This module connects model internals to a Java backend application. Read in order; a chatbot does not automatically become an agent.

| Concept | Responsibility | Employee/Task example |
|---|---|---|
| Generative AI | Create content | Draft a task summary |
| LLM | Predict and generate language tokens | Understand a question |
| Embedding model | Convert inputs to comparable vectors | Search policy passages |
| RAG | Supply retrieved evidence during generation | Answer leave policy questions |
| Tool | Execute a permitted operation | Read task status |
| Agent | Choose actions based on observations | Investigate a delayed task |
| Orchestrator | Control state, permissions and execution | Require approval before assigning a task |
| MCP | Standardize discovery and invocation of external capabilities | Connect to a task server |

## Learning sequence

1. [Generative AI and LLM foundations](foundations.md)
2. [Tokens, Transformer and inference](transformer-inference.md)
3. [Training, prompting and fine-tuning](training-prompting.md)
4. [Embeddings and vector search](embeddings-vector-search.md)
5. [RAG ingestion and retrieval](rag-pipeline.md)
6. [RAG quality and evaluation](rag-evaluation.md)
7. [Agentic AI and orchestration](agents-orchestration.md)
8. [Tool calling and MCP](tools-mcp.md)
9. [Security, approvals and failure handling](security-guardrails.md)
10. [Production architecture and observability](production-architecture.md)
11. [Spring AI integration](spring-ai.md)
12. [Employee/Task hands-on lab](employee-task-ai-lab.md)

Then practice [short interview answers](../quick-revision/genai.md) and update your [study tracker](../study-tracker/genai-progress.md).

## When to use what

Start with deterministic code for business rules. Add an LLM only where language interpretation or generation adds value. Use RAG for document evidence, a read tool for live structured data, and an agent only when the sequence of actions cannot be comfortably predefined. Keep business authorization and transactions in backend services.

# Milestone 14 — GenAI, LLM, RAG and Agentic AI

## Source and baseline

Reviewed existing Custom AI Agent Development page and the corresponding original learning conversation (the only dedicated AI transcript in the available archive). The source covered custom agents, tool calling, orchestration, RAG/memory roles, Spring AI, MCP, workflow comparison, production controls and honest interview answers. It referenced earlier GenAI/LLM/RAG lessons, but those dedicated source conversations were not available. Those foundations are newly authored, not reconstructed transcripts. Existing agent page and topic headings retained as entry anchors; personal/domain-specific example generalized to Employee/Task.

| Concept | Baseline | Target |
|---|---|---|
| GenAI, ML, model vs application | Missing | foundations |
| Tokenization, attention, inference, decoding, KV cache | Missing | transformer-inference |
| Training, fine-tuning, prompts, context | Partial | training-prompting |
| Embeddings, cosine, ANN, hybrid/reranking | Missing | embeddings-vector-search |
| Chunking, ingestion/query, ACL and versions | Partial | rag-pipeline |
| Retrieval/generation metrics and abstention | Missing | rag-evaluation |
| Agent components, workflow, dry run, memory, ReAct | Partial | agents-orchestration |
| Tool schemas and MCP | Partial | tools-mcp |
| Permission, prompt injection, HITL, replay | Partial | security-guardrails |
| Capacity, observability, cost, architecture | Partial | production-architecture |
| Spring AI compatibility and execution loop | Version-sensitive | spring-ai |
| Custom agent implementation | Illustration only | employee-task-ai-lab |
| Interview answer integrity | Adequate | quick-revision/genai and legacy guide |

## Verification

Official references linked in lessons: original Transformer and RAG papers, Spring AI 2.0 compatibility/upgrade/tool/API/RAG references and official MCP SDK overview. Spring AI 2.0 documentation supports Boot 4.0/4.1 and distinguishes ChatClient's tool advisor from low-level ChatModel. No provider version is claimed tested.

- 13 canonical pages, one compact page, one progress page, four new SVG diagrams and two reused diagrams.
- Java control-flow lab: 23 passing deterministic checks; compiled with JDK 21 compiler module using Java 17 source/target, run on JRE 21. Strict JDK 17 API/runtime verification remains pending. The model and retrieval are scripted/lexical substitutes, not live neural inference or embedding calls.
- Real model, Spring AI, vector database, durable transactional approvals and integration tests not run; no credentials or external services required for the lab.
- Static nav, changed links, SVG XML and tracker JavaScript validated. Strict MkDocs build unavailable in this environment.

No theme, deployment, existing lesson URL, question bank or practice behavior changed. Next: Docker, Jenkins and CI/CD.

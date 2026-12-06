# RAG ingestion and retrieval

Retrieval-Augmented Generation combines a generator with external evidence selected for the question. It can answer from private or changing documents without updating model weights. It does not automatically return correct or authorized answers.

![RAG ingestion and query flow](../assets/diagrams/genai-rag.svg)

## Ingestion (offline or asynchronous)

1. Extract text and layout from trusted documents; use OCR when required. Retain page/section identifiers.
2. Normalize carefully, remove duplicates, preserve tables and structure.
3. Split into coherent chunks (for example 300–600 tokens as a starting experiment, not a universal optimum). Use overlap selectively so evidence near boundaries is not lost.
4. Embed chunks in batches with rate limits; validate dimensions.
5. Upsert with stable IDs, document versions and access metadata. Record ingestion failures and retry idempotently.
6. Publish a consistent index revision; remove deleted or superseded content, respecting retention obligations.

Small chunks improve focused retrieval but may lose surrounding meaning; large chunks consume more context and dilute relevance. Parent-child retrieval can match small chunks and fetch larger sections.

## Query (online)

Authenticate and derive tenant/permissions from server identity. Normalize or rewrite the question without changing its meaning. Retrieve authorized passages using similarity and/or keyword search. Rerank, deduplicate and fit evidence into a context budget. Put passage IDs alongside text, ask for grounded answers and validate cited IDs against retrieved sources. Return insufficient evidence instead of inventing policy.

Example: "Can I reassign a closed task?" finds policy P3 revision 2, section 4: closed tasks must be reopened before reassignment. The model summarizes that evidence with citation P3. The Task Service still checks the actual task's state at write time.

## Variants and boundaries

Query rewriting helps ambiguous language; multiple-query retrieval broadens recall; metadata filters constrain scope; graph retrieval can represent linked entities. Agentic RAG lets a model request additional searches, but requires the same budget and authorization controls as other tools. Choose simpler retrieval first.

Use SQL/API tools for exact current task status rather than stale embeddings. Do not embed secrets by default. Retrieval is not fine-tuning; context expires after inference unless retained by the application.

Reference: [Retrieval-Augmented Generation paper](https://arxiv.org/abs/2005.11401).

**Interview answer:** RAG has two stages: index trusted documents as chunked embeddings, then retrieve relevant authorized evidence for each question and include it in the generation context. It improves grounding, but I still evaluate retrieval and verify citations.

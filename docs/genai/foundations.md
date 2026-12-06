# Generative AI and LLM foundations

## AI, ML, deep learning and generative AI

AI is the broad field of building systems that perform tasks associated with intelligence. Machine learning learns patterns from data rather than relying exclusively on explicit rules. Deep learning uses neural networks with multiple processing layers. Generative AI produces new outputs such as text, images or code; it is not restricted to LLMs.

A discriminative model may predict whether a task is overdue from its attributes. A generative model may draft a status report. Neither replaces the actual deadline calculation or database state.

## What is an LLM?

A large language model is a neural network trained on large text or multimodal datasets to model language. A typical autoregressive LLM learns to predict the next token given previous tokens. The learned weights contain statistical relationships, not an exact searchable database of facts.

| Term | Meaning |
|---|---|
| Model | Architecture plus learned weights |
| Parameter | Learned numerical value in a model |
| Token | Unit processed by a tokenizer/model |
| Context window | Maximum input and generated context supported by the model, subject to API limits |
| Inference | Running the trained model to produce output |
| Hallucination | Plausible but unsupported or incorrect generated content |

An LLM application includes the model, transport/API, prompts, application state, validation and optionally retrieval/tools. A model can run through a managed service or an independently hosted inference server. Open-weight models may be deployed privately subject to licensing and infrastructure constraints.

## Example: report generation

A Task Service obtains actual completed and pending counts from MySQL. The application sends those counts with a request to produce a short summary. The model generates language; Java verifies structured fields and does not let the model update counts. If no counts are available, return an explicit unavailable result.

A model can sound confident while being wrong: next-token probability is not the probability that a factual claim is true. Retrieval can reduce unsupported statements, but does not guarantee correctness.

## Model selection

Compare quality on a representative evaluation set, context capacity, tool support, latency, price, throughput, deployment/data privacy and licensing. A small model may be sufficient for routing while a larger one handles complex synthesis. Benchmark rather than assuming parameter count predicts performance.

**Interview answer:** An LLM is a trained language model that generates tokens from context. GenAI is the broader class of systems that generate content. I wrap the model with deterministic backend validations and use trusted evidence whenever facts matter.

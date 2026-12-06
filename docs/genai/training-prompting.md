# Training, prompting and fine-tuning

## Model lifecycle

Pretraining learns broad language patterns by optimizing a prediction objective on large datasets. For a causal model, the loss penalizes low probability assigned to the actual next token. Gradient-based optimization updates weights. Instruction tuning trains on examples of requests and desired responses. Preference optimization can use human or model feedback; RLHF and direct preference optimization are different approaches, not required for every model.

Inference does not update weights merely because a user sent a message.

## Choosing an adaptation technique

| Method | Changes weights? | Good for | Limitation |
|---|---|---|---|
| Prompting | No | Role, task and output rules | Context and reliability limits |
| Few-shot prompting | No | Examples of desired format or mapping | Uses context tokens |
| RAG | No in typical application | Changing/private knowledge | Retrieval quality and permissions |
| Fine-tuning | Yes (including adapters) | Repeated behavioral/format tasks | Training data, evaluation, maintenance |
| Tool calling | No | Live facts and business operations | Runtime security and failure handling |

LoRA trains low-rank adapters rather than updating all original weights. It reduces trainable parameters but does not make private knowledge retrieval or safety automatic. A company policy changes daily; index it with RAG rather than retraining each day.

## Prompt construction

Separate system/developer instructions, user request, retrieved data and tool results using the API's message roles and structured boundaries. Give the model an explicit task and output format. Example:

```text
Summarize the supplied task facts in two sentences.
Use only the supplied facts; say "unknown" if missing.
Return JSON with summary and missingFields.
FACTS: {taskId:42, status:"OPEN", dueDate:"unknown"}
```

Treat JSON output as untrusted input: parse against the schema, reject unexpected fields, validate business constraints and handle refusal/truncation. Structured output helps enforce format when the provider supports it; it does not prove truth or permission.

## Context management

Budget for instructions, conversation, retrieved content, schemas, tool results and output. Keep important constraints, drop redundant text, retrieve relevant passages, summarize older history with provenance and preserve tool-call/result pairs. Never interpret old summaries as current authorization. Context is temporary input; conversation storage is application memory.

**Interview answer:** I start with prompting and evaluation. RAG supplies changing document facts, tools fetch current transactional data, and fine-tuning improves repeatable model behavior when a good training set justifies the cost.

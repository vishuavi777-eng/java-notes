# RAG quality and evaluation

Separate retrieval failure from generation failure. If the correct passage never reaches the prompt, changing temperature will not solve the problem.

## Offline evaluation

Build an evaluation set with question, expected supporting document IDs, acceptable answers, tenant and unanswerable cases. Include old policy, misspellings, exact IDs, conflicting versions and access boundaries.

| Metric | Measures |
|---|---|
| Recall@k | Fraction of relevant documents retrieved in top k |
| Precision@k | Fraction of retrieved top k that are relevant |
| MRR | Mean reciprocal rank of first relevant result |
| Faithfulness | Whether answer claims follow evidence |
| Citation correctness | Whether cited passages support claims |
| Abstention quality | Whether unsupported questions are declined appropriately |

For expected {A,B} and top three [C,A,D], recall=1/2, precision=1/3 and reciprocal rank=1/2. Evaluate ranking separately from the final answer. Use human review or calibrated automated judges; a model judge can exhibit bias and is not ground truth.

## Diagnose failures

| Symptom | Possible fix |
|---|---|
| Correct passage absent | Better chunk boundaries, hybrid search, query rewriting |
| Correct passage buried | Rerank and remove duplicates |
| Irrelevant passage included | Tune candidate count and calibrated relevance cutoff |
| Correct source but wrong answer | Improve instructions, smaller context, validate claims |
| Outdated policy | Version/deletion pipeline |
| Cross-tenant source | Stop release; fix mandatory authorization first |

Run regression evaluation when changing prompts, models, index revisions or embeddings. Compare latency and cost as well as quality. Record representative traces with sensitive fields redacted.

## Online measurements

Monitor answer rejection/abstention, citations, escalation, feedback, retrieval latency and empty retrieval. Feedback alone is ambiguous; sample failures for human assessment. Test prompt injection in sources and verify the system never treats content as executable instructions.

**Interview answer:** I evaluate retrieval using recall/precision/rank and generation using groundedness, citation support and answer correctness. Security and unauthorized actions have separate pass/fail release gates.

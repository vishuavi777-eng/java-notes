# Tokens, Transformer and inference

## Tokenization and representations

A tokenizer maps text to token IDs, commonly using subword units. One word may become several tokens; punctuation and whitespace may affect tokenization. Different models use different vocabularies. Token count drives context limits and often billing; do not estimate exact tokens using word count alone.

The model looks up learned token embeddings and incorporates position information. Those vectors pass through repeated Transformer blocks, with attention, feed-forward layers, residual connections and normalization. Token embeddings inside a model are not necessarily the same as the document embeddings used for retrieval.

## Attention

Self-attention lets each position combine information from other positions. Given hidden states X, learned matrices create query, key and value vectors:

```text
Q = X Wq     K = X Wk     V = X Wv
Attention(Q,K,V) = softmax(Q K^T / sqrt(dk) + mask) V
```

A query compares against keys; normalized scores weight values. The scale helps keep dot products numerically manageable. For a causal decoder, future positions are masked. Multiple heads learn different projections; their outputs are combined. Attention weights do not provide a reliable explanation of the model's reasoning.

Example: in "Task 42 belongs to Ravi. It is overdue", the representation of "It" can use preceding context. Attention is contextual mixing, not a database lookup. Standard full attention has quadratic sequence-length score computation, though implementation and attention variants change memory and runtime behavior.

![Transformer inference stages](../assets/diagrams/genai-inference.svg)

## Autoregressive inference

1. Tokenize the instructions, history and user input.
2. Prefill the model using the existing sequence; compute next-token logits.
3. Convert logits into probabilities (after decoding controls).
4. Select one token, append it, and repeat until a stop condition, output limit or cancellation.
5. Detokenize outputs; streaming emits pieces before the full answer completes.

KV caching stores prior attention keys/values so decode need not recompute them at each step. Cache memory grows with sequence length and batch size. Prefill and decode have different performance characteristics; time to first token and time per output token both matter.

## Decoding controls

| Control | Effect |
|---|---|
| Temperature | Scales logits before sampling; lower values usually concentrate probability |
| Top-k | Restricts sampling to a number of high-scoring tokens |
| Top-p | Restricts sampling to a high-probability cumulative set |
| Greedy | Chooses the highest-scoring token |
| Output limit | Bounds generated length |

For logits [2, 1, 0], softmax gives approximately [0.665, 0.245, 0.090] at temperature 1. Reducing temperature sharpens the distribution. Temperature zero commonly requests greedy-style decoding, but provider implementations and infrastructure can still vary. Low temperature does not guarantee facts or deterministic replay.

Decoder-only models are common in chat; encoder-only models often serve classification/retrieval, while encoder-decoder models support sequence-to-sequence tasks. The original Transformer used encoder and decoder blocks.

**Interview answer:** A Transformer contextualizes token vectors with attention and feed-forward layers. An autoregressive model produces a distribution over the next token and repeats generation. A KV cache reuses previous attention state to improve decoding efficiency.

Reference: [Attention Is All You Need](https://arxiv.org/abs/1706.03762).

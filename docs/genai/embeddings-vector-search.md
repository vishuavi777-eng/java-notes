# Embeddings and vector search

An embedding model maps input to a numerical vector whose geometry captures learned relationships. Similar concepts often lie near each other. The vector is not a reversible text encoding or guaranteed factual equivalence.

## Similarity and ranking

Cosine similarity is dot(a,b)/(norm(a)*norm(b)); dot product and Euclidean distance are also common. Cosine requires nonzero vectors. Unit-normalized vectors give the same cosine and dot-product ranking; distance ordering is then equivalent. Some stores report distance rather than similarity, so confirm whether higher or lower is better.

Example: query q=(1,1), document A=(2,2), B=(1,0). cos(q,A)=1 and cos(q,B)=0.707. A ranks first. High scores are not calibrated probabilities.

## Index and search

Store each chunk with document ID, source, revision, tenant, ACL and vector. Embed queries with a compatible model, dimension and preprocessing. Changing embedding model generally requires re-embedding and rebuilding/versioning the index.

| Approach | Mechanism | Trade-off |
|---|---|---|
| Exact nearest neighbors | Compare against all candidates | Accurate but linear scan |
| HNSW | Navigate a multilayer proximity graph | Fast approximate retrieval, RAM/build cost |
| IVF | Search selected clusters | Speed vs missed matches, training/build |
| Keyword/BM25 | Match rare and relevant terms | Strong for IDs and exact terms |
| Hybrid | Combine lexical and semantic results | Tune ranking, deduplicate |
| Reranker | Score query/passage pairs after retrieval | Better precision at added latency |

A cross-encoder jointly processes query and candidate; it is usually more expensive than precomputed embeddings. Retrieve a broader candidate set and rerank a smaller set.

## Production choices

Vector search may live in PostgreSQL with pgvector, a dedicated vector database or an existing search engine. Compare index type, filtering semantics, tenant isolation, updates/deletes, backup, throughput, recall and operations. Mandatory ACL constraints should apply during retrieval and be checked again before prompt construction; filtering only the final top-k can starve results.

**Interview answer:** Embeddings convert text to vectors for similarity-based retrieval. ANN trades some recall for speed; hybrid search and reranking improve evidence retrieval, especially for exact identifiers. The vector database stores evidence references, not an LLM's memory or training weights.

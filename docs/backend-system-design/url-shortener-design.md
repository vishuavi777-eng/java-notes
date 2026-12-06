# URL shortener — HLD case study

Requirements: create a short code for an allowed long URL; resolve code to redirect; optional expiry/custom alias, ownership and abuse handling. Optimize read-heavy workload; define expiration and whether analytics can be asynchronous.

API: POST /links returns 201 with code; GET /{code} returns appropriate redirect (302 for potentially mutable links, 301 only for intended permanent semantics), 404/410 when missing/expired per contract. Validate allowed http/https scheme and destination syntax; consider malware/abuse controls, quotas and avoid open admin redirect behavior.

Schema: links(code PK, target_url, owner_id, created_at, expires_at, version). Generate a random base62 code, insert with unique constraint and retry collision boundedly. With 8 characters the space is 62^8 ≈ 218 trillion; collision probability increases with total issued codes, so still enforce uniqueness. A sequence encoded base62 also works but is predictable; it is not an authorization token.

Read flow: API → cache by code → authoritative DB on miss → cache TTL bounded by expiry → redirect. Negative-cache only confirmed absent briefly and invalidate on creation. Hot links may use local cache if freshness rules allow. Store click analytics asynchronously; avoid delaying redirect and deduplicate if counts require it.

Start with primary relational DB and indexes; scale read replicas/caches if needed while protecting read-your-writes. Shard by code only when measured need arises. Monitor redirect latency, errors, cache misses, abuse and expiration. For user-editable targets, version or invalidate after commit; strict revocation must not rely solely on stale cached redirects.

**Interview answer:** I design unique code mapping, fast lookup/cache, explicit expiration and abuse controls, and background analytics. I scale reads based on measured traffic and keep creation uniqueness authoritative.

# JWT Logout, Revocation and Redis Denylist

## Why logout is not enough

A self-contained JWT carries signed claims. Clearing the client's token or revoking refresh stops future access issuance, but an already-issued valid access token can still be replayed until its acceptance window ends. Design the revocation policy according to risk.

| Strategy | Benefit | Cost |
|---|---|---|
| Short access lifetime + revoke refresh | No per-request revocation lookup | Access remains valid until expiry |
| Denylist per token | Immediately reject targeted token when store available | Shared state on each request |
| User/grant version | Revoke many tokens with one change | Compare against trusted current state |
| Opaque token + introspection | Central active-state decision | Network/cache latency and availability |
| Signing key retirement | Emergency broad revocation | Invalidates all tokens using that key |

## Redis denylist design

After full signature/claim validation, read trusted issuer + unique jti. On logout store an issuer-qualified token ID, with TTL until the latest time the decoder could accept token (expiry plus configured clock skew). For example, use StringRedisTemplate.opsForValue().set(key, "revoked", duration) with positive Duration; this sets value and TTL in one operation. No raw access token in key. Use unambiguous namespacing, e.g. encoded issuer and jti components. Require jti for access tokens if denylist policy depends on it.

```java
Duration ttl = Duration.between(clock.instant(), expiresAt.plus(allowedSkew));
if (!ttl.isNegative() && !ttl.isZero()) {
    redis.opsForValue().set(revocationKey, "revoked", ttl);
}
```

Illustrative fragment; validate issuer, audience, expiry, jti, token type **first**. On subsequent requests consult shared store only after decoding validated token; add an OAuth2TokenValidator or post-authentication policy check designed for this lookup. If denied, do not proceed to controller. Revoking a family on refresh doesn't automatically know every outstanding jti; also track grant/version if needed.

## Failures and consistency

Redis unavailable: choose explicit threat/availability policy. For endpoints promising immediate revocation, fail closed (reject/degrade with appropriate 503 rather than pretending token invalid or silently allowing); a deliberately fail-open low-risk policy needs security review, observability and bounded acceptance. Avoid broad exception swallowing. Eviction, replica lag and stale negative cache can undo revocation guarantees; design durable/available storage and routing accordingly. TTL cleanup is not a security proof; check actual expiry.

Role change, account disable and reset can require grant revocation or fresh permission check. Distributed services should agree on token validation/clock tolerance and revocation consistency. Revoke refresh family in a durable transaction; avoid falsely claiming logout success if required revocation write failed.

## Interview Answer

JWT logout is a policy decision. I revoke refresh sessions and clear credentials; for immediate access-token invalidation I use a shared denylist or grant version, with TTL through expiry plus skew and an explicit store-failure policy. That introduces server-side state.

[RFC 7009 revocation](https://www.rfc-editor.org/rfc/rfc7009) · [RFC 7662 introspection](https://www.rfc-editor.org/rfc/rfc7662) · [Redis expiration](https://redis.io/docs/latest/commands/set/)

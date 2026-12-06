# JWT Flow

JWT is a JSON claims format (RFC 7519). A signed compact JWS has three Base64URL segments; encrypted JWE has five compact segments. The common signed JWT is readable, not encrypted. Base64URL is encoding, not protection.

![Signed JWT structure](../../assets/diagrams/security-jwt-structure.svg)

| Segment | Example meaning |
|---|---|
| Header | alg=RS256, kid identifies trusted key version; typ may identify token kind |
| Payload | iss, sub, aud, iat, exp, nbf if used, jti and issuer-defined roles/scopes |
| Signature | Integrity/authenticity check over encoded header + "." + encoded payload |

## Claims and validation

| Claim | Purpose |
|---|---|
| iss | Trusted issuer |
| sub | Subject identity within issuer |
| aud | Intended resource(s); reject wrong API |
| exp | Expiry; require it for access-token policy |
| nbf | Not valid before time |
| iat | Issued at; assess policy/time sanity |
| jti | Unique token identifier for audit/revocation (not a secret) |

A token's unverified claims are input, not identity. Verify signature using trusted configured keys and an algorithm allowlist; never accept alg=none or let token choose arbitrary algorithm/key URL. Validate issuer, audience, expiry, not-before, required subject and token purpose, bounded clock tolerance; restrict privileges to recognized claims. Expired tokens are not refresh credentials. Never log JWT or embed passwords, health data or secrets.

## Signing approaches

| HMAC (HS256) | Asymmetric (RS256/ES256) |
|---|---|
| Same secret signs and verifies | Private key signs; public key verifies |
| Every verifier could mint token if it has secret | Resource servers need only trusted public key |
| Strong randomly generated key required | Private key protected; publish JWKS with key IDs |

Use a maintained library, not hand-written signature logic. Rotate keys with overlap for still-valid tokens; old public keys remain until relevant expiries, unless emergency revocation is needed. Select key by kid only from the trusted issuer's trusted JWKS; never fetch arbitrary URLs from token headers. Separate access and ID token validation policies to prevent substitution.

## Request flow

Login -> trusted authentication -> issuer signs access JWT -> client sends explicit Authorization: Bearer token -> resource server verifies and validates claims -> maps authorities -> authorizes requested resource.

Stateless validation means no server session is required for each access request. Refresh, dynamic permission checks and denylist can still use state. A stolen bearer token can be replayed until expiry/revocation; signature does not prevent theft. See [bearer authentication](bearer-authentication.md), [refresh](refresh-token-lifecycle.md) and [revocation](revocation.md).

## Interview Answer

A signed JWT has header, claims and signature. The issuer signs, API verifies against trusted keys and validates issuer, audience and timing before trusting identity or roles. JWT is readable and replayable; use short lifetime, TLS and appropriate revocation.

[RFC 7519](https://www.rfc-editor.org/rfc/rfc7519) · [JWT best practices RFC 8725](https://www.rfc-editor.org/rfc/rfc8725)

# Access Tokens, Refresh Tokens and Rotation

## Token lifecycle

![Refresh rotation and reuse](../../assets/diagrams/security-refresh-rotation.svg)

| | Access token | Refresh token |
|---|---|---|
| Sent to | Resource API | Authorization server token endpoint |
| Purpose | Authorize resource request | Obtain replacement access token |
| Lifetime | Short, risk-based | Longer, bounded idle and absolute lifetime |
| Format | JWT or opaque | Opaque high-entropy random secret is often suitable |
| State | May be locally verified | Store grant/family state for rotation/revocation |

Generate opaque refresh secrets with SecureRandom (e.g. 32 bytes, Base64URL); store SHA-256 digest rather than raw secret. Unlike passwords, high entropy means no slow password KDF required for this lookup. Do not log tokens or put them in URLs. Bind to user, client and grant/session; for OAuth public clients use rotation or sender-constraining as required by RFC 9700.

## Durable data model

| Column | Purpose |
|---|---|
| digest (unique) | Lookup by digest; no plaintext |
| family_id, subject, client_id | Grant and ownership |
| issued_at, expires_at | Time limits |
| consumed_at, revoked_at | State, keep spent tokens long enough to detect reuse |
| replacement_id (optional) | Audit token chain |

Separate family row tracks revocation and absolute expiry. Validate current user status and allowed scopes on refresh. Use a transaction and consistent locking of family then token (or compare-and-set plus unique constraints) across all instances. Conceptual algorithm:

1. Hash presented secret; resolve family and lock it; reread state under lock.
2. Unknown, expired, revoked or wrong client: reject generically.
3. If consumed token is presented, revoke family and commit that change; then return invalid_grant (do not throw inside a transaction and roll back the revocation).
4. Otherwise consume old token and insert exactly one replacement digest in same transaction; enforce absolute expiry.
5. Issue access token only for trusted current authorities and the same authorized grant.

Two concurrent refresh calls: one wins; second sees spent token and may revoke family under strict reuse policy. Client should single-flight refresh and re-authenticate when refresh is rejected. Lost response can also look like replay; any grace/idempotency design must explicitly model security trade-offs. Do not issue two active replacements.

## Storage and logout

Browser storage decisions depend on architecture. A BFF with HttpOnly Secure SameSite session cookie keeps tokens server-side; protect cookie-authenticated writes against CSRF. JS-readable storage is vulnerable to XSS; memory reduces persistence but not XSS while running. Native app use platform-backed credential storage. Refresh cookie still creates CSRF risk at refresh/logout. Never store real tokens in shared shell history or logs.

Logout revokes refresh family and clears local credentials. Still-valid access JWTs remain usable unless separately revoked. [Revocation strategies](revocation.md).

The [local lab](employee-security-lab.md) includes a synchronized pure Java store to demonstrate single-process rotation, reuse and expiry. It is not a distributed durable store or OAuth authorization server; persistent SQL atomicity and client binding are production requirements.

## Interview Answer

Access token is short-lived and used at the API. Refresh token is a separate high-entropy credential sent only to the issuer. I hash it at rest, rotate atomically, detect reuse and revoke its family. On refresh, re-check user/grant status; logout alone does not invalidate access JWTs.

[RFC 9700 refresh protection](https://www.rfc-editor.org/rfc/rfc9700#section-4.14) · [RFC 6749](https://www.rfc-editor.org/rfc/rfc6749)

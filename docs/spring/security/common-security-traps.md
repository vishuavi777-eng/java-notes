# Common Security Traps

Security is a policy and threat model, not dependency installation.

| Mistake | Why dangerous | Better approach |
|---|---|---|
| Plaintext, fast password hash | Offline guessing | Adaptive salted password encoder |
| Trust frontend role/record ID | Broken object authorization | Check authenticated principal, ownership, tenant |
| JWT decode without validate | Tampered or wrong issuer token trusted | Algorithm/key allowlist, issuer/audience/time/subject/type |
| Long-lived bearer tokens | Theft/replay window | Short risk-based expiry, refresh rotation |
| Store plaintext refresh tokens | DB leak → active credentials | Random opaque tokens, digest at rest |
| Logout only clears client | Stolen token survives | Revoke grant, access policy as required |
| Disable CSRF because JWT | Cookie still ambient | Evaluate credential transport |
| Wildcard CORS for all | Overbroad cross-origin access | Explicit trusted origins |
| Ignore public routes in security | Loses security headers | permitAll and selective protections |
| JWT private key in Git | Credential forgery | Managed keys, rotation, public JWKS |
| Log request Authorization or password | Sensitive credential leak | Redact and minimize observability |
| No limits on login/refresh | Abuse and resource exhaustion | Rate limit, monitor, generic errors |
| Gateway only security | Services exposed internally | Authenticate and authorize at service boundaries |

## Test matrix before release

- Missing bearer, malformed, expired, wrong issuer/audience, tampered signature, wrong token type → reject.
- Valid USER accessing ADMIN route → deny; ADMIN allowed; employee cannot read another employee's record.
- Multiple refresh attempts, replay of consumed token, expiry, logout and permission changes.
- CSRF on unsafe cookie-authenticated calls; legitimate preflight, disallowed origin.
- Revocation store unavailable and key rotation; check documented failure behavior.
- Error responses reveal no credentials, hash or internal exception; preserve 401/403 semantics.

Use HTTPS everywhere outside disposable loopback lab. Use policy-specific token lifetimes, key management, incident response and auditing. Review actual dependencies and security updates rather than assuming a version is safe forever. Do not publish test passwords or live tokens.

## Interview Answer

I protect credentials, validate tokens completely, enforce object-level permissions and test failure paths. I use standard security components, not homemade cryptography. A production deployment also needs key rotation, rate limiting, revocation policy and monitoring.

[JWT BCP](https://www.rfc-editor.org/rfc/rfc8725) · [OAuth security BCP](https://www.rfc-editor.org/rfc/rfc9700) · [OWASP API Security](https://owasp.org/API-Security/)

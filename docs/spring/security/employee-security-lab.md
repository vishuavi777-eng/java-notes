# Hands-on Employee Security Lab

## Goal

Build a separate disposable Employee API using Java 17 / Spring Boot 4.1.0, Spring Security and OAuth2 Resource Server. It uses in-memory users, BCrypt via delegating encoder, an ephemeral RSA key, JWT access tokens, opaque rotating refresh tokens and role rules. It is not a production OAuth/OIDC server, and does not change the actual Employee or Task microservices.

[Complete Maven project on the review branch](https://github.com/vishuavi777-eng/java-notes/tree/docs/technical-refactoring/examples/spring-employee-security)

Prerequisites: Java 17+, Maven 3.6.3+, dependencies available, Python 3 for optional checks.

```bash
cd examples/spring-employee-security
# Set two different disposable local passwords in the environment first.
mvn spring-boot:run
```

The server binds only to 127.0.0.1:8080. Set distinct passwords at most 72 UTF-8 bytes (BCrypt limit) in LAB_USER_PASSWORD and LAB_ADMIN_PASSWORD privately (e.g. bash read -s and export). No passwords or signing keys are committed. Use only temporary test credentials. Restart loses users' refresh state and signing keys; existing tokens no longer validate. Never expose this no-TLS lab remotely; production needs TLS, managed keys, durable grants, rate limits and a supported authorization server.

## Source walkthrough

| Component | Responsibility |
|---|---|
| DaoAuthenticationProvider | Validate credentials using UserDetailsService and PasswordEncoder |
| JwtEncoder | Sign five-minute RS256 access JWT with issuer, audience, subject, exp, jti, roles and token_use=access |
| JwtDecoder | Verify public key and RS256; validate issuer, audience, timing, required exp/subject and purpose |
| JwtAuthenticationConverter | Map signed roles to ROLE_ authorities |
| BearerTokenAuthenticationFilter | Authenticate bearer requests; no hand-written JWT parser |
| RefreshStore | Store digest, family and consumed state; rotate with synchronized critical section, one-hour absolute lifetime |
| EmployeeSecurityController | Login, refresh, logout and protected example resources |

The lab is explicit header bearer / JSON refresh only; does not use authentication cookies or Basic auth. CSRF is disabled only for this teaching model. Unknown routes denied. API challenges use standard resource server 401/403. Login and refresh use generic custom 400 error (not an OAuth token protocol response). No CORS browser configuration is assumed.

## Endpoints and expected results

| Method and route | Credential | Expected |
|---|---|---|
| POST /auth/login | JSON username/password | 200 accessToken, refreshToken, Bearer, expiresIn; no-store |
| GET /api/me | access JWT | 200 username |
| GET /api/admin | ADMIN access JWT | 200 admin message |
| GET /api/admin | USER access JWT | 403 |
| GET /api/me | missing/invalid token or refresh secret | 401 |
| POST /auth/refresh | JSON refreshToken | 200 new pair; previous refresh spent |
| POST /auth/refresh | spent token | 400; revoke its family |
| POST /auth/logout | JSON refreshToken | 204; revoke its family |

Call login without Authorization header, then present access token only to resource routes. Present refresh secret only to refresh/logout endpoints, without an expired bearer header which may itself fail validation. The optional Python check script uses environment passwords and keeps tokens in memory. From the lab directory, with the app already running:

```bash
python3 checks/http_check.py
```

It checks wrong credentials, valid USER/ADMIN, missing and modified bearer signatures, refresh token rejected as bearer, rotation, reuse, logout and access-token survival. It does not print credentials. Run on disposable localhost only.

## Why rotation is atomic

The store uses SecureRandom 32-byte secrets and SHA-256 lookup digests. Synchronized rotate consumes the presented entry and creates a replacement; a replay revokes the entire family. Expiry is absolute and checked on access, spent entries retained while family exists. The pure Java check uses a mutable clock and two competing refresh calls. Only one can rotate, and strict replay handling invalidates its replacement too.

The app rechecks current account status and loads current roles after rotation. A race after rotation can still mint an access token; the policy intentionally allows valid access JWTs to survive refresh-family revocation until expiry. The lab is not durable, multi-instance, client-bound or bounded for hostile request volumes. Use a transactional store and supported token endpoint in production; see [refresh design](refresh-token-lifecycle.md) and [Redis denylist](revocation.md). Redis revocation is documented, not implemented in the lab.

## Verification

The pure-Java RefreshStoreCheck compiled with Java 17 language/target settings and passed rotation, reuse, logout, expiry, malformed token and concurrent checks using the available Java 21 compiler. The full Java source syntax and Maven XML are validated separately. Maven/Spring dependencies unavailable in the documentation environment; the Spring app and HTTP script have not been run against a server. Expected endpoint outcomes are exercises, not observed HTTP results.

# Milestone 7 — Spring Security and JWT

## Scope and source comparison

Reviewed seven canonical security pages and the four related interview-preparation pages, tracker, quick revision and navigation against the original **Java Security JWT Focus** conversation (ten parts: authentication, filter chain, providers, password encoder, JWT, custom filter, authorization, refresh and Redis revocation). Existing deeper notes already covered much of the conceptual flow, but canonical lessons were brief, refresh/revocation and OAuth/browser protections lacked dedicated pages, and the old manual lab only issued access tokens. Preserve useful concepts rather than raw transcripts. Java 17 and Boot 4.1.0 correspond to the user's project context; the Boot 4.1.0 dependency BOM manages Spring Security 7.1.0.

| Concept | Baseline finding | Canonical destination |
|---|---|---|
| Authentication vs authorization, resource ownership | Basic | [Authentication vs authorization](docs/spring/security/authentication-vs-authorization.md) |
| DelegatingFilterProxy, FilterChainProxy, first-match chains, filters | Partial | [Filter chain](docs/spring/security/security-filter-chain.md) |
| AuthenticationManager, ProviderManager, DAO provider, UserDetailsService | Scattered in deeper notes | [Authentication internals](docs/spring/security/authentication-internals.md) |
| Context lifecycle, persistence, thread-local, async boundary | Partial | [Authentication internals](docs/spring/security/authentication-internals.md) |
| BCrypt, salt, adaptive KDF, upgrade/migration | Basic | [Password hashing](docs/spring/security/password-hashing.md) |
| JWT header, claims, signature vs encryption, issuer/audience/expiry | Partial | [JWT flow](docs/spring/security/jwt-flow.md) |
| HS/RS, key rotation and algorithm verification | Partial | [JWT flow](docs/spring/security/jwt-flow.md) |
| OncePerRequestFilter, failure/registration/dispatch caveats, resource server | Canonical implied custom filter was usual | [Bearer authentication](docs/spring/security/bearer-authentication.md) |
| URL and method authorization, roles/scopes/authorities, ownership | Partial | [Role-based access](docs/spring/security/role-based-access.md) |
| 401, 403 and security vs MVC error boundary | Scattered | [Filter chain](docs/spring/security/security-filter-chain.md) |
| Access vs refresh, hash at rest, rotation and concurrent reuse | Missing standalone; existing deep notes | [Refresh lifecycle](docs/spring/security/refresh-token-lifecycle.md) |
| Durable refresh transaction, consumed token reuse and failure handling | Partial in earlier material | [Refresh lifecycle](docs/spring/security/refresh-token-lifecycle.md) |
| Logout, Redis denylist TTL+skew, versioning, store failure | Missing canonical | [Revocation](docs/spring/security/revocation.md) |
| Session policies, CSRF, CORS, XSS and credential transport | Partial | [Web security](docs/spring/security/web-security.md) |
| OAuth2, OIDC, grant types, PKCE, scopes, token purpose | Limited | [OAuth/OIDC](docs/spring/security/oauth-oidc.md) |
| Production threat and negative test matrix | Basic | [Common traps](docs/spring/security/common-security-traps.md) |
| Hands-on lab | Access-only inline tutorial | [Employee security lab](docs/spring/security/employee-security-lab.md) |

## Delivered

Seven canonical pages rewritten, seven new lessons and five diagrams; four existing technical-interview-prep pages retained and cross-linked to the new canonical lessons. Updated roadmap, quick notes, study tracker and navigation. The local Maven lab uses Boot 4.1.0, Java 17, framework-provided JWT resource server, generated RSA key, two in-memory users with environment-supplied passwords and opaque rotating refresh tokens. Added Java checks of refresh rotation, consumed-token reuse, logout, expiry, malformed input and concurrent rotation; optional Python HTTP exercises test access denial, JWT tampering, refresh as bearer, rotation/replay and logout semantics.

A supported resource server is preferable to a custom JWT filter when applicable; the prior filter approach is explained explicitly without implementing a second redundant parser. This lab is not a production OAuth/OIDC provider, not multi-instance or durable, not rate limited, and not connected to the original Employee or Task services. It intentionally allows valid access JWTs to survive refresh-family revocation until expiry; Redis immediate access-token denylisting and its failure policy are documented designs, not an implemented integration.

## Validation

- Framework-independent RefreshStoreCheck compiled using the available Java 21 compiler targeting Java 17 and passed rotation, reuse, logout, expiry, malformed input, and concurrent uniqueness of replacement.
- Three complete Java source files parsed with Java 17 syntax; Python AST and Maven/XML validated; strict MkDocs build and generated security pages/assets checked.
- Maven/Spring dependencies unavailable: no dependency compilation, server launch, actual HTTP results, Redis test or browser-rendering check. HTTP script is provided for local runtime exercises, not claimed as executed.
- Existing page URLs preserved. Rewritten headings may change old fragments. Existing summary notes kept for compatibility and compact revision.

## Official references

- [Boot 4.1.0 BOM](https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-dependencies/4.1.0)
- [Spring Security 7.1](https://docs.spring.io/spring-security/reference/7.1/)
- [Spring Boot 4.1 OAuth2](https://docs.spring.io/spring-boot/4.1/reference/security/oauth2.html)
- [JWT RFC 7519](https://www.rfc-editor.org/rfc/rfc7519), [JWT BCP RFC 8725](https://www.rfc-editor.org/rfc/rfc8725), [OAuth security BCP RFC 9700](https://www.rfc-editor.org/rfc/rfc9700), [revocation RFC 7009](https://www.rfc-editor.org/rfc/rfc7009)
- [OWASP password storage](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html), [OIDC Core](https://openid.net/specs/openid-connect-core-1_0.html)

## Future work

Dedicated testing milestone for Spring Security MVC and integration tests with real dependencies; distributed persistence/Redis revocation test, provider integration, key management, refresh grant/client binding and threat review for production. Broader application security and authorization-server implementation not claimed complete.

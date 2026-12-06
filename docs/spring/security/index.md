# Spring Security Fundamentals

Security is a chain of decisions: identify the caller, decide what they may do, and protect the credentials and data throughout the request. Spring Security supplies the servlet filter chain, authentication providers, authorization managers and common web defenses. Spring Boot configures defaults; your application owns its security policy.

## Learning path

| Lesson | What you learn |
|---|---|
| [Authentication vs authorization](authentication-vs-authorization.md) | Identity, permissions, threat boundaries |
| [Security filter chain](security-filter-chain.md) | Request matching, filter order and exception translation |
| [Authentication internals](authentication-internals.md) | Manager, provider, UserDetails, context lifecycle |
| [Password hashing](password-hashing.md) | BCrypt, adaptive hashing, salts, migration |
| [JWT flow](jwt-flow.md) | Structure, signing, claims, validation and keys |
| [Bearer filter and resource server](bearer-authentication.md) | Framework-managed JWT validation vs custom filter |
| [Role-based access](role-based-access.md) | Authorities, ownership, method security |
| [Access and refresh tokens](refresh-token-lifecycle.md) | Rotation, concurrency and reuse detection |
| [Logout and revocation](revocation.md) | Redis denylist, TTL, role changes and failure policies |
| [Sessions, CSRF and CORS](web-security.md) | Credential transport, browser threats and defenses |
| [OAuth 2.0 and OIDC](oauth-oidc.md) | Roles, grants, PKCE, identity vs access tokens |
| [Security traps](common-security-traps.md) | Production hardening and negative tests |
| [Employee security lab](employee-security-lab.md) | Java 17 / Boot 4.1.0 local API and refresh simulation |

## Employee Task project connection

Admin can assign tasks, employee can access only assigned tasks. Gateway authentication helps reject invalid requests early, but each service must enforce its own resource authorization. Never trust caller-supplied employee ID or role just because a request crossed a gateway. Independent services can verify access tokens using issuer public keys; do not distribute a signing private key to every service.

## Interview Answer

Spring Security intercepts requests before MVC. It authenticates credentials, populates a security context, and enforces authorization at request and service boundaries. Password hashing, token verification and browser protections solve different threats. JWT is one credential format, not an entire security architecture.

[Spring Security reference](https://docs.spring.io/spring-security/reference/7.1/) · [Boot OAuth2](https://docs.spring.io/spring-boot/4.1/reference/security/oauth2.html)

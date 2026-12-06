# OAuth 2.0, OpenID Connect and JWT

## Different concepts

OAuth 2.0 is a delegated authorization framework; OpenID Connect adds identity/authentication on top of OAuth 2.0. JWT is a token representation, not a protocol. OAuth access tokens may be opaque or JWT; OIDC ID tokens are JWTs intended for the client, not general API credentials.

| Role | Example |
|---|---|
| Resource owner | Employee who grants access |
| Client | Web application or workload requesting tokens |
| Authorization server | Trusted identity/authorization service issuing tokens |
| Resource server | Employee API verifying tokens |

## Grant choices

- Authorization code + PKCE (S256): redirect to authorization server; user authenticates/consents as appropriate; server returns short-lived code to registered redirect URI; client exchanges code with verifier and client authentication where applicable; API receives access token. Client uses state for correlation/CSRF defenses and OIDC nonce for ID-token replay binding as applicable; enforce exact registered redirect URIs.
- Client credentials: confidential workload authenticates as itself; no human user delegation necessarily. Use scoped service identity.
- Refresh grant: client exchanges valid refresh token under grant policy.
- Implicit and resource owner password credentials are not recommended modern choices; RFC 9700 prohibits password grant.

For login via OIDC, client validates issuer, audience, signature, timing, nonce where required, and other ID-token rules. API validates access token separately and refuses ID tokens. Scopes describe delegated access; application roles and tenant checks are separate policies.

## Spring components

| Component | What it does |
|---|---|
| OAuth2 Client / oauth2Login | Browser client and OIDC login; handles authorization code exchange |
| Resource Server | Verifies incoming bearer access tokens |
| Authorization Server | Issues tokens and manages client/grant lifecycle; use standards-compliant provider |

Do not build a production identity provider from a tutorial custom login endpoint. The Employee lab is a local first-party demonstration, not an OAuth grant endpoint or OIDC server. For enterprise microservices use trusted issuer metadata/JWKS, audience-specific access tokens, TLS, and least-privilege scopes.

## Interview Answer

OAuth 2.0 delegates access, OIDC adds login identity, JWT is a format. Authorization server issues access tokens; resource server verifies them. For browser sign-in use authorization code with PKCE, for service identity use client credentials, and never substitute ID tokens for API access tokens.

[RFC 6749](https://www.rfc-editor.org/rfc/rfc6749) · [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700) · [OIDC Core](https://openid.net/specs/openid-connect-core-1_0.html) · [Spring OAuth2](https://docs.spring.io/spring-security/reference/7.1/servlet/oauth2/index.html)

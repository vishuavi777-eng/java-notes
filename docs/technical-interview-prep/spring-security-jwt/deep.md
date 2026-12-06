# Spring Security and JWT — Deep Preparation

[Canonical security roadmap](../../spring/security/index.md) · [Checked-in Employee security lab with refresh rotation](../../spring/security/employee-security-lab.md)

[Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md) · [Request flow diagram](diagrams.md)

In the [Employee API lab](tutorial.md), Asha can read her own account details and the admin can open the admin endpoint. Use those two accounts to trace where Spring verifies identity and where it checks permissions.

## 1. Authentication and authorization

**Authentication** checks who is making the request. It can verify a username and password at login or a signed access token during an API call. The **principal** represents the authenticated identity. **Authorities** are strings that describe its permissions or roles. Spring puts this information in an `Authentication` object.

**Authorization** decides what that identity can do. An authenticated employee can read an endpoint allowed for employees. An admin endpoint can require an additional role. A task endpoint may also need to check whether the user owns the task. A valid identity and the right to access a specific record are two different decisions. [Spring Security authentication architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html) · [Request authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)

## 2. Follow the Spring Security filter chain

Spring Security runs before the MVC controller. The servlet container calls a `DelegatingFilterProxy`, which forwards to Spring Security's `FilterChainProxy`. Spring uses the first `SecurityFilterChain` that matches the request. Its filters can extract credentials, build the security context, and check authorization. Only a request that passes the relevant checks continues to Spring MVC.

A chain's matcher decides **which requests use that chain**. Rules inside the chain, such as `requestMatchers("/api/admin/**").hasRole("ADMIN")`, decide **what those requests need**. When using several chains, put the more specific chains first and include a fallback that covers the other routes. Within a chain, put specific authorization rules before broad ones. [Spring Security filter architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html) · [Request matching and rule order](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)

The **SecurityContext** holds the current `Authentication`. Code can read it through `SecurityContextHolder` or accept an `Authentication` parameter in a controller. In a stateless bearer-token API, Spring builds the context for the current request from its token. It does not need to restore the identity from an HTTP session on the next request. [Authentication and the SecurityContext](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html) · [Session management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html)

## 3. How username and password login works

1. The application gives the supplied credentials to an `AuthenticationManager`. Its usual implementation, `ProviderManager`, delegates to an `AuthenticationProvider` that supports those credentials.
2. `DaoAuthenticationProvider` asks `UserDetailsService` for the account. `UserDetails` exposes the stored password hash, authorities, and flags such as whether the account is enabled.
3. The provider uses `PasswordEncoder.matches(rawPassword, storedHash)` to verify the password. Account checks can also reject login. When the provider succeeds, it returns an authenticated identity.
4. A session-based login can save that identity for later requests. In the lab, the controller uses the authenticated identity to issue a JWT and the client sends the JWT with later calls.

[DaoAuthenticationProvider flow](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html)

Store passwords using a one-way password hash designed for password storage. **BCrypt** uses a random salt and a configurable work cost. Two hashes of the same password can look different because they can use different salts. Use the encoder's `matches` method so it reads the settings from the stored hash. Spring's `DelegatingPasswordEncoder` uses a format identifier, such as `{bcrypt}`, so it can verify hashes made with different supported encoders. Keep password hashes and raw credentials out of API responses and logs. Return a generic login error so callers get the same message for an unknown username and an incorrect password. [Spring Security password storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html)

## 4. JWT parts, claims, and signing

A **JWT** carries claims, which are named values about the subject and the token. A signed JWT used by this API has three dot-separated parts.

| Part | What it contains |
| --- | --- |
| Header | The signing algorithm and, when used, a key ID such as `kid`. |
| Payload | Claims such as the subject and expiry time. The payload is encoded and can be read by anyone who has the signed token. |
| Signature | A value computed over the header and payload. The API checks it with a trusted key. |

Common claims include **sub** for the subject, **iss** for the issuer, **aud** for the intended API, **exp** for expiry, **nbf** for the earliest time it may be used, **iat** for when it was issued, and **jti** for the token ID. `roles` is a custom claim in the lab. Keep claims limited to information the receiving API needs. A signature protects integrity and identifies the trusted signer. Protect confidential traffic with HTTPS, and keep confidential values out of the payload. [JWT claims](https://www.rfc-editor.org/rfc/rfc7519) · [JWT best practices](https://www.rfc-editor.org/rfc/rfc8725)

**HS256** uses a shared secret to sign and verify. Every service that has that secret can also sign tokens. **RS256** uses a private key to sign and a public key to verify. An authorization server can hold the private key while several resource servers verify with public keys. A **JWKS** endpoint publishes public keys. A key ID helps select the correct key during rotation. Accept only the algorithms and keys configured for your trusted issuer. [Spring Resource Server trusted algorithms and keys](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)

JWT is a token format. OAuth 2.0 defines how a client gets access to a protected API. An OAuth access token can use a JWT or an opaque value. OpenID Connect adds sign-in and identity information on top of OAuth 2.0. In an OpenID Connect system, an ID token is for the client to learn about a sign-in. The API expects the access token issued for it. [OAuth 2.0 access tokens](https://www.rfc-editor.org/rfc/rfc6749) · [OpenID Connect Core](https://openid.net/specs/openid-connect-core-1_0.html)

## 5. Follow a Bearer request

1. The client sends `Authorization: Bearer <access-token>`.
2. Spring Security's bearer filter extracts the token and passes it for authentication. In a JWT resource server, `JwtAuthenticationProvider` uses a `JwtDecoder` to verify the signature and validate claims.
3. Check expiry and the allowed time range, issuer, and audience. Requiring an expiry claim and validating the expected audience helps each API accept tokens intended for it. Allow small clock differences where the system needs them.
4. `JwtAuthenticationConverter` maps trusted claims to Spring authorities and produces an authenticated identity. Spring sets it in the current request's SecurityContext. The request then reaches the authorization rules.

[Spring Security Resource Server JWT flow](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) · [JWT validation rules](https://www.rfc-editor.org/rfc/rfc8725)

The extracted chat shows these responsibilities inside a custom JWT filter. The lab puts them in Spring Security's resource server support. When an identity provider issues tokens, configure the API with the trusted `issuer-uri` and the expected `audiences`. Spring can discover public keys and use them to verify tokens. This also shows why a database lookup on every request is optional. With sufficient trusted claims, the resource server can verify the token and create the identity directly. [Spring Resource Server with an issuer and audience](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)

## 6. Roles, authorities, and 401 vs. 403

An authority is a string Spring checks, such as `employee:read` or `ROLE_ADMIN`. A role is often a group of permissions represented by an authority with a `ROLE_` prefix. By default, `hasRole("ADMIN")` checks for `ROLE_ADMIN`. `hasAuthority("employee:read")` checks that exact string. The default JWT converter maps scope values to authorities such as `SCOPE_employee.read`. If the issuer uses a custom roles claim, configure how to turn it into the authority names your rules expect. [Spring request authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html) · [Resource Server authority mapping](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)

URL rules can protect a group of endpoints. Method security can add a check at the service method, for example with `@EnableMethodSecurity` and `@PreAuthorize`. If permission depends on the actual record, check the owner or tenant in the business action. The same employee role can apply to two users with access to different tasks. [Spring method security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)

| Protected resource request | What Spring normally returns |
| --- | --- |
| Missing, expired, or otherwise invalid Bearer credentials | **401 Unauthorized**. An authentication entry point can send a Bearer challenge. |
| Valid token and missing permission | **403 Forbidden**. An access-denied handler responds when an authenticated caller is refused. |
| Valid token with permission | The request can reach the controller. The application then handles the business result. |

These errors can happen before the controller, so handle security responses at the filter chain boundary. Controller advice handles errors inside Spring MVC. [Spring exception translation](https://docs.spring.io/spring-security/reference/servlet/architecture.html) · [Bearer token error responses](https://www.rfc-editor.org/rfc/rfc6750)

## 7. Access tokens, refresh tokens, and logout

An **access token** goes to the API and normally has a short lifetime. A **refresh token** goes to the authorization server to obtain a new access token. It normally lasts longer and can be a random string. Do not use the refresh token as the API's Bearer credential. In a design that supports refresh, make sure the token is still active, unexpired, and bound to the correct client or session. [OAuth 2.0 token lifecycle](https://www.rfc-editor.org/rfc/rfc6749) · [OAuth security best practices](https://www.rfc-editor.org/rfc/rfc9700)

### Rotation and reuse

If you design a refresh token store for opaque random tokens, store a hash of the token, its user or grant, client or session, expiry, and revocation state. With **rotation**, a successful refresh consumes the current token and issues a replacement. Record the relationship between tokens from the same sign-in so that using a spent token can trigger revocation for that session. Consume the old token and create the new one as one transaction, so concurrent requests cannot create two active replacements. The client can also keep just one refresh request in progress. [OAuth refresh token protection](https://www.rfc-editor.org/rfc/rfc9700#section-4.14)

### Logout and permission changes

Logging out can clear the client's credentials and revoke the refresh token or its session. A still-valid access JWT can be accepted until expiry when APIs verify it without revocation state. If you need to stop that token earlier, the API can check a shared denylist. One design uses the issuer plus `jti` as the key and expires the record when the token can no longer be accepted, including any allowed clock skew. Redis is one option for a shared store. Another design uses opaque tokens and asks the authorization server whether the token is active. [OAuth token revocation](https://www.rfc-editor.org/rfc/rfc7009) · [OAuth token introspection](https://www.rfc-editor.org/rfc/rfc7662)

When a user's role changes, a JWT that already contains the old role keeps that claim. Short-lived access tokens reduce how long that can matter. For changes that must take effect immediately, enforce them through a current permission check or token revocation. Choose the behavior based on how quickly access needs to change.

## 8. Sessions, CSRF, and CORS

A **session** stores login state on the server or in a shared session store. A browser usually sends the session cookie automatically. In a **stateless bearer API**, each request supplies the token in a header, so the server can build a security context for that request. Refresh tokens, revocation, and current permission checks can still use server-side state. [Spring session management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html)

**CSRF** is when a browser is made to send an unwanted request using credentials it attaches automatically, such as a cookie. The credential transport matters. A JWT kept in an authentication cookie still needs CSRF protection for requests that can change data. The local lab uses an explicit header for the access token. **CORS** is the browser's rule for reading responses across origins. Configure the allowed origins and let the CORS preflight be processed before authentication. CORS and CSRF solve different problems. [Spring Security CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) · [Spring Security CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html)

## Explain it aloud

> At login I use an authentication provider to load the user and check the password hash. The issuer can then give the client a short-lived access token. For each API request, Spring Security verifies the token, checks where it came from and who it was issued for, and maps its claims to authorities. A missing or invalid token gives 401. A valid token without the needed authority gives 403. If I need immediate logout, I also plan how to revoke the refresh session and stop any still-valid access tokens.

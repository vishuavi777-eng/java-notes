# Spring Security and JWT — Compact Interview Notes

[Canonical security roadmap](../../spring/security/index.md) · [Checked-in Employee security lab with refresh rotation](../../spring/security/employee-security-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Request flow diagram](diagrams.md) · [Interview Practice](../../interview-practice/index.md)

## Authentication and authorization

**Authentication** checks who is making the request. **Authorization** checks what that person or service can do. A user can log in successfully and still lack permission to open the admin page.

Spring represents the current identity with an `Authentication` object. The **principal** is the identity. The **authorities** are the permissions or roles Spring can check. The `SecurityContext` holds the current authentication while the request is being handled.

## SecurityFilterChain and request flow

Spring Security runs in servlet filters before the controller. It chooses the first matching `SecurityFilterChain`. The filters can check credentials, set the security context, and check permissions. If a check stops the request, the controller method does not run.

When several chains exist, the chain matcher decides which chain handles a request. The authorization rules inside that chain decide what access the request needs. Put specific chains and rules first. In a stateless bearer-token API, Spring checks the token again and builds the identity for each request.

## Username and password login

The application sends the credentials to the `AuthenticationManager`. It delegates to a provider. For password login, `DaoAuthenticationProvider` asks `UserDetailsService` to load the user's account and then uses `PasswordEncoder` to verify the password. `UserDetails` holds the username, password hash, authorities, and account flags such as whether the account is enabled.

Store a one-way password hash such as BCrypt. Its salt means two accounts can have different hashes even if they use the same password. Use `matches(rawPassword, storedHash)` when checking the password. After login, the application can start a session or issue a token for later requests.

## JWT structure and validation

A signed **JWT** has a header, a payload, and a signature. The header identifies the signing algorithm. The payload contains **claims**, which are values such as the user ID or expiry time. The signature lets the API check that the header and payload came from a trusted signer and stayed intact. The payload can be read by anyone who has the token, so keep passwords and other secrets out of it.

- **sub** identifies the subject. **iss** identifies the issuer. **aud** says which API should accept the token.
- **exp** is the expiry time. **nbf** is the earliest time it may be used. **iat** is when it was issued. **jti** identifies a specific token.

**HS256** signs and checks tokens with the same secret. **RS256** signs with a private key and checks with a public key. This lets multiple APIs verify tokens while the issuer keeps the private key. The API should check the signature, expected issuer, expected audience, and allowed times. Configure the accepted signing algorithms and trusted keys.

## Bearer tokens, roles, and permissions

The client sends the access token in the `Authorization: Bearer` header. Spring Security's resource server support reads the header and validates the JWT. A converter turns token claims into authorities and Spring sets the identity for the request. When the verified claims provide the information needed, the API can do this without a user lookup on every request.

`hasRole("ADMIN")` normally checks for `ROLE_ADMIN`. `hasAuthority` checks the exact string you give it. OAuth scopes can map to authorities such as `SCOPE_employee.read`. A custom roles claim can use a different mapping. Use route rules for broad access and service checks for permissions that depend on a record, such as who owns a task.

For a protected API, missing or invalid credentials normally give **401**. A valid identity with too little permission gets **403**. With a valid token and the required permission, the request can reach the controller.

## Access tokens, refresh tokens, and logout

The client sends a short-lived **access token** to the API. It sends a **refresh token** to the authorization server to get a new access token. A refresh token can be a random string. When the server uses **refresh token rotation**, it consumes the old token and issues a new one. If the old token is used again, the server can revoke the related sign-in session.

Logout can clear the client's tokens and revoke its refresh token. An access JWT can still work until it expires if the API checks it without revocation state. When it must stop immediately, use a design such as a shared denylist that checks the token ID and keeps the entry until the token can no longer be accepted. The same issue matters when a role changes, because a token that already contains the old role keeps that claim.

## Sessions, CSRF, and CORS

With session-based login, the server keeps login state and the browser usually sends a session cookie. A stateless bearer API builds the identity from the token sent with each request. If credentials such as a JWT are kept in a cookie that the browser sends automatically, requests that change data still need CSRF protection.

**CSRF** protection helps stop unwanted requests that use credentials the browser sends automatically. **CORS** controls which origins in a browser may read cross-origin responses. Handle the browser's CORS preflight before a rule that requires user authentication.

## JWT, OAuth 2.0, and OpenID Connect

JWT is a format for carrying claims. OAuth 2.0 describes how a client gets access to an API. An OAuth access token can be a JWT or another kind of token. OpenID Connect adds sign-in and identity information. The client uses an ID token to learn about the sign-in. The API uses an access token issued for that API.

## Practice questions

Answer each question aloud before revealing the answer.

??? question "1. What happens before a protected request reaches the controller?"

    Spring Security chooses the matching filter chain. Its filters check the credentials and set the identity. The authorization rules then check whether that identity can access the route.

    **Follow-up** — What happens when two filter chains match the same request?

??? question "2. Who checks the password during login?"

    The AuthenticationManager delegates to DaoAuthenticationProvider. The provider loads the account with UserDetailsService and checks the supplied password with PasswordEncoder.

    **Follow-up** — Why can the same password produce two different BCrypt hashes?

??? question "3. Which JWT fields should an API check?"

    It should verify the signature using a trusted key and algorithm. It should also check the allowed times, who issued the token, and whether the audience includes this API.

    **Follow-up** — Why should you keep secrets out of a signed JWT's payload?

??? question "4. When does the API return 401 and when does it return 403?"

    A protected endpoint normally gives 401 when the token is missing or invalid. It gives 403 when the token is valid but the user lacks permission. Asha's regular user token is valid. It still cannot open the admin endpoint.

    **Follow-up** — Does the controller run when the security filter rejects the request?

??? question "5. How does hasRole differ from hasAuthority?"

    With the usual prefix, hasRole("ADMIN") checks for ROLE_ADMIN. hasAuthority checks the exact value you supply. I'd check how the token claims are mapped if a user has an admin claim but receives 403.

    **Follow-up** — Where would you check whether an employee owns a specific task?

??? question "6. Why use both an access token and a refresh token?"

    The access token is short-lived and goes to the API. The refresh token lets the client get a new one from the authorization server. With rotation, each successful refresh replaces the old refresh token.

    **Follow-up** — What should the server do if a spent refresh token is used again?

??? question "7. Why can a JWT still work after logout?"

    The API may verify its signature and expiry without checking whether the user logged out. Revoking refresh stops new tokens for that session. To end access immediately, the API can also check whether the current access token has been revoked.

    **Follow-up** — How long should a denylist entry live?

??? question "8. Does using JWT mean you can disable CSRF?"

    It depends on how the client sends credentials. If the browser automatically sends a JWT in a cookie, requests that change data still need CSRF protection. A bearer-header API has a different setup.

    **Follow-up** — Why does the browser's CORS preflight need to be handled before user authentication?

# Bearer Authentication and Resource Server

## Built-in flow

![Bearer request](../../assets/diagrams/security-bearer-flow.svg)

1. BearerTokenAuthenticationFilter extracts credentials using BearerTokenResolver, normally the Authorization header. No token: continue; protected resource later challenges. Malformed/invalid supplied token: reject.
2. It constructs BearerTokenAuthenticationToken and calls AuthenticationManager.
3. JwtAuthenticationProvider delegates to JwtDecoder for signature and claim validation.
4. JwtAuthenticationConverter maps verified claims to principal name and GrantedAuthority values.
5. Filter puts the resulting Authentication into a fresh SecurityContext. AuthorizationFilter checks rules. For stateless policy the context is not a login session.
6. Filter chain clears request context after processing.

```java
http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(converter)));
```

With an external authorization server, configure trusted metadata and audience:

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://issuer.example
spring.security.oauth2.resourceserver.jwt.audiences=employee-api
```

Illustrative placeholders; obtain issuer and audiences from actual registration. Boot can configure the decoder and JWKS discovery; a custom decoder must explicitly supply its validators. A signature-valid JWT from another audience is not valid for this API.

## What about OncePerRequestFilter?

Earlier learning used a custom JwtAuthenticationFilter, often inserted before UsernamePasswordAuthenticationFilter. It is useful for understanding mechanics but not necessary for standard bearer JWT requests. OncePerRequestFilter aims to execute once for a dispatch; async and error dispatch handling are configurable, so not a guarantee of one execution across all dispatches. If custom integration is truly needed:

- Resolve credentials using a well-defined parser; do not accept tokens from arbitrary URL parameters.
- Do not extract roles or username and establish authentication before full validation. Use a trusted AuthenticationManager/decoder; failed validation stops protected processing.
- Create an empty SecurityContext and set only a verified Authentication, then continue chain exactly once. Do not overwrite an established context without a deliberate policy.
- On authentication failure, clear context and delegate to the configured entry point/failure handler. Exceptions thrown before ExceptionTranslationFilter are not automatically handled by it.
- Register exactly once in the security chain; a Filter bean that Boot also registers as a servlet filter can run outside the intended order. Disable its servlet registration if needed. Exclude endpoints/dispatches only deliberately.
- Test absence, malformed headers, expiry, tampering, wrong issuer/audience, revoked tokens and insufficient authority.

Use built-in filter with a custom decoder/validator, converter or provider rather than reimplementing the whole pipeline. Stateless JWT validation usually does not call UserDetailsService on each request. If permissions must reflect account changes immediately, add a current authenticated-principal permission check or revocation state.

## Interview Answer

BearerTokenAuthenticationFilter creates an authentication request, JwtAuthenticationProvider verifies JWT via decoder, and converter maps trusted authorities. I prefer the standard resource server over custom filters, but know how to integrate custom authentication safely and where failures are translated.

[Resource Server JWT](https://docs.spring.io/spring-security/reference/7.1/servlet/oauth2/resource-server/jwt.html) · [Servlet architecture](security-filter-chain.md)

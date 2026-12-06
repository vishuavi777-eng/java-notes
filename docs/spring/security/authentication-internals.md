# AuthenticationManager, Providers and SecurityContext

## Username/password flow

![Authentication provider flow](../../assets/diagrams/security-password-flow.svg)

1. Login filter or JSON login controller builds an unauthenticated UsernamePasswordAuthenticationToken.
2. AuthenticationManager (normally ProviderManager) delegates to providers that support that authentication type.
3. DaoAuthenticationProvider calls UserDetailsService.loadUserByUsername. It retrieves user data and encoded password, checks account state and uses PasswordEncoder.matches.
4. Success returns an authenticated Authentication with trusted authorities; credentials normally erased by ProviderManager. Failure raises AuthenticationException.
5. A login filter may establish and save context for session authentication. A JSON token issuer can instead issue a signed access token and let later bearer requests authenticate independently.

| Component | Responsibility |
|---|---|
| Authentication | Principal, credentials, authorities, details, authenticated flag |
| AuthenticationManager | Entry point to authentication |
| ProviderManager | Dispatch to supporting AuthenticationProvider(s) |
| AuthenticationProvider | Validate a specific credential type |
| UserDetailsService | Load user record; does not itself authenticate |
| UserDetails | Username/password hash, authorities, enabled/locked/expired flags |
| PasswordEncoder | One-way password encoding and match |
| SecurityContext | Contains Authentication |
| SecurityContextHolder | Access context for current execution (ThreadLocal by default) |
| SecurityContextRepository | Load/save context across requests where appropriate |

```java
@Bean
AuthenticationManager manager(UserDetailsService users, PasswordEncoder encoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
    provider.setPasswordEncoder(encoder);
    return new ProviderManager(provider);
}

Authentication result = manager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(username, password));
```

The last statement belongs inside login handling, not bean creation. UserDetailsService may load from a repository or in-memory fixture; ensure authorities come from the trusted user record. Never create an authenticated token from unverified request data. Use generic failures for nonexistent user and wrong password; rate-limit attempts.

## SecurityContext lifecycle

```java
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
```

In servlet MVC, prefer method parameter Authentication or @AuthenticationPrincipal where possible. Anonymous Authentication can exist and report authenticated=true, so check actual authorization with framework rules rather than relying on that flag alone. The context is request-scoped in a stateless bearer API and cleared in filter cleanup. Thread reuse without cleanup would leak identity.

In session applications a SecurityContextRepository may persist context. SecurityContextHolderFilter loads it; when doing manual session login, explicitly save it using the configured repository and apply session authentication strategy. Do not put mutable security state in singleton services. ThreadLocal doesn't automatically cross @Async, executors or remote calls. Use framework context delegation when required; reactive security uses Reactor context instead.

## Interview Answer

ProviderManager selects a provider for the credential. DAO provider loads UserDetails and compares the password hash, then returns authenticated authorities. Spring stores Authentication in the context for authorization; in a bearer API the context is rebuilt per request.

[Authentication architecture](https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/architecture.html) · [DAO provider](https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/passwords/dao-authentication-provider.html)

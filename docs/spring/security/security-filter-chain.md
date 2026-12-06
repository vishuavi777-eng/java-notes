# Spring Security Filter Chain

## How it fits into Spring MVC

![Servlet security and MVC pipeline](../../assets/diagrams/security-filter-flow.svg)

The servlet container invokes DelegatingFilterProxy, which delegates to Spring's FilterChainProxy. The proxy uses HttpFirewall and selects the first matching SecurityFilterChain. It invokes that chain's filters before DispatcherServlet. A chain matcher chooses which chain applies; authorizeHttpRequests request matchers choose policy within the selected chain.

## Simplified order (illustrative, not every filter)

| Stage | Typical component and responsibility |
|---|---|
| Context | SecurityContextHolderFilter loads context from repository; lifecycle cleanup |
| Web defenses | HeaderWriterFilter, CorsFilter if configured, CsrfFilter if enabled |
| Logout | LogoutFilter when configured |
| Authentication | UsernamePasswordAuthenticationFilter for form login, BasicAuthenticationFilter or BearerTokenAuthenticationFilter depending on configuration |
| Anonymous identity | AnonymousAuthenticationFilter when no identity established |
| Exception translation | ExceptionTranslationFilter wraps later work |
| Authorization | AuthorizationFilter evaluates request policy |
| Application | DispatcherServlet, controller, service and method security |

The actual chain depends on enabled features and framework version. Inspect DEBUG chain startup logs in local development. Do not assume every filter is installed. Authentication filters can handle their own failures before ExceptionTranslationFilter; it catches downstream exceptions rather than every exception in the container.

## Multiple chains

```java
@Bean
@Order(1)
SecurityFilterChain api(HttpSecurity http) throws Exception {
    return http.securityMatcher("/api/**")
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .csrf(csrf -> csrf.disable()) // only explicit header bearer API, no cookies
        .authorizeHttpRequests(a -> a.anyRequest().authenticated())
        .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
        .build();
}

@Bean
@Order(2)
SecurityFilterChain fallback(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(a -> a.anyRequest().denyAll()).build();
}
```

Excerpt assumes a configured JwtDecoder and imports. First match wins; a request unmatched by every chain may not be protected by Spring Security. Add a fallback. permitAll still passes through applicable security filters; ignoring a path removes those protections. Prefer permitAll for public routes where appropriate.

## 401 vs 403 and MVC advice

AuthenticationEntryPoint initiates authentication (for bearer API, 401 and WWW-Authenticate). AccessDeniedHandler handles an authenticated caller denied access (403). CSRF denial can be 403 even without normal bearer authorization failure. MVC ControllerAdvice handles exceptions in MVC, not failures that never enter MVC; configure the security handlers separately. Preserve bearer challenge semantics and avoid exposing validation internals.

## Interview Answer

DelegatingFilterProxy connects the servlet container to FilterChainProxy. It picks the first matching chain, establishes context, applies authentication and web defenses, then authorization. Missing or invalid bearer credentials produce 401; valid credentials without permission produce 403. Only allowed requests reach MVC.

[Spring Security architecture](https://docs.spring.io/spring-security/reference/7.1/servlet/architecture.html) · [Current context](authentication-internals.md)

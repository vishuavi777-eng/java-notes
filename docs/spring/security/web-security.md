# Session Authentication, CSRF and CORS

## Session versus bearer

| | Session | Explicit bearer access token |
|---|---|---|
| Credential | Opaque session cookie | Authorization header |
| State | Server/session store | JWT may validate locally; opaque token may introspect |
| Logout | Invalidate session | Revoke refresh, access may survive |
| Browser risk | Automatically attached cookie → CSRF | JS-readable tokens → XSS; no ambient auth if header only |
| Scaling | Shared store or affinity | Local verification keys; revocation still shared state |

Spring session creation policies: ALWAYS, IF_REQUIRED, NEVER (use existing but don't create), STATELESS (no session for security context). STATELESS does not forbid all application code from creating HttpSession. Session login should rotate session identifier to mitigate fixation and invalidate on logout; configure Secure, HttpOnly and suitable SameSite cookies.

## CSRF

A victim's browser can submit malicious cross-site requests with automatically attached credentials (session cookie, JWT cookie, cached HTTP Basic). Attack does not need to read the response. Protect unsafe methods using CSRF token attached explicitly by legitimate client; SameSite and origin checks are defense in depth. GET should not mutate state. Login and logout can be vulnerable too. A cookie-based refresh endpoint needs protection even if access token uses header.

Pure API-only explicit bearer header, no cookie/basic/session auth: disabling CSRF may be appropriate for that chain. Do not infer from JWT or STATELESS label alone. Separate browser/session endpoints and apply CSRF where needed.

## CORS

Origin is scheme + host + port. Browser cross-origin fetch may send OPTIONS preflight with requested method/headers; preflight often lacks authentication. CORS controls which origins can read responses (and whether preflight permits some requests). It is not server authorization or CSRF defense. curl and other non-browser callers ignore browser CORS restrictions.

```java
@Bean
CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration cors = new CorsConfiguration();
    cors.setAllowedOrigins(List.of("https://app.example"));
    cors.setAllowedMethods(List.of("GET", "POST"));
    cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    cors.setAllowCredentials(false);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", cors);
    return source;
}
// In the relevant security chain: http.cors(Customizer.withDefaults());
```

Placeholder origin, configure actual trusted client and methods per route; configure refresh/login separately if cross-origin. With credentials, explicitly allow trusted origins, not wildcard. CORS must be processed before authentication; test preflight. Browser credential storage is chosen by threat model, not because JWT implies localStorage.

## Security headers and other threats

Use TLS, appropriate HSTS on HTTPS, content security policy for browser UI, nosniff and framing restrictions as appropriate. XSS can execute authorized actions and steal JS-readable tokens; sanitize/render safely and restrict script execution. Security headers do not replace output encoding or authorization.

## Interview Answer

CSRF exploits automatically attached credentials; CORS is browser cross-origin policy. I keep CSRF for cookie/session flows and only disable for a deliberately header-only bearer API. I configure explicit origins, use HTTPS and validate permissions on the server.

[CSRF](https://docs.spring.io/spring-security/reference/7.1/servlet/exploits/csrf.html) · [CORS](https://docs.spring.io/spring-security/reference/7.1/servlet/integrations/cors.html) · [Session management](https://docs.spring.io/spring-security/reference/7.1/servlet/authentication/session-management.html)

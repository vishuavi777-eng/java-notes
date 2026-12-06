# Spring Security and JWT Testing

Test authentication (credential validation) separately from authorization (rule). A test identity is useful but does not exercise signature validation.

| Test | What it proves |
|---|---|
| @WithMockUser | Rule with an injected principal/roles |
| MockMvc jwt() | Rule with synthetic JWT authentication/authorities |
| Bearer header + mocked JwtDecoder | Filter path and conversion, not actual cryptography |
| Bearer header + real signed JWT and real decoder | Signature, times, issuer/audience, claim mapping and policy |
| Real endpoint integration | Installed config and HTTP response behavior |

```java
mvc.perform(get("/employees/admin"))
    .andExpect(status().isUnauthorized());

mvc.perform(get("/employees/admin").with(jwt()
        .authorities(new SimpleGrantedAuthority("ROLE_USER"))))
    .andExpect(status().isForbidden());

mvc.perform(get("/employees/admin").with(jwt()
        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
    .andExpect(status().isOk());
```

Use spring-security-test (Boot 4.1 modular security test starter available) and static SecurityMockMvcRequestPostProcessors.jwt. WithMockUser creates a username/password-like authentication, not JwtAuthenticationToken; use jwt() for JWT-specific principal behavior. Keep filters enabled, import relevant SecurityFilterChain and configure decoder.

## Real decoder negative checks

Create ephemeral test keys; sign a test access token with expected issuer/audience/expiry and send actual Authorization header. Assert missing, tampered, expired beyond tolerance, wrong issuer, wrong audience and insufficient permission. Do not use production keys, tokens, or external identity server. The lab includes real encoder/decoder with temporary RSA keys and explicit validators, as well as synthetic identities. This is not the same as testing every OAuth flow.

## Browser and object-level coverage

For cookie-authenticated mutation, test no CSRF token (403), valid csrf() and invalid token. Test CORS preflight with allowed/disallowed origin. JWT bearer-only lab intentionally has no cookie authentication; CSRF behavior needs separate browser-mode config. Test users with same role but different owned record/tenant: access to another user's task must be rejected.

## Interview Answer

I test denial and success with synthetic identities for fast authorization feedback, then real bearer tokens for decoder validation and filter integration. I never equate jwt() with testing cryptography.

[Security MockMvc](https://docs.spring.io/spring-security/reference/7.1/servlet/test/mockmvc/index.html) · [JWT support](https://docs.spring.io/spring-security/reference/7.1/servlet/test/mockmvc/oauth2.html)

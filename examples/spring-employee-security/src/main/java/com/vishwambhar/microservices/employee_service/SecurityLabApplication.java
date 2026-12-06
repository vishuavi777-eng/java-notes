package com.vishwambhar.microservices.employee_service;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.time.Clock;
import java.time.Duration;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class SecurityLabApplication {
    static final String ISSUER = "urn:employee-security-lab";
    static final String AUDIENCE = "employee-api";

    public static void main(String[] args) {
        SpringApplication.run(SecurityLabApplication.class, args);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    UserDetailsService users(PasswordEncoder encoder,
            @Value("${LAB_USER_PASSWORD}") String userPassword,
            @Value("${LAB_ADMIN_PASSWORD}") String adminPassword) {
        if (userPassword.isBlank() || adminPassword.isBlank() || userPassword.equals(adminPassword) ||
                userPassword.getBytes(StandardCharsets.UTF_8).length > 72 ||
                adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Set distinct nonblank lab passwords, each at most 72 UTF-8 bytes.");
        }
        return new InMemoryUserDetailsManager(
                User.withUsername("asha").password(encoder.encode(userPassword)).roles("USER").build(),
                User.withUsername("admin").password(encoder.encode(adminPassword)).roles("ADMIN").build());
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    @Bean
    KeyPair labKeys() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    @Bean
    JwtEncoder jwtEncoder(KeyPair keys) {
        return NimbusJwtEncoder.withKeyPair(
                (RSAPublicKey) keys.getPublic(), (RSAPrivateKey) keys.getPrivate()).build();
    }

    @Bean
    JwtDecoder jwtDecoder(KeyPair keys) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) keys.getPublic())
                .signatureAlgorithm(SignatureAlgorithm.RS256)
                .build();
        JwtClaimValidator<List<String>> audience = new JwtClaimValidator<>("aud",
                value -> value != null && value.contains(AUDIENCE));
        JwtClaimValidator<Instant> expiryRequired = new JwtClaimValidator<>("exp", Objects::nonNull);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(ISSUER), audience, expiryRequired,
                new JwtClaimValidator<String>("sub", v -> v != null && !v.isBlank()),
                new JwtClaimValidator<String>("token_use", "access"::equals)));
        return decoder;
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    @Bean
    RefreshStore refreshStore() {
        return new RefreshStore(Clock.systemUTC(), Duration.ofHours(1));
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, JwtAuthenticationConverter converter)
            throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/refresh", "/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/admin").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/me").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }
}

record LoginRequest(String username, String password) {}
record TokenRequest(String refreshToken) {}
record LoginResponse(String accessToken, String refreshToken, String tokenType, long expiresIn) {}

@RestController
class EmployeeSecurityController {
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder encoder;
    private final RefreshStore refresh;
    private final UserDetailsService users;

    EmployeeSecurityController(AuthenticationManager authenticationManager, JwtEncoder encoder,
                               RefreshStore refresh, UserDetailsService users) {
        this.authenticationManager = authenticationManager;
        this.encoder = encoder;
        this.refresh = refresh;
        this.users = users;
    }

    @PostMapping(path = "/auth/login", consumes = "application/json")
    ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request.username() == null || request.password() == null ||
                request.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new BadCredentialsException("Invalid login");
        Authentication result = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        RefreshStore.Grant grant = refresh.issue(result.getName());
        return tokens(result.getName(), result.getAuthorities(), grant.refreshToken());
    }

    @PostMapping(path = "/auth/refresh", consumes = "application/json")
    ResponseEntity<LoginResponse> refresh(@RequestBody TokenRequest request) {
        RefreshStore.Grant grant = refresh.rotate(request.refreshToken());
        UserDetails user;
        try {
            user = users.loadUserByUsername(grant.subject());
        } catch (UsernameNotFoundException ex) {
            refresh.revoke(grant.refreshToken());
            throw new RefreshStore.Rejected();
        }
        if (!user.isEnabled() || !user.isAccountNonLocked() ||
                !user.isAccountNonExpired() || !user.isCredentialsNonExpired()) {
            refresh.revoke(grant.refreshToken());
            throw new RefreshStore.Rejected();
        }
        return tokens(user.getUsername(), user.getAuthorities(), grant.refreshToken());
    }

    @PostMapping(path = "/auth/logout", consumes = "application/json")
    ResponseEntity<Void> logout(@RequestBody TokenRequest request) {
        try { refresh.revoke(request.refreshToken()); }
        catch (RefreshStore.Rejected ignored) { /* idempotent generic logout */ }
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    private ResponseEntity<LoginResponse> tokens(String subject,
            java.util.Collection<? extends GrantedAuthority> authorities, String refreshToken) {
        List<String> roles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(value -> value.startsWith("ROLE_"))
                .map(value -> value.substring("ROLE_".length()))
                .toList();
        Instant now = Instant.now();
        long lifetimeSeconds = 300;
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(SecurityLabApplication.ISSUER)
                .subject(subject)
                .audience(List.of(SecurityLabApplication.AUDIENCE))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(lifetimeSeconds))
                .id(UUID.randomUUID().toString())
                .claim("roles", roles)
                .claim("token_use", "access")
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.PRAGMA, "no-cache")
                .body(new LoginResponse(token, refreshToken, "Bearer", lifetimeSeconds));
    }

    @ExceptionHandler({AuthenticationException.class, RefreshStore.Rejected.class})
    ProblemDetail loginFailed() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid credentials or refresh grant.");
    }

    @GetMapping("/api/me")
    Map<String, String> me(Authentication authentication) {
        return Map.of("username", authentication.getName());
    }

    @GetMapping("/api/admin")
    Map<String, String> admin() {
        return Map.of("message", "Admin access granted");
    }
}

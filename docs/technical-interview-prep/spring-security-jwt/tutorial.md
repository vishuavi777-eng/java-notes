# Spring Security and JWT — Hands-on Tutorial

This is the earlier access-token-only manual variant. Prefer the checked-in lab for rotation and negative exercises. All HTTP outcomes here are expected, not observed runtime results.

[Canonical security roadmap](../../spring/security/index.md) · [Checked-in Employee security lab with refresh rotation](../../spring/security/employee-security-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Request flow diagram](diagrams.md)

This lab runs an Employee API on your own machine. You log in with a username and password, use the returned JWT to call the API, then compare what happens with a regular user and an admin. The app keeps two users in memory and generates a fresh signing key on startup. The lab uses access tokens, while the [deep notes](deep.md#7-access-tokens-refresh-tokens-and-logout) cover refresh and logout design.

## 1. Set up the project

Create a Maven project with Spring Boot 4.1.0 and Java 17 or newer. Put the code in `src/main/java/com/vishwambhar/microservices/employee_service/SecurityLabApplication.java`.

~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
    </parent>
    <groupId>com.vishwambhar.microservices</groupId>
    <artifactId>employee-security-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security-oauth2-resource-server</artifactId>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
~~~

Set the address in `src/main/resources/application.properties` to keep the lab local.

~~~properties
server.address=127.0.0.1
server.port=8080
~~~

## 2. Configure login, token validation, and access rules

~~~java
package com.vishwambhar.microservices.employee_service;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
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
        if (userPassword.isBlank() || adminPassword.isBlank() || userPassword.equals(adminPassword)) {
            throw new IllegalArgumentException("Set two different nonblank lab passwords.");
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
                JwtValidators.createDefaultWithIssuer(ISSUER), audience, expiryRequired));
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
    SecurityFilterChain security(HttpSecurity http, JwtAuthenticationConverter converter)
            throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/admin").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/me").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }
}

record LoginRequest(String username, String password) {}
record LoginResponse(String accessToken, String tokenType, long expiresIn) {}

@RestController
class EmployeeSecurityController {
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder encoder;

    EmployeeSecurityController(AuthenticationManager authenticationManager, JwtEncoder encoder) {
        this.authenticationManager = authenticationManager;
        this.encoder = encoder;
    }

    @PostMapping(path = "/auth/login", consumes = "application/json")
    ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        Authentication result = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        List<String> roles = result.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(value -> value.startsWith("ROLE_"))
                .map(value -> value.substring("ROLE_".length()))
                .toList();
        Instant now = Instant.now();
        long lifetimeSeconds = 300;
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(SecurityLabApplication.ISSUER)
                .subject(result.getName())
                .audience(List.of(SecurityLabApplication.AUDIENCE))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(lifetimeSeconds))
                .id(UUID.randomUUID().toString())
                .claim("roles", roles)
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.PRAGMA, "no-cache")
                .body(new LoginResponse(token, "Bearer", lifetimeSeconds));
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail loginFailed() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid login.");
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
~~~

The `/auth/login` controller calls `AuthenticationManager` to check the credentials. It signs the JWT only after successful login. For later requests, Spring Security's built-in bearer filter uses the public key to verify the signature and the configured validators to check the claims. The converter turns a token role such as `ADMIN` into the authority `ROLE_ADMIN` so that `hasRole("ADMIN")` can use it. [Username and password authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html) · [Resource Server JWT validation](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)

The lab uses JSON credentials for login and an explicit Bearer header for later requests. It keeps no login session and uses no authentication cookies. That is why the lab disables CSRF checks. If a browser automatically sends an authentication cookie, keep CSRF protection for requests that can change data. Use HTTPS and a proper authorization server for a deployed API. [Spring Security CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html)

## 3. Run and call the API

Set two different temporary passwords in the terminal running Maven. Replace the sample values before you start the app.

~~~bash
export LAB_USER_PASSWORD='your-local-user-password'
export LAB_ADMIN_PASSWORD='your-local-admin-password'
mvn spring-boot:run
~~~

Use `./mvnw spring-boot:run` when a Maven wrapper is available.

For the first call, put your user password in the JSON body.

~~~bash
curl -i http://127.0.0.1:8080/auth/login \
  -H 'Content-Type: application/json' \
  --data '{"username":"asha","password":"YOUR_LAB_USER_PASSWORD"}'
~~~

Copy the returned `accessToken` into a terminal variable and call the protected endpoint.

~~~bash
TOKEN='paste-the-lab-access-token'
curl -i http://127.0.0.1:8080/api/me -H "Authorization: Bearer ${TOKEN}"
~~~

Use the same app to check the following results.

| Call | Expected result |
| --- | --- |
| POST to `/auth/login` with the right credentials | 200, a five-minute access token, and cache-control set to no-store. |
| POST to `/auth/login` with the wrong credentials | 400 and the generic error used by this lab's login endpoint. |
| GET `/api/me` with no token | 401 with a Bearer challenge. |
| GET `/api/me` with Asha's token | 200 with Asha's username. |
| GET `/api/admin` with Asha's token | 403, because she has the USER role. |
| GET `/api/admin` with the admin's token | 200, because the token maps to `ROLE_ADMIN`. |

## 4. Try two changes

1. Restart the app and call `/api/me` with the earlier lab token. The new instance has a new signing key, so it returns 401. Log in again to receive a token that the new instance can verify.
2. Make the role rule for `/api/admin` require `hasAuthority("ROLE_ADMIN")` and compare it with `hasRole("ADMIN")`. Both work with this lab's authority mapping. Use the exact authority name with `hasAuthority`. Restore the original rule when you finish.

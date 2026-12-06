package com.vishwambhar.microservices.employee_service;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@WebMvcTest(EmployeeController.class)
@Import(LabSecurity.class)
class EmployeeSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired JwtEncoder encoder;
    @MockitoBean EmployeeService service;

    @Test void missingToken() throws Exception {
        mvc.perform(get("/employees/admin")).andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"));
    }

    @Test void syntheticUserDenied() throws Exception {
        mvc.perform(get("/employees/admin").with(jwt().authorities(
            new SimpleGrantedAuthority("ROLE_USER")))).andExpect(status().isForbidden());
    }

    @Test void syntheticAdminAllowed() throws Exception {
        mvc.perform(get("/employees/admin").with(jwt().authorities(
            new SimpleGrantedAuthority("ROLE_ADMIN")))).andExpect(status().isOk());
    }

    @Test void signedAdminAllowed() throws Exception {
        bearer(token(LabSecurity.ISSUER, LabSecurity.AUDIENCE, 300, "ADMIN"))
                .andExpect(status().isOk());
    }

    @Test void signedUserDenied() throws Exception {
        bearer(token(LabSecurity.ISSUER, LabSecurity.AUDIENCE, 300, "USER"))
                .andExpect(status().isForbidden());
    }

    @Test void wrongIssuer() throws Exception {
        bearer(token("urn:wrong", LabSecurity.AUDIENCE, 300, "ADMIN"))
                .andExpect(status().isUnauthorized());
    }

    @Test void wrongAudience() throws Exception {
        bearer(token(LabSecurity.ISSUER, "other-api", 300, "ADMIN"))
                .andExpect(status().isUnauthorized());
    }

    @Test void expiredBeyondSkew() throws Exception {
        bearer(token(LabSecurity.ISSUER, LabSecurity.AUDIENCE, -600, "ADMIN"))
                .andExpect(status().isUnauthorized());
    }

    @Test void modifiedSignature() throws Exception {
        String[] parts = token(LabSecurity.ISSUER, LabSecurity.AUDIENCE, 300, "ADMIN").split("\\.");
        parts[2] = (parts[2].startsWith("A") ? "B" : "A") + parts[2].substring(1);
        bearer(String.join(".", parts)).andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.ResultActions bearer(String value) throws Exception {
        return mvc.perform(get("/employees/admin").header("Authorization", "Bearer " + value));
    }

    private String token(String issuer, String audience, long seconds, String role) {
        Instant now = Instant.now();
        Instant issued = seconds < 0 ? now.minusSeconds(1200) : now;
        var claims = JwtClaimsSet.builder().issuer(issuer).audience(List.of(audience))
                .subject("asha").issuedAt(issued).expiresAt(now.plusSeconds(seconds))
                .claim("roles", List.of(role)).claim("token_use", "access").build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
    }
}

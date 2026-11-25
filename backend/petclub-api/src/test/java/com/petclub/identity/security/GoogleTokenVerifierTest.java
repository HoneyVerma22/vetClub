
package com.petclub.identity.security;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoogleTokenVerifierTest {

    private JwtDecoder decoder;
    private GoogleTokenVerifier verifier;

    @BeforeEach
    void setUp() {
        decoder = mock(JwtDecoder.class);
        verifier = new GoogleTokenVerifier(decoder);
    }

    private Jwt createJwt(boolean emailVerified) {
        Instant now = Instant.now();

        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("google-user-123")
                .claim("email", "test@example.com")
                .claim("email_verified", emailVerified)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
    }

    @Test
    void shouldVerifyValidToken() {
        Jwt jwt = createJwt(true);
        when(decoder.decode("valid-token")).thenReturn(jwt);

        Jwt result = verifier.verify("valid-token");

        assertEquals("google-user-123", result.getSubject());
    }

    @Test
    void shouldRejectEmptyToken() {
        assertThrows(
                BadCredentialsException.class,
                () -> verifier.verify(" ")
        );
    }

    @Test
    void shouldRejectInvalidToken() {
        when(decoder.decode("invalid-token"))
                .thenThrow(new JwtException("Invalid signature"));

        assertThrows(
                BadCredentialsException.class,
                () -> verifier.verify("invalid-token")
        );
    }

    @Test
    void shouldReturnVerifiedEmail() {
        Jwt jwt = createJwt(true);

        assertEquals(
                "test@example.com",
                verifier.getEmail(jwt)
        );
    }

    @Test
    void shouldRejectUnverifiedEmail() {
        Jwt jwt = createJwt(false);

        assertThrows(
                BadCredentialsException.class,
                () -> verifier.getEmail(jwt)
        );
    }
}

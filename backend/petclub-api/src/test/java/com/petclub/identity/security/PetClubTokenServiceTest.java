
package com.petclub.identity.security;

import com.petclub.identity.entity.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import java.lang.reflect.Field;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PetClubTokenServiceTest {

    private PetClubTokenService tokenService;
    private JwtDecoder jwtDecoder;

    private User user;

    @BeforeEach
    void setUp() throws Exception {

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(3072);

        KeyPair keyPair = generator.generateKeyPair();

        RSAKey rsaKey = new RSAKey.Builder(
                (RSAPublicKey) keyPair.getPublic()
        )
                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                .keyID("test-key")
                .build();

        JWKSet jwkSet = new JWKSet(rsaKey);

        JWKSource<SecurityContext> jwkSource =
                (selector, context) -> selector.select(jwkSet);

        JwtEncoder encoder = new NimbusJwtEncoder(jwkSource);

        jwtDecoder = NimbusJwtDecoder
                .withPublicKey((RSAPublicKey) keyPair.getPublic())
                .build();

        tokenService = new PetClubTokenService(
                encoder,
                "https://petclub.local",
                Duration.ofMinutes(15)
        );

        user = new User();
        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, UUID.randomUUID());
    }

    @Test
    void shouldIssueValidAccessToken() {

        String token = tokenService.issueAccessToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());

        Jwt decoded = jwtDecoder.decode(token);

        assertEquals(
        "https://petclub.local",
        decoded.getIssuer().toString()
        );
        assertEquals(user.getId().toString(), decoded.getSubject());
        assertNotNull(decoded.getId());
        assertNotNull(decoded.getIssuedAt());
        assertNotNull(decoded.getExpiresAt());
        assertTrue(decoded.getAudience().contains("petclub-api"));
    }

    @Test
    void shouldSetAccessTokenExpiryToFifteenMinutes() {

        String token = tokenService.issueAccessToken(user);

        Jwt decoded = jwtDecoder.decode(token);

        Duration lifetime = Duration.between(
                decoded.getIssuedAt(),
                decoded.getExpiresAt()
        );

        assertEquals(Duration.ofMinutes(15), lifetime);
    }

    @Test
    void shouldGenerateUniqueTokenIds() {

        String firstToken = tokenService.issueAccessToken(user);
        String secondToken = tokenService.issueAccessToken(user);

        Jwt first = jwtDecoder.decode(firstToken);
        Jwt second = jwtDecoder.decode(secondToken);

        assertNotEquals(first.getId(), second.getId());
    }
}

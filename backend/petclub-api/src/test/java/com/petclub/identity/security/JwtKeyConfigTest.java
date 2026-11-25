
package com.petclub.identity.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtKeyConfigTest {

    private static final String ISSUER = "https://petclub.local";
    private static final String AUDIENCE = "petclub-api";

    private JwtDecoder decoder;
    private JwtEncoder encoder;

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

        encoder = new NimbusJwtEncoder(jwkSource);

        decoder = new JwtKeyConfig().petClubJwtDecoder(
                rsaKey,
                ISSUER
        );
    }

    private String createToken(
            String issuer,
            List<String> audience,
            Instant issuedAt,
            Instant expiresAt) {

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("test-user")
                .audience(audience)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .id("test-token-id")
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    @Test
    void shouldAcceptValidToken() {

        Instant now = Instant.now();

        String token = createToken(
                ISSUER,
                List.of(AUDIENCE),
                now,
                now.plusSeconds(900)
        );

        assertDoesNotThrow(() -> decoder.decode(token));
    }

    @Test
    void shouldRejectIncorrectIssuer() {

        Instant now = Instant.now();

        String token = createToken(
                "https://attacker.example",
                List.of(AUDIENCE),
                now,
                now.plusSeconds(900)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    @Test
    void shouldRejectIncorrectAudience() {

        Instant now = Instant.now();

        String token = createToken(
                ISSUER,
                List.of("another-api"),
                now,
                now.plusSeconds(900)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    @Test
    void shouldRejectExpiredToken() {

        Instant now = Instant.now();

        String token = createToken(
                ISSUER,
                List.of(AUDIENCE),
                now.minusSeconds(600),
                now.minusSeconds(120)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }


    @Test
    void shouldRejectTokenSignedWithDifferentRsaKey() throws Exception {

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(3072);

        KeyPair differentKeyPair = generator.generateKeyPair();

        RSAKey differentRsaKey = new RSAKey.Builder(
                (RSAPublicKey) differentKeyPair.getPublic()
        )
                .privateKey((RSAPrivateKey) differentKeyPair.getPrivate())
                .keyID("different-key")
                .build();

        JWKSet differentJwkSet = new JWKSet(differentRsaKey);

        JWKSource<SecurityContext> differentJwkSource =
                (selector, context) -> selector.select(differentJwkSet);

        JwtEncoder differentEncoder =
                new NimbusJwtEncoder(differentJwkSource);

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject("test-user")
                .audience(List.of(AUDIENCE))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .id("different-key-token")
                .build();

        String token = differentEncoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(SignatureAlgorithm.RS256).build(),
                        claims
                )
        ).getTokenValue();

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

}

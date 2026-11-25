
package com.petclub.identity.security;

import java.io.InputStream;
import java.security.Key;
import java.security.KeyStore;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.proc.SecurityContext;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.JWKSource;

@Configuration
public class JwtKeyConfig {

    @Bean
    public RSAKey petClubRsaKey(
            @Value("${app.security.jwt.keystore-location}") Resource jwtKeystore,
            @Value("${app.security.jwt.key-alias}") String keyAlias,
            @Value("${app.security.jwt.keystore-password}") String password
    ) {
        try {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");

            try (InputStream inputStream = jwtKeystore.getInputStream()) {
                keyStore.load(inputStream, password.toCharArray());
            }

            Key key = keyStore.getKey(keyAlias, password.toCharArray());

            if (!(key instanceof RSAPrivateKey privateKey)) {
                throw new IllegalStateException(
                        "Configured alias does not contain an RSA private key"
                );
            }

            var certificate = keyStore.getCertificate(keyAlias);

            if (certificate == null ||
                    !(certificate.getPublicKey() instanceof RSAPublicKey publicKey)) {
                throw new IllegalStateException(
                        "RSA public certificate not found"
                );
            }

            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(keyAlias)
                    .build();

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to load petClub JWT signing key",
                    exception
            );
        }
    }

    @Bean
    public JwtEncoder petClubJwtEncoder(
            RSAKey petClubRsaKey
    ) {
        JWKSet jwkSet = new JWKSet(petClubRsaKey);

        JWKSource<SecurityContext> jwkSource =
                (selector, context) -> selector.select(jwkSet);

        return new NimbusJwtEncoder(jwkSource);
    }

    
    
    @Bean
    public JwtDecoder petClubJwtDecoder(
            RSAKey petClubRsaKey,
            @Value("${app.security.jwt.issuer}") String issuer) {

        try {
            NimbusJwtDecoder decoder = NimbusJwtDecoder
                    .withPublicKey(petClubRsaKey.toRSAPublicKey())
                    .build();

            OAuth2TokenValidator<Jwt> audienceValidator =
                    new JwtClaimValidator<List<String>>(
                            "aud",
                            audiences -> audiences != null
                                    && audiences.contains("petclub-api")
                    );

            OAuth2TokenValidator<Jwt> validators =
                    new DelegatingOAuth2TokenValidator<>(
                            JwtValidators.createDefaultWithIssuer(issuer),
                            audienceValidator
                    );

            decoder.setJwtValidator(validators);

            return decoder;

        } catch (com.nimbusds.jose.JOSEException exception) {
            throw new IllegalStateException(
                    "Unable to configure petClub JWT decoder",
                    exception
            );
        }
    }


}

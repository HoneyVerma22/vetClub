
package com.petclub.identity.security;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import com.petclub.identity.entity.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import java.util.List;

@Service
public class PetClubTokenService {

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final Duration accessTokenTtl;

    public long getAccessTokenTtlSeconds() {
    return accessTokenTtl.toSeconds();
}

    public PetClubTokenService(
            JwtEncoder petClubJwtEncoder,
            @Value("${app.security.jwt.issuer}") String issuer,
            @Value("${app.security.jwt.access-token-ttl}") Duration accessTokenTtl) {

        this.jwtEncoder = petClubJwtEncoder;
        this.issuer = issuer;
        this.accessTokenTtl = accessTokenTtl;

        

        Assert.hasText(issuer, "JWT issuer must not be empty");
        Assert.isTrue(
                !accessTokenTtl.isZero() && !accessTokenTtl.isNegative(),
                "JWT access token lifetime must be positive"
        );
    }

    public String issueAccessToken(User user) {

        Assert.notNull(user, "User must not be null");
        Assert.notNull(user.getId(), "User ID must not be null");

        Instant now = Instant.now();
        Instant expiresAt = now.plus(accessTokenTtl);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .audience(List.of("petclub-api"))
                .issuedAt(now)
                .expiresAt(expiresAt)
                .id(UUID.randomUUID().toString())
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}

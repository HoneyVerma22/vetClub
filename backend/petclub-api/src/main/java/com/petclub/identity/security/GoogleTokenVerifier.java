
package com.petclub.identity.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class GoogleTokenVerifier {

    private final JwtDecoder googleJwtDecoder;

   public GoogleTokenVerifier(
        @Qualifier("googleJwtDecoder") JwtDecoder googleJwtDecoder) {
    this.googleJwtDecoder = googleJwtDecoder;
}

    public Jwt verify(String idToken) {

        if (!StringUtils.hasText(idToken)) {
            throw new BadCredentialsException(
                    "Google ID token must not be empty"
            );
        }

        try {
            Jwt jwt = googleJwtDecoder.decode(idToken);

            if (!StringUtils.hasText(jwt.getSubject())) {
                throw new BadCredentialsException(
                        "Google ID token does not contain a subject"
                );
            }

            return jwt;

        } catch (JwtException exception) {
            throw new BadCredentialsException(
                    "Invalid Google ID token",
                    exception
            );
        }
    }

    public boolean isEmailVerified(Jwt jwt) {
        Boolean emailVerified = jwt.getClaim("email_verified");

        return Boolean.TRUE.equals(emailVerified);
    }

    public String getEmail(Jwt jwt) {
        String email = jwt.getClaimAsString("email");

        if (!StringUtils.hasText(email)) {
            throw new BadCredentialsException(
                    "Google account does not contain an email address"
            );
        }

        if (!isEmailVerified(jwt)) {
            throw new BadCredentialsException(
                    "Google email address is not verified"
            );
        }

        return email;
    }


}

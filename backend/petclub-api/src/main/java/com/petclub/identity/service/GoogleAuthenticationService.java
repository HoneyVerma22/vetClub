
package com.petclub.identity.service;

import com.petclub.identity.entity.User;
import com.petclub.identity.security.GoogleTokenVerifier;
import com.petclub.identity.security.PetClubTokenService;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoogleAuthenticationService {

    private final GoogleTokenVerifier googleTokenVerifier;
    private final GoogleAccountService googleAccountService;
    private final PetClubTokenService petClubTokenService;

    public GoogleAuthenticationService(
            GoogleTokenVerifier googleTokenVerifier,
            GoogleAccountService googleAccountService,
            PetClubTokenService petClubTokenService) {

        this.googleTokenVerifier = googleTokenVerifier;
        this.googleAccountService = googleAccountService;
        this.petClubTokenService = petClubTokenService;
    }

    @Transactional
    public String authenticate(String googleIdToken) {

        // 1. Verify the Google ID token.
        Jwt verifiedGoogleToken =
                googleTokenVerifier.verify(googleIdToken);

        // 2. Find an existing user or create a new one.
        User user = googleAccountService
                .findOrCreateGoogleUser(verifiedGoogleToken);

        // 3. Prevent inactive accounts from authenticating.
        if (!user.isActive()) {
            throw new DisabledException(
                    "This account has been deactivated."
            );
        }

        // 4. Issue a petClub access token.
        return petClubTokenService.issueAccessToken(user);
    }
}

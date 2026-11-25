
package com.petclub.identity.service;

import com.petclub.common.exception.EmailAlreadyRegisteredException;
import com.petclub.identity.entity.AuthIdentity;
import com.petclub.identity.entity.User;
import com.petclub.identity.repository.AuthIdentityRepository;
import com.petclub.identity.repository.UserRepository;
import com.petclub.identity.security.GoogleTokenVerifier;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Service
public class GoogleAccountService {

    private static final String GOOGLE_PROVIDER = "GOOGLE";

    private final UserRepository userRepository;
    private final AuthIdentityRepository authIdentityRepository;
    private final GoogleTokenVerifier googleTokenVerifier;

    public GoogleAccountService(
            UserRepository userRepository,
            AuthIdentityRepository authIdentityRepository,
            GoogleTokenVerifier googleTokenVerifier) {

        this.userRepository = userRepository;
        this.authIdentityRepository = authIdentityRepository;
        this.googleTokenVerifier = googleTokenVerifier;
    }

    @Transactional
    public User findOrCreateGoogleUser(Jwt jwt) {

        String googleSubject = jwt.getSubject();
        String email = googleTokenVerifier.getEmail(jwt)
                .trim()
                .toLowerCase(Locale.ROOT);

        // 1. Check whether this Google identity already exists.
        return authIdentityRepository
                .findByProviderAndProviderSubject(
                        GOOGLE_PROVIDER,
                        googleSubject
                )
                .map(AuthIdentity::getUser)
                .orElseGet(() -> createGoogleUser(jwt, googleSubject, email));
    }

    private User createGoogleUser(
            Jwt jwt,
            String googleSubject,
            String email) {

        // 2. Never silently merge accounts based on email.
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyRegisteredException(
                    "An account with this email already exists. "
                    + "Use the existing account's sign-in method."
            );
        }

        // 3. Create the petClub user.
        User user = new User();

        String firstName = jwt.getClaimAsString("given_name");
        String lastName = jwt.getClaimAsString("family_name");

        // Google may not supply separate name claims.
        if (!StringUtils.hasText(firstName)) {
            String fullName = jwt.getClaimAsString("name");

            if (!StringUtils.hasText(fullName)) {
                throw new IllegalArgumentException(
                        "Google account does not contain a name. "
                        + "Profile completion is required."
                );
            }

            String[] parts = fullName.trim().split("\\s+", 2);
            firstName = parts[0];

            if (!StringUtils.hasText(lastName) && parts.length > 1) {
                lastName = parts[1];
            }
        }

        user.setFirstName(firstName.trim());
        user.setLastName(
                lastName == null ? "" : lastName.trim()
        );
        user.setEmail(email);
        user.setActive(true);

        user = userRepository.save(user);

        // 4. Link the Google identity to the petClub user.
        AuthIdentity identity = new AuthIdentity();

        identity.setUser(user);
        identity.setProvider(GOOGLE_PROVIDER);
        identity.setProviderSubject(googleSubject);
        identity.setProviderEmail(email);
        identity.setProviderEmailVerified(true);

        authIdentityRepository.save(identity);

        return user;
    }
}

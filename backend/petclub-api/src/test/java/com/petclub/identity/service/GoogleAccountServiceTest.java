
package com.petclub.identity.service;

import com.petclub.common.exception.EmailAlreadyRegisteredException;
import com.petclub.identity.entity.AuthIdentity;
import com.petclub.identity.entity.User;
import com.petclub.identity.repository.AuthIdentityRepository;
import com.petclub.identity.repository.UserRepository;
import com.petclub.identity.security.GoogleTokenVerifier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GoogleAccountServiceTest {

    private UserRepository userRepository;
    private AuthIdentityRepository authIdentityRepository;
    private GoogleTokenVerifier googleTokenVerifier;

    private GoogleAccountService googleAccountService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        authIdentityRepository = mock(AuthIdentityRepository.class);
        googleTokenVerifier = mock(GoogleTokenVerifier.class);

        googleAccountService = new GoogleAccountService(
                userRepository,
                authIdentityRepository,
                googleTokenVerifier
        );
    }

    private Jwt createJwt() {
        Instant now = Instant.now();

        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("google-user-123")
                .claim("email", "test@example.com")
                .claim("given_name", "Test")
                .claim("family_name", "User")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
    }

    @Test
    void shouldCreateNewGoogleUser() {
        Jwt jwt = createJwt();

        when(googleTokenVerifier.getEmail(jwt))
                .thenReturn("test@example.com");

        when(authIdentityRepository.findByProviderAndProviderSubject(
                "GOOGLE", "google-user-123"))
                .thenReturn(Optional.empty());

        when(userRepository.existsByEmailIgnoreCase("test@example.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(authIdentityRepository.save(any(AuthIdentity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = googleAccountService.findOrCreateGoogleUser(jwt);

        assertEquals("test@example.com", result.getEmail());
        assertEquals("Test", result.getFirstName());
        assertEquals("User", result.getLastName());

        verify(userRepository).save(any(User.class));
        verify(authIdentityRepository).save(any(AuthIdentity.class));
    }

    @Test
    void shouldReturnExistingUserForReturningGoogleLogin() {
        Jwt jwt = createJwt();

        User existingUser = new User();
        existingUser.setEmail("test@example.com");

        AuthIdentity existingIdentity = new AuthIdentity();
        existingIdentity.setUser(existingUser);

        when(googleTokenVerifier.getEmail(jwt))
                .thenReturn("test@example.com");

        when(authIdentityRepository.findByProviderAndProviderSubject(
                "GOOGLE", "google-user-123"))
                .thenReturn(Optional.of(existingIdentity));

        User result = googleAccountService.findOrCreateGoogleUser(jwt);

        assertSame(existingUser, result);

        verify(userRepository, never()).save(any(User.class));
        verify(authIdentityRepository, never()).save(any(AuthIdentity.class));
    }

    @Test
    void shouldRejectEmailAlreadyRegistered() {
        Jwt jwt = createJwt();

        when(googleTokenVerifier.getEmail(jwt))
                .thenReturn("test@example.com");

        when(authIdentityRepository.findByProviderAndProviderSubject(
                "GOOGLE", "google-user-123"))
                .thenReturn(Optional.empty());

        when(userRepository.existsByEmailIgnoreCase("test@example.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyRegisteredException.class,
                () -> googleAccountService.findOrCreateGoogleUser(jwt)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(authIdentityRepository, never()).save(any(AuthIdentity.class));
    }
}

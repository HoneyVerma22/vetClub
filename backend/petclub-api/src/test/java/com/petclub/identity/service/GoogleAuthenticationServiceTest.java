
package com.petclub.identity.service;

import com.petclub.identity.entity.User;
import com.petclub.identity.security.GoogleTokenVerifier;
import com.petclub.identity.security.PetClubTokenService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoogleAuthenticationServiceTest {

    private GoogleTokenVerifier googleTokenVerifier;
    private GoogleAccountService googleAccountService;
    private PetClubTokenService petClubTokenService;

    private GoogleAuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        googleTokenVerifier = mock(GoogleTokenVerifier.class);
        googleAccountService = mock(GoogleAccountService.class);
        petClubTokenService = mock(PetClubTokenService.class);

        authenticationService = new GoogleAuthenticationService(
                googleTokenVerifier,
                googleAccountService,
                petClubTokenService
        );
    }

    @Test
    void shouldAuthenticateActiveUser() {

        String googleIdToken = "valid-google-token";
        String petClubToken = "petclub-access-token";

        Jwt googleJwt = mock(Jwt.class);

        User user = mock(User.class);
        when(user.isActive()).thenReturn(true);

        when(googleTokenVerifier.verify(googleIdToken))
                .thenReturn(googleJwt);

        when(googleAccountService.findOrCreateGoogleUser(googleJwt))
                .thenReturn(user);

        when(petClubTokenService.issueAccessToken(user))
                .thenReturn(petClubToken);

        String result = authenticationService.authenticate(googleIdToken);

        assertEquals(petClubToken, result);

        verify(googleTokenVerifier).verify(googleIdToken);
        verify(googleAccountService).findOrCreateGoogleUser(googleJwt);
        verify(petClubTokenService).issueAccessToken(user);
    }

    @Test
    void shouldRejectInactiveUser() {

        String googleIdToken = "valid-google-token";

        Jwt googleJwt = mock(Jwt.class);

        User user = mock(User.class);
        when(user.isActive()).thenReturn(false);

        when(googleTokenVerifier.verify(googleIdToken))
                .thenReturn(googleJwt);

        when(googleAccountService.findOrCreateGoogleUser(googleJwt))
                .thenReturn(user);

        assertThrows(
                DisabledException.class,
                () -> authenticationService.authenticate(googleIdToken)
        );

        verify(petClubTokenService, never()).issueAccessToken(any());
    }

    @Test
    void shouldNotCreateTokenWhenGoogleVerificationFails() {

        String googleIdToken = "invalid-google-token";

        when(googleTokenVerifier.verify(googleIdToken))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException(
                        "Invalid Google ID token"
                ));

        assertThrows(
                org.springframework.security.authentication.BadCredentialsException.class,
                () -> authenticationService.authenticate(googleIdToken)
        );

        verifyNoInteractions(googleAccountService);
        verifyNoInteractions(petClubTokenService);
    }
}

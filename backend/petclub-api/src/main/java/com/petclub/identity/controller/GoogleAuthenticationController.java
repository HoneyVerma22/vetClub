
package com.petclub.identity.controller;

import com.petclub.identity.dto.GoogleAuthenticationRequest;
import com.petclub.identity.dto.GoogleAuthenticationResponse;
import com.petclub.identity.security.PetClubTokenService;
import com.petclub.identity.service.GoogleAuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class GoogleAuthenticationController {

    private final GoogleAuthenticationService authenticationService;
    private final PetClubTokenService tokenService;

    public GoogleAuthenticationController(
            GoogleAuthenticationService authenticationService,
            PetClubTokenService tokenService) {
        this.authenticationService = authenticationService;
        this.tokenService = tokenService;
    }

    @PostMapping("/google")
    public ResponseEntity<GoogleAuthenticationResponse> authenticateWithGoogle(
            @Valid @RequestBody GoogleAuthenticationRequest request) {

        String accessToken =
                authenticationService.authenticate(request.credential());

        GoogleAuthenticationResponse response =
                GoogleAuthenticationResponse.bearer(
                        accessToken,
                        tokenService.getAccessTokenTtlSeconds()
                );

        return ResponseEntity.ok(response);
    }
}

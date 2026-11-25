
package com.petclub.identity.dto;

import jakarta.validation.constraints.NotBlank;

public record GoogleAuthenticationRequest(
        @NotBlank(message = "Google ID token is required")
        String credential
) {}


package com.petclub.identity.dto;

public record GoogleAuthenticationResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {

    public static GoogleAuthenticationResponse bearer(
            String accessToken,
            long expiresIn
    ) {
        return new GoogleAuthenticationResponse(
                accessToken,
                "Bearer",
                expiresIn
        );
    }
}

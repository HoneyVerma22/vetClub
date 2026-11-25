package com.petclub.identity.dto;

import java.util.UUID;

public record CurrentUserResponse(
        UUID id,
        String firstName,
        String lastName,
        String email
) {}
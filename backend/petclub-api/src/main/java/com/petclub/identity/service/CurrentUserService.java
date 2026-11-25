
package com.petclub.identity.service;

import com.petclub.common.exception.ResourceNotFoundException;
import com.petclub.identity.dto.CurrentUserResponse;
import com.petclub.identity.entity.User;
import com.petclub.identity.repository.UserRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User account not found."
                ));

        if (!user.isActive()) {
            throw new DisabledException(
                    "This account has been deactivated."
            );
        }

        return new CurrentUserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
    }
}

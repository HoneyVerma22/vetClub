
package com.petclub.identity.service;

import com.petclub.common.exception.ResourceNotFoundException;
import com.petclub.identity.dto.CurrentUserResponse;
import com.petclub.identity.entity.User;
import com.petclub.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.DisabledException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CurrentUserService currentUserService;

    private UUID userId;
    private User activeUser;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        activeUser = new User();
        activeUser.setFirstName("Alex");
        activeUser.setLastName("Morgan");
        activeUser.setEmail("alex@example.com");
        activeUser.setActive(true);
    }

    @Test
    void shouldReturnCurrentUserProfileWhenUserExistsAndIsActive() {
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        CurrentUserResponse response =
                currentUserService.getCurrentUser(userId);

        assertNotNull(response);
        assertEquals(activeUser.getFirstName(), response.firstName());
        assertEquals(activeUser.getLastName(), response.lastName());
        assertEquals(activeUser.getEmail(), response.email());

        verify(userRepository).findById(userId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenUserDoesNotExist() {
        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> currentUserService.getCurrentUser(userId)
        );

        verify(userRepository).findById(userId);
    }

    @Test
    void shouldThrowDisabledExceptionWhenUserIsInactive() {
        activeUser.setActive(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(activeUser));

        assertThrows(
                DisabledException.class,
                () -> currentUserService.getCurrentUser(userId)
        );

        verify(userRepository).findById(userId);
    }
}

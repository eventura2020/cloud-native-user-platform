package com.eventura.userservice.service;

import com.eventura.userservice.dto.UserResponseDTO;
import com.eventura.userservice.model.User;
import com.eventura.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void findByIdShouldReturnUserResponseDTO() {
        User user = new User(
                "JUnit Test User",
                "junit.test@example.com"
        );

        when(userRepository.findById(100L))
                .thenReturn(Optional.of(user));

        UserResponseDTO result = userService.findById(100L);

        assertNotNull(result);
        assertEquals("JUnit Test User", result.getName());
        assertEquals("junit.test@example.com", result.getEmail());

        verify(userRepository).findById(100L);
    }
}

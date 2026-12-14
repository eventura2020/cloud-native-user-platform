package com.eventura.userservice.service;

import com.eventura.userservice.model.User;
import com.eventura.userservice.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminService adminService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldNotDemoteLastAdministrator() {

        // Arrange: create a target administrator
        User targetAdmin = new User(
                "Target Administrator",
                "target.admin@example.com"
        );

        ReflectionTestUtils.setField(
                targetAdmin,
                "role",
                "ROLE_ADMIN"
        );

        // Simulate another authenticated administrator
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "another.admin@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        when(userRepository.findById(100L))
                .thenReturn(Optional.of(targetAdmin));

        when(userRepository.countByRole("ROLE_ADMIN"))
                .thenReturn(1L);

        // Act & Assert: the last administrator cannot be demoted
        assertThrows(
                IllegalStateException.class,
                () -> adminService.changeUserRole(100L, "ROLE_USER")
        );

        verify(userRepository, never())
                .updateRoleById(100L, "ROLE_USER");
    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {

        // Arrange: simulate an authenticated administrator
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert: user not found
        assertThrows(
                UserNotFoundException.class,
                () -> adminService.changeUserRole(999L, "ROLE_ADMIN")
        );

        verify(userRepository, never())
                .updateRoleById(999L, "ROLE_ADMIN");
    }

    @Test
    void shouldPromoteUserToAdministrator() {

        // Arrange: create a regular user
        User targetUser = new User(
                "Regular User",
                "regular.user@example.com"
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        when(userRepository.findById(200L))
                .thenReturn(Optional.of(targetUser));

        when(userRepository.updateRoleById(200L, "ROLE_ADMIN"))
                .thenReturn(1);

        // Act
        adminService.changeUserRole(200L, "ROLE_ADMIN");

        // Assert
        verify(userRepository)
                .updateRoleById(200L, "ROLE_ADMIN");
    }
    @Test
    void shouldPreventAdministratorFromDemotingThemselves() {

        // Arrange: create the authenticated administrator
        User adminUser = new User(
                "Administrator",
                "admin@example.com"
        );

        ReflectionTestUtils.setField(
                adminUser,
                "role",
                "ROLE_ADMIN"
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        when(userRepository.findById(100L))
                .thenReturn(Optional.of(adminUser));

        // Act & Assert: administrator cannot demote themselves
        assertThrows(
                IllegalArgumentException.class,
                () -> adminService.changeUserRole(100L, "ROLE_USER")
        );

        verify(userRepository, never())
                .updateRoleById(100L, "ROLE_USER");

    }
    @Test
    void shouldRejectInvalidRole() {

        // Arrange: authenticate as administrator
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        // Act & Assert: invalid role must be rejected
        assertThrows(
                IllegalArgumentException.class,
                () -> adminService.changeUserRole(200L, "ROLE_SUPER_ADMIN")
        );

        verify(userRepository, never())
                .findById(200L);

        verify(userRepository, never())
                .updateRoleById(200L, "ROLE_SUPER_ADMIN");

    }

    @Test
    void shouldNotUpdateRoleWhenUserAlreadyHasRequestedRole() {

        // Arrange: create a user who is already an administrator
        User targetUser = new User(
                "Existing Administrator",
                "existing.admin@example.com"
        );

        ReflectionTestUtils.setField(
                targetUser,
                "role",
                "ROLE_ADMIN"
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        when(userRepository.findById(200L))
                .thenReturn(Optional.of(targetUser));

        // Act: request the role the user already has
        adminService.changeUserRole(200L, "ROLE_ADMIN");

        // Assert: no database update should occur
        verify(userRepository, never())
                .updateRoleById(200L, "ROLE_ADMIN");
    }
    @Test
    void shouldThrowExceptionWhenRoleUpdateFails() {

        // Arrange: create a regular user
        User targetUser = new User(
                "Regular User",
                "regular.user@example.com"
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        when(userRepository.findById(300L))
                .thenReturn(Optional.of(targetUser));

        when(userRepository.updateRoleById(300L, "ROLE_ADMIN"))
                .thenReturn(0);

        // Act & Assert: update failure must throw an exception
        assertThrows(
                IllegalStateException.class,
                () -> adminService.changeUserRole(300L, "ROLE_ADMIN")
        );

        verify(userRepository)
                .updateRoleById(300L, "ROLE_ADMIN");
    }
        @Test
    void shouldRejectUnauthenticatedUser() {

        // Arrange: ensure no user is authenticated
        SecurityContextHolder.clearContext();

        // Act & Assert: unauthenticated request must be rejected
        assertThrows(
                SecurityException.class,
                () -> adminService.changeUserRole(400L, "ROLE_ADMIN")
        );

        verify(userRepository, never())
                .findById(400L);

        verify(userRepository, never())
                .updateRoleById(400L, "ROLE_ADMIN");
    }
}

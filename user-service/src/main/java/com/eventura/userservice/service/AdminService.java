package com.eventura.userservice.service;

import com.eventura.userservice.model.User;
import com.eventura.userservice.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void changeUserRole(Long userId, String newRole) {

        // 1. Validate the requested role
        if (!"ROLE_USER".equals(newRole)
                && !"ROLE_ADMIN".equals(newRole)) {
            throw new IllegalArgumentException(
                    "Invalid role. Allowed roles: ROLE_USER or ROLE_ADMIN."
            );
        }

        // 2. Identify the authenticated administrator
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new SecurityException(
                    "Authentication is required."
            );
        }

        String authenticatedEmail = authentication.getName();
        // 3. Find the target user
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found with ID: " + userId
                ));

        // 4. Prevent an administrator from demoting themselves
        if (targetUser.getEmail().equalsIgnoreCase(authenticatedEmail)
                && "ROLE_USER".equals(newRole)) {
            throw new IllegalArgumentException(
                    "Administrators cannot demote themselves."
            );
        }

        // 5. Avoid unnecessary updates
        if (targetUser.getRole().equals(newRole)) {
            return;
        }

        // 6. Protect the last administrator
        if ("ROLE_ADMIN".equals(targetUser.getRole())
                && "ROLE_USER".equals(newRole)
                && userRepository.countByRole("ROLE_ADMIN") <= 1) {
            throw new IllegalStateException(
                    "The last administrator cannot be demoted."
            );
        }

        // 7. Update the role
        int updated = userRepository.updateRoleById(userId, newRole);

        if (updated != 1) {
            throw new IllegalStateException(
                    "Could not update user role."
            );
        }
    }
}
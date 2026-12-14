package com.eventura.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangeRoleRequestDTO {

    @NotBlank(message = "Role is required.")
    @Pattern(
        regexp = "ROLE_USER|ROLE_ADMIN",
        message = "Role must be ROLE_USER or ROLE_ADMIN."
    )
    private String role;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
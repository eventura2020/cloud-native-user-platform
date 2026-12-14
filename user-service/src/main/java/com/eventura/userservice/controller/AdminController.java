package com.eventura.userservice.controller;

import com.eventura.userservice.dto.ChangeRoleRequestDTO;
import com.eventura.userservice.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/test")
    public String adminTest() {
        return "Acesso administrativo autorizado.";
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<String> changeUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody ChangeRoleRequestDTO request) {

        adminService.changeUserRole(userId, request.getRole());

        return ResponseEntity.ok(
                "User role updated successfully."
        );
    }
}
package com.practo.appointmentsystem.controller;

import com.practo.appointmentsystem.dto.AdminDto.*;
import com.practo.appointmentsystem.dto.ApiResponse;
import com.practo.appointmentsystem.entity.Role;
import com.practo.appointmentsystem.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    /**
     * GET /api/admin/dashboard
     * Analytics dashboard with key metrics.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboardStats()));
    }

    /**
     * GET /api/admin/users?role=PATIENT&page=0&size=20
     * List users filtered by role.
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserListItem>>> getUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUsers(role, page, size)));
    }

    /**
     * PUT /api/admin/users/{id}/toggle?enabled=false
     * Enable or disable a user account.
     */
    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleUser(
            @PathVariable Long id, @RequestParam boolean enabled) {
        adminService.toggleUserStatus(id, enabled);
        return ResponseEntity.ok(ApiResponse.success("User status updated", null));
    }

    /**
     * PUT /api/admin/doctors/{id}/verify
     * Verify a doctor's profile.
     */
    @PutMapping("/doctors/{id}/verify")
    public ResponseEntity<ApiResponse<Void>> verifyDoctor(@PathVariable Long id) {
        adminService.verifyDoctor(id);
        return ResponseEntity.ok(ApiResponse.success("Doctor verified", null));
    }
}

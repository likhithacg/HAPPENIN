
package com.happenin.backend.controller;

import com.happenin.backend.admindto.AdminUserResponse;
import com.happenin.backend.service.AdminService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/{adminId}/users")
    public ResponseEntity<?> getAllUsers(
            @PathVariable Long adminId) {

        try {
            List<AdminUserResponse> users =
                    adminService.getAllUsers(adminId);

            return ResponseEntity.ok(users);

        } catch (RuntimeException exception) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", exception.getMessage()));
        }
    }

    @GetMapping("/{adminId}/stats")
    public ResponseEntity<?> getAdminStats(
            @PathVariable Long adminId) {

        try {
            long totalUsers =
                    adminService.getTotalUsers(adminId);

            return ResponseEntity.ok(
                    Map.of("totalUsers", totalUsers)
            );

        } catch (RuntimeException exception) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", exception.getMessage()));
        }
    }
}

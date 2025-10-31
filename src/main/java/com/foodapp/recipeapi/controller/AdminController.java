package com.foodapp.recipeapi.controller;

import com.foodapp.recipeapi.dto.ErrorResponse;
import com.foodapp.recipeapi.model.User;
import com.foodapp.recipeapi.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    private final AdminService adminService;

    /**
     * Get all users (ADMIN ONLY)
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(users);
    }

    /**
     * Get user by ID
     */
    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        try {
            User user = adminService.getUserById(id);
            user.setPassword(null);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "User not found"));
        }
    }

    /**
     * Ban user (ADMIN ONLY)
     */
    @PutMapping("/users/{id}/ban")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> banUser(@PathVariable String id, @RequestBody Map<String, String> body) {
        try {
            String reason = body.getOrDefault("reason", "No reason provided");
            Map<String, String> response = adminService.banUser(id, reason);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Ban failed"));
        }
    }

    /**
     * Unban a user
     */
    @PutMapping("/users/{id}/unban")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> unbanUser(@PathVariable String id) {
        try {
            Map<String, String> response = adminService.unbanUser(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Unban failed"));
        }
    }

    /**
     * Suspend a user
     */
    @PutMapping("/users/{id}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> suspendUser(@PathVariable String id,
                                         @RequestBody Map<String, Object> body) {
        try {
            String reason = (String) body.getOrDefault("reason", "No reason provided");
            int days = (int) body.getOrDefault("days", 7);

            Map<String, String> response = adminService.suspendUser(id, reason, days);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Suspend failed"));
        }
    }

    /**
     * Soft delete a user
     */
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        try {
            Map<String, String> response = adminService.deleteUser(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Delete failed"));
        }
    }

    /**
     * Restore a soft-deleted user
     */
    @PutMapping("/users/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> restoreUser(@PathVariable String id) {
        try {
            Map<String, String> response = adminService.restoreUser(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Restore failed"));
        }
    }

    /**
     * Permanently delete a user (hard delete)
     * WARNING: This action is irreversible!
     */
    @DeleteMapping("/users/{id}/permanent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> permanentlyDeleteUser(@PathVariable String id) {
        try {
            Map<String, String> response = adminService.permanentlyDeleteUser(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Permanent delete failed"));
        }
    }

    /**
     * Get all deleted users
     */
    @GetMapping("/users/deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAllDeletedUsers() {
        List<User> users = adminService.getAllDeletedUsers();
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(users);
    }

    /**
     * Get user statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = adminService.getUserStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * Search users
     */
    @GetMapping("/users/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> searchUsers(@RequestParam String query) {
        List<User> users = adminService.searchUsers(query);
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(users);
    }

    /**
     * Get users by status
     */
    @GetMapping("/users/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getUsersByStatus(@PathVariable String status) {
        List<User> users = adminService.getUsersByStatus(status);
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(users);
    }
}
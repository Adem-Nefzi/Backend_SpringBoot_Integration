package com.foodapp.recipeapi.service;

import com.foodapp.recipeapi.model.User;
import com.foodapp.recipeapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;

    /**
     * Get all active (non-deleted) users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get user by ID
     */
    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Ban a user
     */
    public Map<String, String> banUser(String userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if already banned
        if ("BANNED".equals(user.getStatus())) {
            throw new RuntimeException("User is already banned");
        }

        // Update user status
        user.setStatus("BANNED");
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User banned successfully");
        response.put("userId", userId);
        response.put("reason", reason);
        return response;
    }

    /**
     * Unban a user
     */
    public Map<String, String> unbanUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if already active
        if ("ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("User is not banned");
        }

        // Update user status
        user.setStatus("ACTIVE");
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User unbanned successfully");
        response.put("userId", userId);
        return response;
    }

    /**
     * Suspend a user temporarily
     */
    public Map<String, String> suspendUser(String userId, String reason, int days) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update user status
        user.setStatus("SUSPENDED");
        // Note: You'll need to add suspendedUntil field to User model
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User suspended for " + days + " days");
        response.put("userId", userId);
        response.put("reason", reason);
        return response;
    }

    /**
     * Soft delete a user
     */
    public Map<String, String> deleteUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if trying to delete an admin
        if ("ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Cannot delete admin users");
        }

        // Soft delete: set deletedAt timestamp
        user.setDeletedAt(LocalDateTime.now());
        user.setStatus("DELETED");
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User deleted successfully");
        response.put("userId", userId);
        response.put("deletedAt", user.getDeletedAt().toString());
        return response;
    }

    /**
     * Restore a soft-deleted user
     */
    public Map<String, String> restoreUser(String userId) {
        User user = userRepository.findByIdIncludingDeleted(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getDeletedAt() == null) {
            throw new RuntimeException("User is not deleted");
        }

        // Restore user
        user.setDeletedAt(null);
        user.setStatus("ACTIVE");
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User restored successfully");
        response.put("userId", userId);
        return response;
    }

    /**
     * Permanently delete a user (hard delete)
     * Use with caution - this is irreversible
     */
    public Map<String, String> permanentlyDeleteUser(String userId) {
        User user = userRepository.findByIdIncludingDeleted(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if trying to delete an admin
        if ("ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Cannot permanently delete admin users");
        }

        // Hard delete from database
        userRepository.delete(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User permanently deleted");
        response.put("userId", userId);
        return response;
    }

    /**
     * Get user statistics
     */
    public Map<String, Object> getUserStatistics() {
        List<User> allUsers = userRepository.findAll();
        List<User> deletedUsers = userRepository.findAllDeleted();

        long totalUsers = allUsers.size();
        long activeUsers = allUsers.stream().filter(u -> "ACTIVE".equals(u.getStatus())).count();
        long bannedUsers = allUsers.stream().filter(u -> "BANNED".equals(u.getStatus())).count();
        long suspendedUsers = allUsers.stream().filter(u -> "SUSPENDED".equals(u.getStatus())).count();
        long adminUsers = allUsers.stream().filter(u -> "ADMIN".equals(u.getRole())).count();
        long softDeletedUsers = deletedUsers.size();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", activeUsers);
        stats.put("bannedUsers", bannedUsers);
        stats.put("suspendedUsers", suspendedUsers);
        stats.put("adminUsers", adminUsers);
        stats.put("regularUsers", totalUsers - adminUsers);
        stats.put("deletedUsers", softDeletedUsers);

        return stats;
    }

    /**
     * Search users by username or email
     */
    public List<User> searchUsers(String query) {
        return userRepository.findByUsernameContainingOrEmailContaining(query, query);
    }

    /**
     * Get users by status
     */
    public List<User> getUsersByStatus(String status) {
        return userRepository.findByStatus(status);
    }

    /**
     * Get all deleted users (for recovery purposes)
     */
    public List<User> getAllDeletedUsers() {
        return userRepository.findAllDeleted();
    }
}
package com.foodapp.recipeapi.service;

import com.foodapp.recipeapi.dto.ChangePasswordRequest;
import com.foodapp.recipeapi.dto.UpdateProfileRequest;
import com.foodapp.recipeapi.dto.UserProfileResponse;
import com.foodapp.recipeapi.model.User;
import com.foodapp.recipeapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Get user profile by ID
     */
    public UserProfileResponse getUserProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getProfilePicture(),
                user.getCreatedAt(),
                user.getLastLogin()
        );
    }

    /**
     * Update user profile
     */
    public UserProfileResponse updateProfile(String userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if username is already taken by another user
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new RuntimeException("Username already taken");
            }
            user.setUsername(request.getUsername());
        }

        // Check if email is already taken by another user
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already taken");
            }
            user.setEmail(request.getEmail());
        }

        // Update profile picture
        if (request.getProfilePicture() != null) {
            user.setProfilePicture(request.getProfilePicture());
        }

        User updatedUser = userRepository.save(user);

        return new UserProfileResponse(
                updatedUser.getId(),
                updatedUser.getUsername(),
                updatedUser.getEmail(),
                updatedUser.getRole(),
                updatedUser.getStatus(),
                updatedUser.getProfilePicture(),
                updatedUser.getCreatedAt(),
                updatedUser.getLastLogin()
        );
    }

    /**
     * Change user password
     */
    public Map<String, String> changePassword(String userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Check if new password is different
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new RuntimeException("New password must be different from current password");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password changed successfully");
        return response;
    }

    /**
     * Soft delete user account
     */
    public Map<String, String> deleteAccount(String userId, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify password before deletion
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Password is incorrect");
        }

        // Prevent admins from deleting their own account via this endpoint
        if ("ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Admin accounts cannot be deleted through this method. Contact support.");
        }

        // Soft delete: set deletedAt timestamp
        user.setDeletedAt(LocalDateTime.now());
        user.setStatus("DELETED"); // Optional: update status as well
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Account deleted successfully");
        response.put("deletedAt", user.getDeletedAt().toString());
        return response;
    }
}
package com.foodapp.recipeapi.controller;

import com.foodapp.recipeapi.dto.ChangePasswordRequest;
import com.foodapp.recipeapi.dto.ErrorResponse;
import com.foodapp.recipeapi.dto.UpdateProfileRequest;
import com.foodapp.recipeapi.dto.UserProfileResponse;
import com.foodapp.recipeapi.model.User;
import com.foodapp.recipeapi.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class UserProfileController {

    private final UserProfileService userProfileService;

    /**
     * Get current user's profile
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserProfile(Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            UserProfileResponse profile = userProfileService.getUserProfile(user.getId());
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Failed to get profile"));
        }
    }

    /**
     * Get user profile by ID (anyone can view)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserProfile(@PathVariable String id) {
        try {
            UserProfileResponse profile = userProfileService.getUserProfile(id);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "User not found"));
        }
    }

    /**
     * Update current user's profile
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            UserProfileResponse updatedProfile = userProfileService.updateProfile(user.getId(), request);
            return ResponseEntity.ok(updatedProfile);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Update failed"));
        }
    }

    /**
     * Change password
     */
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            Map<String, String> response = userProfileService.changePassword(user.getId(), request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Password change failed"));
        }
    }

    /**
     * Delete account
     */
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteAccount(
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            String password = body.get("password");

            if (password == null || password.isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body(new ErrorResponse("Password is required", "Delete failed"));
            }

            Map<String, String> response = userProfileService.deleteAccount(user.getId(), password);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse(e.getMessage(), "Delete failed"));
        }
    }
}
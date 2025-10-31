package com.foodapp.recipeapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserProfileResponse {
    private String id;
    private String username;
    private String email;
    private String role;
    private String status;
    private String profilePicture;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
}
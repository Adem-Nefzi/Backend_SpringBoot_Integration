package com.foodapp.recipeapi.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    // Firebase UID when user authenticates with Firebase (optional)
    @Indexed(unique = true, sparse = true)
    private String firebaseUid;

    private String password; // Will be hashed

    private String role = "USER"; // USER or ADMIN

    private String status = "ACTIVE"; // ACTIVE, BANNED, SUSPENDED

    private String profilePicture;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime lastLogin;
    private LocalDateTime lastLogout;

    private LocalDateTime deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
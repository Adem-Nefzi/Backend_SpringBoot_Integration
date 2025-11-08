package com.foodapp.recipeapi.repository;

import com.foodapp.recipeapi.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    // Existing methods updated to exclude soft-deleted users
    @Query("{ 'email': ?0, 'deletedAt': null }")
    Optional<User> findByEmail(String email);

    @Query("{ 'username': ?0, 'deletedAt': null }")
    Optional<User> findByUsername(String username);

    @Query(value = "{ 'email': ?0, 'deletedAt': null }", exists = true)
    Boolean existsByEmail(String email);

    @Query(value = "{ 'username': ?0, 'deletedAt': null }", exists = true)
    Boolean existsByUsername(String username);

    @Query("{ 'status': ?0, 'deletedAt': null }")
    List<User> findByStatus(String status);

    @Query("{ $or: [ { 'username': { $regex: ?0, $options: 'i' } }, { 'email': { $regex: ?1, $options: 'i' } } ], 'deletedAt': null }")
    List<User> findByUsernameContainingOrEmailContaining(String username, String email);

    @Query("{ 'role': ?0, 'deletedAt': null }")
    List<User> findByRole(String role);

    // Override findById to exclude soft-deleted users
    @Query("{ '_id': ?0, 'deletedAt': null }")
    Optional<User> findById(String id);

    // Override findAll to exclude soft-deleted users
    @Query("{ 'deletedAt': null }")
    List<User> findAll();

    // New methods for soft delete functionality

    /**
     * Find all soft-deleted users
     */
    @Query("{ 'deletedAt': { $ne: null } }")
    List<User> findAllDeleted();

    /**
     * Find user by ID including deleted ones (for admin recovery)
     */
    @Query("{ '_id': ?0 }")
    Optional<User> findByIdIncludingDeleted(String id);

    /**
     * Find by email including deleted users (for admin purposes)
     */
    @Query("{ 'email': ?0 }")
    Optional<User> findByEmailIncludingDeleted(String email);

    /**
     * Find by username including deleted users (for admin purposes)
     */
    @Query("{ 'username': ?0 }")
    Optional<User> findByUsernameIncludingDeleted(String username);

    /**
     * Find by Firebase UID (non-deleted)
     */
    @Query("{ 'firebaseUid': ?0, 'deletedAt': null }")
    Optional<User> findByFirebaseUid(String firebaseUid);
}
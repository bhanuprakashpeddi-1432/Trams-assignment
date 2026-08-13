package com.bhanu.userservice.service;

import com.bhanu.userservice.dto.user.CreateUserRequest;
import com.bhanu.userservice.dto.user.UpdateUserRequest;
import com.bhanu.userservice.dto.user.UserResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for user management operations.
 * Defines the contract that the controller layer depends on.
 */
public interface UserService {

    /**
     * Create a new user from the registration request.
     * Hashes the password and assigns the default USER role.
     *
     * @throws com.bhanu.userservice.exception.DuplicateResourceException if email already exists
     */
    UserResponse createUser(CreateUserRequest request);

    /**
     * Retrieve a user by their unique identifier.
     *
     * @throws com.bhanu.userservice.exception.ResourceNotFoundException if user not found
     */
    UserResponse getUserById(UUID id);

    /**
     * Retrieve all users.
     */
    List<UserResponse> getAllUsers();

    /**
     * Update an existing user.
     * Only provided (non-null) fields are updated.
     *
     * @throws com.bhanu.userservice.exception.ResourceNotFoundException if user not found
     * @throws com.bhanu.userservice.exception.DuplicateResourceException if new email already taken
     */
    UserResponse updateUser(UUID id, UpdateUserRequest request);

    /**
     * Delete a user by their unique identifier.
     *
     * @throws com.bhanu.userservice.exception.ResourceNotFoundException if user not found
     */
    void deleteUser(UUID id);
}

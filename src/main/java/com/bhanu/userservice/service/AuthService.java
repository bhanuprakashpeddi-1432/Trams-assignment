package com.bhanu.userservice.service;

import com.bhanu.userservice.dto.auth.LoginRequest;
import com.bhanu.userservice.dto.auth.LoginResponse;
import com.bhanu.userservice.dto.user.CreateUserRequest;
import com.bhanu.userservice.dto.user.UserResponse;

/**
 * Service interface for authentication operations (register and login).
 */
public interface AuthService {

    /**
     * Register a new user and return their profile.
     *
     * @throws com.bhanu.userservice.exception.DuplicateResourceException if email already exists
     */
    UserResponse register(CreateUserRequest request);

    /**
     * Authenticate a user and return a JWT access token.
     *
     * @throws com.bhanu.userservice.exception.InvalidCredentialsException if credentials are invalid
     */
    LoginResponse login(LoginRequest request);
}

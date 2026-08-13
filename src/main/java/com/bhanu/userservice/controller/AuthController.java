package com.bhanu.userservice.controller;

import com.bhanu.userservice.dto.auth.LoginRequest;
import com.bhanu.userservice.dto.auth.LoginResponse;
import com.bhanu.userservice.dto.user.CreateUserRequest;
import com.bhanu.userservice.dto.user.UserResponse;
import com.bhanu.userservice.service.AuthService;
import com.bhanu.userservice.util.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for authentication operations.
 * All endpoints are public (no JWT required).
 */
@RestController
@RequestMapping(Constants.AUTH_BASE)
@Tag(name = "Authentication", description = "Registration and login APIs")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @SecurityRequirements  // No auth required — removes the lock icon in Swagger
    @Operation(summary = "Register a new user", description = "Create a new user account")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<UserResponse> register(@Valid @RequestBody CreateUserRequest request) {
        log.debug("POST {}/register - Registration request", Constants.AUTH_BASE);
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @SecurityRequirements  // No auth required
    @Operation(summary = "Login", description = "Authenticate and receive a JWT access token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.debug("POST {}/login - Login request", Constants.AUTH_BASE);
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}

package com.bhanu.userservice.controller;

import com.bhanu.userservice.dto.auth.LoginRequest;
import com.bhanu.userservice.dto.auth.LoginResponse;
import com.bhanu.userservice.dto.user.CreateUserRequest;
import com.bhanu.userservice.dto.user.UserResponse;
import com.bhanu.userservice.entity.Role;
import com.bhanu.userservice.exception.DuplicateResourceException;
import com.bhanu.userservice.exception.InvalidCredentialsException;
import com.bhanu.userservice.security.CustomUserDetailsService;
import com.bhanu.userservice.security.JwtAuthenticationFilter;
import com.bhanu.userservice.security.JwtService;
import com.bhanu.userservice.security.SecurityConfig;
import com.bhanu.userservice.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMvc tests for {@link AuthController}.
 * Tests HTTP layer: validation, status codes, response structure.
 */
@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    // ── Register ────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 201 on success")
    void register_success() throws Exception {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Bhanu Prakash")
                .email("bhanu@example.com")
                .password("StrongPassword123")
                .build();

        UserResponse response = UserResponse.builder()
                .id(UUID.randomUUID())
                .name("Bhanu Prakash")
                .email("bhanu@example.com")
                .role(Role.USER)
                .build();

        when(authService.register(any(CreateUserRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Bhanu Prakash"))
                .andExpect(jsonPath("$.email").value("bhanu@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 400 for blank name")
    void register_blankName_returns400() throws Exception {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("")
                .email("bhanu@example.com")
                .password("StrongPassword123")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 400 for invalid email")
    void register_invalidEmail_returns400() throws Exception {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Test User")
                .email("not-an-email")
                .password("StrongPassword123")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 400 for short password")
    void register_shortPassword_returns400() throws Exception {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .password("short")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 409 for duplicate email")
    void register_duplicateEmail_returns409() throws Exception {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Test User")
                .email("existing@example.com")
                .password("StrongPassword123")
                .build();

        when(authService.register(any(CreateUserRequest.class)))
                .thenThrow(new DuplicateResourceException("User", "email", "existing@example.com"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DUPLICATE_RESOURCE"));
    }

    // ── Login ───────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/v1/auth/login - should return 200 with token on success")
    void login_success() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("bhanu@example.com")
                .password("StrongPassword123")
                .build();

        LoginResponse response = LoginResponse.builder()
                .accessToken("jwt-token")
                .tokenType("Bearer")
                .expiresIn(3600)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - should return 401 for invalid credentials")
    void login_invalidCredentials_returns401() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("bhanu@example.com")
                .password("WrongPassword")
                .build();

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - should return 400 for missing email")
    void login_missingEmail_returns400() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .password("StrongPassword123")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}

package com.bhanu.userservice.controller;

import com.bhanu.userservice.dto.user.UpdateUserRequest;
import com.bhanu.userservice.dto.user.UserResponse;
import com.bhanu.userservice.entity.Role;
import com.bhanu.userservice.exception.ResourceNotFoundException;
import com.bhanu.userservice.security.CustomUserDetailsService;
import com.bhanu.userservice.security.JwtAuthenticationFilter;
import com.bhanu.userservice.security.JwtService;
import com.bhanu.userservice.security.SecurityConfig;
import com.bhanu.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMvc tests for {@link UserController}.
 * Tests HTTP layer: authentication, authorization, status codes, response structure.
 */
@WebMvcTest(controllers = UserController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private final UUID testUserId = UUID.randomUUID();

    private UserResponse buildTestUserResponse() {
        return UserResponse.builder()
                .id(testUserId)
                .name("Bhanu Prakash")
                .email("bhanu@example.com")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ── Authentication Tests ────────────────────────────────────

    @Test
    @DisplayName("GET /api/v1/users - should return 403 without authentication")
    void getAllUsers_unauthenticated_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/users/{id} - should return 403 without authentication")
    void getUserById_unauthenticated_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/users/" + testUserId))
                .andExpect(status().isForbidden());
    }

    // ── GET All Users ───────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("GET /api/v1/users - should return 200 with user list")
    void getAllUsers_authenticated_returnsOk() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(buildTestUserResponse()));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Bhanu Prakash"))
                .andExpect(jsonPath("$[0].email").value("bhanu@example.com"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    // ── GET User by ID ──────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("GET /api/v1/users/{id} - should return 200 when found")
    void getUserById_found_returnsOk() throws Exception {
        when(userService.getUserById(testUserId)).thenReturn(buildTestUserResponse());

        mockMvc.perform(get("/api/v1/users/" + testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUserId.toString()))
                .andExpect(jsonPath("$.name").value("Bhanu Prakash"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/v1/users/{id} - should return 404 when not found")
    void getUserById_notFound_returns404() throws Exception {
        UUID unknownId = UUID.randomUUID();
        when(userService.getUserById(unknownId))
                .thenThrow(new ResourceNotFoundException("User", "id", unknownId));

        mockMvc.perform(get("/api/v1/users/" + unknownId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
    }

    // ── PUT Update User ─────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("PUT /api/v1/users/{id} - should return 200 on success")
    void updateUser_success() throws Exception {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .name("Updated Name")
                .build();

        when(userService.updateUser(eq(testUserId), any(UpdateUserRequest.class)))
                .thenReturn(buildTestUserResponse());

        mockMvc.perform(put("/api/v1/users/" + testUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bhanu Prakash"));
    }

    // ── DELETE User ─────────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("DELETE /api/v1/users/{id} - should return 204 on success")
    void deleteUser_success() throws Exception {
        doNothing().when(userService).deleteUser(testUserId);

        mockMvc.perform(delete("/api/v1/users/" + testUserId))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /api/v1/users/{id} - should return 404 when not found")
    void deleteUser_notFound_returns404() throws Exception {
        UUID unknownId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("User", "id", unknownId))
                .when(userService).deleteUser(unknownId);

        mockMvc.perform(delete("/api/v1/users/" + unknownId))
                .andExpect(status().isNotFound());
    }
}

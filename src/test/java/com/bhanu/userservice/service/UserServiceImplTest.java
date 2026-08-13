package com.bhanu.userservice.service;

import com.bhanu.userservice.dto.user.CreateUserRequest;
import com.bhanu.userservice.dto.user.UpdateUserRequest;
import com.bhanu.userservice.dto.user.UserResponse;
import com.bhanu.userservice.entity.Role;
import com.bhanu.userservice.entity.User;
import com.bhanu.userservice.event.UserEventPublisher;
import com.bhanu.userservice.exception.DuplicateResourceException;
import com.bhanu.userservice.exception.ResourceNotFoundException;
import com.bhanu.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserServiceImpl}.
 * Uses Mockito to mock all dependencies.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserEventPublisher eventPublisher;

    private UserServiceImpl userService;

    private User testUser;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, passwordEncoder, Optional.of(eventPublisher));

        testUserId = UUID.randomUUID();
        testUser = User.builder()
                .id(testUserId)
                .name("Bhanu Prakash")
                .email("bhanu@example.com")
                .password("encoded-password")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("createUser")
    class CreateUserTests {

        @Test
        @DisplayName("Should create user successfully")
        void createUser_success() {
            CreateUserRequest request = CreateUserRequest.builder()
                    .name("Bhanu Prakash")
                    .email("bhanu@example.com")
                    .password("StrongPassword123")
                    .build();

            when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            UserResponse response = userService.createUser(request);

            assertThat(response.getName()).isEqualTo("Bhanu Prakash");
            assertThat(response.getEmail()).isEqualTo("bhanu@example.com");
            assertThat(response.getRole()).isEqualTo(Role.USER);
            verify(userRepository).save(any(User.class));
            verify(passwordEncoder).encode("StrongPassword123");
            verify(eventPublisher).publishUserCreated(any(User.class));
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException for existing email")
        void createUser_duplicateEmail_throwsException() {
            CreateUserRequest request = CreateUserRequest.builder()
                    .name("Test User")
                    .email("existing@example.com")
                    .password("Password123")
                    .build();

            when(userRepository.existsByEmailIgnoreCase("existing@example.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.createUser(request))
                    .isInstanceOf(DuplicateResourceException.class);

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserByIdTests {

        @Test
        @DisplayName("Should return user when found")
        void getUserById_found() {
            when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

            UserResponse response = userService.getUserById(testUserId);

            assertThat(response.getId()).isEqualTo(testUserId);
            assertThat(response.getName()).isEqualTo("Bhanu Prakash");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when not found")
        void getUserById_notFound() {
            UUID unknownId = UUID.randomUUID();
            when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.getUserById(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAllUsers")
    class GetAllUsersTests {

        @Test
        @DisplayName("Should return list of all users")
        void getAllUsers_returnsList() {
            when(userRepository.findAll()).thenReturn(List.of(testUser));

            List<UserResponse> users = userService.getAllUsers();

            assertThat(users).hasSize(1);
            assertThat(users.getFirst().getEmail()).isEqualTo("bhanu@example.com");
        }

        @Test
        @DisplayName("Should return empty list when no users")
        void getAllUsers_empty() {
            when(userRepository.findAll()).thenReturn(List.of());

            List<UserResponse> users = userService.getAllUsers();

            assertThat(users).isEmpty();
        }
    }

    @Nested
    @DisplayName("updateUser")
    class UpdateUserTests {

        @Test
        @DisplayName("Should update user name")
        void updateUser_nameOnly() {
            UpdateUserRequest request = UpdateUserRequest.builder()
                    .name("Updated Name")
                    .build();

            when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            UserResponse response = userService.updateUser(testUserId, request);

            assertThat(response).isNotNull();
            verify(userRepository).save(any(User.class));
            verify(eventPublisher).publishUserUpdated(any(User.class));
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when updating to existing email")
        void updateUser_duplicateEmail() {
            UpdateUserRequest request = UpdateUserRequest.builder()
                    .email("taken@example.com")
                    .build();

            when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
            when(userRepository.existsByEmailIgnoreCase("taken@example.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.updateUser(testUserId, request))
                    .isInstanceOf(DuplicateResourceException.class);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user not found")
        void updateUser_notFound() {
            UUID unknownId = UUID.randomUUID();
            UpdateUserRequest request = UpdateUserRequest.builder().name("Test").build();

            when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.updateUser(unknownId, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteUser")
    class DeleteUserTests {

        @Test
        @DisplayName("Should delete user successfully")
        void deleteUser_success() {
            when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

            userService.deleteUser(testUserId);

            verify(userRepository).delete(testUser);
            verify(eventPublisher).publishUserDeleted(testUser);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user not found")
        void deleteUser_notFound() {
            UUID unknownId = UUID.randomUUID();
            when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.deleteUser(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}

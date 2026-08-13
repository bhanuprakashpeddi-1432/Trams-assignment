package com.bhanu.userservice.service;

import com.bhanu.userservice.dto.auth.LoginRequest;
import com.bhanu.userservice.dto.auth.LoginResponse;
import com.bhanu.userservice.dto.user.CreateUserRequest;
import com.bhanu.userservice.dto.user.UserResponse;
import com.bhanu.userservice.entity.Role;
import com.bhanu.userservice.entity.User;
import com.bhanu.userservice.exception.InvalidCredentialsException;
import com.bhanu.userservice.repository.UserRepository;
import com.bhanu.userservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuthServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userService, userRepository, passwordEncoder, jwtService);
    }

    @Nested
    @DisplayName("register")
    class RegisterTests {

        @Test
        @DisplayName("Should delegate registration to UserService")
        void register_delegatesToUserService() {
            CreateUserRequest request = CreateUserRequest.builder()
                    .name("Bhanu Prakash")
                    .email("bhanu@example.com")
                    .password("StrongPassword123")
                    .build();

            UserResponse expectedResponse = UserResponse.builder()
                    .id(UUID.randomUUID())
                    .name("Bhanu Prakash")
                    .email("bhanu@example.com")
                    .role(Role.USER)
                    .build();

            when(userService.createUser(request)).thenReturn(expectedResponse);

            UserResponse response = authService.register(request);

            assertThat(response.getEmail()).isEqualTo("bhanu@example.com");
            verify(userService).createUser(request);
        }
    }

    @Nested
    @DisplayName("login")
    class LoginTests {

        private User testUser;

        @BeforeEach
        void setUp() {
            testUser = User.builder()
                    .id(UUID.randomUUID())
                    .name("Bhanu Prakash")
                    .email("bhanu@example.com")
                    .password("encoded-password")
                    .role(Role.USER)
                    .build();
        }

        @Test
        @DisplayName("Should return token on successful login")
        void login_success() {
            LoginRequest request = LoginRequest.builder()
                    .email("bhanu@example.com")
                    .password("StrongPassword123")
                    .build();

            when(userRepository.findByEmailIgnoreCase("bhanu@example.com"))
                    .thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("StrongPassword123", "encoded-password"))
                    .thenReturn(true);
            when(jwtService.generateToken(any(UUID.class), any(), any()))
                    .thenReturn("jwt-token");
            when(jwtService.getExpirationSeconds()).thenReturn(3600L);

            LoginResponse response = authService.login(request);

            assertThat(response.getAccessToken()).isEqualTo("jwt-token");
            assertThat(response.getTokenType()).isEqualTo("Bearer");
            assertThat(response.getExpiresIn()).isEqualTo(3600L);
        }

        @Test
        @DisplayName("Should throw InvalidCredentialsException for non-existent email")
        void login_emailNotFound() {
            LoginRequest request = LoginRequest.builder()
                    .email("unknown@example.com")
                    .password("Password123")
                    .build();

            when(userRepository.findByEmailIgnoreCase("unknown@example.com"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(InvalidCredentialsException.class);
        }

        @Test
        @DisplayName("Should throw InvalidCredentialsException for wrong password")
        void login_wrongPassword() {
            LoginRequest request = LoginRequest.builder()
                    .email("bhanu@example.com")
                    .password("WrongPassword")
                    .build();

            when(userRepository.findByEmailIgnoreCase("bhanu@example.com"))
                    .thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("WrongPassword", "encoded-password"))
                    .thenReturn(false);

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(InvalidCredentialsException.class);
        }
    }
}

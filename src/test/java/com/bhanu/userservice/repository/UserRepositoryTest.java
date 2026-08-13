package com.bhanu.userservice.repository;

import com.bhanu.userservice.entity.Role;
import com.bhanu.userservice.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository integration tests using Testcontainers with a real PostgreSQL instance.
 * Tests custom query methods against a real database.
 */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_user_service_db")
            .withUsername("testuser")
            .withPassword("testpassword");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    private User savedUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        savedUser = userRepository.save(User.builder()
                .name("Bhanu Prakash")
                .email("bhanu@example.com")
                .password("encoded-password")
                .role(Role.USER)
                .build());
    }

    @Test
    @DisplayName("findByEmailIgnoreCase - should find user with exact email")
    void findByEmailIgnoreCase_exactMatch() {
        Optional<User> found = userRepository.findByEmailIgnoreCase("bhanu@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Bhanu Prakash");
        assertThat(found.get().getId()).isEqualTo(savedUser.getId());
    }

    @Test
    @DisplayName("findByEmailIgnoreCase - should find user case-insensitively")
    void findByEmailIgnoreCase_caseInsensitive() {
        Optional<User> found = userRepository.findByEmailIgnoreCase("BHANU@EXAMPLE.COM");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("bhanu@example.com");
    }

    @Test
    @DisplayName("findByEmailIgnoreCase - should return empty for non-existent email")
    void findByEmailIgnoreCase_notFound() {
        Optional<User> found = userRepository.findByEmailIgnoreCase("unknown@example.com");

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("existsByEmailIgnoreCase - should return true for existing email")
    void existsByEmailIgnoreCase_exists() {
        boolean exists = userRepository.existsByEmailIgnoreCase("bhanu@example.com");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByEmailIgnoreCase - should return true case-insensitively")
    void existsByEmailIgnoreCase_caseInsensitive() {
        boolean exists = userRepository.existsByEmailIgnoreCase("Bhanu@Example.COM");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByEmailIgnoreCase - should return false for non-existent email")
    void existsByEmailIgnoreCase_notExists() {
        boolean exists = userRepository.existsByEmailIgnoreCase("unknown@example.com");

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("save - should generate UUID on persist")
    void save_generatesUuid() {
        assertThat(savedUser.getId()).isNotNull();
    }

    @Test
    @DisplayName("save - should set createdAt timestamp")
    void save_setsCreatedAt() {
        assertThat(savedUser.getCreatedAt()).isNotNull();
    }
}

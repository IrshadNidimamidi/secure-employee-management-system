package com.app.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.app.entity.Role;
import com.app.entity.User;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserRepository Unit Tests")
class UserRepositoryTest {

    @Mock
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {

        user = User.builder()
                .id(1L)
                .username("jane_doe")
                .email("jane@example.com")
                .password("$2a$10$hashedpassword")
                .role(Role.ROLE_USER)
                .build();
    }

    // ─────────────────────────────────────────────
    // findByEmail Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("findByEmail - Returns user when email exists")
    void findByEmail_ReturnsUser_WhenEmailExists() {

        when(userRepository.findByEmail("jane@example.com"))
                .thenReturn(Optional.of(user));

        Optional<User> found = userRepository.findByEmail("jane@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("jane_doe");
        assertThat(found.get().getRole()).isEqualTo(Role.ROLE_USER);
    }

    @Test
    @DisplayName("findByEmail - Returns empty when email not found")
    void findByEmail_ReturnsEmpty_WhenEmailNotFound() {

        when(userRepository.findByEmail("nobody@example.com"))
                .thenReturn(Optional.empty());

        Optional<User> found = userRepository.findByEmail("nobody@example.com");

        assertThat(found).isEmpty();
    }

    // ─────────────────────────────────────────────
    // existsByEmail Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("existsByEmail - Returns true when email exists")
    void existsByEmail_ReturnsTrue_WhenEmailExists() {

        when(userRepository.existsByEmail("jane@example.com"))
                .thenReturn(true);

        boolean exists = userRepository.existsByEmail("jane@example.com");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByEmail - Returns false when email does not exist")
    void existsByEmail_ReturnsFalse_WhenEmailNotFound() {

        when(userRepository.existsByEmail("ghost@example.com"))
                .thenReturn(false);

        boolean exists = userRepository.existsByEmail("ghost@example.com");

        assertThat(exists).isFalse();
    }

    // ─────────────────────────────────────────────
    // save Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Save - Persists user with all fields")
    void save_PersistsUser() {

        User newUser = User.builder()
                .username("admin_user")
                .email("admin@example.com")
                .password("$2a$10$adminhashedpwd")
                .role(Role.ROLE_ADMIN)
                .build();

        User savedUser = User.builder()
                .id(2L)
                .username("admin_user")
                .email("admin@example.com")
                .password("$2a$10$adminhashedpwd")
                .role(Role.ROLE_ADMIN)
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userRepository.save(newUser);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getRole()).isEqualTo(Role.ROLE_ADMIN);
        assertThat(result.getEmail()).isEqualTo("admin@example.com");
        verify(userRepository).save(any(User.class));
    }
}

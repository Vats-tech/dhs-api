package com.dhs.api.auth.service;

import com.dhs.api.user.entity.User;
import com.dhs.api.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsService Tests")
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .passwordHash("hashedPassword123")
                .fullName("Test User")
                .phone("+1-555-0123")
                .lastCheckIn(LocalDateTime.now())
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Should load user by email and return UserDetails")
    void testLoadUserByUsernameSuccess() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("test@example.com");

        // Assert
        assertNotNull(userDetails);
        assertEquals("test@example.com", userDetails.getUsername());
        assertEquals("hashedPassword123", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isCredentialsNonExpired());
        assertTrue(userDetails.isAccountNonLocked());

        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException if user not found")
    void testLoadUserByUsernameNotFound() {
        // Arrange
        when(userRepository.findByEmail("nonexistent@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("nonexistent@example.com")
        );

        assertTrue(exception.getMessage().contains("User not found with email"));
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    @DisplayName("Should include ROLE_USER authority")
    void testLoadUserIncludesRoleUser() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("test@example.com");

        // Assert
        assertTrue(userDetails.getAuthorities()
                .stream()
                .map(SimpleGrantedAuthority.class::cast)
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
    }

    @Test
    @DisplayName("Should have exactly one authority")
    void testLoadUserAuthorityCount() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("test@example.com");

        // Assert
        assertEquals(1, userDetails.getAuthorities().size());
    }

    @Test
    @DisplayName("Should handle inactive users correctly")
    void testLoadInactiveUser() {
        // Arrange
        User inactiveUser = User.builder()
                .id(UUID.randomUUID())
                .email("inactive@example.com")
                .passwordHash("hashedPassword")
                .fullName("Inactive User")
                .isActive(false)
                .build();

        when(userRepository.findByEmail("inactive@example.com"))
                .thenReturn(Optional.of(inactiveUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("inactive@example.com");

        // Assert
        assertFalse(userDetails.isEnabled());
    }

    @Test
    @DisplayName("Should handle active users correctly")
    void testLoadActiveUser() {
        // Arrange
        User activeUser = User.builder()
                .id(UUID.randomUUID())
                .email("active@example.com")
                .passwordHash("hashedPassword")
                .fullName("Active User")
                .isActive(true)
                .build();

        when(userRepository.findByEmail("active@example.com"))
                .thenReturn(Optional.of(activeUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("active@example.com");

        // Assert
        assertTrue(userDetails.isEnabled());
    }

    @Test
    @DisplayName("Should accept email parameter regardless of Spring naming convention")
    void testLoadUserByEmailParameter() {
        // Arrange - Method parameter is named "email" but interface says "username"
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(testUser));

        // Act - Spring convention: parameter name doesn't matter, we're loading by email
        UserDetails userDetails = userDetailsService.loadUserByUsername("test@example.com");

        // Assert
        assertNotNull(userDetails);
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    @DisplayName("Should preserve user password hash exactly")
    void testPasswordHashPreservation() {
        // Arrange
        String expectedHash = "bcrypt$2b$12$abc123xyz";
        User userWithHash = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .passwordHash(expectedHash)
                .fullName("Test User")
                .isActive(true)
                .build();

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(userWithHash));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername("test@example.com");

        // Assert
        assertEquals(expectedHash, userDetails.getPassword());
    }
}

package com.dhs.api.auth.service;

import com.dhs.api.auth.dto.AuthResponse;
import com.dhs.api.auth.dto.LoginRequest;
import com.dhs.api.auth.dto.RegisterRequest;
import com.dhs.api.auth.jwt.JwtTokenProvider;
import com.dhs.api.common.exception.BadRequestException;
import com.dhs.api.switchengine.entity.SwitchConfig;
import com.dhs.api.switchengine.entity.SwitchStatus;
import com.dhs.api.switchengine.repository.SwitchConfigRepository;
import com.dhs.api.user.entity.User;
import com.dhs.api.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SwitchConfigRepository switchConfigRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User testUser;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("SecurePass123!");
        registerRequest.setFullName("Test User");
        registerRequest.setPhone("+1-555-0123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("SecurePass123!");

        testUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .fullName("Test User")
                .phone("+1-555-0123")
                .lastCheckIn(LocalDateTime.now())
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Register should create new user and return auth tokens")
    void testRegisterSuccess() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(switchConfigRepository.save(any(SwitchConfig.class))).thenReturn(new SwitchConfig());
        when(jwtTokenProvider.generateAccessToken(anyString(), any(UUID.class)))
                .thenReturn("access-token-123");
        when(jwtTokenProvider.generateRefreshToken(anyString(), any(UUID.class)))
                .thenReturn("refresh-token-123");

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test User", response.getFullName());
        assertEquals("access-token-123", response.getAccessToken());
        assertEquals("refresh-token-123", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());

        // Verify interactions
        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(userRepository, times(1)).save(any(User.class));
        verify(switchConfigRepository, times(1)).save(any(SwitchConfig.class));
        verify(jwtTokenProvider, times(1)).generateAccessToken(anyString(), any(UUID.class));
        verify(jwtTokenProvider, times(1)).generateRefreshToken(anyString(), any(UUID.class));
    }

    @Test
    @DisplayName("Register should throw exception if email already exists")
    void testRegisterEmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.register(registerRequest)
        );

        assertEquals("Email is already registered", exception.getMessage());
        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Register should create switch config with default values")
    void testRegisterCreatesDefaultSwitchConfig() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(switchConfigRepository.save(any(SwitchConfig.class))).thenReturn(new SwitchConfig());
        when(jwtTokenProvider.generateAccessToken(anyString(), any(UUID.class)))
                .thenReturn("access-token-123");
        when(jwtTokenProvider.generateRefreshToken(anyString(), any(UUID.class)))
                .thenReturn("refresh-token-123");

        // Act
        authService.register(registerRequest);

        // Assert - Verify switch config was created with defaults
        verify(switchConfigRepository, times(1)).save(argThat(config ->
                config.getInactivityDays() == 30 &&
                config.getWarningDaysBefore() == 5 &&
                config.getStatus() == SwitchStatus.DISARMED
        ));
    }

    @Test
    @DisplayName("Login should authenticate user and return tokens")
    void testLoginSuccess() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("test@example.com", "SecurePass123!"));
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtTokenProvider.generateAccessToken(anyString(), any(UUID.class)))
                .thenReturn("access-token-123");
        when(jwtTokenProvider.generateRefreshToken(anyString(), any(UUID.class)))
                .thenReturn("refresh-token-123");

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test User", response.getFullName());
        assertEquals("access-token-123", response.getAccessToken());
        assertEquals("refresh-token-123", response.getRefreshToken());

        // Verify lastCheckIn was updated
        verify(userRepository, times(1)).save(argThat(user ->
                user.getLastCheckIn() != null
        ));
    }

    @Test
    @DisplayName("Login should throw exception if user not found")
    void testLoginUserNotFound() {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("test@example.com", "SecurePass123!"));
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.login(loginRequest)
        );

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    @DisplayName("RefreshToken should generate new tokens")
    void testRefreshTokenSuccess() {
        // Arrange
        String refreshToken = "valid-refresh-token";
        when(jwtTokenProvider.extractEmail(refreshToken)).thenReturn("test@example.com");
        when(jwtTokenProvider.extractTokenType(refreshToken)).thenReturn("refresh");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(jwtTokenProvider.generateAccessToken(anyString(), any(UUID.class)))
                .thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken(anyString(), any(UUID.class)))
                .thenReturn("new-refresh-token");

        // Act
        AuthResponse response = authService.refreshToken(refreshToken);

        // Assert
        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("new-access-token", response.getAccessToken());
        assertEquals("new-refresh-token", response.getRefreshToken());
    }

    @Test
    @DisplayName("RefreshToken should throw exception if token type is invalid")
    void testRefreshTokenInvalidType() {
        // Arrange
        String invalidToken = "access-token-not-refresh";
        when(jwtTokenProvider.extractEmail(invalidToken)).thenReturn("test@example.com");
        when(jwtTokenProvider.extractTokenType(invalidToken)).thenReturn("access");

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.refreshToken(invalidToken)
        );

        assertEquals("Invalid refresh token", exception.getMessage());
    }

    @Test
    @DisplayName("RefreshToken should throw exception if user not found")
    void testRefreshTokenUserNotFound() {
        // Arrange
        String refreshToken = "valid-refresh-token";
        when(jwtTokenProvider.extractEmail(refreshToken)).thenReturn("test@example.com");
        when(jwtTokenProvider.extractTokenType(refreshToken)).thenReturn("refresh");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> authService.refreshToken(refreshToken)
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    @DisplayName("Register should trim and lowercase email")
    void testRegisterEmailNormalization() {
        // Arrange
        registerRequest.setEmail("  TEST@EXAMPLE.COM  ");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(switchConfigRepository.save(any(SwitchConfig.class))).thenReturn(new SwitchConfig());
        when(jwtTokenProvider.generateAccessToken(anyString(), any(UUID.class)))
                .thenReturn("access-token-123");
        when(jwtTokenProvider.generateRefreshToken(anyString(), any(UUID.class)))
                .thenReturn("refresh-token-123");

        // Act
        authService.register(registerRequest);

        // Assert - Verify email was normalized
        verify(userRepository, times(1)).save(argThat(user ->
                user.getEmail().equals("test@example.com")
        ));
    }
}

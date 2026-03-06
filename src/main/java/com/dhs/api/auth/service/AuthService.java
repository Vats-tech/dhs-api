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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SwitchConfigRepository switchConfigRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    /**
     * Registers a new user with the provided email, password and full name.
     * If the email is already registered, a BadRequestException is thrown.
     *
     * @param request the register request containing email, password and full name
     * @return a response entity containing the registration result
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Normalize email first
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        // Check if email already taken
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered");
        }

        // Create user
        User user = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phone(request.getPhone())
                .lastCheckIn(LocalDateTime.now())
                .isActive(true)
                .build();

        user = userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        // Create default switch config (DISARMED)
        SwitchConfig switchConfig = SwitchConfig.builder()
                .user(user)
                .inactivityDays(30)
                .warningDaysBefore(5)
                .status(SwitchStatus.DISARMED)
                .build();

        switchConfigRepository.save(switchConfig);

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user.getEmail(), user.getId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail(), user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    /**
     * Authenticates a user using Spring Security and returns an authentication response containing the access and refresh tokens.
     * If the credentials are invalid, a BadRequestException is thrown.
     *
     * @param request the login request containing email and password
     * @return a response entity containing the authentication result
     */
    public AuthResponse login(LoginRequest request) {
        // Normalize email
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        // Authenticate via Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        normalizedEmail,
                        request.getPassword()
                )
        );

        // Load user
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        // Update last check-in (login counts as check-in)
        user.setLastCheckIn(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user.getEmail(), user.getId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail(), user.getId());

        log.info("User logged in: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    /**
     * Refreshes an access token and returns a new authentication response containing the new access and refresh tokens.
     * If the refresh token is invalid, a BadRequestException is thrown.
     *
     * @param refreshToken the refresh token to validate and generate new tokens from
     * @return a response entity containing the new authentication result
     */
    public AuthResponse refreshToken(String refreshToken) {
        // Validate refresh token
        String email = jwtTokenProvider.extractEmail(refreshToken);
        String tokenType = jwtTokenProvider.extractTokenType(refreshToken);

        if (!"refresh".equals(tokenType)) {
            throw new BadRequestException("Invalid refresh token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        // Generate new tokens
        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getEmail(), user.getId());
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail(), user.getId());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }
}

package com.learn.JWTSecurityToken.service;

import com.learn.JWTSecurityToken.dto.LoginRequest;
import com.learn.JWTSecurityToken.dto.LoginResponse;
import com.learn.JWTSecurityToken.exception.TokenRefreshException;
import com.learn.JWTSecurityToken.model.RefreshToken;
import com.learn.JWTSecurityToken.model.User;
import com.learn.JWTSecurityToken.repository.RefreshTokenRepository;
import com.learn.JWTSecurityToken.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for authentication operations
 *
 * Handles:
 * 1. User login
 * 2. Token generation (access + refresh)
 * 3. Token refresh
 * 4. Logout
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    /**
     * Login user and generate tokens
     *
     * Process:
     * 1. Authenticate user credentials
     * 2. Load user details
     * 3. Generate access token
     * 4. Generate refresh token
     * 5. Save refresh token to database
     * 6. Update last login time
     * 7. Return both tokens
     *
     * @param loginRequest - contains email and password
     * @return LoginResponse with access token and refresh token
     */
    public LoginResponse login(LoginRequest loginRequest) {
        try {
            // 1. Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            // 2. Get authenticated user
            User user = (User) authentication.getPrincipal();

            // 3. Generate access token (15 minutes)
            String accessToken = jwtService.generateAccessToken(user);

            // 4. Generate refresh token (7 days)
            String refreshTokenString = UUID.randomUUID().toString();

            // 5. Save refresh token to database
            RefreshToken refreshToken = new RefreshToken(
                    refreshTokenString,
                    user.getId(),
                    LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000)
            );

            // Delete old refresh tokens for this user
            refreshTokenRepository.deleteByUserId(user.getId());

            // Save new refresh token
            refreshTokenRepository.save(refreshToken);

            // 6. Update last login
            userRepository.updateLastLogin(user.getEmail());

            // 7. Return response
            return new LoginResponse(
                    accessToken,
                    refreshTokenString,
                    user.getId(),
                    user.getEmail(),
                    user.getName(),
                    user.getRoleName()
            );

        } catch (AuthenticationException e) {
            throw new RuntimeException("Invalid email or password");
        }
    }

    /**
     * Refresh access token using refresh token
     *
     * Process:
     * 1. Find refresh token in database
     * 2. Verify it's not expired
     * 3. Get user details
     * 4. Generate new access token
     * 5. Return new access token
     *
     * @param refreshTokenString - refresh token
     * @return new access token
     */
    public String refreshAccessToken(String refreshTokenString) {
        // 1. Find refresh token
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenString)
                .orElseThrow(() -> new TokenRefreshException("Refresh token not found"));

        // 2. Verify expiration
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.deleteByToken(refreshTokenString);
            throw new TokenRefreshException("Refresh token expired. Please login again.");
        }

        // 3. Get user
        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new TokenRefreshException("User not found"));

        // 4. Generate new access token
        return jwtService.generateAccessToken(user);
    }

    /**
     * Logout user
     *
     * Process:
     * 1. Delete refresh token from database
     *
     * Note: Access tokens cannot be invalidated (they expire on their own)
     * But refresh token is removed, so user cannot get new access tokens
     *
     * @param userId - ID of user logging out
     */
    public void logout(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }
}
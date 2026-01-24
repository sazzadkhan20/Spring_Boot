package com.learn.JWTSecurityToken.service;

import com.learn.JWTSecurityToken.model.RefreshToken;
import com.learn.JWTSecurityToken.model.User;
import com.learn.JWTSecurityToken.repository.RefreshTokenRepository;
import com.learn.JWTSecurityToken.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service to handle automatic token refresh
 */
@Service
public class TokenRefreshService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public TokenRefreshService(
            RefreshTokenRepository refreshTokenRepository,
            UserRepository userRepository,
            JwtService jwtService
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    /**
     * Attempt to refresh access token automatically
     *
     * @param email - user email from expired token
     * @return new access token if refresh token is valid, empty otherwise
     */
    public Optional<String> attemptAutoRefresh(String email) {
        try {
            // 1. Find user by email
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isEmpty()) {
                System.out.println("Auto-refresh failed: User not found - " + email);
                return Optional.empty();
            }

            User user = userOpt.get();

            // 2. Find refresh token for this user
            Optional<RefreshToken> refreshTokenOpt = refreshTokenRepository.findByUserId(user.getId());
            if (refreshTokenOpt.isEmpty()) {
                System.out.println("Auto-refresh failed: No refresh token found for user - " + email);
                return Optional.empty();
            }

            RefreshToken refreshToken = refreshTokenOpt.get();

            // 3. Check if refresh token is expired
            if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
                System.out.println("Auto-refresh failed: Refresh token expired for user - " + email);
                // Delete expired token
                refreshTokenRepository.deleteByUserId(user.getId());
                return Optional.empty();
            }

            // 4. Generate new access token
            String newAccessToken = jwtService.generateAccessToken(user);
            System.out.println("Auto-refresh successful for user: " + email);

            return Optional.of(newAccessToken);

        } catch (Exception e) {
            System.err.println("Auto-refresh error: " + e.getMessage());
            return Optional.empty();
        }
    }
}
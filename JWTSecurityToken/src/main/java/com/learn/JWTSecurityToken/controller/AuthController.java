package com.learn.JWTSecurityToken.controller;

import com.learn.JWTSecurityToken.dto.LoginRequest;
import com.learn.JWTSecurityToken.dto.LoginResponse;
import com.learn.JWTSecurityToken.dto.MessageResponse;
import com.learn.JWTSecurityToken.dto.RefreshTokenRequest;
import com.learn.JWTSecurityToken.exception.TokenRefreshException;
import com.learn.JWTSecurityToken.model.User;
import com.learn.JWTSecurityToken.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller
 *
 * Endpoints:
 * POST /api/auth/login - Login user
 * POST /api/auth/refresh - Refresh access token
 * POST /api/auth/logout - Logout user
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Login endpoint
     *
     * Request body:
     * {
     *   "email": "admin@example.com",
     *   "password": "password123"
     * }
     *
     * Response:
     * {
     *   "accessToken": "eyJhbGc...",
     *   "refreshToken": "550e8400-...",
     *   "tokenType": "Bearer",
     *   "userId": 1,
     *   "email": "admin@example.com",
     *   "name": "Admin User",
     *   "role": "ADMIN"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.login(loginRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid email or password"));
        }
    }

    /**
     * Refresh token endpoint
     *
     * Request body:
     * {
     *   "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
     * }
     *
     * Response:
     * {
     *   "accessToken": "eyJhbGc...",
     *   "tokenType": "Bearer"
     * }
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            String newAccessToken = authService.refreshAccessToken(request.getRefreshToken());

            Map<String, String> response = new HashMap<>();
            response.put("accessToken", newAccessToken);
            response.put("tokenType", "Bearer");

            return ResponseEntity.ok(response);
        } catch (TokenRefreshException e) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    /**
     * Logout endpoint
     *
     * Requires authentication (access token in header)
     *
     * Header:
     * Authorization: Bearer <access-token>
     *
     * Response:
     * {
     *   "message": "Logged out successfully"
     * }
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        try {
            // Get authenticated user from security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) authentication.getPrincipal();

            // Delete refresh token
            authService.logout(user.getId());

            return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Logout failed"));
        }
    }

    /**
     * Get current user info (example protected endpoint)
     *
     * Header:
     * Authorization: Bearer <access-token>
     *
     * Response:
     * {
     *   "userId": 1,
     *   "email": "admin@example.com",
     *   "name": "Admin User",
     *   "role": "ADMIN"
     * }
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("userId", user.getId());
        response.put("email", user.getEmail());
        response.put("name", user.getName());
        response.put("role", user.getRoleName());

        return ResponseEntity.ok(response);
    }
}
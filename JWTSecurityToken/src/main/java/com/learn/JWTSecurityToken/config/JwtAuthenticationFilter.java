package com.learn.JWTSecurityToken.config;

import com.learn.JWTSecurityToken.service.CustomUserDetailsService;
import com.learn.JWTSecurityToken.service.JwtService;
import com.learn.JWTSecurityToken.service.TokenRefreshService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * JWT Authentication Filter with Auto Token Refresh
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final TokenRefreshService tokenRefreshService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService,
            TokenRefreshService tokenRefreshService
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.tokenRefreshService = tokenRefreshService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 1. Check if Authorization header exists
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extract token
        jwt = authHeader.substring(7);

        try {
            // 3. Try to extract username (will fail if token is expired)
            userEmail = jwtService.extractUsername(jwt);

            // 4. Check if user is not already authenticated
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 5. Load user details
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                // 6. Validate token
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    // Token is valid - authenticate user
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    System.out.println("Token valid for user: " + userEmail);
                }
            }

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // TOKEN IS EXPIRED - Attempt Auto Refresh
            System.out.println("Token expired, attempting auto-refresh...");

            // Extract username from expired token
            String expiredTokenEmail = jwtService.extractUsernameFromExpiredToken(jwt);

            // Attempt to refresh token
            Optional<String> newAccessToken = tokenRefreshService.attemptAutoRefresh(expiredTokenEmail);

            if (newAccessToken.isPresent()) {
                // Successfully refreshed - set new token in response header
                response.setHeader("X-New-Access-Token", newAccessToken.get());
                response.setHeader("X-Token-Refreshed", "true");

                System.out.println("Token auto-refreshed for user: " + expiredTokenEmail);

                // Authenticate user with new token
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(expiredTokenEmail);
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

            } else {
                // Refresh failed - user must login again
                System.out.println("✗ Auto-refresh failed for user: " + expiredTokenEmail);
                response.setHeader("X-Token-Refreshed", "false");
                // Don't set authentication - request will fail with 401
            }

        } catch (Exception e) {
            // Invalid token
            System.out.println("✗ Invalid token: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
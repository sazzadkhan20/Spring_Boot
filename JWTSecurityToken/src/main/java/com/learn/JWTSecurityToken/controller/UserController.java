package com.learn.JWTSecurityToken.controller;

import com.learn.JWTSecurityToken.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * User Controller - Accessible by both ADMIN and CUSTOMER roles
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("userId", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("role", user.getRoleName());
        response.put("isActive", user.getIsActive());

        return ResponseEntity.ok(response);
    }

    /**
     * Get user bookings
     */
    @GetMapping("/bookings")
    public ResponseEntity<?> getBookings() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User Bookings");
        response.put("userId", user.getId());
        response.put("totalBookings", 5);
        response.put("bookings", new String[]{"Booking #1", "Booking #2", "Booking #3"});

        return ResponseEntity.ok(response);
    }

    /**
     * Create a new booking
     */
    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@RequestBody Map<String, Object> bookingData) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Booking created successfully");
        response.put("userId", user.getId());
        response.put("bookingData", bookingData);

        return ResponseEntity.ok(response);
    }

    /**
     * Update user profile
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> profileData) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Profile updated successfully");
        response.put("userId", user.getId());
        response.put("updatedData", profileData);

        return ResponseEntity.ok(response);
    }
}
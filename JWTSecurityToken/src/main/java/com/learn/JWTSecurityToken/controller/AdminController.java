package com.learn.JWTSecurityToken.controller;

import com.learn.JWTSecurityToken.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Admin Controller - Only accessible by ADMIN role
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /**
     * Admin dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Admin Dashboard");
        response.put("user", user.getName());
        response.put("role", user.getRoleName());
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    /**
     * Get all users (Admin only)
     */
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "List of all users");
        response.put("totalUsers", 3);
        response.put("users", new String[]{"Admin User", "John Doe", "Jane Smith"});

        return ResponseEntity.ok(response);
    }

    /**
     * Create buffet (Admin only)
     */
    @PostMapping("/buffets")
    public ResponseEntity<?> createBuffet(@RequestBody Map<String, Object> buffetData) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Buffet created successfully");
        response.put("buffetData", buffetData);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete user (Admin only)
     */
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User deleted successfully");
        response.put("deletedUserId", userId);

        return ResponseEntity.ok(response);
    }
}
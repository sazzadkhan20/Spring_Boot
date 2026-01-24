package com.learn.JWTSecurityToken.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * User model representing users table
 * Also implements UserDetails for Spring Security
 */
public class User implements UserDetails {

    private Long id;
    private String name;
    private String phone;
    private Long roleId;
    private String roleName;  // Will be fetched from roles table
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // From user_credentials table
    private String email;
    private String password;

    // Constructor
    public User() {}

    public User(Long id, String name, String phone, Long roleId, String roleName,
                Boolean isActive, String email, String password) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.roleId = roleId;
        this.roleName = roleName;
        this.isActive = isActive;
        this.email = email;
        this.password = password;
    }

    // Spring Security Methods

    /**
     * Returns the authorities (roles) granted to the user
     * In our case, it's either ADMIN or CUSTOMER
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + roleName));
    }

    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Username for Spring Security is email in our case
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Account is not expired
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Account is not locked
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Credentials are not expired
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Account is enabled based on is_active field
     */
    @Override
    public boolean isEnabled() {
        return isActive;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
package com.learn.JWTSecurityToken.repository;

import com.learn.JWTSecurityToken.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for User-related database operations using raw SQL
 */
@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    // Constructor injection of JdbcTemplate
    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Find user by email with JOIN to get role name
     *
     * SQL joins:
     * - users table with user_credentials table (to get email and password)
     * - users table with roles table (to get role name)
     */
    public Optional<User> findByEmail(String email) {
        String sql = """
            SELECT 
                u.id, u.name, u.phone, u.role_id, u.is_active, 
                u.created_at, u.updated_at,
                uc.email, uc.password,
                r.role_name
            FROM users u
            INNER JOIN user_credentials uc ON u.id = uc.user_id
            INNER JOIN roles r ON u.role_id = r.id
            WHERE uc.email = ?
            """;

        try {
            User user = jdbcTemplate.queryForObject(sql, new UserRowMapper(), email);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Find user by ID
     */
    public Optional<User> findById(Long userId) {
        String sql = """
            SELECT 
                u.id, u.name, u.phone, u.role_id, u.is_active, 
                u.created_at, u.updated_at,
                uc.email, uc.password,
                r.role_name
            FROM users u
            INNER JOIN user_credentials uc ON u.id = uc.user_id
            INNER JOIN roles r ON u.role_id = r.id
            WHERE u.id = ?
            """;

        try {
            User user = jdbcTemplate.queryForObject(sql, new UserRowMapper(), userId);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Update last login timestamp
     */
    public void updateLastLogin(String email) {
        String sql = "UPDATE user_credentials SET last_login = ? WHERE email = ?";
        jdbcTemplate.update(sql, LocalDateTime.now(), email);
    }

    /**
     * RowMapper to map ResultSet to User object
     * This is how we convert database rows to Java objects
     */
    private static class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setName(rs.getString("name"));
            user.setPhone(rs.getString("phone"));
            user.setRoleId(rs.getLong("role_id"));
            user.setRoleName(rs.getString("role_name"));
            user.setIsActive(rs.getBoolean("is_active"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password"));

            // Handle timestamps (can be null)
            var createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                user.setCreatedAt(createdAt.toLocalDateTime());
            }

            var updatedAt = rs.getTimestamp("updated_at");
            if (updatedAt != null) {
                user.setUpdatedAt(updatedAt.toLocalDateTime());
            }

            return user;
        }
    }
}
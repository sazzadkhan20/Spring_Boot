package com.learn.JWTSecurityToken.repository;

import com.learn.JWTSecurityToken.model.RefreshToken;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for RefreshToken operations using raw SQL
 */
@Repository
public class RefreshTokenRepository {

    private final JdbcTemplate jdbcTemplate;

    public RefreshTokenRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Save refresh token to database
     */
    public RefreshToken save(RefreshToken refreshToken) {
        String sql = "INSERT INTO refresh_tokens (token, user_id, expiry_date) VALUES (?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, refreshToken.getToken());
            ps.setLong(2, refreshToken.getUserId());
            ps.setTimestamp(3, Timestamp.valueOf(refreshToken.getExpiryDate()));
            return ps;
        }, keyHolder);

        refreshToken.setId(keyHolder.getKey().longValue());
        return refreshToken;
    }

    /**
     * Find refresh token by token string
     */
    public Optional<RefreshToken> findByToken(String token) {
        String sql = "SELECT * FROM refresh_tokens WHERE token = ?";

        try {
            RefreshToken refreshToken = jdbcTemplate.queryForObject(
                    sql,
                    new RefreshTokenRowMapper(),
                    token
            );
            return Optional.ofNullable(refreshToken);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Find refresh token by user ID
     * NEW METHOD for auto-refresh
     */
    public Optional<RefreshToken> findByUserId(Long userId) {
        String sql = "SELECT * FROM refresh_tokens WHERE user_id = ? ORDER BY created_at DESC LIMIT 1";

        try {
            RefreshToken refreshToken = jdbcTemplate.queryForObject(
                    sql,
                    new RefreshTokenRowMapper(),
                    userId
            );
            return Optional.ofNullable(refreshToken);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Delete refresh token by user ID
     */
    public void deleteByUserId(Long userId) {
        String sql = "DELETE FROM refresh_tokens WHERE user_id = ?";
        jdbcTemplate.update(sql, userId);
    }

    /**
     * Delete refresh token by token string
     */
    public void deleteByToken(String token) {
        String sql = "DELETE FROM refresh_tokens WHERE token = ?";
        jdbcTemplate.update(sql, token);
    }

    /**
     * Delete all expired tokens
     */
    public void deleteExpiredTokens() {
        String sql = "DELETE FROM refresh_tokens WHERE expiry_date < ?";
        jdbcTemplate.update(sql, LocalDateTime.now());
    }

    /**
     * RowMapper for RefreshToken
     */
    private static class RefreshTokenRowMapper implements RowMapper<RefreshToken> {
        @Override
        public RefreshToken mapRow(ResultSet rs, int rowNum) throws SQLException {
            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setId(rs.getLong("id"));
            refreshToken.setToken(rs.getString("token"));
            refreshToken.setUserId(rs.getLong("user_id"));
            refreshToken.setExpiryDate(rs.getTimestamp("expiry_date").toLocalDateTime());

            var createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                refreshToken.setCreatedAt(createdAt.toLocalDateTime());
            }

            return refreshToken;
        }
    }
}
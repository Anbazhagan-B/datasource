package com.example.datasource.datasource.repository;

import com.example.datasource.datasource.models.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class MySQLUserRepository {
    private final JdbcTemplate jdbcTemplate;

    public MySQLUserRepository(@Qualifier("mysqlJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setId(rs.getString("id"));
            user.setName(rs.getString("name"));
            user.setEmail(rs.getString("email"));
            user.setPhone(rs.getString("phone"));

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                user.setCreatedAt(createdAt.toInstant());
            }

            Timestamp updatedAt = rs.getTimestamp("updated_at");
            if (updatedAt != null) {
                user.setUpdatedAt(updatedAt.toInstant());
            }

            return user;
        }
    }

    @Transactional("mysqlTransactionManager")
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(UUID.randomUUID().toString());
            return create(user);
        } else {
            return update(user);
        }
    }

    private User create(User user) {
        String sql = "INSERT INTO users (id, name, email, phone, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";

        Instant now = Instant.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        jdbcTemplate.update(sql,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                Timestamp.from(user.getCreatedAt()),
                Timestamp.from(user.getUpdatedAt())
        );

        return user;
    }

    private User update(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, phone = ?, updated_at = ? WHERE id = ?";

        user.updateTimestamp();

        int rowsAffected = jdbcTemplate.update(sql,
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                Timestamp.from(user.getUpdatedAt()),
                user.getId()
        );

        if (rowsAffected == 0) {
            throw new RuntimeException("User not found with id: " + user.getId());
        }

        return user;
    }

    public Optional<User> findById(String id) {
        try {
            String sql = "SELECT * FROM users WHERE id = ?";
            User user = jdbcTemplate.queryForObject(sql, new UserRowMapper(), id);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<User> findByEmail(String email) {
        try {
            String sql = "SELECT * FROM users WHERE email = ?";
            User user = jdbcTemplate.queryForObject(sql, new UserRowMapper(), email);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new UserRowMapper());
    }

    public List<User> findByNameContaining(String name) {
        String sql = "SELECT * FROM users WHERE name LIKE ? ORDER BY name";
        return jdbcTemplate.query(sql, new UserRowMapper(), "%" + name + "%");
    }

    @Transactional("mysqlTransactionManager")
    public boolean deleteById(String id) {
        String sql = "DELETE FROM users WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        return rowsAffected > 0;
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM users";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM users WHERE id = ?";
        Long count = jdbcTemplate.queryForObject(sql, Long.class, id);
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Long count = jdbcTemplate.queryForObject(sql, Long.class, email);
        return count != null && count > 0;
    }
}

package com.stadiumeats.dao.impl;

import com.stadiumeats.dao.UserDAO;
import com.stadiumeats.model.User;
import com.stadiumeats.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of the {@link UserDAO} interface.
 * <p>
 * This class provides concrete data-access operations for {@link User} entities
 * using plain JDBC through connections obtained from {@link ConnectionFactory}.
 * Each public method acquires its own connection via try-with-resources, ensuring
 * that database resources are properly released after every operation.
 * </p>
 *
 * @see UserDAO
 * @see User
 * @see ConnectionFactory
 */
public class UserDAOImpl implements UserDAO {

    /**
     * Maps a single row of the given {@link ResultSet} to a {@link User} object.
     *
     * @param rs the result set positioned on the row to map
     * @return a {@link User} populated with values from the current row
     * @throws SQLException if a database access error occurs
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        // passwordHash is set separately only when needed for auth
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setCreatedAt(rs.getString("created_at"));
        return u;
    }

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param id the unique identifier of the user to find
     * @return an {@link Optional} containing the {@link User} if found, or an empty {@code Optional} if no user exists with the given id
     * @throws SQLException if a database access error occurs
     */
    @Override
    public Optional<User> findById(Long id) throws SQLException {
        String sql = "SELECT id, username, email, password_hash, role, created_at FROM users WHERE id = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves all users from the database, ordered by their id.
     *
     * @return a list of all {@link User} entities; an empty list if no users exist
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<User> findAll() throws SQLException {
        String sql = "SELECT id, username, email, password_hash, role, created_at FROM users ORDER BY id";
        List<User> list = new ArrayList<>();
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Persists a new user in the database.
     * <p>
     * After successful insertion the generated primary key is set on the
     * returned {@link User} instance.
     * </p>
     *
     * @param user the {@link User} to persist; must not be {@code null}
     * @return the same {@link User} instance with its {@code id} populated
     * @throws SQLException if a database access error occurs or the insert fails
     */
    @Override
    public User save(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) user.setId(keys.getLong(1));
            }
        }
        return user;
    }

    /**
     * Updates an existing user's username, email, and role in the database.
     * <p>
     * The user is identified by its {@code id}. The password hash is not
     * modified by this method.
     * </p>
     *
     * @param user the {@link User} containing updated field values; its {@code id} must correspond to an existing record
     * @throws SQLException if a database access error occurs or the update fails
     */
    @Override
    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, email = ?, role = ? WHERE id = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole());
            ps.setLong(4, user.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes a user from the database by their unique identifier.
     *
     * @param id the unique identifier of the user to delete
     * @throws SQLException if a database access error occurs or the deletion fails
     */
    @Override
    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the {@link User} if found, or an empty {@code Optional} if no user exists with the given username
     * @throws SQLException if a database access error occurs
     */
    @Override
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, email, password_hash, role, created_at FROM users WHERE username = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves a user by their email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the {@link User} if found, or an empty {@code Optional} if no user exists with the given email
     * @throws SQLException if a database access error occurs
     */
    @Override
    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT id, username, email, password_hash, role, created_at FROM users WHERE email = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }
}

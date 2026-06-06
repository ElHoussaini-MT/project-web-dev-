package com.stadiumeats.dao.impl;

import com.stadiumeats.dao.MenuItemDAO;
import com.stadiumeats.model.MenuItem;
import com.stadiumeats.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of the {@link MenuItemDAO} interface.
 * <p>
 * This class provides concrete data-access operations for {@link MenuItem} entities
 * using plain JDBC through connections obtained from {@link ConnectionFactory}.
 * Each public method acquires its own connection via try-with-resources, ensuring
 * that database resources are properly released after every operation.
 * </p>
 *
 * @see MenuItemDAO
 * @see MenuItem
 * @see ConnectionFactory
 */
public class MenuItemDAOImpl implements MenuItemDAO {

    /**
     * Maps a single row of the given {@link ResultSet} to a {@link MenuItem} object.
     *
     * @param rs the result set positioned on the row to map
     * @return a {@link MenuItem} populated with values from the current row
     * @throws SQLException if a database access error occurs
     */
    private MenuItem mapRow(ResultSet rs) throws SQLException {
        MenuItem m = new MenuItem();
        m.setId(rs.getLong("id"));
        m.setName(rs.getString("name"));
        m.setDescription(rs.getString("description"));
        m.setPrice(rs.getBigDecimal("price"));
        m.setCategory(rs.getString("category"));
        m.setImageUrl(rs.getString("image_url"));
        m.setAvailable(rs.getBoolean("available"));
        return m;
    }

    /**
     * Retrieves a menu item by its unique identifier.
     *
     * @param id the unique identifier of the menu item to find
     * @return an {@link Optional} containing the {@link MenuItem} if found, or an empty {@code Optional} if no item exists with the given id
     * @throws SQLException if a database access error occurs
     */
    @Override
    public Optional<MenuItem> findById(Long id) throws SQLException {
        String sql = "SELECT id, name, description, price, category, image_url, available FROM menu_items WHERE id = ?";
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
     * Retrieves all menu items from the database, ordered by category and then by name.
     *
     * @return a list of all {@link MenuItem} entities; an empty list if none exist
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<MenuItem> findAll() throws SQLException {
        String sql = "SELECT id, name, description, price, category, image_url, available FROM menu_items ORDER BY category, name";
        List<MenuItem> list = new ArrayList<>();
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Retrieves all menu items that are currently marked as available,
     * ordered by category and then by name.
     *
     * @return a list of available {@link MenuItem} entities; an empty list if none are available
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<MenuItem> findAllAvailable() throws SQLException {
        String sql = "SELECT id, name, description, price, category, image_url, available FROM menu_items WHERE available = TRUE ORDER BY category, name";
        List<MenuItem> list = new ArrayList<>();
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /**
     * Retrieves all menu items belonging to the specified category, ordered by name.
     *
     * @param category the category name to filter by
     * @return a list of matching {@link MenuItem} entities; an empty list if none match
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<MenuItem> findByCategory(String category) throws SQLException {
        String sql = "SELECT id, name, description, price, category, image_url, available FROM menu_items WHERE category = ? ORDER BY name";
        List<MenuItem> list = new ArrayList<>();
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Persists a new menu item in the database.
     * <p>
     * After successful insertion the generated primary key is set on the
     * returned {@link MenuItem} instance.
     * </p>
     *
     * @param item the {@link MenuItem} to persist; must not be {@code null}
     * @return the same {@link MenuItem} instance with its {@code id} populated
     * @throws SQLException if a database access error occurs or the insert fails
     */
    @Override
    public MenuItem save(MenuItem item) throws SQLException {
        String sql = "INSERT INTO menu_items (name, description, price, category, image_url, available) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setBigDecimal(3, item.getPrice());
            ps.setString(4, item.getCategory());
            ps.setString(5, item.getImageUrl());
            ps.setBoolean(6, item.isAvailable());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) item.setId(keys.getLong(1));
            }
        }
        return item;
    }

    /**
     * Updates an existing menu item's name, description, price, category,
     * image URL, and availability flag in the database.
     *
     * @param item the {@link MenuItem} containing updated field values; its {@code id} must correspond to an existing record
     * @throws SQLException if a database access error occurs or the update fails
     */
    @Override
    public void update(MenuItem item) throws SQLException {
        String sql = "UPDATE menu_items SET name = ?, description = ?, price = ?, category = ?, image_url = ?, available = ? WHERE id = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setBigDecimal(3, item.getPrice());
            ps.setString(4, item.getCategory());
            ps.setString(5, item.getImageUrl());
            ps.setBoolean(6, item.isAvailable());
            ps.setLong(7, item.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes a menu item from the database by its unique identifier.
     *
     * @param id the unique identifier of the menu item to delete
     * @throws SQLException if a database access error occurs or the deletion fails
     */
    @Override
    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM menu_items WHERE id = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}

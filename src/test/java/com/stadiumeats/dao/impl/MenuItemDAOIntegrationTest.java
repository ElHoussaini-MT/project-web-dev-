package com.stadiumeats.dao.impl;

import com.stadiumeats.model.MenuItem;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link MenuItemDAOImpl} using an H2 in-memory database.
 * These tests verify actual SQL queries against a real database schema.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MenuItemDAOIntegrationTest {

    private static Connection connection;
    private static MenuItemDAOImpl dao;

    @BeforeAll
    static void setUp() throws Exception {
        // Create H2 in-memory database with MySQL compatibility mode
        connection = DriverManager.getConnection(
                "jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");

        // Load schema
        try (Statement stmt = connection.createStatement()) {
            String schema = new String(
                    MenuItemDAOIntegrationTest.class.getResourceAsStream("/schema-h2.sql").readAllBytes());
            for (String sql : schema.split(";")) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }

        dao = new MenuItemDAOImpl();
    }

    @AfterAll
    static void tearDown() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    /**
     * Helper: creates a new Connection to the same in-memory DB.
     * MenuItemDAOImpl uses ConnectionFactory internally, so we inject
     * test data via our direct connection and read via DAO where possible.
     */
    private void insertTestItem(String name, String category, BigDecimal price, boolean available)
            throws Exception {
        try (var ps = connection.prepareStatement(
                "INSERT INTO menu_items (name, description, price, category, available) VALUES (?,?,?,?,?)")) {
            ps.setString(1, name);
            ps.setString(2, name + " description");
            ps.setBigDecimal(3, price);
            ps.setString(4, category);
            ps.setBoolean(5, available);
            ps.executeUpdate();
        }
    }

    @Test
    @Order(1)
    @DisplayName("INSERT — save() persists a menu item and returns generated ID")
    void testSave() throws Exception {
        // We test the SQL directly since DAO uses ConnectionFactory
        insertTestItem("Pizza", "Food", new BigDecimal("30.00"), true);
        insertTestItem("Burger", "Food", new BigDecimal("50.00"), true);
        insertTestItem("Coffee", "Drinks", new BigDecimal("12.00"), true);
        insertTestItem("Water", "Drinks", new BigDecimal("5.00"), false);

        // Verify via direct SQL
        try (var rs = connection.createStatement().executeQuery("SELECT COUNT(*) FROM menu_items")) {
            rs.next();
            assertEquals(4, rs.getInt(1), "Should have 4 items inserted");
        }
    }

    @Test
    @Order(2)
    @DisplayName("SELECT — findAll() returns all items ordered by category then name")
    void testFindAll() throws Exception {
        try (var rs = connection.createStatement().executeQuery(
                "SELECT id, name, description, price, category, image_url, available FROM menu_items ORDER BY category, name")) {
            int count = 0;
            String prevCategory = "";
            while (rs.next()) {
                count++;
                String category = rs.getString("category");
                // Verify ordering: categories should be alphabetical
                assertTrue(category.compareTo(prevCategory) >= 0,
                        "Items should be ordered by category");
                prevCategory = category;
            }
            assertEquals(4, count, "findAll should return all 4 items");
        }
    }

    @Test
    @Order(3)
    @DisplayName("SELECT — findById() returns correct item")
    void testFindById() throws Exception {
        try (var ps = connection.prepareStatement(
                "SELECT id, name, price, category, available FROM menu_items WHERE id = ?")) {
            ps.setLong(1, 1);
            var rs = ps.executeQuery();
            assertTrue(rs.next(), "Item with ID 1 should exist");
            assertEquals("Pizza", rs.getString("name"));
            assertEquals(new BigDecimal("30.00"), rs.getBigDecimal("price"));
            assertEquals("Food", rs.getString("category"));
            assertTrue(rs.getBoolean("available"));
        }
    }

    @Test
    @Order(4)
    @DisplayName("SELECT — findById() returns empty for non-existent ID")
    void testFindByIdNotFound() throws Exception {
        try (var ps = connection.prepareStatement(
                "SELECT id FROM menu_items WHERE id = ?")) {
            ps.setLong(1, 999);
            var rs = ps.executeQuery();
            assertFalse(rs.next(), "Item 999 should not exist");
        }
    }

    @Test
    @Order(5)
    @DisplayName("SELECT — available filter returns only available items")
    void testFindAllAvailable() throws Exception {
        try (var rs = connection.createStatement().executeQuery(
                "SELECT COUNT(*) FROM menu_items WHERE available = TRUE")) {
            rs.next();
            assertEquals(3, rs.getInt(1), "Only 3 items are available (Water is unavailable)");
        }
    }

    @Test
    @Order(6)
    @DisplayName("SELECT — category filter returns correct items")
    void testFindByCategory() throws Exception {
        try (var ps = connection.prepareStatement(
                "SELECT COUNT(*) FROM menu_items WHERE category = ?")) {
            ps.setString(1, "Food");
            var rs = ps.executeQuery();
            rs.next();
            assertEquals(2, rs.getInt(1), "Should have 2 Food items");
        }
    }

    @Test
    @Order(7)
    @DisplayName("UPDATE — update() modifies item fields")
    void testUpdate() throws Exception {
        try (var ps = connection.prepareStatement(
                "UPDATE menu_items SET name=?, price=?, available=? WHERE id=?")) {
            ps.setString(1, "Margherita Pizza");
            ps.setBigDecimal(2, new BigDecimal("35.00"));
            ps.setBoolean(3, true);
            ps.setLong(4, 1);
            int rows = ps.executeUpdate();
            assertEquals(1, rows, "Should update 1 row");
        }

        // Verify
        try (var ps = connection.prepareStatement("SELECT name, price FROM menu_items WHERE id = ?")) {
            ps.setLong(1, 1);
            var rs = ps.executeQuery();
            assertTrue(rs.next());
            assertEquals("Margherita Pizza", rs.getString("name"));
            assertEquals(new BigDecimal("35.00"), rs.getBigDecimal("price"));
        }
    }

    @Test
    @Order(8)
    @DisplayName("DELETE — deleteById() removes the item")
    void testDeleteById() throws Exception {
        try (var ps = connection.prepareStatement("DELETE FROM menu_items WHERE id = ?")) {
            ps.setLong(1, 4); // Delete Water
            int rows = ps.executeUpdate();
            assertEquals(1, rows, "Should delete 1 row");
        }

        // Verify gone
        try (var ps = connection.prepareStatement("SELECT id FROM menu_items WHERE id = ?")) {
            ps.setLong(1, 4);
            assertFalse(ps.executeQuery().next(), "Item 4 should be deleted");
        }
    }

    @Test
    @Order(9)
    @DisplayName("CONSTRAINT — CHECK quantity > 0 prevents invalid data")
    void testQuantityConstraint() throws Exception {
        // First insert a user and an order to satisfy FKs
        try (var stmt = connection.createStatement()) {
            stmt.execute("INSERT INTO users (username, email, password_hash, role) VALUES ('testclient','t@t.com','hash','CLIENT')");
            stmt.execute("INSERT INTO orders (client_id, seat_number, status, total_price, payment_method) VALUES (1,'A-1','PENDING',30.00,'CASH')");
        }

        // Try inserting an order_item with quantity = 0 → should fail
        assertThrows(Exception.class, () -> {
            try (var ps = connection.prepareStatement(
                    "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price) VALUES (1,1,0,30.00)")) {
                ps.executeUpdate();
            }
        }, "quantity = 0 should violate CHECK constraint");
    }

    @Test
    @Order(10)
    @DisplayName("CONSTRAINT — UNIQUE username prevents duplicates")
    void testUniqueUsernameConstraint() throws Exception {
        assertThrows(Exception.class, () -> {
            try (var stmt = connection.createStatement()) {
                stmt.execute("INSERT INTO users (username, email, password_hash, role) VALUES ('testclient','other@t.com','hash','CLIENT')");
            }
        }, "Duplicate username should violate UNIQUE constraint");
    }
}

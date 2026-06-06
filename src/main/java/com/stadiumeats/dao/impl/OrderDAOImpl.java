package com.stadiumeats.dao.impl;

import com.stadiumeats.dao.OrderDAO;
import com.stadiumeats.model.Order;
import com.stadiumeats.model.OrderItem;
import com.stadiumeats.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of the {@link OrderDAO} interface.
 * <p>
 * This class provides concrete data-access operations for {@link Order} entities
 * and their associated {@link OrderItem} line items using plain JDBC through
 * connections obtained from {@link ConnectionFactory}. Most public methods
 * acquire their own connection via try-with-resources. The
 * {@link #saveWithItems(Order, List)} method manages an explicit transaction
 * with commit/rollback semantics to guarantee atomicity.
 * </p>
 *
 * @see OrderDAO
 * @see Order
 * @see OrderItem
 * @see ConnectionFactory
 */
public class OrderDAOImpl implements OrderDAO {

    /**
     * Maps a single row of the given {@link ResultSet} to an {@link Order} object.
     * <p>
     * This method does <em>not</em> load the associated order items; those are
     * populated separately via {@link #loadItems(Long)}.
     * </p>
     *
     * @param rs the result set positioned on the row to map
     * @return an {@link Order} populated with values from the current row
     * @throws SQLException if a database access error occurs
     */
    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setClientId(rs.getLong("client_id"));
        o.setClientUsername(rs.getString("client_username"));
        o.setSeatNumber(rs.getString("seat_number"));
        o.setStatus(rs.getString("status"));
        o.setTotalPrice(rs.getBigDecimal("total_price"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setCreatedAt(rs.getString("created_at"));
        return o;
    }

    /**
     * Loads all {@link OrderItem} line items associated with the given order.
     * <p>
     * The query joins the {@code order_items} table with {@code menu_items}
     * to include the menu item name in each returned {@link OrderItem}.
     * </p>
     *
     * @param orderId the unique identifier of the order whose items are to be loaded
     * @return a list of {@link OrderItem} entities; an empty list if the order has no items
     * @throws SQLException if a database access error occurs
     */
    private List<OrderItem> loadItems(Long orderId) throws SQLException {
        String sql = "SELECT oi.id, oi.order_id, oi.menu_item_id, mi.name AS menu_item_name, " +
                     "oi.quantity, oi.unit_price " +
                     "FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                     "WHERE oi.order_id = ?";
        List<OrderItem> items = new ArrayList<>();
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem oi = new OrderItem();
                    oi.setId(rs.getLong("id"));
                    oi.setOrderId(rs.getLong("order_id"));
                    oi.setMenuItemId(rs.getLong("menu_item_id"));
                    oi.setMenuItemName(rs.getString("menu_item_name"));
                    oi.setQuantity(rs.getInt("quantity"));
                    oi.setUnitPrice(rs.getBigDecimal("unit_price"));
                    items.add(oi);
                }
            }
        }
        return items;
    }

    /**
     * Executes the given SQL query and maps each resulting row to an {@link Order},
     * eagerly loading the associated {@link OrderItem} list for every order.
     *
     * @param sql    the SQL SELECT statement to execute
     * @param params the bind-parameter values to set on the {@link PreparedStatement}
     * @return a list of fully-populated {@link Order} entities; an empty list if no rows match
     * @throws SQLException if a database access error occurs
     */
    private List<Order> queryOrders(String sql, Object... params) throws SQLException {
        List<Order> list = new ArrayList<>();
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapRow(rs);
                    o.setItems(loadItems(o.getId()));
                    list.add(o);
                }
            }
        }
        return list;
    }

    private static final String BASE_SELECT =
        "SELECT o.id, o.client_id, u.username AS client_username, o.seat_number, " +
        "o.status, o.total_price, o.payment_method, " +
        "DATE_FORMAT(o.created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
        "FROM orders o JOIN users u ON o.client_id = u.id ";

    /**
     * Retrieves an order by its unique identifier, including its associated order items.
     *
     * @param id the unique identifier of the order to find
     * @return an {@link Optional} containing the {@link Order} if found, or an empty {@code Optional} if no order exists with the given id
     * @throws SQLException if a database access error occurs
     */
    @Override
    public Optional<Order> findById(Long id) throws SQLException {
        List<Order> result = queryOrders(BASE_SELECT + "WHERE o.id = ?", id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    /**
     * Retrieves all orders from the database, ordered by creation date descending.
     * Each order includes its associated order items.
     *
     * @return a list of all {@link Order} entities; an empty list if no orders exist
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<Order> findAll() throws SQLException {
        return queryOrders(BASE_SELECT + "ORDER BY o.created_at DESC");
    }

    /**
     * Retrieves all orders placed by the specified client, ordered by creation
     * date descending. Each order includes its associated order items.
     *
     * @param clientId the unique identifier of the client whose orders are to be retrieved
     * @return a list of matching {@link Order} entities; an empty list if the client has no orders
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<Order> findByClientId(Long clientId) throws SQLException {
        return queryOrders(BASE_SELECT + "WHERE o.client_id = ? ORDER BY o.created_at DESC", clientId);
    }

    /**
     * Retrieves all orders with the specified status, ordered by creation date ascending.
     * Each order includes its associated order items.
     *
     * @param status the order status to filter by (e.g. {@code "PENDING"}, {@code "COMPLETED"})
     * @return a list of matching {@link Order} entities; an empty list if none match
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<Order> findByStatus(String status) throws SQLException {
        return queryOrders(BASE_SELECT + "WHERE o.status = ? ORDER BY o.created_at ASC", status);
    }

    /**
     * Updates the status of an existing order.
     *
     * @param orderId the unique identifier of the order to update
     * @param status  the new status value to set (e.g. {@code "PENDING"}, {@code "IN_PROGRESS"}, {@code "COMPLETED"})
     * @throws SQLException if a database access error occurs or the update fails
     */
    @Override
    public void updateStatus(Long orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, orderId);
            ps.executeUpdate();
        }
    }

    /**
     * Persists a new order in the database <em>without</em> its associated items.
     * <p>
     * After successful insertion the generated primary key is set on the
     * returned {@link Order} instance. If the order's status is {@code null},
     * it defaults to {@code "PENDING"}.
     * </p>
     *
     * @param order the {@link Order} to persist; must not be {@code null}
     * @return the same {@link Order} instance with its {@code id} populated
     * @throws SQLException if a database access error occurs or the insert fails
     */
    @Override
    public Order save(Order order) throws SQLException {
        String sql = "INSERT INTO orders (client_id, seat_number, status, total_price, payment_method) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, order.getClientId());
            ps.setString(2, order.getSeatNumber());
            ps.setString(3, order.getStatus() != null ? order.getStatus() : "PENDING");
            ps.setBigDecimal(4, order.getTotalPrice());
            ps.setString(5, order.getPaymentMethod());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) order.setId(keys.getLong(1));
            }
        }
        return order;
    }

    /**
     * Persists a new order together with its line items inside a single database
     * transaction.
     * <p>
     * This method disables auto-commit, inserts the order header and all
     * associated {@link OrderItem} records via batch execution, and then
     * commits the transaction. If any {@link SQLException} is thrown during
     * the process, the entire transaction is rolled back and the exception is
     * re-thrown, ensuring atomicity. Auto-commit is restored in a
     * {@code finally} block regardless of the outcome.
     * </p>
     * <p>
     * The order's status is always set to {@code "PENDING"} upon insertion.
     * </p>
     *
     * @param order the {@link Order} header to persist; must not be {@code null}
     * @param items the list of {@link OrderItem} line items to insert alongside the order
     * @return the same {@link Order} instance with its {@code id} and {@code status} populated
     * @throws SQLException if a database access error occurs; the transaction is rolled back before re-throwing
     */
    @Override
    public Order saveWithItems(Order order, List<OrderItem> items) throws SQLException {
        String orderSql = "INSERT INTO orders (client_id, seat_number, status, total_price, payment_method) " +
                          "VALUES (?, ?, 'PENDING', ?, ?)";
        String itemSql  = "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection c = ConnectionFactory.getInstance().getConnection()) {
            c.setAutoCommit(false);
            try {
                long orderId;
                try (PreparedStatement ps = c.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, order.getClientId());
                    ps.setString(2, order.getSeatNumber());
                    ps.setBigDecimal(3, order.getTotalPrice());
                    ps.setString(4, order.getPaymentMethod());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getLong(1);
                    }
                }
                order.setId(orderId);
                order.setStatus("PENDING");

                try (PreparedStatement ps = c.prepareStatement(itemSql)) {
                    for (OrderItem oi : items) {
                        ps.setLong(1, orderId);
                        ps.setLong(2, oi.getMenuItemId());
                        ps.setInt(3, oi.getQuantity());
                        ps.setBigDecimal(4, oi.getUnitPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
        return order;
    }

    /**
     * Updates an existing order by delegating to {@link #updateStatus(Long, String)}.
     * <p>
     * Only the order's status is modified; other fields are not updated.
     * </p>
     *
     * @param order the {@link Order} whose status is to be updated
     * @throws SQLException if a database access error occurs or the update fails
     */
    @Override
    public void update(Order order) throws SQLException {
        updateStatus(order.getId(), order.getStatus());
    }

    /**
     * Deletes an order from the database by its unique identifier.
     *
     * @param id the unique identifier of the order to delete
     * @throws SQLException if a database access error occurs or the deletion fails
     */
    @Override
    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection c = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}

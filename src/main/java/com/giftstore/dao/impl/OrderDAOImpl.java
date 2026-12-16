
package com.giftstore.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.giftstore.dao.OrderDAO;
import com.giftstore.model.Order;
import com.giftstore.model.OrderItem;
import com.giftstore.util.DBConnection;

public class OrderDAOImpl implements OrderDAO {

    // Convert one database row into an Order object
    private Order mapRow(ResultSet rs) throws SQLException {

        Order order = new Order();

        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setPaymentMethod(rs.getString("payment_method"));

        order.setShippingName(rs.getString("shipping_name"));
        order.setShippingPhone(rs.getString("shipping_phone"));
        order.setShippingAddressLine(rs.getString("shipping_address_line"));
        order.setShippingCity(rs.getString("shipping_city"));
        order.setShippingState(rs.getString("shipping_state"));
        order.setShippingPincode(rs.getString("shipping_pincode"));

        return order;
    }

    // Validate required delivery information
    private void validateOrder(Order order) throws SQLException {

        if (order == null) {
            throw new SQLException("Order information is required.");
        }

        if (order.getUserId() <= 0) {
            throw new SQLException("A valid user ID is required.");
        }

        requireText(order.getShippingName(), "Shipping name");
        requireText(order.getShippingPhone(), "Shipping phone");
        requireText(order.getShippingAddressLine(), "Shipping address");
        requireText(order.getShippingCity(), "Shipping city");
        requireText(order.getShippingState(), "Shipping state");
        requireText(order.getShippingPincode(), "Shipping PIN code");
    }

    private void requireText(String value, String field)
            throws SQLException {

        if (value == null || value.isBlank()) {
            throw new SQLException(field + " is required.");
        }
    }

    // Place an order and update inventory in one transaction
    @Override
    public int placeOrder(Order order, List<OrderItem> items)
            throws SQLException {

        validateOrder(order);

        if (items == null || items.isEmpty()) {
            throw new SQLException(
                    "An order must contain at least one item.");
        }

        // Aggregate quantities and sort product IDs to lock
        // products in a consistent order.
        Map<Integer, Integer> quantities = new TreeMap<>();

        for (OrderItem item : items) {

            if (item == null || item.getProductId() <= 0
                    || item.getQuantity() <= 0) {
                throw new SQLException("Invalid order item.");
            }

            int productId = item.getProductId();
            int oldQuantity = quantities.getOrDefault(productId, 0);

            try {
                quantities.put(
                        productId,
                        Math.addExact(oldQuantity, item.getQuantity()));
            } catch (ArithmeticException e) {
                throw new SQLException(
                        "Requested product quantity is too large.", e);
            }
        }

        String lockSql =
                "SELECT price, stock_quantity, is_active "
              + "FROM products WHERE product_id = ? FOR UPDATE";

        String orderSql =
                "INSERT INTO orders "
              + "(user_id, total_amount, order_status, payment_method, "
              + "shipping_name, shipping_phone, shipping_address_line, "
              + "shipping_city, shipping_state, shipping_pincode) "
              + "VALUES (?, ?, 'PLACED', 'COD', ?, ?, ?, ?, ?, ?)";

        String itemSql =
                "INSERT INTO order_items "
              + "(order_id, product_id, quantity, unit_price) "
              + "VALUES (?, ?, ?, ?)";

        String stockSql =
                "UPDATE products "
              + "SET stock_quantity = stock_quantity - ? "
              + "WHERE product_id = ? "
              + "AND is_active = TRUE "
              + "AND stock_quantity >= ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                Map<Integer, BigDecimal> prices = new HashMap<>();

                // Lock products and verify availability.
                // The locking query must run inside this transaction.
                for (Map.Entry<Integer, Integer> entry
                        : quantities.entrySet()) {

                    int productId = entry.getKey();
                    int requestedQuantity = entry.getValue();

                    try (PreparedStatement ps =
                            con.prepareStatement(lockSql)) {

                        ps.setInt(1, productId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Product not found: " + productId);
                            }

                            if (!rs.getBoolean("is_active")) {
                                throw new SQLException(
                                        "Product is unavailable: "
                                        + productId);
                            }

                            int availableStock =
                                    rs.getInt("stock_quantity");

                            if (availableStock < requestedQuantity) {
                                throw new SQLException(
                                        "Insufficient stock for product: "
                                        + productId);
                            }

                            prices.put(
                                    productId,
                                    rs.getBigDecimal("price"));
                        }
                    }
                }

                // Calculate the total using current database prices,
                // never prices supplied by the browser.
                BigDecimal total = BigDecimal.ZERO;

                for (OrderItem item : items) {

                    BigDecimal price = prices.get(item.getProductId());

                    total = total.add(
                            price.multiply(
                                    BigDecimal.valueOf(item.getQuantity())));

                    item.setUnitPrice(price);
                }

                order.setTotalAmount(total);
                order.setOrderStatus("PLACED");
                order.setPaymentMethod("COD");

                int orderId;

                // Insert the order header.
                try (PreparedStatement ps = con.prepareStatement(
                        orderSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, order.getUserId());
                    ps.setBigDecimal(2, total);
                    ps.setString(3, order.getShippingName());
                    ps.setString(4, order.getShippingPhone());
                    ps.setString(5, order.getShippingAddressLine());
                    ps.setString(6, order.getShippingCity());
                    ps.setString(7, order.getShippingState());
                    ps.setString(8, order.getShippingPincode());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Failed to create the order.");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "No order ID was generated.");
                        }

                        orderId = keys.getInt(1);
                    }
                }

                // Insert each order item.
                try (PreparedStatement ps =
                        con.prepareStatement(itemSql)) {

                    for (OrderItem item : items) {

                        ps.setInt(1, orderId);
                        ps.setInt(2, item.getProductId());
                        ps.setInt(3, item.getQuantity());
                        ps.setBigDecimal(4, item.getUnitPrice());

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Failed to insert an order item.");
                        }

                        item.setOrderId(orderId);
                    }
                }

                // Reduce stock only if sufficient stock remains.
                try (PreparedStatement ps =
                        con.prepareStatement(stockSql)) {

                    for (Map.Entry<Integer, Integer> entry
                            : quantities.entrySet()) {

                        int quantity = entry.getValue();
                        int productId = entry.getKey();

                        ps.setInt(1, quantity);
                        ps.setInt(2, productId);
                        ps.setInt(3, quantity);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Stock update failed for product: "
                                    + productId);
                        }
                    }
                }

                // Commit only after every operation succeeds.
                con.commit();

                order.setOrderId(orderId);

                return orderId;

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    // Retrieve order history for a specific user
    @Override
    public List<Order> findByUserId(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new SQLException("A valid user ID is required.");
        }

        List<Order> orders = new ArrayList<>();

        String sql =
                "SELECT order_id, user_id, order_date, total_amount, "
              + "order_status, payment_method, shipping_name, "
              + "shipping_phone, shipping_address_line, shipping_city, "
              + "shipping_state, shipping_pincode "
              + "FROM orders WHERE user_id = ? "
              + "ORDER BY order_date DESC, order_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        }

        return orders;
    }
}

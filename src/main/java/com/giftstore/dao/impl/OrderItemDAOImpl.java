
package com.giftstore.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.giftstore.dao.OrderItemDAO;
import com.giftstore.model.OrderItem;
import com.giftstore.util.DBConnection;

public class OrderItemDAOImpl implements OrderItemDAO {

    @Override
    public List<OrderItem> findByOrderId(int orderId)
            throws SQLException {

        if (orderId <= 0) {
            throw new SQLException("A valid order ID is required.");
        }

        List<OrderItem> items = new ArrayList<>();

        String sql =
                "SELECT order_item_id, order_id, product_id, "
              + "quantity, unit_price "
              + "FROM order_items "
              + "WHERE order_id = ? "
              + "ORDER BY order_item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    OrderItem item = new OrderItem();

                    item.setOrderItemId(
                            rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));

                    items.add(item);
                }
            }
        }

        return items;
    }
}

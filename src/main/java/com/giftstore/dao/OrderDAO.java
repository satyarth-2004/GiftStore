
package com.giftstore.dao;

import java.sql.SQLException;
import java.util.List;
import com.giftstore.model.Order;
import com.giftstore.model.OrderItem;

public interface OrderDAO {

    int placeOrder(Order order, List<OrderItem> items)
            throws SQLException;

    List<Order> findByUserId(int userId) throws SQLException;
}

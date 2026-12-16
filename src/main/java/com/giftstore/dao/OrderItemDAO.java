
package com.giftstore.dao;

import java.sql.SQLException;
import java.util.List;
import com.giftstore.model.OrderItem;

public interface OrderItemDAO {

    List<OrderItem> findByOrderId(int orderId)
            throws SQLException;
}


package com.giftstore.dao;

import java.sql.SQLException;
import java.util.List;
import com.giftstore.model.Product;

public interface ProductDAO {

    List<Product> findAllActive() throws SQLException;

    Product findById(int productId) throws SQLException;

    int add(Product product) throws SQLException;

    boolean update(Product product) throws SQLException;

    boolean deactivate(int productId) throws SQLException;
}

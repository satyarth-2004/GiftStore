
package com.giftstore.test;

import java.sql.SQLException;
import java.util.List;

import com.giftstore.dao.impl.ProductDAOImpl;
import com.giftstore.model.Product;

public class ProductDAOTest {

    public static void main(String[] args) {

        ProductDAOImpl productDAO = new ProductDAOImpl();

        try {
            List<Product> products = productDAO.findAllActive();

            System.out.println("Database connection successful.");
            System.out.println("Products found: " + products.size());
            System.out.println("-----------------------------------");

            for (Product product : products) {
                System.out.println(
                        product.getProductId() + " | "
                        + product.getProductName() + " | Rs. "
                        + product.getPrice() + " | Stock: "
                        + product.getStockQuantity());
            }

        } catch (SQLException e) {
            System.out.println(
                    "Failed to retrieve products from the database.");
            e.printStackTrace();
        }
    }
}

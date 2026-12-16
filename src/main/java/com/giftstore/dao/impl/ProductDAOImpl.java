
package com.giftstore.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.giftstore.dao.ProductDAO;
import com.giftstore.model.Product;
import com.giftstore.util.DBConnection;

public class ProductDAOImpl implements ProductDAO {

    // Convert one database row into a Product object
    private Product mapRow(ResultSet rs) throws SQLException {

        Product product = new Product();

        product.setProductId(rs.getInt("product_id"));
        product.setProductName(rs.getString("product_name"));
        product.setDescription(rs.getString("description"));
        product.setCategory(rs.getString("category"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStockQuantity(rs.getInt("stock_quantity"));
        product.setImageUrl(rs.getString("image_url"));
        product.setActive(rs.getBoolean("is_active"));

        return product;
    }

    // Retrieve all active products
    @Override
    public List<Product> findAllActive() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT product_id, product_name, description, "
                + "category, price, stock_quantity, image_url, is_active "
                + "FROM products WHERE is_active = TRUE "
                + "ORDER BY product_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapRow(rs));
            }
        }

        return products;
    }

    // Find one active product by its ID
    @Override
    public Product findById(int productId) throws SQLException {

        String sql = "SELECT product_id, product_name, description, "
                + "category, price, stock_quantity, image_url, is_active "
                + "FROM products "
                + "WHERE product_id = ? AND is_active = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    // Insert a new product and return its generated ID
    @Override
    public int add(Product product) throws SQLException {

        String sql = "INSERT INTO products "
                + "(product_name, description, category, price, "
                + "stock_quantity, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, product.getProductName());
            ps.setString(2, product.getDescription());
            ps.setString(3, product.getCategory());
            ps.setBigDecimal(4, product.getPrice());
            ps.setInt(5, product.getStockQuantity());
            ps.setString(6, product.getImageUrl());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "Adding product failed; no rows were inserted.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    int productId = keys.getInt(1);

                    product.setProductId(productId);
                    product.setActive(true);

                    return productId;
                }
            }

            throw new SQLException(
                    "Adding product failed; no generated ID was returned.");
        }
    }

    // Update an existing product
    @Override
    public boolean update(Product product) throws SQLException {

        String sql = "UPDATE products SET "
                + "product_name = ?, description = ?, category = ?, "
                + "price = ?, stock_quantity = ?, image_url = ?, "
                + "is_active = ? WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getProductName());
            ps.setString(2, product.getDescription());
            ps.setString(3, product.getCategory());
            ps.setBigDecimal(4, product.getPrice());
            ps.setInt(5, product.getStockQuantity());
            ps.setString(6, product.getImageUrl());
            ps.setBoolean(7, product.isActive());
            ps.setInt(8, product.getProductId());

            return ps.executeUpdate() > 0;
        }
    }

    // Hide a product without deleting its historical order records
    @Override
    public boolean deactivate(int productId) throws SQLException {

        String sql = "UPDATE products "
                + "SET is_active = FALSE WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;
        }
    }
}

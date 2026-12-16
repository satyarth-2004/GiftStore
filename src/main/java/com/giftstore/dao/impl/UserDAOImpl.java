
package com.giftstore.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.giftstore.dao.UserDAO;
import com.giftstore.model.User;
import com.giftstore.util.DBConnection;

public class UserDAOImpl implements UserDAO {

    private static final String SELECT_USER_COLUMNS =
            "SELECT user_id, full_name, email, password_hash, "
          + "phone, address_line, city, state, pincode, "
          + "role, created_at FROM users ";

    // Convert one database row into a User object
    private User mapRow(ResultSet rs) throws SQLException {

        User user = new User();

        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setPhone(rs.getString("phone"));
        user.setAddressLine(rs.getString("address_line"));
        user.setCity(rs.getString("city"));
        user.setState(rs.getString("state"));
        user.setPincode(rs.getString("pincode"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(rs.getTimestamp("created_at"));

        return user;
    }

    // Register a new customer
    @Override
    public int register(User user) throws SQLException {

        if (user == null) {
            throw new SQLException("User information is required.");
        }

        if (user.getPasswordHash() == null
                || user.getPasswordHash().isBlank()) {
            throw new SQLException("Password hash is required.");
        }

        String sql = "INSERT INTO users "
                + "(full_name, email, password_hash, phone, "
                + "address_line, city, state, pincode, role) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'CUSTOMER')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getAddressLine());
            ps.setString(6, user.getCity());
            ps.setString(7, user.getState());
            ps.setString(8, user.getPincode());

            int affectedRows = ps.executeUpdate();

            if (affectedRows != 1) {
                throw new SQLException(
                        "Registration failed. User was not inserted.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    int userId = keys.getInt(1);

                    user.setUserId(userId);
                    user.setRole("CUSTOMER");

                    return userId;
                }
            }

            throw new SQLException(
                    "Registration succeeded, but no user ID was returned.");
        }
    }

    // Find a user by email address
    @Override
    public User findByEmail(String email) throws SQLException {

        String sql = SELECT_USER_COLUMNS + "WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    // Find a user by their ID
    @Override
    public User findById(int userId) throws SQLException {

        String sql = SELECT_USER_COLUMNS + "WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }
}

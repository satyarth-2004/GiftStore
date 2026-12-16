package com.giftstore.test;

import java.sql.SQLException;

import com.giftstore.dao.impl.UserDAOImpl;

public class UserDAOTest {

    public static void main(String[] args) {

        UserDAOImpl userDAO = new UserDAOImpl();

        try {
            if (userDAO.findByEmail(
                    "not-found@example.com") == null) {

                System.out.println(
                        "User lookup completed. No matching user found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
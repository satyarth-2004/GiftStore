
package com.giftstore.dao;

import java.sql.SQLException;
import com.giftstore.model.User;

public interface UserDAO {

    int register(User user) throws SQLException;

    User findByEmail(String email) throws SQLException;

    User findById(int userId) throws SQLException;
}

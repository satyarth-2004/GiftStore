
package com.giftstore.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

import com.giftstore.dao.impl.UserDAOImpl;
import com.giftstore.model.User;
import com.giftstore.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(RegisterServlet.class.getName());

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserDAOImpl userDAO = new UserDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession(false) != null
                && request.getSession(false).getAttribute("userId") != null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        showRegisterPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = value(request, "fullName");
        String email = value(request, "email")
                .toLowerCase(Locale.ROOT);
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String phone = value(request, "phone");
        String addressLine = value(request, "addressLine");
        String city = value(request, "city");
        String state = value(request, "state");
        String pincode = value(request, "pincode");

        String error = null;

        if (fullName.isBlank() || email.isBlank()
                || password == null || confirmPassword == null
                || password.isBlank() || phone.isBlank()
                || addressLine.isBlank() || city.isBlank()
                || state.isBlank() || pincode.isBlank()) {

            error = "Please fill in all required fields.";

        } else if (fullName.length() > 100
                || email.length() > 120
                || phone.length() > 15
                || addressLine.length() > 200
                || city.length() > 60
                || state.length() > 60
                || pincode.length() > 10) {

            error = "One or more fields exceed the allowed length.";

        } else if (!EMAIL_PATTERN.matcher(email).matches()) {

            error = "Please enter a valid email address.";

        } else if (!phone.matches("[0-9]{10}")) {

            error = "Enter a valid 10-digit mobile number.";

        } else if (!pincode.matches("[0-9]{6}")) {

            error = "Enter a valid 6-digit PIN code.";

        } else if (password.length() < 8) {

            error = "Password must contain at least 8 characters.";

        } else if (!password.equals(confirmPassword)) {

            error = "Passwords do not match.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            showRegisterPage(request, response);
            return;
        }

        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        user.setPhone(phone);
        user.setAddressLine(addressLine);
        user.setCity(city);
        user.setState(state);
        user.setPincode(pincode);

        try {
            userDAO.register(user);

            response.sendRedirect(
                    request.getContextPath() + "/login?registered=1");

        } catch (SQLException e) {

            // Temporary diagnostic logging
            System.err.println("=== GIFTSTORE REGISTRATION ERROR ===");
            System.err.println("SQL error code: " + e.getErrorCode());
            System.err.println("SQL state: " + e.getSQLState());
            e.printStackTrace();

            if (e.getErrorCode() == 1062) {
                request.setAttribute(
                        "error", "This email address is already registered.");
            } else {
                LOGGER.log(Level.SEVERE, "Registration failed.", e);
                request.setAttribute(
                        "error", "Registration failed. Please try again.");
            }

            showRegisterPage(request, response);
        }
    }

    private String value(HttpServletRequest request, String name) {
        String result = request.getParameter(name);
        return result == null ? "" : result.trim();
    }

    private void showRegisterPage(HttpServletRequest request,
                                  HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/register.jsp").forward(request, response);
    }
}

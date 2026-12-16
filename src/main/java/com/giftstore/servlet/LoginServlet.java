
package com.giftstore.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.giftstore.dao.impl.UserDAOImpl;
import com.giftstore.model.User;
import com.giftstore.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(LoginServlet.class.getName());

    private final UserDAOImpl userDAO = new UserDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null
                && session.getAttribute("userId") != null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        if ("1".equals(request.getParameter("registered"))) {
            request.setAttribute(
                    "message", "Account created successfully. Please log in.");
        }
        else if ("checkout".equals(request.getParameter("next"))) {
            request.setAttribute(
                    "message", "Please log in to continue to checkout.");
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {

            request.setAttribute(
                    "error", "Please enter your email and password.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        try {
            User user = userDAO.findByEmail(email);

            if (user == null
                    || !PasswordUtil.verifyPassword(
                            password, user.getPasswordHash())) {

                request.setAttribute(
                        "error", "Invalid email or password.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            String role = user.getRole();

            if (!"CUSTOMER".equals(role) && !"ADMIN".equals(role)) {
                request.setAttribute(
                        "error", "This account does not have a valid role.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            // Create/rotate the session ID after successful authentication.
            request.getSession(true);
            request.changeSessionId();

            HttpSession session = request.getSession(false);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getFullName());
            session.setAttribute("userRole", role);
            session.setMaxInactiveInterval(30 * 60);

            String next = request.getParameter("next");

            if ("checkout".equals(next)) {
                response.sendRedirect(
                        request.getContextPath() + "/checkout");

            } else if ("orders".equals(next)) {
                response.sendRedirect(
                        request.getContextPath() + "/orders");

            } else {
                response.sendRedirect(
                        request.getContextPath() + "/index.jsp");
            }

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Login database error.", e);

            request.setAttribute(
                    "error", "Login is temporarily unavailable. Please try again.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/login.jsp").forward(request, response);
        }
    }
}

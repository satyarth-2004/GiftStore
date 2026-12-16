
package com.giftstore.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.giftstore.dao.impl.OrderDAOImpl;
import com.giftstore.model.Order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/orders")
public class MyOrdersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(MyOrdersServlet.class.getName());

    private final OrderDAOImpl orderDAO = new OrderDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        Object value = session == null
                ? null : session.getAttribute("userId");

        if (!(value instanceof Number)) {
            response.sendRedirect(
                    request.getContextPath() + "/login?next=orders");
            return;
        }

        int userId = ((Number) value).intValue();

        try {
            List<Order> orders = orderDAO.findByUserId(userId);
            request.setAttribute("orders", orders);

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE,
                    "Unable to load order history.", e);

            request.setAttribute(
                    "error", "Unable to load your orders. Please try again.");

            request.setAttribute("orders", Collections.emptyList());
        }

        // Display the success message for the order just placed.
        if (Boolean.TRUE.equals(session.getAttribute("orderPlaced"))) {

            request.setAttribute("orderPlaced", Boolean.TRUE);
            request.setAttribute(
                    "lastOrderId", session.getAttribute("lastOrderId"));

            session.removeAttribute("orderPlaced");
            session.removeAttribute("lastOrderId");
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/my-orders.jsp").forward(request, response);
    }
}

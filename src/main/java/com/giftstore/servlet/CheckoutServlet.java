
package com.giftstore.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.giftstore.dao.impl.OrderDAOImpl;
import com.giftstore.dao.impl.ProductDAOImpl;
import com.giftstore.dao.impl.UserDAOImpl;
import com.giftstore.model.CartItem;
import com.giftstore.model.Order;
import com.giftstore.model.OrderItem;
import com.giftstore.model.Product;
import com.giftstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(CheckoutServlet.class.getName());

    private final UserDAOImpl userDAO = new UserDAOImpl();
    private final ProductDAOImpl productDAO = new ProductDAOImpl();
    private final OrderDAOImpl orderDAO = new OrderDAOImpl();

    private Integer getUserId(HttpSession session) {
        if (session == null) {
            return null;
        }

        Object value = session.getAttribute("userId");

        if (value instanceof Number) {
            return ((Number) value).intValue();
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> getCart(HttpSession session) {

        Object value = session.getAttribute("cart");

        if (value instanceof Map<?, ?>) {
            return (Map<Integer, Integer>) value;
        }

        Map<Integer, Integer> cart = new LinkedHashMap<>();
        session.setAttribute("cart", cart);

        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer userId = getUserId(session);

        if (userId == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login?next=checkout");
            return;
        }

        try {
            showCheckoutPage(request, response, userId);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to load checkout.", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load checkout. Please try again.");
        }
    }

    private void showCheckoutPage(HttpServletRequest request,
                                  HttpServletResponse response,
                                  int userId)
            throws ServletException, IOException, SQLException {

        HttpSession session = request.getSession(false);
        User user = userDAO.findById(userId);

        if (user == null) {
            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        Map<Integer, Integer> cart = getCart(session);

        if (cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        List<CartItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        Iterator<Map.Entry<Integer, Integer>> iterator =
                cart.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<Integer, Integer> entry = iterator.next();

            Integer productId = entry.getKey();
            Integer quantity = entry.getValue();

            if (productId == null || quantity == null || quantity <= 0) {
                iterator.remove();
                continue;
            }

            Product product = productDAO.findById(productId);

            if (product == null) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/cart?message=unavailable");
                return;
            }

            if (quantity > product.getStockQuantity()) {
                response.sendRedirect(
                        request.getContextPath() + "/cart?message=stock");
                return;
            }

            items.add(new CartItem(product, quantity));

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            total = total.add(subtotal);
        }

        if (items.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        request.setAttribute("user", user);
        request.setAttribute("checkoutItems", items);
        request.setAttribute("checkoutTotal", total);

        request.getRequestDispatcher(
                "/WEB-INF/views/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Integer userId = getUserId(session);

        if (userId == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login?next=checkout");
            return;
        }

        String name = value(request, "shippingName");
        String phone = value(request, "shippingPhone");
        String address = value(request, "shippingAddressLine");
        String city = value(request, "shippingCity");
        String state = value(request, "shippingState");
        String pincode = value(request, "shippingPincode");

        String error = null;

        if (name.isBlank() || phone.isBlank() || address.isBlank()
                || city.isBlank() || state.isBlank()
                || pincode.isBlank()) {

            error = "Please fill in every delivery field.";

        } else if (name.length() > 100 || phone.length() > 15
                || address.length() > 200 || city.length() > 60
                || state.length() > 60 || pincode.length() > 10) {

            error = "One or more delivery fields are too long.";

        } else if (!phone.matches("[0-9]{10}")) {

            error = "Enter a valid 10-digit mobile number.";

        } else if (!pincode.matches("[0-9]{6}")) {

            error = "Enter a valid 6-digit PIN code.";
        }

        if (error != null) {
            request.setAttribute("error", error);

            try {
                showCheckoutPage(request, response, userId);
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE,
                        "Unable to reload checkout.", e);
                response.sendError(500, "Unable to load checkout.");
            }

            return;
        }

        try {
            User user = userDAO.findById(userId);

            if (user == null) {
                session.invalidate();
                response.sendRedirect(
                        request.getContextPath() + "/login");
                return;
            }

            Map<Integer, Integer> cart = getCart(session);

            if (cart.isEmpty()) {
                response.sendRedirect(
                        request.getContextPath() + "/cart");
                return;
            }

            List<OrderItem> orderItems = new ArrayList<>();

            for (Map.Entry<Integer, Integer> entry
                    : cart.entrySet()) {

                OrderItem item = new OrderItem();
                item.setProductId(entry.getKey());
                item.setQuantity(entry.getValue());

                orderItems.add(item);
            }

            Order order = new Order();

            order.setUserId(userId);
            order.setShippingName(name);
            order.setShippingPhone(phone);
            order.setShippingAddressLine(address);
            order.setShippingCity(city);
            order.setShippingState(state);
            order.setShippingPincode(pincode);

            // The DAO calculates prices and saves the order
            // transactionally, including the stock updates.
            int orderId = orderDAO.placeOrder(order, orderItems);

            cart.clear();

            session.setAttribute("orderPlaced", Boolean.TRUE);
            session.setAttribute("lastOrderId", orderId);

            response.sendRedirect(
                    request.getContextPath() + "/orders");

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Unable to place order.", e);

            request.setAttribute(
                    "error",
                    "Could not place the order. Please check your cart and try again.");

            try {
                showCheckoutPage(request, response, userId);
            } catch (SQLException reloadError) {
                LOGGER.log(Level.SEVERE,
                        "Unable to reload checkout after an error.",
                        reloadError);
                response.sendError(500, "Unable to load checkout.");
            }
        }
    }

    private String value(HttpServletRequest request, String name) {
        String result = request.getParameter(name);
        return result == null ? "" : result.trim();
    }
}

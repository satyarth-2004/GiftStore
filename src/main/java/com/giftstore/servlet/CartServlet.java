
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

import com.giftstore.dao.impl.ProductDAOImpl;
import com.giftstore.model.CartItem;
import com.giftstore.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(CartServlet.class.getName());

    private final ProductDAOImpl productDAO = new ProductDAOImpl();

    // Get the cart from the session, creating it if necessary.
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

    // Display the cart and calculate its total.
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Map<Integer, Integer> cart = getCart(session);

        List<CartItem> cartItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        try {
            Iterator<Map.Entry<Integer, Integer>> iterator =
                    cart.entrySet().iterator();

            while (iterator.hasNext()) {

                Map.Entry<Integer, Integer> entry = iterator.next();

                Product product = productDAO.findById(entry.getKey());
                Integer quantity = entry.getValue();

                // Remove products that are no longer active.
                if (product == null || quantity == null || quantity <= 0) {
                    iterator.remove();
                    continue;
                }

                CartItem item = new CartItem(product, quantity);
                cartItems.add(item);

                BigDecimal subtotal = product.getPrice()
                        .multiply(BigDecimal.valueOf(quantity));

                total = total.add(subtotal);
            }

            request.setAttribute("cartItems", cartItems);
            request.setAttribute("cartTotal", total);

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Unable to load the shopping cart.", e);

            request.setAttribute(
                    "error", "Could not load your cart. Please try again.");

            request.setAttribute("cartItems", new ArrayList<CartItem>());
            request.setAttribute("cartTotal", BigDecimal.ZERO);
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/cart.jsp").forward(request, response);
    }

    // Add a product, update its quantity, or remove it.
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        Map<Integer, Integer> cart = getCart(session);

        String action = request.getParameter("action");
        int productId;
        Integer quantity = null;

        try {
            productId = Integer.parseInt(
                    request.getParameter("productId"));

            if (productId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException | NullPointerException e) {

            response.sendRedirect(
                    request.getContextPath() + "/cart?message=invalid");
            return;
        }

        if ("remove".equals(action)) {

            cart.remove(productId);

            response.sendRedirect(
                    request.getContextPath() + "/cart?message=removed");
            return;
        }

        if (!"add".equals(action) && !"update".equals(action)) {

            response.sendRedirect(
                    request.getContextPath() + "/cart?message=invalid");
            return;
        }

        if ("update".equals(action)) {
            try {
                quantity = Integer.parseInt(
                        request.getParameter("quantity"));

                if (quantity <= 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException | NullPointerException e) {

                response.sendRedirect(
                        request.getContextPath() + "/cart?message=invalid");
                return;
            }
        }

        try {
            Product product = productDAO.findById(productId);

            if (product == null) {
                response.sendRedirect(
                        request.getContextPath() + "/cart?message=unavailable");
                return;
            }

            int newQuantity;

            if ("add".equals(action)) {

                int currentQuantity = cart.getOrDefault(productId, 0);

                if (currentQuantity == Integer.MAX_VALUE) {
                    response.sendRedirect(
                            request.getContextPath() + "/cart?message=invalid");
                    return;
                }

                newQuantity = currentQuantity + 1;

            } else {
                newQuantity = quantity;
            }

            if (newQuantity > product.getStockQuantity()) {

                response.sendRedirect(
                        request.getContextPath() + "/cart?message=stock");
                return;
            }

            if (newQuantity < 1) {

                response.sendRedirect(
                        request.getContextPath() + "/cart?message=invalid");
                return;
            }

            cart.put(productId, newQuantity);

            response.sendRedirect(
                    request.getContextPath() + "/cart?message=updated");

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Unable to update the shopping cart.", e);

            response.sendRedirect(
                    request.getContextPath() + "/cart?message=error");
        }
    }
}

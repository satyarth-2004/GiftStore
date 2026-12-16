
package com.giftstore.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.giftstore.dao.impl.ProductDAOImpl;
import com.giftstore.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(ProductServlet.class.getName());

    private final ProductDAOImpl productDAO = new ProductDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<Product> products = productDAO.findAllActive();

            request.setAttribute("products", products);

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE,
                    "Could not load products from the database.", e);

            request.setAttribute(
                    "error", "Products are temporarily unavailable.");

            request.setAttribute("products",
                    Collections.<Product>emptyList());
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/products.jsp").forward(request, response);
    }
}

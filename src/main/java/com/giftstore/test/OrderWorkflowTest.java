
package com.giftstore.test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.giftstore.dao.impl.OrderDAOImpl;
import com.giftstore.dao.impl.OrderItemDAOImpl;
import com.giftstore.dao.impl.ProductDAOImpl;
import com.giftstore.dao.impl.UserDAOImpl;
import com.giftstore.model.Order;
import com.giftstore.model.OrderItem;
import com.giftstore.model.Product;
import com.giftstore.model.User;
import com.giftstore.util.PasswordUtil;

public class OrderWorkflowTest {

    private static final String TEST_EMAIL =
            "giftstore.order.test@example.com";

    private static final String TEST_PASSWORD =
            "GiftStoreTest@123";

    public static void main(String[] args) {

        try {
            // 1. Find or create a test customer
            UserDAOImpl userDAO = new UserDAOImpl();

            User user = userDAO.findByEmail(TEST_EMAIL);

            if (user == null) {

                user = new User();

                user.setFullName("GiftStore Test Customer");
                user.setEmail(TEST_EMAIL);
                user.setPasswordHash(
                        PasswordUtil.hashPassword(TEST_PASSWORD));
                user.setPhone("9876543210");
                user.setAddressLine("12 Sample Road");
                user.setCity("Bhopal");
                user.setState("Madhya Pradesh");
                user.setPincode("462001");

                int userId = userDAO.register(user);
                user.setUserId(userId);

                System.out.println("Test customer created.");
            } else {

                if (!PasswordUtil.verifyPassword(
                        TEST_PASSWORD, user.getPasswordHash())) {

                    throw new IllegalStateException(
                            "The test email already exists with a "
                          + "different password hash. Use another "
                          + "test email address.");
                }

                System.out.println("Using existing test customer.");
            }

            // 2. Find two active products with available stock
            ProductDAOImpl productDAO = new ProductDAOImpl();

            List<Product> availableProducts =
                    productDAO.findAllActive();

            Product firstProduct = null;
            Product secondProduct = null;

            for (Product product : availableProducts) {

                if (product.getStockQuantity() <= 0) {
                    continue;
                }

                if (firstProduct == null) {
                    firstProduct = product;

                } else if (product.getProductId()
                        != firstProduct.getProductId()) {

                    secondProduct = product;
                    break;
                }
            }

            if (firstProduct == null || secondProduct == null) {
                throw new IllegalStateException(
                        "At least two active products with stock "
                      + "are required for this test.");
            }

            int firstStockBefore =
                    firstProduct.getStockQuantity();

            int secondStockBefore =
                    secondProduct.getStockQuantity();

            // 3. Prepare an order
            Order order = new Order();

            order.setUserId(user.getUserId());

            order.setShippingName(user.getFullName());
            order.setShippingPhone(user.getPhone());
            order.setShippingAddressLine(user.getAddressLine());
            order.setShippingCity(user.getCity());
            order.setShippingState(user.getState());
            order.setShippingPincode(user.getPincode());

            // 4. Add two different products
            List<OrderItem> items = new ArrayList<>();

            OrderItem firstItem = new OrderItem();
            firstItem.setProductId(firstProduct.getProductId());
            firstItem.setQuantity(1);
            items.add(firstItem);

            OrderItem secondItem = new OrderItem();
            secondItem.setProductId(secondProduct.getProductId());
            secondItem.setQuantity(1);
            items.add(secondItem);

            // 5. Place the order using the DAO
            OrderDAOImpl orderDAO = new OrderDAOImpl();

            int orderId = orderDAO.placeOrder(order, items);

            System.out.println("Order placed successfully.");
            System.out.println("Order ID: " + orderId);
            System.out.println(
                    "Order total: Rs. " + order.getTotalAmount());

            // 6. Verify the order total
            BigDecimal expectedTotal =
                    firstProduct.getPrice()
                            .add(secondProduct.getPrice());

            if (order.getTotalAmount().compareTo(expectedTotal) != 0) {
                throw new IllegalStateException(
                        "Order total does not match product prices.");
            }

            // 7. Verify that the order and its two items were saved
            boolean orderFound = false;

            for (Order savedOrder :
                    orderDAO.findByUserId(user.getUserId())) {

                if (savedOrder.getOrderId() == orderId) {
                    orderFound = true;
                    break;
                }
            }

            if (!orderFound) {
                throw new IllegalStateException(
                        "The order was not found in order history.");
            }

            OrderItemDAOImpl orderItemDAO =
                    new OrderItemDAOImpl();

            List<OrderItem> savedItems =
                    orderItemDAO.findByOrderId(orderId);

            if (savedItems.size() != 2) {
                throw new IllegalStateException(
                        "Expected two saved order items.");
            }

            // 8. Verify that product stock decreased by one each
            Product firstAfter =
                    productDAO.findById(firstProduct.getProductId());

            Product secondAfter =
                    productDAO.findById(secondProduct.getProductId());

            if (firstAfter == null
                    || firstAfter.getStockQuantity()
                            != firstStockBefore - 1) {

                throw new IllegalStateException(
                        "Stock verification failed for the first product.");
            }

            if (secondAfter == null
                    || secondAfter.getStockQuantity()
                            != secondStockBefore - 1) {

                throw new IllegalStateException(
                        "Stock verification failed for the second product.");
            }

            // 9. All checks have passed
            System.out.println("Saved order items: " + savedItems.size());
            System.out.println("Order history: verified.");
            System.out.println("Stock updates: verified.");
            System.out.println("ALL ORDER WORKFLOW TESTS PASSED.");

        } catch (SQLException e) {

            System.err.println(
                    "A database error occurred during testing.");
            e.printStackTrace();

        } catch (IllegalStateException e) {

            System.err.println("Test verification failed.");
            e.printStackTrace();
        }
    }
}

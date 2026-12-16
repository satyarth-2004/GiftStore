
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Checkout - GiftStore</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

<header class="site-header">
    <a href="<%= request.getContextPath() %>/index.jsp"
       class="brand">GiftStore 🎁</a>

    <nav>
        <a href="<%= request.getContextPath() %>/products">Browse Gifts</a>
        <a href="<%= request.getContextPath() %>/cart">My Cart</a>
        <a href="<%= request.getContextPath() %>/orders">My Orders</a>
    </nav>
</header>

<main class="products-container">

    <h1>Checkout</h1>

    <c:if test="${not empty requestScope.error}">
        <p class="error">
            <c:out value="${requestScope.error}"/>
        </p>
    </c:if>

    <section class="checkout-panel">
        <h2>Order Summary</h2>

        <table class="checkout-table">
            <thead>
                <tr>
                    <th>Gift</th>
                    <th>Price</th>
                    <th>Quantity</th>
                    <th>Subtotal</th>
                </tr>
            </thead>

            <tbody>
                <c:forEach var="item" items="${checkoutItems}">
                    <tr>
                        <td>
                            <c:out value="${item.product.productName}"/>
                        </td>
                        <td>
                            ₹<c:out value="${item.product.price}"/>
                        </td>
                        <td>
                            <c:out value="${item.quantity}"/>
                        </td>
                        <td>
                            ₹<c:out
                                value="${item.product.price * item.quantity}"/>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <h2 class="checkout-total">
            Total: ₹<c:out value="${checkoutTotal}"/>
        </h2>
    </section>

    <section class="checkout-panel">
        <h2>Delivery Details</h2>

        <form action="${pageContext.request.contextPath}/checkout"
              method="post">

            <label for="shippingName">Recipient name</label>
            <input type="text" id="shippingName"
                   name="shippingName" maxlength="100"
                   value="<c:out value='${user.fullName}'/>"
                   autocomplete="name" required>

            <label for="shippingPhone">Mobile number</label>
            <input type="tel" id="shippingPhone"
                   name="shippingPhone" maxlength="10"
                   pattern="[0-9]{10}"
                   value="<c:out value='${user.phone}'/>"
                   autocomplete="tel" required>

            <label for="shippingAddressLine">Delivery address</label>
            <input type="text" id="shippingAddressLine"
                   name="shippingAddressLine" maxlength="200"
                   value="<c:out value='${user.addressLine}'/>"
                   autocomplete="street-address" required>

            <label for="shippingCity">City</label>
            <input type="text" id="shippingCity"
                   name="shippingCity" maxlength="60"
                   value="<c:out value='${user.city}'/>"
                   autocomplete="address-level2" required>

            <label for="shippingState">State</label>
            <input type="text" id="shippingState"
                   name="shippingState" maxlength="60"
                   value="<c:out value='${user.state}'/>"
                   autocomplete="address-level1" required>

            <label for="shippingPincode">PIN code</label>
            <input type="text" id="shippingPincode"
                   name="shippingPincode" maxlength="6"
                   pattern="[0-9]{6}"
                   value="<c:out value='${user.pincode}'/>"
                   autocomplete="postal-code" required>

            <h3>Payment Method</h3>
            <p>Cash on Delivery (COD)</p>

            <button type="submit">Place Order</button>

        </form>

        <p>
            <a href="<%= request.getContextPath() %>/cart">
                Return to Cart
            </a>
        </p>
    </section>

</main>

</body>
</html>

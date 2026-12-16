
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>My Orders - GiftStore</title>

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

    <h1>My Orders</h1>

    <c:if test="${requestScope.orderPlaced}">
        <p class="success">
            Your order was placed successfully!
            Order ID:
            <c:out value="${requestScope.lastOrderId}"/>
        </p>
    </c:if>

    <c:if test="${not empty requestScope.error}">
        <p class="error">
            <c:out value="${requestScope.error}"/>
        </p>
    </c:if>

    <c:choose>

        <c:when test="${not empty orders}">

            <section class="orders-list">

                <c:forEach var="order" items="${orders}">

                    <article class="order-card">

                        <h2>
                            Order #<c:out value="${order.orderId}"/>
                        </h2>

                        <p>
                            Date:
                            <c:out value="${order.orderDate}"/>
                        </p>

                        <p>
                            Total:
                            ₹<c:out value="${order.totalAmount}"/>
                        </p>

                        <p>
                            Payment:
                            <c:out value="${order.paymentMethod}"/>
                        </p>

                        <p>
                            Status:
                            <c:out value="${order.orderStatus}"/>
                        </p>

                    </article>

                </c:forEach>

            </section>

        </c:when>

        <c:otherwise>

            <section class="card">
                <h2>No orders yet</h2>
                <p>Your placed orders will appear here.</p>

                <a class="button"
                   href="<%= request.getContextPath() %>/products">
                    Browse Gifts
                </a>
            </section>

        </c:otherwise>

    </c:choose>

</main>

</body>
</html>

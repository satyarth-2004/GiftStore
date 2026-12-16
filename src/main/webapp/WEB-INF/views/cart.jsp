
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Shopping Cart - GiftStore</title>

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
    </nav>
</header>

<main class="products-container">

    <h1>My Shopping Cart</h1>

    <c:choose>
        <c:when test="${param.message == 'updated'}">
            <p class="success">Cart updated successfully.</p>
        </c:when>
        <c:when test="${param.message == 'removed'}">
            <p class="success">Product removed from your cart.</p>
        </c:when>
        <c:when test="${param.message == 'stock'}">
            <p class="error">
                Requested quantity exceeds available stock.
            </p>
        </c:when>
        <c:when test="${param.message == 'unavailable'}">
            <p class="error">
                This product is no longer available.
            </p>
        </c:when>
        <c:when test="${param.message == 'invalid'}">
            <p class="error">Invalid product or quantity.</p>
        </c:when>
        <c:when test="${param.message == 'error'}">
            <p class="error">
                Could not update the cart. Please try again.
            </p>
        </c:when>
    </c:choose>

    <c:if test="${not empty requestScope.error}">
        <p class="error">
            <c:out value="${requestScope.error}"/>
        </p>
    </c:if>

    <c:choose>

        <c:when test="${not empty cartItems}">

            <section class="cart-list">

                <c:forEach var="item" items="${cartItems}">

                    <article class="cart-item">

                        <div class="cart-product">
                            <h2>
                                <c:out value="${item.product.productName}"/>
                            </h2>

                            <p>
                                Price: ₹<c:out value="${item.product.price}"/>
                            </p>

                            <p>
                                Available stock:
                                <c:out value="${item.product.stockQuantity}"/>
                            </p>

                            <p class="product-price">
                                Subtotal: ₹<c:out
                                    value="${item.product.price * item.quantity}"/>
                            </p>
                        </div>

                        <div class="cart-actions">

                            <form action="${pageContext.request.contextPath}/cart"
                                  method="post">

                                <input type="hidden" name="action"
                                       value="update">

                                <input type="hidden" name="productId"
                                       value="${item.product.productId}">

                                <label for="quantity-${item.product.productId}">
                                    Quantity
                                </label>

                                <input type="number"
                                       id="quantity-${item.product.productId}"
                                       name="quantity"
                                       min="1"
                                       max="${item.product.stockQuantity}"
                                       value="${item.quantity}"
                                       required>

                                <button type="submit">Update</button>
                            </form>

                            <form action="${pageContext.request.contextPath}/cart"
                                  method="post">

                                <input type="hidden" name="action"
                                       value="remove">

                                <input type="hidden" name="productId"
                                       value="${item.product.productId}">

                                <button type="submit"
                                        class="remove-button">
                                    Remove
                                </button>
                            </form>

                        </div>

                    </article>

                </c:forEach>

            </section>

            <section class="cart-summary">
                <h2>
                    Total: ₹<c:out value="${cartTotal}"/>
                </h2>

                <p>
                    <a class="button"
                       href="<%= request.getContextPath() %>/products">
                        Continue Shopping
                    </a>
                </p>
                
				<p>
				    <a class="button"
				       href="<%= request.getContextPath() %>/checkout">
				        Proceed to Checkout
				    </a>
				</p>
				
				<p>
				    <a href="<%= request.getContextPath() %>/orders">
				        My Orders
				    </a>
				</p>
                

                <p>
                    Checkout will be available in the next step.
                </p>
            </section>

        </c:when>

        <c:otherwise>

            <section class="card">
                <h2>Your cart is empty.</h2>

                <p>Add some gifts to get started.</p>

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

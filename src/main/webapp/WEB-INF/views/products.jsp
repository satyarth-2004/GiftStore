
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Our Gifts - GiftStore</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

<header class="site-header">
    <a href="<%= request.getContextPath() %>/index.jsp"
       class="brand">GiftStore 🎁</a>

    <nav>
        <a href="<%= request.getContextPath() %>/index.jsp">Home</a>
        <a href="<%= request.getContextPath() %>/products">Browse Gifts</a>
        <a href="<%= request.getContextPath() %>/cart">My Cart</a>

        <c:choose>
            <c:when test="${not empty sessionScope.userId}">
                <form action="${pageContext.request.contextPath}/logout"method="post" class="nav-form"><button type="submit" class="nav-button">Logout</button>
                </form>
            </c:when>

            <c:otherwise>
                <a href="<%= request.getContextPath() %>/login">Login</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>

<main class="products-container">

    <section class="catalogue-heading">
        <h1>Find the Perfect Gift</h1>
        <p>Thoughtful gifts for birthdays, anniversaries and festivals.</p>
    </section>

    <c:if test="${not empty requestScope.error}">
        <p class="error"><c:out value="${requestScope.error}"/></p>
    </c:if>

    <c:choose>

        <c:when test="${not empty products}">

            <section class="product-grid">

                <c:forEach var="product" items="${products}">

                    <article class="product-card">

                        <div class="product-image" aria-hidden="true">
                            🎁
                        </div>

                        <div class="product-details">

                            <span class="product-category">
                                <c:out value="${product.category}"/>
                            </span>

                            <h2>
                                <c:out value="${product.productName}"/>
                            </h2>

                            <p class="product-description">
                                <c:out value="${product.description}"/>
                            </p>

                            <p class="product-price">
                                ₹<c:out value="${product.price}"/>
                            </p>

                            <c:choose>
                                <c:when test="${product.stockQuantity > 0}">
                                    <p class="stock-available">
                                        In stock
                                    </p>
                                </c:when>

                                <c:otherwise>
                                    <p class="stock-unavailable">
                                        Out of stock
                                    </p>
                                </c:otherwise>
                            </c:choose>
                            
                            
							<c:if test="${product.stockQuantity > 0}">
							    <form action="${pageContext.request.contextPath}/cart"
							          method="post"><input type="hidden" name="action" value="add">
							            <input type="hidden" name="productId"
							               value="${product.productId}">
							
							        <button type="submit">Add to Cart</button>
							    </form>
							</c:if>
                            

                        </div>

                    </article>

                </c:forEach>

            </section>

        </c:when>

        <c:otherwise>

            <p class="empty-message">
                No gifts are available at the moment.
            </p>

        </c:otherwise>

    </c:choose>

</main>

<footer class="site-footer">
    <p>GiftStore - Make every occasion special.</p>
</footer>

</body>
</html>


<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>GiftStore - Home</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>

<header class="site-header">

    <a href="<%= request.getContextPath() %>/index.jsp"
       class="brand">GiftStore 🎁</a>

    <nav>
        <a href="<%= request.getContextPath() %>/products">
            Browse Gifts
        </a>

        <a href="<%= request.getContextPath() %>/cart">
            My Cart
        </a>

        <c:choose>

            <c:when test="${not empty sessionScope.userId}">

                <a href="<%= request.getContextPath() %>/orders">
                    My Orders
                </a>

                <form action="<%= request.getContextPath() %>/logout"
                      method="post" class="nav-form">

                    <button type="submit" class="nav-button">
                        Logout
                    </button>

                </form>

            </c:when>

            <c:otherwise>

                <a href="<%= request.getContextPath() %>/login">
                    Login
                </a>

                <a href="<%= request.getContextPath() %>/register">
                    Create Account
                </a>

            </c:otherwise>

        </c:choose>
    </nav>

</header>

<main class="container">

    <section class="card">

        <h1>GiftStore 🎁</h1>

        <p>
            Find thoughtful gifts for birthdays, anniversaries
            and special occasions.
        </p>

        <c:if test="${param.logout == '1'}">
            <p class="success">
                You have been logged out successfully.
            </p>
        </c:if>

        <c:choose>

            <c:when test="${not empty sessionScope.userId}">

                <h2>
                    Welcome,
                    <c:out value="${sessionScope.userName}"/>!
                </h2>

                <p>
                    Explore our gifts, manage your cart,
                    or view your previous orders.
                </p>

                <div class="actions">

                    <a class="button"
                       href="<%= request.getContextPath() %>/products">
                        Browse Gifts
                    </a>

                    <a class="button secondary"
                       href="<%= request.getContextPath() %>/cart">
                        My Cart
                    </a>

                    <a class="button secondary"
                       href="<%= request.getContextPath() %>/orders">
                        My Orders
                    </a>

                </div>

            </c:when>

            <c:otherwise>

                <p>
                    Create an account or log in to enjoy
                    your gift-shopping experience.
                </p>

                <div class="actions">

                    <a class="button"
                       href="<%= request.getContextPath() %>/products">
                        Browse Gifts
                    </a>

                    <a class="button secondary"
                       href="<%= request.getContextPath() %>/login">
                        Customer Login
                    </a>

                    <a class="button secondary"
                       href="<%= request.getContextPath() %>/register">
                        Create Account
                    </a>

                </div>

            </c:otherwise>

        </c:choose>

    </section>

</main>

<footer class="site-footer">
    <p>GiftStore - Make every occasion special.</p>
</footer>

</body>
</html>

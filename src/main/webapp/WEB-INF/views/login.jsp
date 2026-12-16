
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Customer Login - GiftStore</title>
    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <main class="container">
        <section class="card">
            <h1>Customer Login</h1>
            <p>Welcome back to GiftStore.</p>

            <p class="error">${requestScope.error}</p>
            <p class="success">${requestScope.message}</p>

            <form action="<%= request.getContextPath() %>/login"
                  method="post">
                  <input type="hidden" name="next"
       value="<c:out value='${param.next}'/>">
                <label for="email">Email address</label>
                <input type="email" id="email" name="email"
                       maxlength="120" autocomplete="email" required>

                <label for="password">Password</label>
                <input type="password" id="password" name="password"
                       autocomplete="current-password" required>

                <button type="submit">Login</button>
            </form>

            <p>
                New customer?
                <a href="<%= request.getContextPath() %>/register">
                    Create an account
                </a>
            </p>

            <a href="<%= request.getContextPath() %>/index.jsp">
                Back to Home
            </a>
        </section>
    </main>
</body>
</html>

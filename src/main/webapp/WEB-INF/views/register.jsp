
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Create Account - GiftStore</title>
    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <main class="container">
        <section class="card">
            <h1>Create Your Account</h1>
            <p>Register to start shopping for gifts.</p>

            <p class="error">${requestScope.error}</p>

            <form action="<%= request.getContextPath() %>/register"
                  method="post">
                <label for="fullName">Full name</label>
                <input type="text" id="fullName" name="fullName"
                       maxlength="100" autocomplete="name" required>

                <label for="email">Email address</label>
                <input type="email" id="email" name="email"
                       maxlength="120" autocomplete="email" required>

                <label for="password">Password</label>
                <input type="password" id="password" name="password"
                       minlength="8" autocomplete="new-password" required>

                <label for="confirmPassword">Confirm password</label>
                <input type="password" id="confirmPassword"
                       name="confirmPassword"
                       minlength="8" autocomplete="new-password" required>

                <label for="phone">Indian mobile number</label>
                <input type="tel" id="phone" name="phone"
                       pattern="[0-9]{10}" maxlength="10"
                       title="Enter a 10-digit mobile number"
                       autocomplete="tel" required>

                <label for="addressLine">Address</label>
                <input type="text" id="addressLine" name="addressLine"
                       maxlength="200" autocomplete="street-address" required>

                <label for="city">City</label>
                <input type="text" id="city" name="city"
                       maxlength="60" autocomplete="address-level2" required>

                <label for="state">State</label>
                <input type="text" id="state" name="state"
                       maxlength="60" autocomplete="address-level1" required>

                <label for="pincode">PIN code</label>
                <input type="text" id="pincode" name="pincode"
                       pattern="[0-9]{6}" maxlength="6"
                       title="Enter a 6-digit PIN code"
                       autocomplete="postal-code" required>

                <button type="submit">Register</button>
            </form>

            <p>
                Already registered?
                <a href="<%= request.getContextPath() %>/login">
                    Login here
                </a>
            </p>

            <a href="<%= request.getContextPath() %>/index.jsp">
                Back to Home
            </a>
        </section>
    </main>
</body>
</html>

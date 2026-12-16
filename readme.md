
# GiftStore - Online Gift Shopping Application

## About the Project

GiftStore is an online gift-shopping web application developed using Java and MySQL. It allows customers to browse gifts, manage their shopping cart, place orders and view their order history.

## Technologies Used

- Java
- JSP
- Servlets
- JDBC
- MySQL
- HTML
- CSS
- Apache Tomcat
- Maven

## Features

- User Registration and Login
- Product Browsing
- Shopping Cart Management
- Update and Remove Cart Items
- Order Placement (Cash on Delivery)
- Order History
- Database Connectivity using JDBC

## Project Structure

- `src/main/java` - Java source code
- `src/main/resources` - Application configuration
- `src/main/webapp` - JSP pages and CSS
- `pom.xml` - Maven dependencies and configuration

## Database

Database Name: `gift_store`

Main Tables:
- users
- products
- orders
- order_items

## How to Run

1. Clone or download this repository.
2. Import the project into Eclipse as an existing Maven project.
3. Create the MySQL database and required tables.
4. Copy `db.properties.example` to `db.properties` inside `src/main/resources`.
5. Enter your local MySQL credentials in `db.properties`.
6. Update Maven dependencies.
7. Configure Apache Tomcat.
8. Run the application on the server.

## Author

Satyarth Verma

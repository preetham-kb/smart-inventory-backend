# Smart Inventory and Order Management System

An industry-style Spring Boot backend for managing products, suppliers, inventory stock movements, purchase orders, customer orders, reports, and secure role-based access.

This project is designed as a resume-ready backend system for Java fresher roles. It goes beyond basic CRUD by implementing real business workflows such as stock-in, stock-out, purchase order receiving, customer order stock deduction, low-stock detection, dashboard reporting, JWT authentication, and role-based authorization.

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Web
- Spring Security with JWT
- Spring Data JPA / Hibernate
- H2 database for quick local testing
- MySQL profile for persistent database setup
- Swagger / OpenAPI
- Maven
- JUnit 5 and Mockito
- Docker and Docker Compose

## Features

- User registration and login with JWT
- Roles: `ADMIN`, `MANAGER`, `STAFF`
- Product management
- Supplier management
- Product-to-supplier relationship
- Stock-in and stock-out movement history
- Purchase order creation, receiving, and cancellation
- Customer order placement and cancellation
- Automatic stock updates from purchase and customer orders
- Low-stock product detection
- Dashboard summary report
- DTO validation
- Global exception handling
- Unit tests for important business logic

## Project Structure

```text
src/main/java/com/ise/inventory
  config        -> security and Swagger configuration
  controller    -> REST API endpoints
  dto           -> request and response models
  entity        -> JPA database entities
  exception     -> global error handling
  repository    -> Spring Data JPA repositories
  security      -> JWT filter and user details service
  service       -> business logic
```

## Main API Modules

| Module | Endpoints |
| --- | --- |
| Auth | `/api/auth/register`, `/api/auth/login` |
| Products | `/api/products` |
| Suppliers | `/api/suppliers` |
| Stock Movements | `/api/stock-movements/in`, `/api/stock-movements/out` |
| Purchase Orders | `/api/purchase-orders` |
| Customer Orders | `/api/customer-orders` |
| Reports | `/api/reports/dashboard-summary` |

## Run With H2gi

```bash
mvn spring-boot:run
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

H2 console:

```text
http://localhost:8080/h2-console
```

H2 values:

```text
JDBC URL: jdbc:h2:mem:inventorydb
Username: sa
Password: leave empty
```

## Run With MySQL

Create database:

```sql
CREATE DATABASE smart_inventory;
```

Run:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

If your MySQL password is different:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql -Dspring-boot.run.jvmArguments="-DDB_USERNAME=root -DDB_PASSWORD=your_password"
```

## Run With Docker

Install Docker Desktop first, then run:

```bash
docker compose up --build
```

Stop containers:

```bash
docker compose down
```

Remove MySQL data also:

```bash
docker compose down -v
```

## Authentication Flow

Register admin:

```json
{
  "name": "Admin User",
  "email": "admin@example.com",
  "password": "admin123",
  "role": "ADMIN"
}
```

Login:

```json
{
  "email": "admin@example.com",
  "password": "admin123"
}
```

Copy the JWT token from the response, click **Authorize** in Swagger, paste the token, and test protected APIs.

## Sample Workflow

1. Register or login as admin.
2. Create supplier.
3. Create product with `supplierId`.
4. Create purchase order.
5. Receive purchase order to increase stock.
6. Create customer order to reduce stock.
7. Check stock movement history.
8. Check dashboard summary report.

## Run Tests

```bash
mvn test
```

Current test coverage includes stock movement and customer order business rules.

## Documentation

- [Project introduction](docs/project-introduction.md)
- [ER diagram](docs/er-diagram.md)
- [Resume summary](docs/resume-summary.md)

## Resume Point

Built a production-style Smart Inventory and Order Management backend using Spring Boot, Spring Security, JWT, role-based access control, Spring Data JPA, REST APIs, DTO validation, Swagger, MySQL, Docker, JUnit, and Mockito, implementing product inventory tracking, supplier management, stock movement history, purchase orders, customer orders, dashboard reports, and low-stock detection.

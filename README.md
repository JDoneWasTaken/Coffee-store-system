# Coffee Bean Store Management System

A full-stack Spring Boot MVC web application for managing coffee bean inventory, customers, and customers order. Built for our final assignment project using JAVA, Spring Boot, Thymeleaf, and MySQL.

---

## Prerequisites

- **Backend:** Java 25, Spring Boot (Spring MVC, Spring Data JPA, Jakarta Validation)
- **Frontend:** Thymeleaf, HTML, CSS
- **Database:** MySQL 8.0
- **Build Tool:** Maven

## Setup and Run

1. **Create the database:** open MySQL Workbench (or phpMyAdmin), run `database/mydb.sql`.
   This creates the `mydb` database, all tables and the sample data.
   Run it again to reset the data.
2. **Database login:** the app connects as `root` using the password in the `DB_PASSWORD`
   environment variable (default `password`). Set it to your own MySQL password, or edit
   `spring.datasource.password` in `src/main/resources/application.properties`.
   (XAMPP's root password is empty by default.)
3. **Start the app:** run `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`),
   or run `FinalassignmentApplication` from your IDE.
4. **Open** http://localhost:8080

---

## Key Feature

- **Catalog & Inventory Management:** Create, view, update, search, filter, and delete coffee bean products and categories with duplicate-name and in-use protection.
- **User Management:** Customer can sign up for new account and place order. A single pre-made admin manages everything else.
- **Order Processing:** Customer can place multi-items orders with bag size price multipliers, grind options, automatic unit/total calculation, and real-time stock deduction (restored on cancellation).
- **Dashboard & Navigation:** Centralized homepage hub linking all store management modules with friendly error and confirmation feedback for the admin.

---

## Login Accounts

| Role     | Email                    | Password   |
|----------|--------------------------|------------|
| Admin    | admin@coffee.com         | 0000       |
| Customer | joseph@gmail.com         | Password1  |
| Customer | bennett@gmail.com        | Password1  |
| Customer | alan@gmail.com           | Password1  |

These are the pre-made accounts saved in `database/mydb.sql`, you can edit or add more admin account in there if needed.
New customers can register at `/signup`. There is only one admin account; it cannot be created via sign-up.

## Roles

- **Customer:** home page, browse products, place orders, view only their own orders.
- **Admin:** manage products, categories, bag sizes, grind options, users and all orders.

---

## Project Structure

src/
├── main/
│   ├── java/my/edu/mckl/finalassignment/
│   │   ├── controller/   # Spring MVC web controllers
│   │   ├── dataTransfer/          # Form and data transfer objects (OrderForm, OrderItemForm)
│   │   ├── exception/    # Custom exceptions & GlobalExceptionHandler
│   │   ├── model/        # JPA entities & enums
│   │   ├── repository/   # Spring Data JPA repositories
│   │   ├── security/     # Login, roles and access rules
│   │   └── service/      # Service interfaces & transactional implementations
│   └── resources/
│       ├── static/css    # CSS and background images
│       ├── templates/    # Thymeleaf HTML views
│       └── application.properties
database/
└── mydb.sql              # Database schema and initial seed data
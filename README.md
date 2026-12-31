# ECart — Spring Boot E-Commerce Shopping Platform

A full-stack, Amazon-inspired e-commerce web application built with **Spring Boot 4**, **Thymeleaf**, **Spring Security**, **Spring Data JPA**, and **MySQL**. Features a custom **ECart** brand identity, multi-category product catalog, search & filters, persistent shopping cart, checkout with multiple payment methods, order tracking, printable invoices, and an admin dashboard.

---

## Features

- **Storefront & Branding**: Custom ECart SVG logo (dark/light) & favicon, navy header with category-scoped search bar, auto-advancing hero carousel, quad category cards, Today's Deals shelf, and responsive product grid.
- **Product Catalog (15 Seeded Products)**: Five departments — **Shirts**, **Pants**, **Mobiles**, **Mobile Accessories**, and **Laptops** — with bundled studio images, ratings, specs, highlights, and discounts.
- **Search, Filter & Sort**: Filter by category, keyword, price range, minimum rating, and in-stock availability; sort by featured, price, rating, or biggest discount.
- **Authentication & Profile**: User registration and login with BCrypt password hashing and Spring Security; editable profile and saved delivery address at `/profile`.
- **Persistent Shopping Cart**: Add to Cart, Buy Now, quantity stepper, remove items, automatic free-delivery threshold indicator (₹499+), and live header cart badge.
- **Checkout & Payments**: Credit/Debit Card (**only masked last 4 digits stored**), UPI (with handle chips), Net Banking, and Cash on Delivery (COD).
- **Orders & Invoices**: Order confirmation page, `/orders` history, **Buy it again**, printable invoice view, and order cancellation (restores stock and marks paid orders `REFUNDED`).
- **Admin Dashboard (`/admin/products`)**: Full CRUD for products (with duplicate-SKU and foreign-key delete guards) and order status management (cancelling from admin also restores stock & refunds paid orders).

---

## Tech Stack

- **Backend**: Java 17+, Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-thymeleaf`)
- **Database**: MySQL 8.0 (Hibernate auto-DDL `update`)
- **Frontend**: Thymeleaf, HTML5, CSS3, Vanilla JavaScript
- **Testing**: JUnit 5, Mockito (`spring-boot-starter-test`)

---

## Project Structure

```text
src/main/java/com/gravity/ecart/
├── ECartApplication.java        # Spring Boot entry point
├── config/DataInitializer.java  # Seeds demo users, categories & 15 products
├── controller/                  # Home, Auth, Cart, Order, Admin & global model advice
├── dto/                         # CartSummary, CheckoutForm, ProductForm, RegisterForm
├── entity/                      # User, Category, Product, CartItem, Order, OrderItem, Payment
├── repository/                  # Spring Data JPA repositories
├── security/                    # SecurityConfig & CustomUserDetailsService
└── service/                     # UserService, ProductService, CartService, OrderService
```

---

## Database Schema

Hibernate automatically creates/updates the following tables on startup:

| Table | Purpose |
| --- | --- |
| `users` | Registered customers & admins (BCrypt passwords, saved address) |
| `categories` | Product departments (`Shirts`, `Pants`, `Mobiles`, `Mobile Accessories`, `Laptops`) |
| `products` | Full catalog with SKU, brand, price, MRP, stock, rating, specs & image URL |
| `cart_items` | Persistent shopping cart items per logged-in user |
| `orders` | Placed orders with totals, status, and shipping address snapshot |
| `order_items` | Line-item snapshots captured at purchase time |
| `payments` | Payment records (method, status, unique `TXN-` ref, masked instrument) |

---

## Setup & Configuration

### 1. Create the MySQL Database

```sql
CREATE DATABASE IF NOT EXISTS gravity;
```

### 2. Configure Credentials

Secrets are **not** hardcoded in `src/main/resources/application.properties`. Provide your database credentials using environment variables:

| Variable | Default | Description |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/gravity` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |

Example on **Windows PowerShell**:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

Alternatively, create an untracked `src/main/resources/application-local.properties` and run with `--spring.profiles.active=local`.

### 3. Run the Application

**Using Maven:**

```bash
mvn spring-boot:run
```

**Using Eclipse / Spring Tool Suite (STS):**
1. **File → Import → Maven → Existing Maven Projects** and select the `ecart` folder.
2. Add `DB_PASSWORD` under **Run Configurations → Environment**.
3. Right-click `ECartApplication.java` → **Run As → Spring Boot App**.

Open [http://localhost:8080](http://localhost:8080) in your browser.

---

## Pre-Seeded Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| Customer | `demo@ecart.in` | `demo123` |
| Admin | `admin@ecart.in` | `admin123` |

*(You can also register a new customer account at `/register`.)*

---

## Running Tests

```bash
mvn test
```

Includes unit tests in `ECartServiceTest` covering cart pricing & free-delivery threshold, product discount/spec parsing, and order placement with card masking and stock deduction.

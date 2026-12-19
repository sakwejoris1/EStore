# EStore — Spring Boot eCommerce Application

This project transforms the static **EStore** HTML/CSS/JS template into a complete full-stack **Java 17+ / Spring Boot 3.3.5** web application powered by **Spring Web MVC**, **Thymeleaf**, **Spring Data JPA**, and **H2 Database**.

## Tech Stack
- **Java 17+** (works on JDK 17, 21, and newer)
- **Spring Boot 3.3.5** (Web, Thymeleaf, Data JPA)
- **H2 Database** (in-memory by default; zero setup required)
- **Bootstrap 4 + Font Awesome + Slick Carousel** (original EStore design preserved)
- **Maven** build

## Features
- **Home (`/`)**: Hero slider, categories menu, brand carousel, featured & recent product sliders, newsletter signup, customer reviews.
- **Product Catalog (`/products`)**: Search, category filter, brand filter, tag cloud, price range filter, sorting (newest, popular, most sold, price low/high), and pagination.
- **Product Detail (`/products/{slug}`)**: Gallery, stock info, quantity selector, add to cart / buy now, wishlist toggle, customer reviews + submit new review, and related products.
- **Shopping Cart (`/cart`)**: DB-backed cart with quantity updates, item removal, clear cart, and coupon codes (`SAVE10`, `WELCOME20`, `FREESHIP`).
- **Wishlist (`/wishlist`)**: Save favorites, remove items, or move items straight to the cart.
- **Checkout & Order Confirmation (`/checkout`, `/orders/{orderNumber}`)**: Billing & optional different shipping address, optional account creation at checkout, payment method selector, transactional order placement with stock updates.
- **User Accounts (`/login`, `/register`, `/account`)**: Salted PBKDF2 password hashing, session auth, guest cart/wishlist merge on login, profile editor, and order history.
  - Seeded demo account: **`demo@estore.com` / `demo123`**
- **Contact Form (`/contact`)**: Saves inquiries directly to the database.
- **REST API (`/api/...`)**:
  - `GET /api/products` (supports `q`, `category`, `brand`, `tag`, `minPrice`, `maxPrice`, `sort`, `page`, `size`)
  - `GET /api/products/{id}`
  - `GET /api/categories`
  - `GET /api/brands`
  - `GET /api/orders/{orderNumber}`
- **Legacy URL Redirects**: `/index.html`, `/product-list.html`, `/cart.html`, `/checkout.html`, `/contact.html`, `/wishlist.html` redirect cleanly to their Spring MVC routes.

## Running Locally

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
mvn spring-boot:run
```

Then open **http://localhost:8080**.

- **H2 Database Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:estoredb`
  - Username: `sa`
  - Password: *(blank)*

## Running Tests

```bash
mvn test
```

## Attribution
Original HTML storefront template design by [HTML Codex](https://htmlcodex.com). See `LICENSE.txt` for details.

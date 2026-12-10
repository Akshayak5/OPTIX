<div align="center">

#  OPTIX

### Eyewear Retail Web Application

A Java web application for an eyewear store, with a storefront, eye-power (prescription) selection, cart and checkout, wishlist, and an admin panel.

![Java](https://img.shields.io/badge/Java-11+-ED8B00?logo=openjdk&logoColor=white)
![Servlet](https://img.shields.io/badge/Servlet-4.0-007396)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![JavaScript](https://img.shields.io/badge/Frontend-Vanilla%20JS-F7DF1E?logo=javascript&logoColor=black)

</div>

---

## Overview

**OPTIX** is an eyewear retail platform covering the path from browsing to order placement. Shoppers can search and filter frames, add their eye power, save favourites, and check out. Admins get a panel to manage products, frame options, orders, and users.

The backend uses Java Servlets with JDBC and MySQL, packaged as a Maven WAR. The frontend is HTML, CSS, JavaScript, and JSP, with no JavaScript framework.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Admin Access](#admin-access)
- [API Overview](#api-overview)
- [Database](#database)
- [Course Phase Mapping](#course-phase-mapping)
- [Security](#security)
- [Limitations and Roadmap](#limitations-and-roadmap)
- [Screenshots](#screenshots)
- [Author](#author)

---

## Features

### Storefront

- **Product browsing**: search, filter by category, gender, brand, frame shape, colour, availability and price, then sort and paginate.
- **Categories**: eyeglasses, sunglasses, contact lenses, and accessories.
- **Product pages**: details, rating, stock status, and related products.
- **Eye power**: add SPH, CYL, AXIS and optional PD for each eye on eyeglasses, sunglasses and contact lenses. Myopia, hypermetropia and astigmatism are detected from the values.
- **Wishlist**: save products and view them on the wishlist page.

### Cart and Checkout

- **Cart**: quantity controls, order summary, and promo codes. Login is required.
- **Checkout**: shipping, payment (UPI, card, or cash on delivery), review, and confirmation.
- **Shipping**: free from ₹999 after discount, otherwise ₹99.
- **Promo codes**: `OPTIX10` (10% off) and `WELCOME200` (₹200 off orders of ₹1,999 or more).
- **Server-side pricing**: totals, discounts, shipping and stock are recalculated on the server.

### Accounts

- **Registration**: validated in the browser and on the server, with duplicate checks for username, email and phone.
- **Login**: with username, email, or phone number.
- **Sessions**: `HttpSession` based, with a 30-minute inactivity timeout and logout.
- **Redirects**: shoppers return to the page they came from, and admins go to the admin panel.

### Admin Panel

- **Overview**: revenue, order, product and user counts, and low-stock figures.
- **Products**: add, edit, delete, hide or show, and mark as trending. Upload a photo (JPG, PNG, WebP or GIF up to 2 MB) or use an image URL.
- **Frame options**: manage frame shapes and colours used by products and store filters.
- **Orders**: view items, eye power and customer details, change status, or delete.
- **Users**: promote, demote, or delete accounts.

---

## Technology Stack

- **Backend**: Java 11, Servlet 4.0, JSP, JSTL
- **Database**: MySQL 8 with JDBC (`mysql-connector-j`)
- **Frontend**: HTML5, CSS3, vanilla JavaScript
- **Build**: Maven (WAR packaging)
- **Server**: Apache Tomcat

## Project Structure

```text
optix/
├── pom.xml
└── src/main/
    ├── java/com/optix/
    │   ├── model/              # User, Product, Prescription
    │   ├── service/            # UserOperations and its implementation
    │   ├── dao/                # Product, Order, Admin, FrameOption
    │   ├── servlet/            # Request handlers
    │   ├── filter/             # Auth, ShopAuth, Admin
    │   ├── exception/          # Custom exceptions
    │   └── util/               # DB connection, initializer, JSON, redirects
    ├── resources/db/
    │   └── schema.sql
    └── webapp/
        ├── index.html          # Home
        ├── eyeglasses.html     # Product listing
        ├── product.html        # Product details
        ├── cart.html
        ├── checkout.html
        ├── wishlist.html
        ├── login.html
        ├── register.html
        ├── forgot-password.html
        ├── dashboard.jsp       # Admin only
        ├── admin.jsp           # Admin panel
        ├── css/                # style.css, shop.css, admin.css
        ├── js/                 # validation, shop, eye power, admin, etc.
        └── WEB-INF/web.xml
```

---

## Getting Started

### Prerequisites

- **JDK** 11 or later
- **Maven**
- **MySQL Server** 8.x
- **Apache Tomcat** 9 (only for WAR deployment; Tomcat 10+ is not compatible with the `javax` packages used here)

### 1. Clone the repository

```bash
git clone https://github.com/Akshayak5/OPTIX.git
cd OPTIX
```

### 2. Create the database and user

```sql
CREATE DATABASE optix;
CREATE USER 'optix'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON optix.* TO 'optix'@'localhost';
```

### 3. Configure the connection

Edit `src/main/java/com/optix/util/DatabaseConnection.java` and set `URL`, `USER` and `PASSWORD` to match your MySQL setup.

### 4. Run the app

**Option A: embedded Tomcat plugin**

```bash
mvn tomcat7:run
```

Open **http://localhost:8080/**

**Option B: deploy the WAR**

```bash
mvn clean package
# copy target/optix.war into <TOMCAT_HOME>/webapps/
```

Start Tomcat and open **http://localhost:8080/optix/**

On startup, the app creates any missing tables and seeds the default frame shapes, colours, and 25 sample products. The site root opens the login page.

---

## Admin Access

No admin account is seeded. Register normally, then promote your account:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

Log in again and you are sent to `/admin.jsp`.

---

## API Overview

Routes marked **login** need a signed-in user. Routes marked **admin** need an admin session.

```
POST   /register                          Create an account
POST   /login                             Log in
GET    /logout                            Log out
GET    /api/user                          Current user as JSON             login

GET    /catalog                           List products
GET    /catalog?category=sunglasses       Filter by category
GET    /catalog?featured=1                Trending products
GET    /catalog?options=1                 Frame shapes and colours
GET    /product-image?id=<id>             Uploaded product photo
POST   /place-order                       Place an order                   login

GET    /admin/api/stats                   Dashboard figures                admin
GET    /admin/api/products                List all products                admin
POST   /admin/api/products                Create or update a product       admin
POST   /admin/api/products/delete         Delete a product                 admin
POST   /admin/api/products/toggle         Toggle active or featured        admin
GET    /admin/api/orders                  List orders                      admin
POST   /admin/api/orders/status           Update order status              admin
POST   /admin/api/orders/delete           Delete an order                  admin
GET    /admin/api/users                   List users                       admin
POST   /admin/api/users/role              Change a user's role             admin
POST   /admin/api/users/delete            Delete a user                    admin
GET    /admin/api/options                 List frame options               admin
POST   /admin/api/options/shape           Add a frame shape                admin
POST   /admin/api/options/shape/delete    Delete a frame shape             admin
POST   /admin/api/options/color           Add a frame colour               admin
POST   /admin/api/options/color/delete    Delete a frame colour            admin
```

Admin `POST` requests must include the header `X-Requested-With: optix-admin`.

---

## Database

- **`users`**: accounts and roles (`USER` or `ADMIN`).
- **`products`**: catalogue, pricing, stock, and photos.
- **`orders`**: customer, address, payment type, totals, and status.
- **`order_items`**: line items with a name and price snapshot, plus eye power.
- **`frame_shapes`**: admin-managed frame shapes.
- **`frame_colors`**: admin-managed frame colours.

The full DDL is in `src/main/resources/db/schema.sql`.

---

## Course Phase Mapping

- **Phase 1, core Java**: `User` entity with constructors, methods, and string validation.
- **Phase 2, structured programming**: packages, the `UserOperations` interface, and custom exceptions.
- **Phase 3, client side**: HTML/CSS forms, JavaScript validation (`validation.js`), and JSON user data (`JsonUtil`, `/api/user`).
- **Phase 4, server side**: Servlets, `HttpSession`, JSP pages, access filters, logout, and WAR deployment.

---

## Security

- **Access filters**: `AuthFilter`, `ShopAuthFilter` and `AdminFilter` protect restricted routes on the server.
- **Prepared statements**: user input is passed to SQL as parameters.
- **CSRF guard**: admin `POST` requests require a custom header.
- **Safe redirects**: post-login redirects are limited to a list of allowed pages.
- **Upload checks**: product photos are limited by declared content type and size.
- **Card data**: card numbers and CVV are never sent to the server.

## Limitations and Roadmap

- **Plain-text passwords**: hash them (for example with BCrypt) before any real use.
- **Hard-coded database credentials**: move them to environment variables, and change any password already committed.
- **Simulated payments**: no payment is processed. Integrate a payment gateway for real transactions.
- **Forgot password**: the page is a front-end demo and sends no email.
- **Browser-only storage**: cart, wishlist and eye power are kept in `localStorage`, so they do not follow a user across devices.
- **Order history**: customers have no server-backed order history page.
- **Testing**: no automated tests yet.

## Screenshots

Add images to a `docs/screenshots/` folder and link them here.

- **Storefront**: `![Storefront](docs/screenshots/storefront.png)`
- **Product page**: `![Product](docs/screenshots/product.png)`
- **Checkout**: `![Checkout](docs/screenshots/checkout.png)`
- **Admin panel**: `![Admin](docs/screenshots/admin.png)`

## Author

**Akshaya K**

GitHub: [@Akshayak5](https://github.com/Akshayak5)
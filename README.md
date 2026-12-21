# E-Pin Store - Digital Game Code Sales Platform

A full-stack digital E-Pin storefront built with Java Spring Boot, PostgreSQL, Firebase Authentication, and vanilla HTML/CSS/JavaScript for the **Web Design and Programming (CEN301)** course at Istanbul Topkapi University. Guests can browse products and public Q&A entries, registered customers (`USER`) can buy digital codes and open support tickets, and administrators (`ADMIN`) can manage inventory and respond to inquiries from an Admin Panel.

## Tech Stack

* **Backend:** Java 21 (21.0.13.1), Spring Boot 4.2.0, Spring Security, Spring Data JPA, Hibernate ORM 7.4.15.Final, Maven
* **Web Server:** Apache Tomcat 11.0.27 (embedded, `localhost:8080`)
* **Database:** PostgreSQL 18.7 (`ecommdb`)
* **Authentication:** Firebase Authentication & Firebase Admin SDK (stateless JWT verification)
* **Frontend:** HTML5, CSS3, Vanilla JavaScript (ES Modules), Firebase JS SDK 11.0.2

## Features

* **Guest Users:** View available E-Pin products, filter by category (`Valorant`, `League of Legends`, `Steam`, `PUBG`), and read public product Q&A entries.
* **Registered Customers (`USER`):**
  * Register and sign in via Firebase Authentication (email and password).
  * Purchase in-stock items; stock is deducted inside a `@Transactional` flow and a unique `EPIN-XXXX-XXXX-XXXX` code is generated immediately.
  * View purchase history and generated codes under **My Orders**.
  * Ask questions on product pages and submit tickets under **Support Requests**.
* **Administrators (`ADMIN`):**
  * Add new E-Pin products, update stock quantities, and delete listings.
  * Answer customer product questions and reply to incoming support tickets from the **Admin Panel**.

## Folder Structure

```text
epin-store-project/
├── README.md
└── SourceCode/
    ├── backend/
    │   ├── pom.xml
    │   ├── mvnw / mvnw.cmd
    │   └── src/main/
    │       ├── java/backend/
    │       │   ├── BackendApplication.java
    │       │   ├── controller/   # REST API endpoints
    │       │   ├── dto/          # Request validation DTOs
    │       │   ├── entity/       # JPA entity classes
    │       │   ├── exception/    # GlobalExceptionHandler
    │       │   ├── repository/   # Spring Data JPA repositories (5 interfaces)
    │       │   ├── security/     # FirebaseConfig, FirebaseTokenFilter, SecurityConfig
    │       │   └── service/      # Business logic and @Transactional order flow
    │       └── resources/
    │           └── application.properties
    ├── database/
    │   └── ecommdb_backup.sql    # Plain SQL dump created with pg_dump
    └── frontend/
        ├── index.html            # Storefront, orders, support, Admin Panel, modals
        ├── style.css             # Responsive styling
        ├── app.js                # API requests, session handling, DOM updates
        └── firebase-config.js    # Firebase Web SDK setup and API base URL
```

## REST API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/products` | Public | List products (supports `?category=` filtering) |
| `POST` | `/api/products` | `ADMIN` | Add a new E-Pin product |
| `PATCH` | `/api/products/{id}/stock` | `ADMIN` | Update stock quantity of a product |
| `DELETE` | `/api/products/{id}` | `ADMIN` | Delete a product from the catalog |
| `GET` | `/api/users/me` | Authenticated | Return the signed-in user's profile and role |
| `POST` | `/api/orders` | Authenticated | Validate stock, create an order, and generate an E-Pin |
| `GET` | `/api/orders/my` | Authenticated | List the signed-in user's order history |
| `GET` | `/api/questions/product/{id}` | Public | List questions and answers for a product |
| `POST` | `/api/questions` | Authenticated | Submit a new question for a product |
| `PUT` | `/api/questions/{id}/answer` | `ADMIN` | Post a seller answer to a product question |
| `POST` | `/api/support` | Authenticated | Create a new customer support ticket |
| `GET` | `/api/support/my` | Authenticated | List the signed-in user's support tickets |
| `GET` | `/api/support` | `ADMIN` | List all submitted support tickets |
| `PUT` | `/api/support/{id}/reply` | `ADMIN` | Reply to a customer support ticket |

## Setup and Running

1. **Database:** Create a PostgreSQL database named `ecommdb`. Optionally restore `SourceCode/database/ecommdb_backup.sql` to load the schema and sample data.
2. **Backend Configuration:** Update your PostgreSQL username and password in `SourceCode/backend/src/main/resources/application.properties`.
3. **Firebase Key:** Download your Firebase Admin service account key, rename it to `serviceAccountKey.json`, and place it in `SourceCode/backend/src/main/resources/`. (Excluded from GitHub via `.gitignore`.)
4. **Start Backend:** Run `BackendApplication.java` from IntelliJ IDEA or Maven. The API listens on `http://localhost:8080`.
5. **Start Frontend:** Serve `SourceCode/frontend/` with VS Code Live Server or `python -m http.server 5500` and open `http://localhost:5500` in your browser.
6. **Grant Admin Role:** On a fresh database, promote a registered account to administrator via PostgreSQL:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE email = 'admin@epinstore.com';
   ```
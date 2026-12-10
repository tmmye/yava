# Ndagani Agrovet POS

Desktop system for Ndagani Agrovet (Ndagani market shop + Chuka Town head office).

## Programs
- **JavaFX POS client** (`agrovet-pos`) — used by cashiers/supervisors to log in, sell goods, and sync with head office.
- **Swing Back Office** (`agrovet-backoffice`) — used by the administrator to manage products and view daily sales reports.
- **RMI Head Office service** — exposed by the back office (`HeadOfficeService`) for price updates and daily total submission.
- **MySQL database** (`ndagani_pos`) — stores users, products, sales, and sale items.

## Setup
1. **Prerequisites**
   - Java 25 (project is configured for Java 25)
   - Maven
   - MySQL 8

2. **Database**
   - Create/load schema:
     - `mysql -u root -p < db/schema.sql`
   - Load seed data (demo users + 16 products across 4 categories):
     - `mysql -u root -p < db/seed.sql`

3. **Configure DB connection**
   - Edit `agrovet-core/src/main/resources/db.properties`:
     - `db.url=jdbc:mysql://localhost:3306/ndagani_pos`
     - `db.user=...`
     - `db.password=...`
     - `db.driver=com.mysql.cj.jdbc.Driver`

4. **Build**
   - `mvn clean test-compile`

5. **Run**
   - Start Back Office first (launches Swing UI and registers the RMI service on port `1099`):
     - run `com.ndagani.agrovet.backoffice.BackOfficeApp`
   - Start POS:
     - run `com.ndagani.agrovet.pos.PosApp`

## Demo logins
- `admin` / `admin123` (ADMIN)
- `supervisor` / `supervisor123` (SUPERVISOR)
- `cashier` / `cashier123` (CASHIER)

Passwords are stored as salted BCrypt hashes (no plain-text passwords).

## Architecture

```text
+---------------------------+        RMI (port 1099)        +-----------------------------+
|   JavaFX POS Client       | <---------------------------> |   Swing Back Office         |
|   (agrovet-pos)           |   getPriceUpdate()            |   (agrovet-backoffice)      |
|                           |   submitDailyTotal(...)       |                             |
| - Login (BCrypt verify)   |                               | - Product CRUD (JTable)     |
| - Sales / Cart / Checkout |                               | - Daily sales report        |
| - Sync with Head Office   |                               | - Registers RMI service     |
+-------------+-------------+                               +-------------+---------------+
              |                                                           |
              | JDBC (PreparedStatement)                                  | JDBC (PreparedStatement)
              |                                                           |
              +---------------------------+-------------------------------+
                                          |
                                 +--------v---------+
                                 |   MySQL 8        |
                                 |   ndagani_pos    |
                                 | users/products/  |
                                 | sales/sale_items |
                                 +------------------+

RMI server: HeadOfficeServiceImpl (back office) exposes pending price updates and receives daily totals.
```

## Notes
- POS sync ("Synchronise with Head Office", available to Supervisor/Admin) runs in a JavaFX background `Task`. It fetches price updates, applies them through the product DAO, and submits the day's completed-sales total. If the head office cannot be reached, the POS displays **"Head office offline"** and continues to work.
- `saveSale()` records a sale transactionally (insert sale, insert sale items, reduce stock) and rolls back on insufficient stock.

## ORM (Hibernate/JPA) vs plain JDBC
For this system, **plain JDBC is a better fit than Hibernate/JPA**.

- **Simplicity / scope:** the domain is small (users, products, sales, sale_items, reports, sync). Plain JDBC with DAOs keeps the code easy to understand and debug.
- **Explicit SQL control:** the system needs JDBC with `PreparedStatement`, an atomic stock update (`UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?`), and explicit transaction control for `saveSale()`. JDBC makes this behaviour clear and predictable.
- **Lightweight runtime:** a desktop app using plain Spring (not Spring Boot) does not need ORM mapping/session infrastructure.
- **Clear transactions:** sale persistence uses one connection with manual commit/rollback, which matches the business rule that all steps succeed or none do.

Hibernate/JPA would be useful if the model grew much larger (many entities/relationships), needed caching/lazy loading, or benefited from automatic mapping and query generation. For this case study, that extra complexity would outweigh the benefits.

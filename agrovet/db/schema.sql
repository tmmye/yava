CREATE DATABASE IF NOT EXISTS ndagani_pos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ndagani_pos;

DROP TABLE IF EXISTS sale_items;
DROP TABLE IF EXISTS sales;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  user_id       INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(30)  NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('CASHIER','SUPERVISOR','ADMIN') NOT NULL,
  full_name     VARCHAR(80)  NOT NULL,
  active        BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE products (
  product_id    INT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(80)   NOT NULL,
  category      VARCHAR(40)   NOT NULL,
  unit_price    DECIMAL(10,2) NOT NULL,
  stock         INT           NOT NULL,
  reorder_level INT           NOT NULL,
  unit          VARCHAR(20)   NOT NULL DEFAULT 'piece',
  active        BOOLEAN       NOT NULL DEFAULT TRUE,
  price_updated_at DATETIME   NULL,
  updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_products_price   CHECK (unit_price >= 0),
  CONSTRAINT chk_products_stock   CHECK (stock >= 0),
  CONSTRAINT chk_products_reorder CHECK (reorder_level >= 0),
  INDEX idx_products_category (category),
  INDEX idx_products_name (name)
) ENGINE=InnoDB;

CREATE TABLE sales (
  sale_id        INT AUTO_INCREMENT PRIMARY KEY,
  user_id        INT           NOT NULL,
  sale_time      DATETIME      NOT NULL,
  payment_method ENUM('CASH','MPESA') NOT NULL,
  mpesa_code     VARCHAR(10),
  total          DECIMAL(10,2) NOT NULL,
  amount_tendered DECIMAL(10,2) NULL,
  change_given   DECIMAL(10,2) NULL,
  status         ENUM('COMPLETED','VOIDED') NOT NULL DEFAULT 'COMPLETED',
  synced         BOOLEAN       NOT NULL DEFAULT FALSE,
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT chk_sales_total CHECK (total >= 0),
  CONSTRAINT chk_sales_mpesa CHECK (payment_method <> 'MPESA' OR mpesa_code IS NOT NULL),
  UNIQUE KEY uq_sales_mpesa_code (mpesa_code),
  INDEX idx_sales_time (sale_time),
  INDEX idx_sales_synced (synced, sale_time)
) ENGINE=InnoDB;

CREATE TABLE sale_items (
  sale_id    INT           NOT NULL,
  product_id INT           NOT NULL,
  quantity   INT           NOT NULL,
  line_total DECIMAL(10,2) NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (sale_id, product_id),
  FOREIGN KEY (sale_id)    REFERENCES sales(sale_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_items_qty CHECK (quantity > 0)
) ENGINE=InnoDB;

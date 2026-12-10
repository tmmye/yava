PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
  user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
  username      TEXT    NOT NULL UNIQUE,
  password_hash TEXT    NOT NULL,
  role          TEXT    NOT NULL CHECK (role IN ('CASHIER','SUPERVISOR','ADMIN')),
  full_name     TEXT    NOT NULL,
  active        INTEGER NOT NULL DEFAULT 1,
  created_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
  product_id    INTEGER PRIMARY KEY AUTOINCREMENT,
  name          TEXT    NOT NULL,
  category      TEXT    NOT NULL,
  unit_price    NUMERIC NOT NULL,
  stock         INTEGER NOT NULL,
  reorder_level INTEGER NOT NULL,
  unit          TEXT    NOT NULL DEFAULT 'piece',
  active        INTEGER NOT NULL DEFAULT 1,
  price_updated_at TEXT NULL,
  updated_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_products_price   CHECK (unit_price >= 0),
  CONSTRAINT chk_products_stock   CHECK (stock >= 0),
  CONSTRAINT chk_products_reorder CHECK (reorder_level >= 0)
);

CREATE INDEX IF NOT EXISTS idx_products_category ON products(category);
CREATE INDEX IF NOT EXISTS idx_products_name ON products(name);

CREATE TABLE IF NOT EXISTS sales (
  sale_id        INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id        INTEGER NOT NULL,
  sale_time      TEXT    NOT NULL,
  payment_method TEXT    NOT NULL CHECK (payment_method IN ('CASH','MPESA')),
  mpesa_code     TEXT,
  total          NUMERIC NOT NULL,
  amount_tendered NUMERIC NULL,
  change_given   NUMERIC NULL,
  status         TEXT    NOT NULL DEFAULT 'COMPLETED' CHECK (status IN ('COMPLETED','VOIDED')),
  synced         INTEGER NOT NULL DEFAULT 0,
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT chk_sales_total CHECK (total >= 0),
  CONSTRAINT chk_sales_mpesa CHECK (payment_method <> 'MPESA' OR mpesa_code IS NOT NULL)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_sales_mpesa_code ON sales(mpesa_code) WHERE mpesa_code IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_sales_time ON sales(sale_time);
CREATE INDEX IF NOT EXISTS idx_sales_synced ON sales(synced, sale_time);

CREATE TABLE IF NOT EXISTS sale_items (
  sale_id    INTEGER NOT NULL,
  product_id INTEGER NOT NULL,
  quantity   INTEGER NOT NULL,
  line_total NUMERIC NOT NULL,
  unit_price NUMERIC NOT NULL,
  PRIMARY KEY (sale_id, product_id),
  FOREIGN KEY (sale_id)    REFERENCES sales(sale_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_items_qty CHECK (quantity > 0)
);

PRAGMA foreign_keys = ON;

-- Users (one per role). Passwords are stored as salted BCrypt hashes (no plain text).
-- Demo passwords: admin123 / supervisor123 / cashier123
INSERT INTO users (username, password_hash, role, full_name) VALUES
  ('admin',      '$2a$10$xMw279z3sPQdgrzgsYO4neT0345xoptX9qpcSGFBhVuHppVkCmARu', 'ADMIN',      'System Administrator'),
  ('supervisor', '$2a$10$OxmZ4xV0cgRFP2x7fZzDfeIw5AimUSpMYGrTPayRCfKpkPV6Lv1my', 'SUPERVISOR', 'Shop Supervisor'),
  ('cashier',    '$2a$10$id16Yq13H9b6xOfPds3nKuyI5nE4qqq3FyV472RH4JnQbzNQ9wMaG', 'CASHIER',    'Front Desk Cashier');

-- Sample products (16 products across 4 categories)
INSERT INTO products (name, category, unit_price, stock, reorder_level, unit) VALUES
  ('DAP Fertilizer 50kg',        'FERTILIZER', 5200.00,  4,  5, 'bag'),
  ('CAN Fertilizer 50kg',        'FERTILIZER', 3900.00, 20,  5, 'bag'),
  ('NPK 17:17:17 50kg',          'FERTILIZER', 4800.00, 18,  6, 'bag'),
  ('Urea Fertilizer 50kg',       'FERTILIZER', 4500.00, 12,  5, 'bag'),

  ('Maize Seed H614 2kg',        'SEEDS',       650.00, 50, 10, 'packet'),
  ('Bean Seed Rosecoco 2kg',     'SEEDS',       720.00, 40, 10, 'packet'),
  ('Sukuma Wiki Seed 50g',       'SEEDS',       120.00, 80, 15, 'packet'),
  ('Tomato Seed Hybrid 10g',     'SEEDS',       250.00, 60, 12, 'packet'),

  ('Dairy Meal 70kg',            'FEEDS',      3300.00, 15,  5, 'bag'),
  ('Layers Mash 70kg',           'FEEDS',      3450.00, 14,  5, 'bag'),
  ('Pig Grower Pellets 70kg',    'FEEDS',      3600.00, 10,  4, 'bag'),
  ('Chick Starter Crumbs 10kg',  'FEEDS',       950.00, 25,  8, 'bag'),

  ('Oxytetracycline 100ml',      'VET_DRUGS',   450.00, 30,  8, 'bottle'),
  ('Dewormer Albendazole 1L',    'VET_DRUGS',  1200.00, 20,  6, 'bottle'),
  ('Acaricide Spray 500ml',      'VET_DRUGS',   850.00, 18,  6, 'bottle'),
  ('Multivitamin Supplement 100ml', 'VET_DRUGS', 600.00, 22, 6, 'bottle');

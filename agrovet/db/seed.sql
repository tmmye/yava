USE ndagani_pos;

-- Sample products (optional)
INSERT INTO products (name, category, unit_price, stock, reorder_level, unit) VALUES
  ('DAP Fertilizer 50kg',   'FERTILIZER', 5200.00, 4,  5,  'bag'),
  ('CAN Fertilizer 50kg',   'FERTILIZER', 3900.00, 20, 5,  'bag'),
  ('Maize Seed H614 2kg',   'SEEDS',      650.00,  50, 10, 'packet'),
  ('Dairy Meal 70kg',       'FEEDS',      3300.00, 15, 5,  'bag'),
  ('Oxytetracycline 100ml', 'VET_DRUGS',  450.00,  30, 8,  'bottle');

-- Users are not seeded: create the first ADMIN from the app so the password is hashed properly.

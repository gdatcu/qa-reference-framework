-- Runs after the app's own api/seed.sql. Adds what the live copy has but seed.sql does not create,
-- so the CI copy behaves like apps.qualiadept.eu/testaurant.

-- api.php converts prices with this table (live rates on 21 Dec 2026: 1 RON = 0.20 EUR = 0.22 USD)
CREATE TABLE IF NOT EXISTS exchange_rates (
  base_currency CHAR(3) NOT NULL,
  currency CHAR(3) NOT NULL,
  rate DECIMAL(12,6) NOT NULL,
  PRIMARY KEY (base_currency, currency)
);
INSERT INTO exchange_rates (base_currency, currency, rate) VALUES
  ('RON', 'EUR', 0.200000),
  ('RON', 'USD', 0.220000)
ON DUPLICATE KEY UPDATE rate = VALUES(rate);

-- Menu photos, as on the live copy (seed.sql leaves image_url empty)
UPDATE menu_items SET image_url = CONCAT('http://127.0.0.1:8080/testaurant/menu_photos/', CASE name
  WHEN 'Margherita Pizza' THEN 'margherita.jpg'
  WHEN 'Pepperoni Pizza' THEN 'pepperoni_pizza.jpg'
  WHEN 'Carbonara Pasta' THEN 'carbonara_pasta.jpg'
  WHEN 'Caesar Salad' THEN 'caesar_salad.jpg'
  WHEN 'Lemonade' THEN 'lemonade.jpg'
  WHEN 'Espresso' THEN 'espresso.jpg'
END)
WHERE name IN ('Margherita Pizza', 'Pepperoni Pizza', 'Carbonara Pasta', 'Caesar Salad', 'Lemonade', 'Espresso');

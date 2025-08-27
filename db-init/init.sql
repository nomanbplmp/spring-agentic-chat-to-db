-- Schema and sample data for sales database

CREATE TABLE IF NOT EXISTS customers(
  id SERIAL PRIMARY KEY,
  name TEXT,
  city TEXT
);

CREATE TABLE IF NOT EXISTS orders(
  id SERIAL PRIMARY KEY,
  customer_id INT REFERENCES customers(id),
  amount NUMERIC(10,2),
  created_at TIMESTAMP DEFAULT now()
);

-- Seed data
INSERT INTO customers(name, city) VALUES
  ('Alice','Austin'),
  ('Bob','Boston'),
  ('Carol','Chicago')
ON CONFLICT DO NOTHING;

INSERT INTO orders(customer_id, amount, created_at) VALUES
  (1,120.50, now()-interval '2 days'),
  (1, 80.00, now()-interval '1 day'),
  (2,200.00, now()-interval '7 days'),
  (3, 50.00, now()-interval '3 days')
ON CONFLICT DO NOTHING;

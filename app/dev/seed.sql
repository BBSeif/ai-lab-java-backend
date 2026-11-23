INSERT INTO category (name) SELECT 'cat-' || g FROM generate_series(1, 5) g;

WITH c AS (SELECT id, row_number() OVER (ORDER BY id) - 1 AS rn FROM category)
INSERT INTO product (name, price, category_id)
SELECT 'product-' || g, 10 + g, c.id
FROM generate_series(1, 50) g
JOIN c ON c.rn = g % 5;

INSERT INTO orders (customer_email)
SELECT 'user' || g || '@example.com' FROM generate_series(1, 20) g;

INSERT INTO order_item (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1 + (n % 3), p.price
FROM orders o
CROSS JOIN generate_series(1, 3) n
JOIN (SELECT id, price, row_number() OVER (ORDER BY id) - 1 AS rn FROM product) p
  ON p.rn = (o.id * 3 + n) % 50;
INSERT INTO category (name)
SELECT 'load-cat-' || g FROM generate_series(1, 1000) g;

INSERT INTO product (name, price, category_id)
SELECT 'item ' || substr(md5(g::text), 1, 12),
       round((random() * 1000)::numeric, 2),
       (SELECT min(id) FROM category WHERE name = 'load-cat-1') + (g % 1000)
FROM generate_series(1, 500000) g;

ANALYZE product;
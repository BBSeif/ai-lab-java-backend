\echo === Q1: category + price range
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM product
WHERE category_id = (SELECT min(id) FROM category WHERE name = 'load-cat-1') + 42
  AND price BETWEEN 100 AND 200;

\echo === Q2: price range only
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM product WHERE price BETWEEN 100 AND 110;

\echo === Q3: name contains
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM product WHERE lower(name) LIKE '%a3f9%';
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- category + диапазон цены; левый префикс заменяет idx_product_category_id
CREATE INDEX idx_product_category_price ON product (category_id, price);

-- диапазон цены без категории
CREATE INDEX idx_product_price ON product (price);

-- поиск по подстроке: выражение должно совпадать с запросом (lower(name))
CREATE INDEX idx_product_name_trgm ON product USING gin (lower(name) gin_trgm_ops);

DROP INDEX idx_product_category_id;
INSERT INTO inventory(sku, product_name, quantity)
VALUES ('iphone-13', 'iPhone 13 128GB', 10)
    ON CONFLICT (sku) DO NOTHING;

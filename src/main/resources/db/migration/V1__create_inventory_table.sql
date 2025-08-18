CREATE TABLE inventory (
                           sku TEXT PRIMARY KEY,
                           product_name TEXT NOT NULL,
                           quantity INT NOT NULL,
                           created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
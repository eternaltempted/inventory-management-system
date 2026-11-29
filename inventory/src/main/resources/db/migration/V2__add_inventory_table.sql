CREATE TABLE inventory (
    batch_id BIGINT NOT NULL REFERENCES public.product_batch(id),
    qty NUMERIC(12,3) NOT NULL CHECK (qty>=0),

    PRIMARY KEY (batch_id)
);
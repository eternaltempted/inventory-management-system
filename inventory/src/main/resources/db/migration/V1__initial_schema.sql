CREATE TYPE public.actor_role AS ENUM('administrator', 'manager', 'courier');
CREATE TYPE public.document_status AS ENUM('completed', 'draft', 'cancelled');
CREATE TYPE public.delivery_status AS ENUM('delivered', 'pending', 'not delivered');

CREATE TABLE public.actor (
    id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(60) NOT NULL,
    surname VARCHAR(60) NOT NULL,
    email_address VARCHAR(254) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER
);
CREATE TABLE public.warehouse_actor (
    id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_id INTEGER UNIQUE NOT NULL REFERENCES public.actor(id),
    password_hashed VARCHAR(255) NOT NULL,
    role actor_role NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES public.warehouse_actor(id)
);
CREATE TABLE public.counterparty (
    id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(60),
    surname VARCHAR(60),
    company_name VARCHAR(100),
    phone_number VARCHAR(20) NOT NULL,
    email_address VARCHAR(254) NOT NULL,
    city VARCHAR(60) NOT NULL,
    region VARCHAR(60) NOT NULL,
    district VARCHAR(60) NOT NULL,
    postal_code VARCHAR(5) NOT NULL,
    street_address VARCHAR(100) NOT NULL,

    CHECK (
        (
            first_name IS NOT NULL AND
            surname IS NOT NULL AND
            company_name IS NULL
        )
        OR
        (
            company_name IS NOT NULL AND
            first_name IS NULL AND
            surname IS NULL
        )
    )
);

ALTER TABLE public.actor
ADD CONSTRAINT actor_created_by_fk
FOREIGN KEY (created_by) REFERENCES public.warehouse_actor(id);

CREATE INDEX counterparty_company_name_city_idx ON public.counterparty(company_name, city);

CREATE TABLE public.product_category (
    id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(60) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id)
);
CREATE TABLE public.unit_measure(
    id SMALLINT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    measure_name VARCHAR(10) UNIQUE NOT NULL,
    measure_symbol VARCHAR(10) UNIQUE NOT NULL
);
CREATE TABLE public.vat_rate(
    vat_percentage NUMERIC(5,2) NOT NULL PRIMARY KEY
        CHECK(vat_percentage >= 0 AND vat_percentage <= 100)
);

CREATE TABLE public.product(
    id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(254),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id),
    updated_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id),
    category_id INTEGER NOT NULL REFERENCES public.product_category(id),
    unit_measure SMALLINT NOT NULL REFERENCES public.unit_measure(id),
    unit_price NUMERIC(12,2) NOT NULL CHECK(unit_price>=0),
    abc_classification CHARACTER(1) CHECK (abc_classification IN ('a', 'b', 'c')),
    is_fragile BOOLEAN NOT NULL DEFAULT FALSE,
    contains_toxic_substance BOOLEAN NOT NULL DEFAULT FALSE,
    is_temperature_sensitive BOOLEAN NOT NULL DEFAULT FALSE,
    requires_expiry_control BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE public.product_batch(
    id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES public.product(id),
    batch_number VARCHAR(50) NOT NULL,
    expiry_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id),

    CONSTRAINT product_batch_product_number_uq UNIQUE (product_id, batch_number)
);

CREATE TABLE public.inbound_receipt(
    id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(100) UNIQUE NOT NULL,
    current_status document_status NOT NULL DEFAULT 'draft',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id),
    counterparty_id INTEGER NOT NULL REFERENCES public.counterparty(id),
    delivered_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_sum_without_vat NUMERIC(12,2) NOT NULL CHECK(total_sum_without_vat>=0),
    total_sum_with_vat NUMERIC(12,2) NOT NULL CHECK(total_sum_with_vat>=0 AND total_sum_with_vat >= total_sum_without_vat)
);
CREATE TABLE public.inbound_receipt_item(
    inbound_receipt_id BIGINT NOT NULL REFERENCES inbound_receipt(id),
    batch_id BIGINT NOT NULL REFERENCES product_batch(id),
    unit_price NUMERIC(12,2) NOT NULL CHECK ( unit_price>=0 ),
    price_without_vat NUMERIC(12,2) NOT NULL CHECK ( price_without_vat>=0 ),
    price_with_vat NUMERIC(12,2) NOT NULL CHECK ( price_with_vat>=0 AND price_with_vat >= price_without_vat ),
    qty_accepted NUMERIC(12,3) NOT NULL CHECK ( qty_accepted>=0 ),
    qty_delivered NUMERIC(12,3) NOT NULL CHECK ( qty_delivered>=0 ),
    qty_deviation NUMERIC(12,3) NOT NULL CHECK (qty_deviation = qty_delivered - qty_accepted),
    reason_of_deviation VARCHAR(100),
    vat_percentage NUMERIC(5,2) NOT NULL REFERENCES public.vat_rate(vat_percentage),

    PRIMARY KEY (inbound_receipt_id, batch_id)
);

CREATE TABLE public.outbound_delivery(
    id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(60) UNIQUE NOT NULL,
    current_status document_status NOT NULL DEFAULT 'draft',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by INTEGER NOT NULL REFERENCES public.warehouse_actor(id),
    counterparty_id INTEGER NOT NULL REFERENCES public.counterparty(id),
    courier_id INTEGER NOT NULL references public.warehouse_actor(id),
    delivered_at TIMESTAMPTZ,
    delivery_status delivery_status NOT NULL DEFAULT 'pending',
    reason_of_failed_delivery VARCHAR(100),
    total_sum_without_vat NUMERIC(12,2) NOT NULL CHECK(total_sum_without_vat>=0),
    total_sum_with_vat NUMERIC(12,2) NOT NULL CHECK(total_sum_with_vat>=0 AND total_sum_with_vat >= total_sum_without_vat)
);
CREATE TABLE public.outbound_delivery_item(
    outbound_delivery_id BIGINT NOT NULL REFERENCES outbound_delivery(id),
    batch_id BIGINT NOT NULL REFERENCES public.product_batch(id),
    qty NUMERIC(12,3) NOT NULL CHECK ( qty>0 ),
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price>=0),
    price_without_vat NUMERIC(12,2) NOT NULL CHECK ( price_without_vat>=0),
    price_with_vat NUMERIC(12,2) NOT NULL CHECK ( price_with_vat>=0 AND price_with_vat>=price_without_vat ),
    vat_percentage NUMERIC(5,2) NOT NULL REFERENCES public.vat_rate(vat_percentage),

    PRIMARY KEY(outbound_delivery_id, batch_id)
);
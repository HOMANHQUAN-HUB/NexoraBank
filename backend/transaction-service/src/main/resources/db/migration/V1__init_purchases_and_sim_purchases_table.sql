CREATE TABLE purchases (
    id UUID NOT NULL PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id BIGINT NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    discount_percent NUMERIC(5, 2),
    max_discount_amount NUMERIC(12, 2),
    final_amount NUMERIC(12, 2) NOT NULL,
    transaction_status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE sim_purchases (
    id UUID NOT NULL PRIMARY KEY DEFAULT gen_random_uuid(),
    purchase_id UUID NOT NULL UNIQUE,
    sim_number VARCHAR(10) NOT NULL UNIQUE,
    serial_number VARCHAR(20) NOT NULL UNIQUE,
    carrier VARCHAR(20) NOT NULL,
    type VARCHAR(20) NOT NULL,
    CONSTRAINT FK_sim_purchases_purchases
        FOREIGN KEY (purchase_id) REFERENCES purchases(id)
);
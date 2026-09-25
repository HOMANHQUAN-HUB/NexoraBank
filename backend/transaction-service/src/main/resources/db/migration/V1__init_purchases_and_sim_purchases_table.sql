CREATE TABLE purchases (
    id RAW(16) DEFAULT SYS_GUID() NOT NULL PRIMARY KEY,
    customer_id NUMBER(19) NOT NULL,
    price NUMBER(12, 2) NOT NULL,
    discount_percent NUMBER(5, 2),
    max_discount_amount NUMBER(12, 2),
    final_amount NUMBER(12, 2) NOT NULL,
    transaction_status VARCHAR2(20) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by NUMBER(19),
    updated_by NUMBER(19),
    deleted_at TIMESTAMP,
    deleted_by NUMBER(19),
    version NUMBER(19) DEFAULT 0 NOT NULL
);

CREATE TABLE sim_purchases (
    id RAW(16) DEFAULT SYS_GUID() NOT NULL PRIMARY KEY,
    purchase_id RAW(16) NOT NULL UNIQUE,
    sim_number VARCHAR2(10) NOT NULL UNIQUE,
    serial_number VARCHAR2(20) NOT NULL UNIQUE,
    carrier VARCHAR2(20) NOT NULL,
    type VARCHAR2(20) NOT NULL,
    CONSTRAINT FK_sim_purchases_purchases
        FOREIGN KEY (purchase_id) REFERENCES purchases(id)
);
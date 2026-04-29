CREATE TABLE audit_log (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    action VARCHAR(50) NOT NULL,
    target_id BIGINT,
    audit_status VARCHAR(20) NOT NULL,
    message VARCHAR(255),
    created_at TIMESTAMP
);

CREATE TABLE transfer_account (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_number VARCHAR(15) NOT NULL UNIQUE,
    account_name VARCHAR(50) NOT NULL,
    account_type VARCHAR(10) NOT NULL,
    account_status VARCHAR(10) NOT NULL,
    balance DECIMAL(18, 2) NOT NULL,
    per_transaction_limit DECIMAL(18, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    created_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE transfer_detail (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    from_id BIGINT NOT NULL,
    to_id BIGINT NOT NULL,
    amount DECIMAL(18, 2) NOT NULL,
    transfer_status VARCHAR(20) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    created_at TIMESTAMP
);

INSERT INTO transfer_account (
    customer_id, account_number, account_name, account_type, account_status,
    balance, per_transaction_limit, currency,
    created_at, created_by, updated_at, updated_by, version
)
VALUES
    (3, 'ACC000000000003', 'Nguyen Van An', 'CHECKING', 'ACTIVE', 50000000.00, 20000000.00, 'VND', NOW(), '3', NOW(), '3', 0),
    (4, 'ACC000000000004', 'Tran Thi Bich', 'CHECKING', 'ACTIVE', 30000000.00, 10000000.00, 'VND', NOW(), '4', NOW(), '4', 0),
    (5, 'ACC000000000005', 'Le Hoang Minh', 'SAVINGS',  'INACTIVE', 75000000.00, 15000000.00, 'VND', NOW(), '5', NOW(), '5', 0);
CREATE TABLE audit_log (
                           id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           action VARCHAR2(50) NOT NULL,
                           target_id NUMBER(19),
                           audit_status VARCHAR2(20) NOT NULL,
                           message VARCHAR2(255),
                           created_at TIMESTAMP
);

CREATE TABLE transfer_account (
    id NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id NUMBER(19) NOT NULL,
    account_number VARCHAR2(15) NOT NULL UNIQUE,
    account_name VARCHAR2(50) NOT NULL,
    account_type VARCHAR2(10) NOT NULL,
    account_status VARCHAR2(10) NOT NULL,
    balance NUMBER(18, 2) NOT NULL,
    per_transaction_limit NUMBER(18, 2) NOT NULL,
    currency VARCHAR2(10) NOT NULL,
    created_at TIMESTAMP,
    created_by VARCHAR2(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR2(100),
    version NUMBER(19) DEFAULT 0 NOT NULL
);

CREATE TABLE transfer_detail (
    id RAW(16) DEFAULT SYS_GUID() PRIMARY KEY,
    from_id NUMBER(19) NOT NULL,
    to_id NUMBER(19) NOT NULL,
    amount NUMBER(18, 2) NOT NULL,
    transfer_status VARCHAR2(20) NOT NULL,
    currency VARCHAR2(10) NOT NULL,
    created_at TIMESTAMP
);

INSERT INTO transfer_account (
    customer_id, account_number, account_name, account_type, account_status,
    balance, per_transaction_limit, currency,
    created_at, created_by, updated_at, updated_by, version
)
VALUES
    (3, 'ACC000000000003', 'Nguyen Van An', 'CHECKING', 'ACTIVE', 50000000.00, 20000000.00, 'VND', SYSTIMESTAMP, '3', SYSTIMESTAMP, '3', 0);

INSERT INTO transfer_account (
    customer_id, account_number, account_name, account_type, account_status,
    balance, per_transaction_limit, currency,
    created_at, created_by, updated_at, updated_by, version
)
VALUES
    (4, 'ACC000000000004', 'Tran Thi Bich', 'CHECKING', 'ACTIVE', 30000000.00, 10000000.00, 'VND', SYSTIMESTAMP, '4', SYSTIMESTAMP, '4', 0);

INSERT INTO transfer_account (
    customer_id, account_number, account_name, account_type, account_status,
    balance, per_transaction_limit, currency,
    created_at, created_by, updated_at, updated_by, version
)
VALUES
    (5, 'ACC000000000005', 'Le Hoang Minh', 'SAVINGS', 'INACTIVE', 75000000.00, 15000000.00, 'VND', SYSTIMESTAMP, '5', SYSTIMESTAMP, '5', 0);
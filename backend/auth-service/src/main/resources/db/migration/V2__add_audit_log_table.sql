CREATE TABLE audit_log (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    action VARCHAR(50) NOT NULL,
    target_id BIGINT,
    audit_status VARCHAR(20) NOT NULL,
    message VARCHAR(255),
    created_at DATETIME2
);
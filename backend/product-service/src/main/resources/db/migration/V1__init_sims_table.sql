CREATE TABLE sims (
    id BIGSERIAL PRIMARY KEY,
    sim_number VARCHAR(10) NOT NULL UNIQUE,
    serial_number VARCHAR(20) NOT NULL UNIQUE,
    carrier VARCHAR(20) NOT NULL,
    type VARCHAR(20) NOT NULL,
    sim_status VARCHAR(20) NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    created_at TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP,
    updated_by BIGINT,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_sims_sim_status ON sims(sim_status);
CREATE INDEX idx_sims_carrier ON sims(carrier);
CREATE INDEX idx_sims_type ON sims(type);
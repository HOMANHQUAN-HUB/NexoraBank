CREATE TABLE sim_discounts (
    id BIGSERIAL PRIMARY KEY,
    sim_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    discount_percent NUMERIC(5, 2) NOT NULL,
    max_discount_amount NUMERIC(12, 2),
    started_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP NOT NULL,
    discount_status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP,
    updated_by BIGINT,
    deleted_at TIMESTAMP,
    deleted_by BIGINT,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_sim_discounts_sim_id ON sim_discounts (sim_id);
CREATE INDEX idx_sim_discounts_discount_status ON sim_discounts (discount_status);

INSERT INTO sim_discounts (sim_id, name, description, discount_percent, max_discount_amount, started_at, ended_at, discount_status)
VALUES
    (1,  'Khuyến mãi Viettel tháng 4',   'Giảm giá SIM Viettel nhân dịp 30/4',    20.00, 50000.00, '2026-04-01 00:00:00', '2026-04-30 23:59:59', 'ACTIVE'),
    (2,  'Flash Sale SIM Viettel',       'Flash sale cuối tuần',                  15.00, 30000.00, '2026-03-29 00:00:00', '2026-03-30 23:59:59', 'ACTIVE'),
    (6,  'Ưu đãi eSIM Viettel',          'Giảm giá eSIM Viettel tháng 3',         10.00, NULL,     '2026-03-01 00:00:00', '2026-03-31 23:59:59', 'ACTIVE'),
    (7,  'Combo eSIM Viettel',           'Ưu đãi mua combo eSIM + gói data',      25.00, 75000.00, '2026-04-01 00:00:00', '2026-04-15 23:59:59', 'ACTIVE'),
    (8,  'Khuyến mãi MobiFone tháng 4',  'Giảm giá SIM MobiFone nhân dịp lễ',     15.00, 40000.00, '2026-04-01 00:00:00', '2026-04-30 23:59:59', 'ACTIVE'),
    (9,  'Sale SIM MobiFone',            'Ưu đãi cuối tháng MobiFone',            10.00, 20000.00, '2026-03-25 00:00:00', '2026-03-31 23:59:59', 'ACTIVE'),
    (11, 'Ưu đãi eSIM MobiFone',         'Giảm giá eSIM MobiFone tháng 3',        20.00, NULL,     '2026-03-01 00:00:00', '2026-03-31 23:59:59', 'ACTIVE'),
    (13, 'Khuyến mãi VinaPhone tháng 4', 'Giảm giá SIM VinaPhone nhân dịp 30/4',  10.00, 25000.00, '2026-04-01 00:00:00', '2026-04-30 23:59:59', 'ACTIVE'),
    (16, 'Ưu đãi eSIM VinaPhone',        'Khuyến mãi eSIM VinaPhone đặc biệt',    15.00, 35000.00, '2026-03-15 00:00:00', '2026-04-15 23:59:59', 'ACTIVE'),
    (17, 'Sale SIM Vietnamobile',        'Giảm giá mạnh SIM Vietnamobile tháng 3',30.00, 30000.00, '2026-03-01 00:00:00', '2026-03-31 23:59:59', 'EXPIRED'),
    (20, 'Ưu đãi eSIM Vietnamobile',     'Khuyến mãi eSIM Vietnamobile đặc biệt', 25.00, NULL,     '2026-04-01 00:00:00', '2026-04-30 23:59:59', 'ACTIVE');
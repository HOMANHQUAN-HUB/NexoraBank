CREATE TABLE fund (
    id          BIGINT        IDENTITY(1,1) NOT NULL PRIMARY KEY,
    entity_id   NVARCHAR(20)  NOT NULL,
    fund_name   NVARCHAR(100) NOT NULL,
    fund_staus  NVARCHAR(20)  NOT NULL,   -- keep typo to match entity field
    short_code  NVARCHAR(10)  NOT NULL,
    CONSTRAINT uq_fund_entity UNIQUE (entity_id)
);

CREATE TABLE product_group (
    id                 BIGINT        IDENTITY(1,1) NOT NULL PRIMARY KEY,
    fund_id            BIGINT        NOT NULL,
    product_group_name NVARCHAR(100) NOT NULL,
    product_status     NVARCHAR(20)  NOT NULL,
    short_code         NVARCHAR(10)  NOT NULL,
    CONSTRAINT fk_pg_fund FOREIGN KEY (fund_id) REFERENCES fund(id)
);

CREATE TABLE product (
    id               BIGINT        IDENTITY(1,1) NOT NULL PRIMARY KEY,
    product_group_id BIGINT        NOT NULL,
    product_name     NVARCHAR(100) NOT NULL,
    product_type     NVARCHAR(20)  NOT NULL,   -- ACCUMULATION | PENSION
    product_status   NVARCHAR(20)  NOT NULL,
    short_code       NVARCHAR(10)  NOT NULL,
    CONSTRAINT fk_product_group FOREIGN KEY (product_group_id) REFERENCES product_group(id)
);

CREATE TABLE investment (
    id                 BIGINT        IDENTITY(1,1) NOT NULL PRIMARY KEY,
    product_id         BIGINT        NOT NULL,
    investment_name    NVARCHAR(100) NOT NULL,
    investment_status  NVARCHAR(20)  NOT NULL,
    short_code         NVARCHAR(10)  NOT NULL,
    selection_method   NVARCHAR(20)  NOT NULL,  -- EXACT_DATE | NEAREST_DATE
    CONSTRAINT fk_investment_product FOREIGN KEY (product_id) REFERENCES product(id)
);

CREATE TABLE unit_price (
    id            BIGINT          IDENTITY(1,1) NOT NULL PRIMARY KEY,
    investment_id BIGINT          NOT NULL,
    price_date    DATE            NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    unit_price    DECIMAL(18, 2)  NOT NULL,
    CONSTRAINT fk_unit_price_investment FOREIGN KEY (investment_id) REFERENCES investment(id)
);

CREATE TABLE investor_account_investment (
    id                  BIGINT          IDENTITY(1,1) NOT NULL PRIMARY KEY,
    investment_id       BIGINT          NOT NULL,
    investor_account_id BIGINT          NOT NULL,
    balance             DECIMAL(18, 2)  NULL,
    strategy            DECIMAL(8, 6)   NOT NULL,
    units               DECIMAL(8, 6)   NULL,
    unit_price_id       BIGINT          NOT NULL,
    CONSTRAINT fk_iai_investment       FOREIGN KEY (investment_id)       REFERENCES investment(id),
    CONSTRAINT fk_iai_investor_account FOREIGN KEY (investor_account_id) REFERENCES investor_account(id),
    CONSTRAINT fk_iai_unit_price       FOREIGN KEY (unit_price_id)       REFERENCES unit_price(id)
);
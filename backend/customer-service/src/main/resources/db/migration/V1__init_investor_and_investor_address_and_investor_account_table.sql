CREATE TABLE investor (
    id             BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    given_name     NVARCHAR(50)  NOT NULL,
    surname        NVARCHAR(50)  NOT NULL,
    dob            DATE          NOT NULL,
    status         NVARCHAR(20)  NOT NULL,
    title          NVARCHAR(10)  NOT NULL,
    gender         NVARCHAR(10)  NOT NULL,
    retirement_age INT           NOT NULL,
    tfn            NVARCHAR(9)   NOT NULL,
    email          NVARCHAR(100) NOT NULL,
    primary_phone  NVARCHAR(25)  NOT NULL,
    best_contact_method  NVARCHAR(30) NOT NULL,
    next_contact_method  NVARCHAR(30) NOT NULL,
    mobile         NVARCHAR(25)  NOT NULL,
    second_phone   NVARCHAR(25)  NOT NULL,
    created_at     DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
    updated_at     DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
    version        BIGINT        NOT NULL DEFAULT 0
);

CREATE TABLE investor_account (
    id          BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    status      NVARCHAR(20) NOT NULL,
    investor_id BIGINT       NOT NULL,
    product_id  BIGINT       NULL,
    start_date  DATE,
    created_at  DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
    version     BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_investor_account_investor FOREIGN KEY (investor_id) REFERENCES investor(id)
);

CREATE TABLE investor_address (
    id            BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    street_number NVARCHAR(20)  NOT NULL,
    street_name_1 NVARCHAR(100) NOT NULL,
    street_name_2 NVARCHAR(100) NULL,
    city          NVARCHAR(50)  NOT NULL,
    property_name NVARCHAR(100) NULL,
    district      NVARCHAR(50)  NOT NULL,
    post_code     NVARCHAR(25)  NOT NULL,
    investor_id   BIGINT        NOT NULL UNIQUE,
    CONSTRAINT fk_investor_address_investor FOREIGN KEY (investor_id) REFERENCES investor(id)
);
CREATE TABLE user_profiles(
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    given_name NVARCHAR(50) NOT NULL,
    surname NVARCHAR(50) NOT NULL,
    dob DATE NOT NULL,
    phone NVARCHAR(15) UNIQUE NOT NULL,
    address NVARCHAR(255),
    gender NVARCHAR(255) NOT NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE users(
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_profile_id BIGINT NOT NULL,
    username NVARCHAR(32) UNIQUE NOT NULL,
    password NVARCHAR(255) NOT NULL,
    email NVARCHAR(255) UNIQUE NOT NULL,
    user_status NVARCHAR(255) NOT NULL,
    role NVARCHAR(255) NOT NULL,
    last_login DATETIME2,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT FK_users_user_profiles
        FOREIGN KEY (user_profile_id) REFERENCES user_profiles(id)
);
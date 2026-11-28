-- Minimal user table. Auth fields (password hash, etc.) are added by a later migration.
CREATE TABLE users (
    id               UUID         PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    email            VARCHAR(255) NOT NULL,
    upi_id           VARCHAR(100),
    time_zone        VARCHAR(64)  NOT NULL DEFAULT 'UTC',
    default_currency VARCHAR(3)   NOT NULL DEFAULT 'INR',
    created_at       TIMESTAMPTZ  NOT NULL,
    updated_at       TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
);
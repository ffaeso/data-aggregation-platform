CREATE EXTENSION IF NOT EXISTS citext;

CREATE TABLE users
(
    id         bigserial PRIMARY KEY,
    username   citext    NOT NULL UNIQUE,
    password   text      NOT NULL,
    role       text      NOT NULL DEFAULT 'ADMIN',
    enabled    boolean   NOT NULL DEFAULT TRUE,
    created_at timestamp NOT NULL DEFAULT NOW(),
    updated_at timestamp NOT NULL DEFAULT NOW()
);

-- fast email lookups during login
CREATE INDEX idx_users_username ON users (username);

-- index for filtering by role
CREATE INDEX idx_users_role ON users (role);
CREATE TABLE users (
                       id              UUID PRIMARY KEY,
                       email           VARCHAR(255) NOT NULL UNIQUE,
                       password_hash   VARCHAR(255) NOT NULL,  -- Argon2id or BCrypt
                       status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                       created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE user_roles (
                            user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                            role_name       VARCHAR(50) NOT NULL,
                            PRIMARY KEY (user_id, role_name)
);

CREATE TABLE refresh_tokens (
                                id              UUID PRIMARY KEY,
                                user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                token_hash      CHAR(64) NOT NULL UNIQUE,
                                family_id       UUID NOT NULL,
                                replaced_by     UUID NULL,
                                expires_at      TIMESTAMPTZ NOT NULL,
                                revoked_at      TIMESTAMPTZ NULL,
                                created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE accounts ADD COLUMN owner_user_id UUID REFERENCES users(id);
CREATE INDEX idx_accounts_owner ON accounts(owner_user_id);
-- Case-insensitive uniqueness (handles User@Example.com vs user@example.com)
CREATE UNIQUE INDEX uq_users_email_lower ON users (LOWER(email));

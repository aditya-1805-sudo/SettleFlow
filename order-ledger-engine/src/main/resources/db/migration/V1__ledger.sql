CREATE TABLE accounts (
                          id              UUID PRIMARY KEY,
                          currency        VARCHAR(3) NOT NULL,
                          status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                          version         BIGINT NOT NULL DEFAULT 0,
                          created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ledger_entries (
                                id              UUID PRIMARY KEY,
                                account_id      UUID NOT NULL REFERENCES accounts(id),
                                entry_type      VARCHAR(10) NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
                                amount_minor    BIGINT NOT NULL CHECK (amount_minor > 0),
                                reference_id    UUID NOT NULL,          -- order_id or transfer_id
                                idempotency_key VARCHAR(128) NOT NULL UNIQUE,
                                created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_ledger_account_created ON ledger_entries(account_id, created_at DESC);

--Tracks the lifecycle state of a customer request
CREATE TABLE orders (
                        id              UUID PRIMARY KEY,
                        account_id      UUID NOT NULL REFERENCES accounts(id),
                        amount_minor    BIGINT NOT NULL CHECK (amount_minor > 0),
                        status          VARCHAR(24) NOT NULL,   -- PENDING, SETTLED, FAILED
                        version         BIGINT NOT NULL DEFAULT 0,
                        updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE idempotency_keys (
    idempotency_key VARCHAR(128) PRIMARY KEY,
    endpoint        VARCHAR(100) NOT NULL,
    request_hash    CHAR(64) NOT NULL,      -- SHA-256 of canonicalized request body
    response_status INT NOT NULL,
    response_body   JSONB NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
--kafka
-- Solves the "DB commit succeeded, Kafka publish failed" problem.
CREATE TABLE outbox_events (
                               id              UUID PRIMARY KEY,
                               aggregate_type  VARCHAR(50) NOT NULL,
                               aggregate_id    UUID NOT NULL,
                               event_type      VARCHAR(80) NOT NULL,
                               partition_key   VARCHAR(128) NOT NULL,
                               payload         JSONB NOT NULL,
                               status          VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, PUBLISHED, FAILED
                               retry_count     INT NOT NULL DEFAULT 0,
                               created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               published_at    TIMESTAMPTZ
);
CREATE INDEX idx_outbox_pending ON outbox_events(status, created_at) WHERE status = 'PENDING';


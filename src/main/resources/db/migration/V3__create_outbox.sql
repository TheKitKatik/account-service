CREATE TABLE account_create_outbox (
    account_id BIGINT PRIMARY KEY,
    is_pushed BOOLEAN NOT NULL DEFAULT FALSE,
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX account_create_outbox_pending_idx
    ON account_create_outbox (next_attempt_at, account_id)
    WHERE NOT is_pushed;

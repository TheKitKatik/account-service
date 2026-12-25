CREATE TABLE inbox_balance_event (
    account_id BIGINT PRIMARY KEY,
    event_id UUID NOT NULL,
    created_at TIMESTAMPTZ(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
);

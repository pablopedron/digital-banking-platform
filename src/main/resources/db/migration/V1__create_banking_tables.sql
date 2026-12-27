CREATE TABLE customers (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL CHECK (length(trim(name)) > 0),
    email VARCHAR(254) NOT NULL UNIQUE CHECK (length(trim(email)) > 0 AND email = lower(trim(email)))
);

CREATE TABLE accounts (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id),
    balance NUMERIC NOT NULL DEFAULT 0.00
        CHECK (balance >= 0 AND balance <= 9999999999999999.99 AND scale(balance) <= 2),
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR' CHECK (currency = 'EUR')
);

CREATE INDEX accounts_customer_id_idx ON accounts(customer_id);

CREATE TABLE transfers (
    id UUID PRIMARY KEY,
    source_account_id UUID NOT NULL REFERENCES accounts(id),
    target_account_id UUID NOT NULL REFERENCES accounts(id),
    amount NUMERIC NOT NULL
        CHECK (amount > 0 AND amount <= 9999999999999999.99 AND scale(amount) <= 2),
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR' CHECK (currency = 'EUR'),
    created_at TIMESTAMPTZ NOT NULL,
    CHECK (source_account_id <> target_account_id)
);

CREATE INDEX transfers_source_account_idx ON transfers(source_account_id);
CREATE INDEX transfers_target_account_idx ON transfers(target_account_id);

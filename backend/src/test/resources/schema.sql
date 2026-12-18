DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS categories;

-- Safe to re-run: nothing is dropped, so data survives restarts.
CREATE TABLE IF NOT EXISTS categories (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS transactions (
    id               BIGSERIAL PRIMARY KEY,
    description      VARCHAR(255)   NOT NULL,
    amount           NUMERIC(12,2)  NOT NULL CHECK (amount > 0),
    type             VARCHAR(10)    NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    category_id      BIGINT         NOT NULL,
    transaction_date DATE           NOT NULL,
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaction_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE INDEX IF NOT EXISTS idx_transactions_date ON transactions(transaction_date);
CREATE INDEX IF NOT EXISTS idx_transactions_category ON transactions(category_id);

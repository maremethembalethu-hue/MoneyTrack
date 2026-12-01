DROP TABLE IF EXISTS "categories"
DROP TABLE IF EXISTS "transactions"


CREATE TABLE IF NOT EXISTS "categories" (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS "transactions" (
    id                BIGSERIAL PRIMARY KEY,
    description       VARCHAR(255)  NOT NULL,
    amount            NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    type              VARCHAR(10)   NOT NULL CHECK (type IN ('INCOME','EXPENSE')),
    transaction_date  DATE          NOT NULL,
    category_id       BIGINT        NOT NULL REFERENCES categories(id),
    created_at        TIMESTAMP     NOT NULL DEFAULT NOW()
);
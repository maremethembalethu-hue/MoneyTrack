DROP TABLE IF EXISTS "transactions";
DROP TABLE IF EXISTS "categories";


CREATE TABLE IF NOT EXISTS "categories" (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS "transactions" (
    id BIGSERIAL PRIMARY KEY,
    description VARCHAR(255) NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    type VARCHAR(50) NOT NULL,
    category_id BIGINT NOT NULL,
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_transaction_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
);
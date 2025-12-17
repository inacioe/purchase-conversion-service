CREATE TABLE purchases (
    id VARCHAR(36) PRIMARY KEY,
    description VARCHAR(50) NOT NULL,
    transaction_date DATE NOT NULL,
    amount_usd NUMERIC(12, 2) NOT NULL
);

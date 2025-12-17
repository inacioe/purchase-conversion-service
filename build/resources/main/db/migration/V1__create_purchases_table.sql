CREATE TABLE purchases (
    id UUID PRIMARY KEY,
    description VARCHAR(50) NOT NULL,
    transaction_date DATE NOT NULL DEFAULT CURRENT_DATE,
    amount_usd DECIMAL(10,2) NOT NULL
);

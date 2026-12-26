-- Banking Application Database Schema

CREATE TABLE IF NOT EXISTS accounts (
                                        account_number VARCHAR(20) PRIMARY KEY,
    account_holder_name VARCHAR(100) NOT NULL,
    balance NUMERIC(15,2) NOT NULL CHECK (balance >= 0),
    failed_withdrawal_attempts INT NOT NULL DEFAULT 0 CHECK (failed_withdrawal_attempts >= 0),
    locked BOOLEAN NOT NULL DEFAULT FALSE
    );

CREATE TABLE IF NOT EXISTS transactions (
                                            transaction_id BIGSERIAL PRIMARY KEY,
                                            transaction_type VARCHAR(20) NOT NULL,
    source_account VARCHAR(20),
    destination_account VARCHAR(20),

    amount NUMERIC(15,2) NOT NULL CHECK (amount > 0),
    transaction_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,

    FOREIGN KEY (source_account)
    REFERENCES accounts(account_number)
    ON DELETE RESTRICT,

    FOREIGN KEY (destination_account)
    REFERENCES accounts(account_number)
    ON DELETE RESTRICT
    );
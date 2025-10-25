-- src/main/resources/schema.sql

-- Drop tables if they exist to allow clean restart
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS refund;

-- Payment Table
CREATE TABLE payment (
                         id VARCHAR(255) PRIMARY KEY,
                         amount DECIMAL(10, 2) NOT NULL,
                         currency VARCHAR(3) NOT NULL,
                         status VARCHAR(50) NOT NULL,
                         captured_amount DECIMAL(10, 2)
);

-- Refund Table
CREATE TABLE refund (
                        id VARCHAR(255) PRIMARY KEY,
                        payment_id VARCHAR(255) NOT NULL,
                        amount DECIMAL(10, 2) NOT NULL,
                        status VARCHAR(50) NOT NULL,
                        FOREIGN KEY (payment_id) REFERENCES payment(id)
);
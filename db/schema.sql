CREATE TABLE IF NOT EXISTS customers (
    customer_id TEXT PRIMARY KEY,
    first_name TEXT NOT NULL,
    surname TEXT NOT NULL,
    address TEXT NOT NULL,
    contact_details TEXT NOT NULL,
    password_hash TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number TEXT PRIMARY KEY,
    customer_id TEXT NOT NULL,
    account_type TEXT NOT NULL,
    balance REAL NOT NULL,
    company_name TEXT,
    company_address TEXT,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
    account_number TEXT NOT NULL,
    transaction_type TEXT NOT NULL,
    amount REAL NOT NULL,
    transaction_date TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

INSERT OR IGNORE INTO customers (customer_id, first_name, surname, address, contact_details, password_hash) VALUES
('CUST-001', 'Tsholofelo', 'Ramakaba', 'Plot 1042, Gaborone', '71111111', 'hash_pass_001'),
('CUST-002', 'Kabo', 'Motsumi', 'Plot 218, Francistown', '72222222', 'hash_pass_002'),
('CUST-003', 'Neo', 'Kgosi', 'Plot 89, Maun', '73333333', 'hash_pass_003'),
('CUST-004', 'Boitumelo', 'Tau', 'Plot 512, Palapye', '74444444', 'hash_pass_004');

INSERT OR IGNORE INTO accounts (account_number, customer_id, account_type, balance, company_name, company_address) VALUES
('ACC-1001', 'CUST-001', 'SAVINGS', 1500.00, NULL, NULL),
('ACC-1002', 'CUST-001', 'INVESTMENT', 2500.00, NULL, NULL),
('ACC-1003', 'CUST-001', 'CHEQUE', 3200.00, 'Botswana Tech Solutions', 'Plot 45, CBD Gaborone'),
('ACC-2001', 'CUST-002', 'SAVINGS', 800.00, NULL, NULL),
('ACC-2002', 'CUST-002', 'CHEQUE', 1950.00, 'Northern Logistics Ltd', 'Industrial Site, Francistown'),
('ACC-3001', 'CUST-003', 'INVESTMENT', 1200.00, NULL, NULL);

INSERT OR IGNORE INTO transactions (account_number, transaction_type, amount, transaction_date) VALUES
('ACC-1001', 'DEPOSIT', 1500.00, '2026-11-01 09:00:00'),
('ACC-1002', 'DEPOSIT', 2500.00, '2026-11-02 10:15:00'),
('ACC-1003', 'DEPOSIT', 3500.00, '2026-11-03 11:30:00'),
('ACC-1003', 'WITHDRAWAL', 300.00, '2026-11-05 14:20:00'),
('ACC-2001', 'DEPOSIT', 800.00, '2026-11-06 08:45:00'),
('ACC-3001', 'DEPOSIT', 1200.00, '2026-11-07 16:10:00');

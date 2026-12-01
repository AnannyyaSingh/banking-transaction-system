-- ==================================================
-- Banking Transaction Processing System
-- SQL Reporting
-- Newgen Software Assignment
-- ==================================================

USE banking_transaction_system;

-- ==================================================
-- Report 1: Top 10 Accounts by Transaction Volume
-- ==================================================

SELECT
    a.account_id,
    a.account_number,
    c.full_name AS customer_name,
    COUNT(t.transaction_id) AS total_transactions,
    SUM(t.amount) AS total_transaction_amount
FROM account a
INNER JOIN customer c
    ON a.customer_id = c.customer_id
INNER JOIN bank_transaction t
    ON (
        a.account_id = t.source_account_id
        OR a.account_id = t.destination_account_id
    )
WHERE t.status = 'SUCCESS'
GROUP BY
    a.account_id,
    a.account_number,
    c.full_name
ORDER BY
    total_transactions DESC,
    a.account_id ASC
LIMIT 10;

-- ==================================================
-- Report 2: Failed Transactions Grouped by Reason
-- ==================================================

SELECT
    failure_reason,
    COUNT(*) AS total_failures
FROM failed_transaction
GROUP BY failure_reason
ORDER BY
    total_failures DESC,
    failure_reason ASC;


-- ==================================================
-- Report 3: Daily Transaction Amounts
-- ==================================================

SELECT
    DATE(created_at) AS transaction_date,
    transaction_type,
    COUNT(*) AS total_transactions,
    SUM(amount) AS total_amount
FROM bank_transaction
WHERE status = 'SUCCESS'
GROUP BY
    DATE(created_at),
    transaction_type
ORDER BY
    transaction_date DESC,
    transaction_type ASC;


-- ==================================================
-- Report 4: Accounts with More Than N Transactions
-- ==================================================

SET @min_transactions = 100;

SELECT
    a.account_id,
    a.account_number,
    c.full_name AS customer_name,
    COUNT(t.transaction_id) AS total_transactions
FROM account a
INNER JOIN customer c
    ON a.customer_id = c.customer_id
INNER JOIN bank_transaction t
    ON (
        a.account_id = t.source_account_id
        OR a.account_id = t.destination_account_id
    )
WHERE t.status = 'SUCCESS'
GROUP BY
    a.account_id,
    a.account_number,
    c.full_name
HAVING COUNT(t.transaction_id) > @min_transactions
ORDER BY
    total_transactions DESC,
    a.account_id ASC;


-- ==================================================
-- Report 5: Customer Transaction History
-- ==================================================

SET @customer_id = 1;

SELECT
    c.customer_id,
    c.full_name AS customer_name,
    a.account_number,
    t.transaction_id,
    t.transaction_type,
    t.amount,
    CASE
        WHEN t.source_account_id = a.account_id
            THEN 'DEBIT'
        WHEN t.destination_account_id = a.account_id
            THEN 'CREDIT'
    END AS transaction_direction,
    t.status,
    t.description,
    t.created_at,
    t.completed_at
FROM customer c
INNER JOIN account a
    ON c.customer_id = a.customer_id
INNER JOIN bank_transaction t
    ON (
        a.account_id = t.source_account_id
        OR a.account_id = t.destination_account_id
    )
WHERE c.customer_id = @customer_id
ORDER BY
    t.created_at DESC,
    t.transaction_id DESC,
    a.account_id ASC
LIMIT 100;
-- ==================================================
-- Idempotency Key Collation Optimization
-- Banking Transaction Processing System
-- ==================================================

USE banking_transaction_system;

-- Exact idempotency key matching for transactions

ALTER TABLE bank_transaction
MODIFY COLUMN idempotency_key VARCHAR(100)
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_bin
NOT NULL;

-- Consistent matching for transaction audit records

ALTER TABLE transaction_audit
MODIFY COLUMN idempotency_key VARCHAR(100)
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_bin
DEFAULT NULL;

-- Consistent matching for failed transaction records

ALTER TABLE failed_transaction
MODIFY COLUMN idempotency_key VARCHAR(100)
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_bin
DEFAULT NULL;

-- ==================================================
-- Verify updated collation
-- ==================================================

SELECT
    TABLE_NAME,
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLLATION_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
AND COLUMN_NAME = 'idempotency_key';
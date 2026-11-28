-- ==================================================
-- Database Index Optimization
-- Banking Transaction Processing System
-- ==================================================

USE banking_transaction_system;

-- Improve transaction audit lookup by idempotency key

CREATE INDEX idx_audit_idempotency_key
ON transaction_audit (idempotency_key);

-- Improve failed transaction lookup by idempotency key

CREATE INDEX idx_failed_idempotency_key
ON failed_transaction (idempotency_key);

-- ==================================================
-- Verify newly created indexes
-- ==================================================

SHOW INDEX FROM transaction_audit;

SHOW INDEX FROM failed_transaction;
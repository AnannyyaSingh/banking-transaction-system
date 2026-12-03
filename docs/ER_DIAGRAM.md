# Entity Relationship (ER) Diagram

## 1. Database Overview

The Banking Transaction Processing System uses MySQL
as its relational database management system.

Database Name: `banking_transaction_system`

The database consists of five primary tables containing
35 columns and five foreign key relationships.

| Table | Number of Columns | Purpose |
|---|---:|---|
| customer | 5 | Customer information |
| account | 6 | Bank accounts and balances |
| bank_transaction | 10 | Banking transaction records |
| failed_transaction | 6 | Failed and rejected transactions |
| transaction_audit | 8 | Transaction audit trail |
| Total | 35 | |

## 2. Entity Relationship Diagram

```mermaid
erDiagram

    CUSTOMER ||--o{ ACCOUNT : owns
    ACCOUNT o|--o{ BANK_TRANSACTION : source
    ACCOUNT o|--o{ BANK_TRANSACTION : destination
    BANK_TRANSACTION o|--o{ FAILED_TRANSACTION : records
    BANK_TRANSACTION o|--o{ TRANSACTION_AUDIT : tracks

    CUSTOMER {
        bigint customer_id PK
        varchar(100) full_name
        varchar(100) email UK
        varchar(15) phone
        timestamp created_at
    }

    ACCOUNT {
        bigint account_id PK
        bigint customer_id FK
        varchar(20) account_number UK
        decimal(15,2) balance
        varchar(20) account_status
        timestamp created_at
    }

    BANK_TRANSACTION {
        bigint transaction_id PK
        varchar(100) idempotency_key UK
        varchar(20) transaction_type
        bigint source_account_id FK
        bigint destination_account_id FK
        decimal(15,2) amount
        varchar(20) status
        varchar(255) description
        timestamp created_at
        timestamp completed_at
    }

    FAILED_TRANSACTION {
        bigint failed_id PK
        bigint transaction_id FK
        varchar(100) idempotency_key
        varchar(100) failure_reason
        varchar(500) failure_description
        timestamp failed_at
    }

    TRANSACTION_AUDIT {
        bigint audit_id PK
        bigint transaction_id FK
        varchar(100) idempotency_key
        varchar(50) event_type
        varchar(20) previous_status
        varchar(20) new_status
        varchar(500) message
        timestamp created_at
    }
```

### Diagram Legend

- PK: Primary Key
- FK: Foreign Key
- UK: Unique Key
- One-to-many: One parent may have multiple child records.
- Optional relationship: A foreign key may contain NULL.

## 3. Database Table Definitions

### 3.1 Customer Table

The customer table stores customer identification
and contact information.

| Column | Data Type | Nullable | Constraint / Default |
|---|---|---|---|
| customer_id | BIGINT | No | PK, AUTO_INCREMENT |
| full_name | VARCHAR(100) | No | Required |
| email | VARCHAR(100) | No | UNIQUE |
| phone | VARCHAR(15) | Yes | NULL |
| created_at | TIMESTAMP | Yes | CURRENT_TIMESTAMP |

### 3.2 Account Table

The account table stores bank account information,
account balances and operational statuses.

| Column | Data Type | Nullable | Constraint / Default |
|---|---|---|---|
| account_id | BIGINT | No | PK, AUTO_INCREMENT |
| customer_id | BIGINT | No | FK |
| account_number | VARCHAR(20) | No | UNIQUE |
| balance | DECIMAL(15,2) | No | 0.00 |
| account_status | VARCHAR(20) | No | ACTIVE |
| created_at | TIMESTAMP | Yes | CURRENT_TIMESTAMP |

Supported account statuses:

- ACTIVE
- INACTIVE
- BLOCKED

### 3.3 Bank Transaction Table

The bank_transaction table stores banking transaction
details, including participating accounts, transaction
amounts, processing statuses and idempotency keys.

| Column | Data Type | Nullable | Constraint / Default |
|---|---|---|---|
| transaction_id | BIGINT | No | PK, AUTO_INCREMENT |
| idempotency_key | VARCHAR(100) | No | UNIQUE |
| transaction_type | VARCHAR(20) | No | Required |
| source_account_id | BIGINT | Yes | FK |
| destination_account_id | BIGINT | Yes | FK |
| amount | DECIMAL(15,2) | No | Required |
| status | VARCHAR(20) | No | PENDING |
| description | VARCHAR(255) | Yes | NULL |
| created_at | TIMESTAMP | Yes | CURRENT_TIMESTAMP |
| completed_at | TIMESTAMP | Yes | NULL |

Supported transaction types:

- DEPOSIT
- WITHDRAWAL
- TRANSFER

Account participation depends on the transaction type.

| Transaction Type | Source Account | Destination Account |
|---|---|---|
| DEPOSIT | NULL | Required |
| WITHDRAWAL | Required | NULL |
| TRANSFER | Required | Required |

These transaction-specific requirements are enforced
through application-level business validation.

### 3.4 Failed Transaction Table

The failed_transaction table records failed and rejected
transaction attempts for troubleshooting and reporting.

| Column | Data Type | Nullable | Constraint / Default |
|---|---|---|---|
| failed_id | BIGINT | No | PK, AUTO_INCREMENT |
| transaction_id | BIGINT | Yes | FK |
| idempotency_key | VARCHAR(100) | Yes | Indexed |
| failure_reason | VARCHAR(100) | No | Indexed |
| failure_description | VARCHAR(500) | Yes | NULL |
| failed_at | TIMESTAMP | Yes | CURRENT_TIMESTAMP |

The transaction_id column is nullable because a
failed transaction may have been rolled back before
a persistent transaction record was created.

The idempotency key can help associate failure
records with the original transaction request when
a valid key is available.

### 3.5 Transaction Audit Table

The transaction_audit table maintains an audit trail
of transaction events and status changes.

| Column | Data Type | Nullable | Constraint / Default |
|---|---|---|---|
| audit_id | BIGINT | No | PK, AUTO_INCREMENT |
| transaction_id | BIGINT | Yes | FK |
| idempotency_key | VARCHAR(100) | Yes | Indexed |
| event_type | VARCHAR(50) | No | Required |
| previous_status | VARCHAR(20) | Yes | NULL |
| new_status | VARCHAR(20) | Yes | NULL |
| message | VARCHAR(500) | Yes | NULL |
| created_at | TIMESTAMP | Yes | CURRENT_TIMESTAMP |

Nullable transaction references allow failure and
rejection events to be recorded independently of
the original transaction record.

## 4. Foreign Key Relationships

The database contains the following five foreign
key constraints.

| Constraint Name | Child Column | Referenced Column |
|---|---|---|
| fk_account_customer | account.customer_id | customer.customer_id |
| fk_transaction_source | bank_transaction.source_account_id | account.account_id |
| fk_transaction_destination | bank_transaction.destination_account_id | account.account_id |
| fk_failed_transaction | failed_transaction.transaction_id | bank_transaction.transaction_id |
| fk_audit_transaction | transaction_audit.transaction_id | bank_transaction.transaction_id |

### 4.1 Customer and Account

Relationship: One-to-many.

A customer may own zero or more bank accounts.
Every bank account must belong to exactly one customer.

### 4.2 Account and Bank Transaction

Relationship: Optional one-to-many.

An account may participate in multiple transactions
as either a source account or a destination account.

Each transaction can reference zero or one account
in each role, depending on the transaction type.

### 4.3 Bank Transaction and Failed Transaction

Relationship: Optional one-to-many.

A transaction may be associated with multiple
failure records.

A failure record may exist without a corresponding
persistent bank transaction record.

### 4.4 Bank Transaction and Transaction Audit

Relationship: Optional one-to-many.

A transaction may generate multiple audit events.

An audit event may exist independently when the
original transaction has been rejected or rolled back.

## 5. Database Integrity

### 5.1 Entity Integrity

Every table contains an auto-incrementing BIGINT
primary key that uniquely identifies each record.

### 5.2 Referential Integrity

Foreign key constraints maintain valid relationships
between customers, accounts, transactions, failure
records and audit records.

### 5.3 Unique Constraints

Unique constraints are maintained on:

- customer.email
- account.account_number
- bank_transaction.idempotency_key

The unique transaction idempotency key provides
database-level protection against duplicate
transaction records.

### 5.4 Monetary Precision

Account balances and transaction amounts use
DECIMAL(15,2) in MySQL and BigDecimal in Java.

This avoids floating-point precision errors during
financial calculations.

### 5.5 Failure and Audit Integrity

Failure and audit records support nullable transaction
references.

The application uses an independent database
transaction for failure logging so that failure
information can be retained after the original
transaction has rolled back.

## 6. Database Indexes

Indexes support transaction retrieval, account
lookups, reporting and audit queries.

| Table | Indexed Columns |
|---|---|
| customer | customer_id, email |
| account | account_id, customer_id, account_number |
| bank_transaction | transaction_id, idempotency_key, source_account_id, destination_account_id, created_at |
| failed_transaction | failed_id, transaction_id, failure_reason, idempotency_key |
| transaction_audit | audit_id, transaction_id, idempotency_key |

Additional indexes introduced during database
optimization:

- idx_failed_idempotency_key
- idx_audit_idempotency_key

Detailed execution plan analysis is available in
[SQL_OPTIMIZATION.md](../SQL_OPTIMIZATION.md).

## 7. Database Design Verification

The database structure was verified using MySQL
INFORMATION_SCHEMA metadata.

The verification confirmed:

- Five database tables.
- Thirty-five column definitions.
- Five foreign key relationships.
- Primary key definitions.
- Unique key definitions.
- Column data types.
- Column nullability.
- Default values.
- Auto-incrementing primary keys.

Verification was performed using read-only queries
without modifying existing database records.

## 8. Conclusion

The relational database design provides a structured
foundation for banking transaction processing.

Primary keys, foreign keys, unique constraints,
precise monetary data types and database indexes
support data consistency and efficient retrieval.

The separation of transaction records, failure
records and audit events supports transaction
traceability, troubleshooting and reporting.
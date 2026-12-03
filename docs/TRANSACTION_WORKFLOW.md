# Transaction Processing Workflow

## 1. Overview

The Banking Transaction Processing System supports
reliable and concurrent execution of banking
transactions.

The system supports three primary transaction types:

- Deposit
- Withdrawal
- Fund Transfer

Transaction processing incorporates business validation,
database transaction management, concurrency control,
idempotency, retry handling and audit logging.

## 2. Overall Transaction Processing Workflow

```mermaid
flowchart TD

    A["Transaction Request"] --> B["TransactionServiceImpl"]
    B --> C["Validate Request and Check Idempotency"]

    C --> D{"Existing Transaction?"}

    D -->|Matching Request| E["Return Existing Transaction"]
    D -->|Conflicting Request| F["Reject Request"]
    D -->|No| G["TransactionRetryService"]

    G --> H["TransactionExecutionService"]
    H --> I["Acquire Account Locks"]
    I --> J["Recheck Idempotency"]
    J --> K["Validate Business Rules"]

    K --> L{"Execution Successful?"}

    L -->|Yes| M["Update Balances and Transaction Record"]
    M --> N["Persist Successful Audit Events"]
    N --> O["Commit Database Transaction"]
    O --> P["Return Transaction Response"]

    L -->|No| Q["Rollback Database Transaction"]
    Q --> R{"Retryable Failure?"}

    R -->|Yes, Attempts Remaining| G
    R -->|No| S["TransactionFailureService"]

    F --> S

    S --> T["Record Failure and Audit Event"]
    T --> U["Commit Independent Failure Transaction"]
    U --> V["Propagate Original Exception"]
```

The diagram represents the logical transaction lifecycle.
Concurrent duplicate requests may also be resolved
through a separate idempotency recovery path.

## 3. Deposit Workflow

A deposit increases the balance of a destination
bank account.

### Processing Steps

1. Receive a deposit request.
2. Validate the account ID, amount and idempotency key.
3. Check for an existing transaction.
4. Acquire a pessimistic write lock on the account.
5. Recheck idempotency.
6. Verify that the account is active.
7. Validate the resulting account balance.
8. Add the deposit amount to the existing balance.
9. Persist the transaction and audit information.
10. Commit the database transaction.
11. Return the transaction response.

### Deposit Flow Diagram

```mermaid
flowchart TD

    A["Deposit Request"] --> B["Validate Request"]
    B --> C["Check Idempotency"]
    C --> D["Lock Destination Account"]
    D --> E["Recheck Idempotency"]
    E --> F{"Account Active and Balance Valid?"}

    F -->|Yes| G["Increase Account Balance"]
    G --> H["Persist Transaction and Audit"]
    H --> I["Commit Transaction"]
    I --> J["Return Response"]

    F -->|No| K["Reject Operation"]
    K --> L["Failure Handling"]
```

### Balance Calculation

New Balance = Current Balance + Deposit Amount

### Example

| Property | Value |
|---|---:|
| Initial balance | 10000.00 |
| Deposit amount | 2500.00 |
| Final balance | 12500.00 |

## 4. Withdrawal Workflow

A withdrawal decreases the balance of a source
bank account.

### Processing Steps

1. Receive a withdrawal request.
2. Validate the request parameters.
3. Check for an existing transaction.
4. Acquire a pessimistic write lock on the account.
5. Recheck idempotency.
6. Verify that the account is active.
7. Verify sufficient available balance.
8. Deduct the withdrawal amount.
9. Persist the transaction and audit information.
10. Commit the database transaction.
11. Return the transaction response.

### Withdrawal Flow Diagram

```mermaid
flowchart TD

    A["Withdrawal Request"] --> B["Validate Request"]
    B --> C["Check Idempotency"]
    C --> D["Lock Source Account"]
    D --> E["Recheck Idempotency"]
    E --> F{"Account Active?"}

    F -->|Yes| G{"Sufficient Balance?"}
    G -->|Yes| H["Deduct Withdrawal Amount"]
    H --> I["Persist Transaction and Audit"]
    I --> J["Commit Transaction"]
    J --> K["Return Response"]

    F -->|No| L["Reject Operation"]
    G -->|No| L
    L --> M["Failure Handling"]
```

### Balance Calculation

New Balance = Current Balance - Withdrawal Amount

### Example

| Property | Value |
|---|---:|
| Initial balance | 10000.00 |
| Withdrawal amount | 3000.00 |
| Final balance | 7000.00 |

Insufficient balance results in transaction rejection
without a committed balance modification.

## 5. Fund Transfer Workflow

A fund transfer moves money from a source account
to a destination account.

Both balance modifications must succeed within
the same database transaction.

### Processing Steps

1. Receive a transfer request.
2. Validate the source and destination account IDs.
3. Validate the amount and idempotency key.
4. Reject transfers between the same account.
5. Check for an existing transaction.
6. Acquire account locks in ascending account ID order.
7. Recheck idempotency.
8. Verify that both accounts are active.
9. Verify sufficient source account balance.
10. Validate the resulting destination balance.
11. Deduct the amount from the source account.
12. Add the amount to the destination account.
13. Persist transaction and audit information.
14. Commit both balance modifications atomically.
15. Return the transaction response.

### Fund Transfer Flow Diagram

```mermaid
flowchart TD

    A["Transfer Request"] --> B["Validate Request"]
    B --> C["Check Idempotency"]
    C --> D["Determine Account Locking Order"]
    D --> E["Lock Lower Account ID"]
    E --> F["Lock Higher Account ID"]
    F --> G["Recheck Idempotency"]

    G --> H{"Business Rules Satisfied?"}

    H -->|Yes| I["Debit Source Account"]
    I --> J["Credit Destination Account"]
    J --> K["Persist Transaction and Audit"]
    K --> L["Commit Atomic Transaction"]
    L --> M["Return Response"]

    H -->|No| N["Reject Operation"]
    N --> O["Rollback and Failure Handling"]
```

### Example

| Property | Before Transfer | After Transfer |
|---|---:|---:|
| Source account | 10000.00 | 7500.00 |
| Destination account | 5000.00 | 7500.00 |
| Combined balance | 15000.00 | 15000.00 |

Transfer Amount: 2500.00

The combined balance remains unchanged because
the transfer moves money between accounts.

## 6. Transaction Atomicity and Rollback

TransactionExecutionService manages the atomic
execution of banking operations using Spring
transaction management.

The transaction execution layer uses READ_COMMITTED
isolation and explicit pessimistic account locking.

For a successful transfer:

- The source account is debited.
- The destination account is credited.
- Transaction information is persisted.
- Successful audit information is persisted.
- The database transaction is committed.

If execution fails before a successful commit,
the transactional balance modifications are rolled back.

```mermaid
flowchart TD

    A["Begin Database Transaction"]
    A --> B["Acquire Account Locks"]
    B --> C["Execute Banking Operation"]
    C --> D["Persist Transaction and Audit"]

    D --> E{"Execution and Commit Successful?"}

    E -->|Yes| F["Changes Committed"]
    E -->|No| G["Rollback on Transaction Failure"]

    F --> H["Return Successful Response"]
    G --> I["Retry or Failure Handling"]
```

This prevents partially completed financial
operations from being committed.

## 7. Concurrent Transaction Processing

The system supports concurrent transaction processing
through asynchronous execution and batch processing.

### Main Components

| Component | Responsibility |
|---|---|
| AsyncConfig | Configures the transaction executor |
| AsyncTransactionService | Supports asynchronous execution |
| BatchTransactionService | Coordinates batch processing |
| TransactionBenchmarkRunner | Generates benchmark workloads |
| TransactionServiceImpl | Coordinates transaction operations |

### Thread Pool Configuration

The executor supports configurable worker counts
and queue capacity.

Configuration properties:

- banking.executor.workers
- banking.executor.queue-capacity

The benchmark evaluates the following worker
configurations:

- 1 worker
- 5 workers
- 10 workers
- 20 workers

Each configuration is evaluated using a workload
of 50,000 transactions.

Detailed benchmark measurements are available in
[BENCHMARK_RESULTS.md](../BENCHMARK_RESULTS.md).

### Logical Concurrent Processing Diagram

```mermaid
flowchart TD

    A["Transaction Workload"] --> B["Concurrent Processing Layer"]
    B --> C["Configurable Worker Pool"]

    C --> D["Worker 1"]
    C --> E["Worker 2"]
    C --> F["Worker N"]

    D --> G["Transaction Services"]
    E --> G
    F --> G

    G --> H["Database Transaction Management"]
    H --> I["Pessimistic Account Locking"]
    I --> J[("MySQL Database")]
```

The diagram represents the logical concurrency
model rather than an exact Java method call graph.

## 8. Pessimistic Locking

Concurrent requests may attempt to modify the
same bank account simultaneously.

AccountRepository provides pessimistic write locking
through its account retrieval method.

Pessimistic locking prevents conflicting balance
updates while a transaction holds the relevant lock.

### Example

Two withdrawal requests target the same account.

```mermaid
sequenceDiagram

    participant T1 as Transaction 1
    participant T2 as Transaction 2
    participant DB as MySQL

    T1->>DB: Acquire account write lock
    T2->>DB: Request same account lock

    Note over T2,DB: Transaction 2 waits for lock

    T1->>DB: Validate and update balance
    T1->>DB: Commit and release lock

    DB-->>T2: Grant account lock
    T2->>DB: Read updated balance
    T2->>DB: Validate withdrawal
    T2->>DB: Commit or rollback
```

The second transaction evaluates the account
balance after obtaining the lock.

This helps prevent lost updates and concurrent
over-withdrawal.

## 9. Deadlock Prevention and Retry Handling

Fund transfers require locks on two accounts.

The system acquires these locks in ascending
account ID order.

For example:

| Transfer | Locking Order |
|---|---|
| Account 1 to Account 2 | Account 1, Account 2 |
| Account 2 to Account 1 | Account 1, Account 2 |

Consistent locking order reduces the risk of
deadlocks between competing fund transfers.

It does not guarantee that all possible database
deadlocks are eliminated.

TransactionRetryService provides bounded retries
for eligible transient concurrency failures.

### Retry Workflow

```mermaid
flowchart TD

    A["Execute Transaction"] --> B{"Successful?"}

    B -->|Yes| C["Return Response"]
    B -->|No| D{"Retryable Exception?"}

    D -->|No| E["Failure Handling"]
    D -->|Yes| F{"Attempts Remaining?"}

    F -->|Yes| G["Apply Retry Delay"]
    G --> A

    F -->|No| E
```

Non-retryable business validation failures are
not intended to be repeatedly executed.

## 10. Idempotency Workflow

Idempotency prevents the same logical transaction
request from producing multiple financial effects.

Every banking transaction request contains an
idempotency key.

The bank_transaction table enforces a unique
constraint on this key.

IdempotencyService compares existing transaction
details with the incoming request.

Relevant parameters include:

- Transaction type
- Source account
- Destination account
- Transaction amount
- Description

### Idempotency Outcomes

| Scenario | Expected Behaviour |
|---|---|
| New idempotency key | Process transaction |
| Existing key with matching request | Return existing transaction |
| Existing key with different request | Reject conflicting request |
| Concurrent duplicate request | Resolve using idempotency and database uniqueness |

### Idempotency Flow Diagram

```mermaid
flowchart TD

    A["Incoming Transaction Request"]
    A --> B["Search Idempotency Key"]
    B --> C{"Existing Transaction Found?"}

    C -->|No| D["Continue Transaction Processing"]

    C -->|Yes| E{"Request Parameters Match?"}

    E -->|Yes| F["Return Existing Transaction"]
    E -->|No| G["Reject Conflicting Request"]

    D --> H["Acquire Account Locks"]
    H --> I["Recheck Idempotency"]
    I --> J["Execute if Still New"]
    J --> K["Database Unique Constraint"]
```

Application-level checks and database-level
uniqueness work together to protect against
duplicate committed transaction records.

## 11. Failure Handling Workflow

TransactionFailureService records failed and
rejected banking transaction attempts.

Failure logging uses the following Spring
transaction propagation setting:

Propagation.REQUIRES_NEW

This creates an independent database transaction
for failure and audit logging.

### Failure Processing Steps

1. The original transaction encounters a failure.
2. The failed execution transaction is rolled back.
3. Eligible transient failures may be retried.
4. Terminal failures are passed to the failure service.
5. The idempotency key is normalized for safe logging.
6. Failure information is persisted.
7. A corresponding audit event is persisted.
8. The independent failure transaction is committed.
9. The original exception is propagated.

### Failure Flow Diagram

```mermaid
flowchart TD

    A["Terminal Transaction Failure"]
    A --> B["Rollback Original Execution if Active"]
    B --> C["TransactionFailureService"]
    C --> D["Begin Independent Transaction"]
    D --> E["Persist FailedTransaction"]
    E --> F["Persist TransactionAudit"]
    F --> G{"Failure Logging Successful?"}

    G -->|Yes| H["Commit Failure Records"]
    G -->|No| I["Rollback Failure Logging"]

    H --> J["Propagate Original Exception"]
    I --> J
```

The failure service supports nullable transaction
references because the original transaction record
may not exist after rollback.

Failure logging is independent of the original
transaction, but successful persistence still
depends on database availability.

## 12. Transaction Audit Trail

The transaction_audit table records transaction
events and status changes.

Audit information includes:

- Transaction reference
- Idempotency key
- Event type
- Previous status
- New status
- Event message
- Creation timestamp

Successful transaction audit records are persisted
as part of the transaction execution workflow.

Failure and rejection audit records are persisted
through the independent failure logging workflow.

Audit records support transaction traceability,
troubleshooting and SQL-based reporting.

## 13. Transaction Processing Scenarios

| Scenario | Expected System Behaviour |
|---|---|
| Valid deposit | Increase destination balance |
| Valid withdrawal | Decrease source balance |
| Valid transfer | Debit and credit atomically |
| Insufficient balance | Reject operation |
| Inactive or blocked account | Reject operation |
| Invalid transaction amount | Reject operation |
| Same source and destination | Reject transfer |
| Matching duplicate request | Return existing transaction |
| Conflicting idempotency key | Reject request |
| Concurrent account updates | Coordinate through account locks |
| Retryable concurrency failure | Apply bounded retry |
| Terminal execution failure | Rollback and attempt failure logging |

## 14. Conclusion

The transaction processing workflow combines
business validation, atomic database transactions,
pessimistic locking, idempotency and bounded retry
handling.

Independent failure logging and transaction audit
records support operational traceability.

The concurrent processing model allows multiple
banking transactions to be processed while
maintaining account balance consistency through
database transaction management and locking.
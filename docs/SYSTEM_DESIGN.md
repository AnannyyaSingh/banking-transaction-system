# Banking Transaction Processing System - System Design

## 1. Introduction

The Banking Transaction Processing System is a Java
and Spring Boot-based backend application designed
to process banking transactions reliably and
concurrently.

The system focuses on financial data consistency,
transaction atomicity, concurrency control,
idempotency, failure handling, auditability and
database performance.

MySQL is used as the relational database for
persistent storage and transaction management.

## 2. System Objectives

The primary objectives of the system are:

- Process deposits, withdrawals and fund transfers.
- Maintain accurate account balances.
- Support concurrent transaction processing.
- Prevent duplicate financial operations.
- Ensure atomic execution of fund transfers.
- Handle transaction failures and rollbacks.
- Reduce the risk of database deadlocks.
- Maintain transaction audit records.
- Support SQL-based analytical reporting.
- Evaluate performance under different worker counts.

## 3. Functional Requirements

| Requirement | Description |
|---|---|
| Customer Management | Create and retrieve customer information |
| Account Management | Manage bank accounts and account balances |
| Deposit | Add funds to an active account |
| Withdrawal | Deduct funds after balance validation |
| Fund Transfer | Transfer funds atomically between accounts |
| Batch Processing | Process multiple transaction requests |
| Asynchronous Processing | Support concurrent transaction execution |
| Idempotency | Prevent duplicate financial effects |
| Failure Handling | Record failed and rejected transactions |
| Audit Logging | Maintain transaction event history |
| SQL Reporting | Generate analytical transaction reports |
| Benchmarking | Evaluate transaction processing performance |

## 4. Non-Functional Requirements

### 4.1 Reliability

Database transaction management ensures that
related financial changes are committed together
or rolled back when execution fails.

### 4.2 Consistency

Business validation, database constraints and
pessimistic locking help maintain valid account
balances during concurrent operations.

### 4.3 Performance

Configurable worker pools, database indexes and
query execution plan analysis support efficient
transaction processing.

### 4.4 Maintainability

The application separates business logic,
validation, persistence, configuration and
data transfer objects into dedicated packages.

### 4.5 Auditability

Transaction audit records and failure records
provide traceability for transaction processing
events and unsuccessful operations.

### 4.6 Scalability

Configurable worker counts allow the application
to evaluate different levels of concurrency.

Increasing worker counts does not necessarily
increase throughput because database connections,
account lock contention and hardware resources
can become limiting factors.

## 5. Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Spring Boot | Application framework |
| Spring Data JPA | Database persistence |
| Hibernate | Object-relational mapping |
| MySQL | Relational database |
| Maven | Dependency and build management |
| Jakarta Validation | Request validation |
| Spring Transactions | Transaction management |
| Java CompletableFuture | Asynchronous result handling |
| ThreadPoolTaskExecutor | Concurrent task execution |
| JUnit | Automated testing |
| Mockito | Mock-based testing |
| Git and GitHub | Version control |
| Mermaid | Technical documentation diagrams |

## 6. High-Level System Design

The application follows a layered,
service-oriented architecture.

```mermaid
flowchart TD

    A["Application Callers and Benchmark Runner"]
    A --> B["Request DTOs"]
    B --> C["Service Layer"]

    C --> D["Transaction Validation"]
    C --> E["Idempotency Management"]
    C --> F["Concurrent Processing"]
    C --> G["Transaction Retry"]

    F --> H["Transaction Execution"]
    G --> H
    C --> H

    H --> I["Repository Layer"]
    C --> J["Failure Management"]
    J --> I

    I --> K[("MySQL Database")]

    K --> L["SQL Reports and Analysis"]
```

The diagram represents logical system components
rather than an exact Java method call graph.

Detailed architecture documentation is available in
[ARCHITECTURE.md](ARCHITECTURE.md).

## 7. Component Design

### 7.1 Customer and Account Management

CustomerService and AccountService provide
customer and account-related business operations.

CustomerRepository and AccountRepository provide
database access for the corresponding entities.

### 7.2 Transaction Coordination

TransactionServiceImpl coordinates banking
transaction operations and their supporting
processing mechanisms.

### 7.3 Transaction Execution

TransactionExecutionService manages the execution
of financial operations within database
transaction boundaries.

Its responsibilities include account locking,
balance modifications and transaction persistence.

### 7.4 Transaction Validation

TransactionValidator provides business validation
for banking transaction requests.

Validation helps prevent invalid amounts,
invalid account operations and other unsupported
transaction scenarios.

### 7.5 Idempotency Management

IdempotencyService checks existing transaction
records and compares incoming request parameters.

A unique database constraint provides additional
protection against duplicate committed records.

### 7.6 Retry Management

TransactionRetryService provides bounded retries
for eligible transient concurrency failures.

### 7.7 Concurrent Processing

AsyncTransactionService and BatchTransactionService
support asynchronous and batch transaction
processing.

AsyncConfig defines the configurable transaction
executor.

### 7.8 Failure Management

TransactionFailureService records failed and
rejected transaction attempts using an independent
database transaction.

### 7.9 Performance Benchmarking

TransactionBenchmarkRunner generates transaction
workloads and supports performance evaluation.

## 8. Database Design

The database contains five related tables.

| Table | Responsibility |
|---|---|
| customer | Stores customer information |
| account | Stores account details and balances |
| bank_transaction | Stores banking transaction records |
| failed_transaction | Stores unsuccessful transaction attempts |
| transaction_audit | Stores transaction events and status changes |

The database uses:

- Primary keys for record identification.
- Foreign keys for referential integrity.
- Unique constraints for business identifiers.
- DECIMAL data types for monetary values.
- Indexes for frequently accessed columns.
- Timestamp columns for record tracking.
- Check constraints for supported data rules.

The database schema contains 35 columns and
five foreign key relationships.

Detailed schema information is available in
[ER_DIAGRAM.md](ER_DIAGRAM.md).

## 9. ACID Transaction Properties

### 9.1 Atomicity

Related financial operations are executed within
a database transaction.

For a fund transfer, the debit and credit must
both succeed before the transaction is committed.

### 9.2 Consistency

Application validation and database constraints
help maintain valid financial data.

### 9.3 Isolation

The transaction execution design combines
READ_COMMITTED isolation with explicit
pessimistic account locking.

### 9.4 Durability

Successfully committed database transactions
are persisted through MySQL transaction
management.

Durability depends on the database engine and
its configuration.

## 10. Concurrency Control Strategy

The system uses pessimistic write locking to
coordinate concurrent modifications of accounts.

When a transaction acquires an account write lock,
competing transactions must wait until the
conflicting lock is released or a database
locking failure occurs.

This approach helps prevent:

- Lost balance updates.
- Conflicting account modifications.
- Concurrent over-withdrawal.
- Inconsistent fund transfer operations.

### Locking Strategy

| Transaction Type | Accounts Locked |
|---|---|
| Deposit | Destination account |
| Withdrawal | Source account |
| Fund Transfer | Source and destination accounts |

Account locks are acquired in a consistent order
during fund transfers to reduce deadlock risk.

## 11. Deadlock Handling

The system reduces deadlock risk by acquiring
multiple account locks in ascending account ID
order.

Eligible transient concurrency failures are
handled through bounded retry attempts.

This strategy reduces deadlock-related failures
but does not guarantee complete elimination of
all database deadlocks.

## 12. Idempotency Design

Every banking transaction request contains an
idempotency key.

The idempotency mechanism combines:

1. Application-level transaction lookup.
2. Comparison of existing request parameters.
3. Rechecking during transaction execution.
4. Database-level uniqueness enforcement.

A matching duplicate request returns the existing
transaction result instead of applying another
financial operation.

A conflicting request using the same key is
rejected.

The unique constraint on bank_transaction provides
a final database-level safeguard against duplicate
committed transaction records.

## 13. Monetary Precision

Financial calculations use Java BigDecimal.

MySQL stores account balances and transaction
amounts using DECIMAL(15,2).

BigDecimal and DECIMAL are used instead of
floating-point types to avoid binary
floating-point rounding errors in financial
calculations.

Request validation and balance checks help
ensure that monetary values remain within
supported precision and business limits.

## 14. Transaction Failure Management

When a banking transaction fails, its
uncommitted financial modifications are
rolled back.

Eligible transient failures may be retried.

Terminal failures are passed to
TransactionFailureService for failure logging.

The failure service uses:

Propagation.REQUIRES_NEW

This allows failure and audit records to be
persisted independently of the original
transaction.

Transaction references in failure and audit
records may be null when the original
transaction record does not exist after rollback.

Independent failure logging still depends on
database availability and successful execution
of the logging transaction.

## 15. Audit Trail Design

The transaction_audit table supports operational
traceability by storing transaction events.

Audit information includes:

- Transaction reference.
- Idempotency key.
- Event type.
- Previous transaction status.
- New transaction status.
- Event message.
- Creation timestamp.

Audit records support transaction history
analysis, troubleshooting and reporting.

The audit trail is application-managed and
is not designed as a tamper-proof regulatory
audit system.

## 16. Thread Pool Design

The transaction executor uses configurable
worker counts and queue capacity.

Configuration properties:

- banking.executor.workers
- banking.executor.queue-capacity

A bounded queue helps limit the number of
tasks waiting for execution.

The executor uses an abort rejection policy
when its capacity is exhausted.

Graceful shutdown configuration allows
submitted tasks an opportunity to complete
during application shutdown.

The worker pool design avoids creating an
unlimited number of threads.

## 17. Performance Benchmarking

The system evaluates transaction processing
performance using 50,000 transactions for
each worker configuration.

| Configuration | Worker Count |
|---|---:|
| Sequential worker configuration | 1 |
| Concurrent configuration 1 | 5 |
| Concurrent configuration 2 | 10 |
| Concurrent configuration 3 | 20 |

Benchmarking helps evaluate the relationship
between concurrency and transaction throughput.

Performance depends on factors including:

- Available CPU resources.
- Database connection availability.
- Database lock contention.
- Transaction complexity.
- Disk performance.
- Executor configuration.

Actual benchmark measurements and observations
are documented in
[BENCHMARK_RESULTS.md](../BENCHMARK_RESULTS.md).

## 18. SQL Reporting

The project includes five analytical SQL reports.

| Report | Purpose |
|---|---|
| Top Active Accounts | Identify accounts with high transaction activity |
| Failure Reason Analysis | Analyze unsuccessful transaction reasons |
| Daily Transaction Summary | Summarize daily transaction activity |
| High Activity Accounts | Identify accounts exceeding an activity threshold |
| Customer Transaction History | Retrieve transactions associated with a customer |

SQL queries are available in
[reports.sql](../sql/reports.sql).

Detailed reporting documentation is available in
[SQL_REPORTS.md](../SQL_REPORTS.md).

## 19. Database Optimization

Database optimization focuses on indexing
frequently searched columns and reviewing
query execution plans.

Additional indexes include:

- idx_audit_idempotency_key
- idx_failed_idempotency_key

MySQL EXPLAIN is used to evaluate:

- Table access methods.
- Selected indexes.
- Estimated rows examined.
- Join behaviour.
- Temporary table usage.
- Sorting operations.

EXPLAIN provides optimizer estimates rather
than direct measurements of execution time.

Detailed findings are available in
[SQL_OPTIMIZATION.md](../SQL_OPTIMIZATION.md).

## 20. Configuration and Security

The project separates database credentials
from committed application source code.

Database passwords are supplied through
external configuration using environment
variables.

Additional configuration practices include:

- Excluding sensitive local configuration from Git.
- Using request validation.
- Applying database constraints.
- Using repository-based database access.
- Limiting monetary value precision.
- Using structured application exceptions.

The project is an educational banking backend
and is not intended for processing real
customer funds in production.

## 21. Testing Strategy

The testing strategy includes automated tests
and database integration verification.

Important validation scenarios include:

- Successful deposit operations.
- Successful withdrawal operations.
- Atomic fund transfers.
- Insufficient balance handling.
- Invalid transaction requests.
- Duplicate transaction handling.
- Transaction rollback.
- Concurrent transaction processing.
- Database persistence.
- SQL reporting and index verification.

Benchmark execution provides additional
performance evaluation under different
worker configurations.

Individual test coverage should be interpreted
according to the implemented test suite.

## 22. Design Decisions and Trade-offs

| Decision | Benefit | Trade-off |
|---|---|---|
| Pessimistic locking | Protects concurrent balance updates | Can increase lock waiting |
| Consistent locking order | Reduces deadlock risk | Requires coordinated lock acquisition |
| BigDecimal | Accurate monetary calculations | More overhead than primitive arithmetic |
| Database unique constraint | Prevents duplicate committed keys | Additional index maintenance |
| Bounded worker pool | Controls resource consumption | Limits simultaneous processing |
| Independent failure logging | Preserves failure information after rollback | Requires an additional transaction |
| Spring Data JPA | Simplifies persistence | ORM overhead |
| Database indexing | Improves selected lookup operations | Additional storage and write overhead |
| Bounded retries | Handles eligible transient failures | Can increase processing latency |

## 23. Current Limitations

The project focuses on the core requirements
of a banking transaction processing assignment.

Current limitations include:

- Single application deployment.
- Single MySQL database instance.
- No distributed transaction coordination.
- No production-grade authentication or authorization.
- No dedicated graphical user interface.
- No distributed message broker.
- No production monitoring infrastructure.
- No tamper-proof regulatory audit storage.
- Benchmark results depend on the local environment.
- Banking operations are primarily exposed through
  the service layer rather than a complete REST API.

These limitations define the current project
scope and should not be interpreted as
implemented production capabilities.

## 24. Future Enhancements

Possible future enhancements include:

- REST API exposure for banking operations.
- Authentication and role-based authorization.
- Distributed transaction processing.
- Message queue integration.
- Application metrics and monitoring.
- Containerized deployment.
- Database replication and high availability.
- Expanded integration and load testing.

These enhancements are outside the current
implementation scope.

## 25. Related Documentation

- [System Architecture](ARCHITECTURE.md)
- [Entity Relationship Diagram](ER_DIAGRAM.md)
- [Transaction Processing Workflow](TRANSACTION_WORKFLOW.md)
- [Benchmark Results](../BENCHMARK_RESULTS.md)
- [SQL Reports](../SQL_REPORTS.md)
- [SQL Optimization](../SQL_OPTIMIZATION.md)
- [Project README](../README.md)

## 26. Conclusion

The Banking Transaction Processing System
demonstrates the design and implementation of
a concurrent banking transaction backend using
Java, Spring Boot and MySQL.

The system combines atomic database transactions,
pessimistic locking, idempotency, bounded retries,
asynchronous processing, failure management
and audit logging.

Performance benchmarking, SQL reporting and
database optimization provide additional
insight into system behaviour and design
trade-offs.

The layered architecture supports maintainability
and provides a foundation for future enhancements.
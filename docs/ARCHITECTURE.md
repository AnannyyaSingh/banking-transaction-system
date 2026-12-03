# System Architecture

## 1. Architecture Overview

The Banking Transaction Processing System is a
Spring Boot-based backend application designed to
process banking transactions reliably and concurrently.

The system follows a layered, service-oriented
architecture with separation of business logic,
transaction coordination, concurrent processing,
validation and database persistence.

The application supports three primary banking
operations:

- Deposit
- Withdrawal
- Fund Transfer

Transaction workloads are generated through a benchmark
runner, allowing the system to evaluate performance
under different worker thread configurations.

## 2. High-Level Architecture Diagram

```mermaid
flowchart TD

    subgraph Input["Input and Benchmark Layer"]
        BR["TransactionBenchmarkRunner"]
    end

    subgraph Concurrent["Concurrent Processing Layer"]
        BS["BatchTransactionService"]
        AS["AsyncTransactionService"]
        AC["AsyncConfig"]
        TP["Configurable Thread Pool"]

        AC --> TP
        AS -.-> TP
    end

    subgraph Business["Business Service Layer"]
        TS["TransactionServiceImpl"]
        CS["CustomerServiceImpl"]
        ACS["AccountServiceImpl"]
    end

    subgraph Processing["Transaction Processing Layer"]
        RS["TransactionRetryService"]
        ES["TransactionExecutionService"]
        IS["IdempotencyService"]
        FS["TransactionFailureService"]
        TV["TransactionValidator"]

        TS --> RS
        RS --> ES
        TS --> FS
        TS --> IS
        ES --> IS
        ES --> TV
    end

    subgraph Persistence["Persistence Layer"]
        AR["AccountRepository"]
        CR["CustomerRepository"]
        TR["BankTransactionRepository"]
        FR["FailedTransactionRepository"]
        AUR["TransactionAuditRepository"]
        JPA["Spring Data JPA / Hibernate"]
    end

    subgraph Database["MySQL Database"]
        CT[("customer")]
        AT[("account")]
        BT[("bank_transaction")]
        FT[("failed_transaction")]
        AUT[("transaction_audit")]
    end

    BR -.-> Concurrent
    BS -.-> AS
    AS --> TS

    CS --> CR
    ACS --> AR

    ES --> AR
    ES --> TR
    ES --> AUR

    IS --> TR

    FS --> FR
    FS --> AUR

    TS --> AR
    TS --> TR
    TS --> FR
    TS --> AUR

    AR --> JPA
    CR --> JPA
    TR --> JPA
    FR --> JPA
    AUR --> JPA

    JPA --> CT
    JPA --> AT
    JPA --> BT
    JPA --> FT
    JPA --> AUT

    classDef input fill:#e3f2fd,stroke:#1565c0,color:#000
    classDef concurrent fill:#ede7f6,stroke:#673ab7,color:#000
    classDef service fill:#e8f5e9,stroke:#2e7d32,color:#000
    classDef processing fill:#fff3e0,stroke:#ef6c00,color:#000
    classDef repository fill:#e0f7fa,stroke:#00838f,color:#000
    classDef database fill:#fce4ec,stroke:#ad1457,color:#000

    class BR input
    class BS,AS,AC,TP concurrent
    class TS,CS,ACS service
    class RS,ES,IS,FS,TV processing
    class AR,CR,TR,FR,AUR,JPA repository
    class CT,AT,BT,FT,AUT database
```

Solid arrows represent principal service and persistence
dependencies. Dashed arrows represent logical workload
and asynchronous processing relationships.

## 3. Architectural Layers

### 3.1 Input and Benchmark Layer

Component:

- TransactionBenchmarkRunner

Responsibilities:

- Generate banking transaction workloads.
- Execute large-scale transaction benchmarks.
- Evaluate different worker thread configurations.
- Measure transaction processing performance.

### 3.2 Concurrent Processing Layer

Components:

- BatchTransactionService
- AsyncTransactionService
- AsyncConfig

Responsibilities:

- Process multiple transactions concurrently.
- Support asynchronous transaction execution.
- Manage a configurable worker thread pool.
- Control task queue capacity.
- Support graceful executor shutdown.

### 3.3 Business Service Layer

Components:

- TransactionServiceImpl
- CustomerServiceImpl
- AccountServiceImpl

Responsibilities:

- Coordinate banking operations.
- Manage customer and account operations.
- Coordinate transaction execution and retry handling.
- Convert persistence entities into response DTOs.
- Retrieve transaction history and audit records.

### 3.4 Transaction Processing Layer

#### TransactionExecutionService

Responsible for:

- Atomic execution of banking transactions.
- Account locking.
- Balance updates.
- Transaction status management.
- Successful transaction audit logging.
- Transaction rollback when execution fails.

#### TransactionRetryService

Responsible for:

- Retrying eligible transient concurrency failures.
- Applying bounded retry attempts.
- Introducing delays between retry attempts.

#### IdempotencyService

Responsible for:

- Detecting previously processed transaction requests.
- Comparing transaction request parameters.
- Returning existing transactions for matching requests.
- Rejecting conflicting requests using the same key.

#### TransactionFailureService

Responsible for:

- Recording failed and rejected transactions.
- Persisting failure descriptions.
- Creating failure audit records.
- Using an independent database transaction for
  failure logging.

#### TransactionValidator

Responsible for:

- Validating transaction amounts.
- Validating account identifiers.
- Checking account status.
- Checking available account balance.
- Validating account balance limits.
- Preventing invalid fund transfers.
- Validating idempotency keys and descriptions.

### 3.5 Persistence Layer

The persistence layer uses Spring Data JPA repositories
and Hibernate ORM to communicate with MySQL.

Repositories:

- AccountRepository
- CustomerRepository
- BankTransactionRepository
- FailedTransactionRepository
- TransactionAuditRepository

Responsibilities:

- Entity persistence.
- Database query execution.
- Account-level pessimistic locking.
- Transaction history retrieval.
- Audit and failure record retrieval.

### 3.6 Database Layer

The MySQL relational database contains five primary
tables:

| Table | Purpose |
|---|---|
| customer | Stores customer information |
| account | Stores account details and balances |
| bank_transaction | Stores banking transactions |
| failed_transaction | Stores failure information |
| transaction_audit | Stores transaction audit events |

Database integrity is maintained through primary keys,
foreign keys, unique constraints, check constraints
and indexes.

## 4. Supporting Components

### Data Transfer Objects (DTOs)

Request and response DTOs separate application inputs
and outputs from persistence entities.

### Exception Handling

Custom banking exceptions represent invalid operations,
insufficient balances, inactive accounts, duplicate
requests and missing entities.

### Enumerations

Enumerations provide standardized values for transaction
types, transaction statuses, account statuses, audit
events and failure reasons.

## 5. Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17+ |
| Application Framework | Spring Boot |
| Persistence Framework | Spring Data JPA |
| ORM | Hibernate |
| Database | MySQL |
| Build Tool | Maven |
| Concurrent Processing | Java Executor / Spring Async |
| Transaction Management | Spring Transactions |
| Testing | JUnit and Mockito |
| Version Control | Git and GitHub |

## 6. Key Architectural Characteristics

- Layered architecture
- Separation of concerns
- Constructor-based dependency injection
- Concurrent transaction processing
- Configurable worker threads
- ACID transaction management
- Pessimistic database locking
- Consistent account locking order
- Idempotent transaction processing
- Bounded retry mechanism
- Independent failure logging
- Transaction audit trail
- Database indexing and query optimization

## 7. Application Interface

The current implementation focuses on service-based
transaction processing and benchmark-driven workload
execution.

A basic /hello REST endpoint is available for application
connectivity verification.

Dedicated banking REST endpoints are not part of the
current implementation. The service layer can support
such an interface as a future extension.

## 8. Conclusion

The architecture provides a modular foundation for
reliable and concurrent banking transaction processing.

The separation of transaction coordination, execution,
validation, retry handling, failure logging and
persistence improves maintainability and testability.

Database transaction management, pessimistic locking
and idempotency mechanisms help maintain financial
data consistency during concurrent operations.
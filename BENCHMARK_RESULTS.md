# Banking Transaction Processing System — Performance Benchmark Report

## 1. Objective

The objective of this benchmark is to evaluate the performance, scalability, reliability, and concurrent transaction processing capabilities of the Banking Transaction Processing System under different worker thread configurations.

## 2. Technology Stack

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- HikariCP
- ThreadPoolTaskExecutor
- Maven

## 3. Benchmark Configuration

| Parameter | Value |
|---|---|
| Transactions per run | 50,000 |
| Worker configurations | 1, 5, 10, 20 |
| Batch size | 100 |
| Executor queue capacity | 100 |
| Maximum database connections | 25 |
| Minimum idle connections | 5 |
| Connection timeout | 30,000 ms |
| Rejection policy | AbortPolicy |
| Database | MySQL |

## 4. Benchmark Results

| Workers | Total Transactions | Successful | Failed | Execution Time (s) | Throughput (TPS) | Success Rate |
|---|---|---|---|---|---|---|
| 1 | 50,000 | 50,000 | 0 | 1053.286 | 47.47 | 100% |
| 5 | 50,000 | 50,000 | 0 | 536.698 | 93.16 | 100% |
| 10 | 50,000 | 50,000 | 0 | 559.678 | 89.34 | 100% |
| 20 | 50,000 | 50,000 | 0 | 418.079 | 119.59 | 100% |

## 5. Overall Benchmark Statistics

- Total benchmark configurations: 4
- Total transactions processed: 200,000
- Total successful transactions: 200,000
- Total reported failed transactions: 0
- Overall reported success rate: 100%
- Highest observed throughput: 119.59 TPS
- Lowest execution time: 418.079 seconds
- Best-performing tested configuration: 20 workers

## 6. Performance Analysis

### Single Worker

The single-worker configuration established the baseline performance, achieving 47.47 transactions per second.

### Five Workers

Increasing the worker count to five improved throughput to 93.16 transactions per second, representing approximately 96.25% improvement over the baseline.

### Ten Workers

The ten-worker configuration achieved 89.34 transactions per second. The slight reduction compared with five workers may be attributed to resource contention, database locking, thread scheduling, or variations in runtime conditions.

### Twenty Workers

The twenty-worker configuration achieved the highest observed throughput of 119.59 transactions per second while maintaining a 100% reported transaction success rate.

Compared with the single-worker configuration:

- Throughput improvement: approximately 151.93%
- Execution time reduction: approximately 60.31%
- Performance speedup: approximately 2.52 times

## 7. Database Verification

The final benchmark results were independently verified using MySQL.

Benchmark Run ID:

`8026b298-bb79-4789-befe-4fc96f451382`

Verification query:

```sql
SELECT status, COUNT(*) AS total
FROM bank_transaction
WHERE idempotency_key LIKE '%8026b298-bb79-4789-befe-4fc96f451382%'
GROUP BY status;
```

Result:

| Status | Total |
|---|---|
| SUCCESS | 50000 |

The database verification confirms that all 50,000 transactions from the final benchmark were successfully persisted with SUCCESS status.

## 8. Repository Integration Test Optimization

During post-benchmark verification, repository integration tests experienced significant execution delays due to unbounded entity retrieval and repeated database queries over the large benchmark dataset.

The tests were optimized using controlled test fixtures and targeted repository queries.

Optimization included:

- Removal of repeated queries inside large loops.
- Reduction of unnecessary entity loading.
- Targeted transaction and audit record verification.
- Preservation of transactional rollback.
- Preservation of existing repository test methods.

After optimization:

| Metric | Result |
|---|---|
| Repository tests | 31 |
| Passed | 31 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven execution time | 36.551 seconds |
| Build status | SUCCESS |

## 9. Recommended Configuration

Based on the observed benchmark results, the recommended configuration for the current environment is:

```properties
banking.executor.workers=20
banking.executor.queue-capacity=100

spring.datasource.hikari.maximum-pool-size=25
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

## 10. Benchmark Limitations

- Each worker configuration was benchmarked once.
- Results depend on hardware, database size, workload, and runtime conditions.
- Higher worker counts were not evaluated.
- Transaction success counts alone do not establish every financial consistency invariant.
- Further repeated benchmarks would be required to establish statistical reliability and production-level capacity.

## 11. Conclusion

The Banking Transaction Processing System successfully processed 200,000 transactions across four benchmark configurations with no reported transaction failures.

The implementation demonstrated the benefits of multithreading, configurable thread pools, database connection pooling, and concurrent transaction processing.

Among the tested configurations, 20 worker threads delivered the highest throughput of 119.59 transactions per second and reduced execution time by approximately 60.31% compared with single-worker processing.

The benchmark demonstrates improved transaction processing performance and reliable transaction completion under the tested workload.

## 12. Comprehensive Post-Benchmark Database Verification

Additional database verification was performed on 30 November 2026 using MySQL Workbench to validate all benchmark runs.

### Workload Characteristics

- Transaction type: Fund transfer
- Amount per transaction: 1.00
- Source and destination accounts: Five existing accounts with IDs 1–5
- Transfer pattern: Circular account-to-account transfers
- Batch size: 100 transactions
- Unique idempotency keys generated for each transaction
- Prerequisites: All five accounts must exist, be active, and have sufficient balances.

### Database Verification Results

| Verification Metric | Result |
|---|---:|
| Full benchmark runs | 4 |
| Small benchmark runs | 1 |
| Transactions across full benchmark runs | 200,000 |
| Additional small benchmark transactions | 100 |
| Total persisted benchmark transactions | 200,100 |
| Successful benchmark transactions | 200,100 |
| Non-successful persisted benchmark transactions | 0 |
| Recorded benchmark failures | 0 |
| Accounts with negative balances | 0 |
| Total amount transferred | 200,100.00 |

### Overall Transaction Status Verification

```sql
SELECT status, COUNT(*) AS total_transactions
FROM bank_transaction
WHERE idempotency_key LIKE 'BENCH-%'
GROUP BY status;
```

Result: 200,100 transactions with SUCCESS status.

### Individual Benchmark Run Verification

```sql
SELECT
    SUBSTRING(idempotency_key, 7, 36) AS run_id,
    COUNT(*) AS total_transactions,
    SUM(CASE WHEN status = 'SUCCESS'
        THEN 1 ELSE 0 END) AS successful,
    SUM(CASE WHEN status <> 'SUCCESS'
        THEN 1 ELSE 0 END) AS non_successful
FROM bank_transaction
WHERE idempotency_key LIKE 'BENCH-%'
GROUP BY run_id;
```

The observed database results establish four full runs of 50,000 successful transactions each and one additional run of 100 successful transactions.

### Failure Verification

```sql
SELECT failure_reason, COUNT(*) AS total_failures
FROM failed_transaction
WHERE idempotency_key LIKE 'BENCH-%'
GROUP BY failure_reason;
```

Result: No rows returned.

### Account Balance Verification

```sql
SELECT account_id, account_number, balance
FROM account
WHERE balance < 0;
```

Result: No rows returned.

### Transfer Amount Verification

```sql
SELECT
    SUBSTRING(idempotency_key, 7, 36) AS run_id,
    COUNT(*) AS total_transfers,
    SUM(amount) AS total_amount_transferred
FROM bank_transaction
WHERE idempotency_key LIKE 'BENCH-%'
    AND transaction_type = 'TRANSFER'
    AND status = 'SUCCESS'
GROUP BY run_id;
```

Result: Each full benchmark run contained 50,000 successful transfers with a total transferred amount of 50,000.00. The additional small benchmark contained 100 successful transfers with a total transferred amount of 100.00.

### Final Test Suite Verification

| Metric | Result |
|---|---:|
| Total automated tests | 103 |
| Passed | 103 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build status | SUCCESS |

### Verification Conclusion

The post-benchmark database checks confirm successful persistence of all 200,100 benchmark transactions, no recorded benchmark failures, and no negative account balances at the time of verification.

The automated test suite provides additional evidence of transaction atomicity, rollback, concurrency handling, and idempotency.

These database checks do not independently establish historical balance conservation without pre-benchmark balance snapshots, nor do they independently associate each run ID with its worker configuration. Performance measurements remain specific to the tested environment and workload.
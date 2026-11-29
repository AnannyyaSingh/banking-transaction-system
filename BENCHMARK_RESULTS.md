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
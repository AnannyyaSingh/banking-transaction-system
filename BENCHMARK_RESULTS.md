# Banking Transaction Processing System — Performance Benchmark

## 1. Objective

The objective of this benchmark is to evaluate the performance, scalability, concurrency handling, and transactional consistency of the Banking Transaction Processing System under different worker thread configurations.

## 2. Benchmark Environment

- Programming Language: Java
- Framework: Spring Boot
- Database: MySQL
- ORM: Spring Data JPA and Hibernate
- Connection Pool: HikariCP
- Concurrency Framework: ThreadPoolTaskExecutor
- Asynchronous Processing: CompletableFuture
- Build Tool: Maven
- Operating System: Windows
- Benchmark Date: 29 November 2026

## 3. Benchmark Configuration

- Transactions per full-scale run: 50,000
- Batch size: 100
- Worker thread configurations: 1, 5, and 10
- Executor queue capacity: 100
- Maximum database connection pool size: 25
- Minimum idle database connections: 5
- Test accounts: 5
- Initial combined account balance: 62,000.00
- Workload: Fund transfer transactions

## 4. Smoke Test

Before executing the full-scale benchmarks, a smoke test was conducted to validate the benchmark runner.

| Metric | Result |
|---|---:|
| Worker threads | 5 |
| Total transactions | 100 |
| Successful transactions | 100 |
| Failed transactions | 0 |
| Execution time | 1.843 seconds |
| Throughput | 54.26 TPS |
| Success rate | 100% |

## 5. Full-Scale Benchmark Results

| Metric | 1 Worker | 5 Workers | 10 Workers |
|---|---:|---:|---:|
| Total transactions | 50,000 | 50,000 | 50,000 |
| Successful transactions | 50,000 | 50,000 | 50,000 |
| Failed transactions | 0 | 0 | 0 |
| Execution time (seconds) | 1053.286 | 536.698 | 559.678 |
| Throughput (TPS) | 47.47 | 93.16 | 89.34 |
| Success rate | 100% | 100% | 100% |
| Speedup | 1.00x | 1.96x | 1.88x |
| Execution time reduction | 0% | 49.05% | 46.86% |

## 6. Benchmark Run IDs

- Single worker: `28fc327d-5550-4c7e-a420-57d9cbbac663`
- Five workers: `935a65d3-97e4-4ed9-9441-f5d884832430`
- Ten workers: `5c59e42c-95d8-4f81-9572-da324ee526a1`

## 7. Performance Analysis

The single-worker configuration established a baseline throughput of 47.47 transactions per second.

Increasing the worker count to five improved throughput to 93.16 transactions per second, representing approximately 96.25% higher throughput and a 49.05% reduction in execution time.

Increasing the worker count further to ten resulted in a throughput of 89.34 transactions per second. Although this configuration performed better than the single-worker configuration, it was slightly slower than the five-worker configuration.

Possible reasons include:

- Database row-level lock contention.
- Competition for shared database resources.
- Thread scheduling and context-switching overhead.
- Limited parallelism due to the small number of test accounts.
- Transaction synchronization requirements.

These potential bottlenecks require further profiling to confirm.

## 8. Data Integrity Verification

Database verification was performed after each full-scale benchmark.

The verification criteria included:

- Preservation of the combined balance of the five test accounts.
- Successful transaction records matching the benchmark transaction count.
- Absence of negative account balances.
- Verification of transaction status using unique benchmark run IDs.

Based on the reported database checks, all verification criteria were satisfied.

## 9. Automated Testing

The automated test suite executed before the full-scale benchmarks produced the following results:

- Total tests: 103
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: SUCCESS

## 10. Combined Benchmark Results

Across the three full-scale benchmark runs:

- Total transactions processed: 150,000
- Successful transactions: 150,000
- Failed transactions: 0
- Overall reported success rate: 100%
- Best observed throughput: 93.16 TPS
- Best-performing tested worker configuration: 5 workers
- Maximum observed speedup: 1.96x

The smoke test is excluded from these totals.

## 11. Recommended Configuration

Based on the observed benchmark results, the five-worker configuration is retained as the default configuration for the tested workload.

```properties
banking.executor.workers=5
banking.executor.queue-capacity=100

spring.datasource.hikari.maximum-pool-size=25
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

## 12. Benchmark Limitations

- Each full-scale worker configuration was measured once.
- The benchmark used only five test accounts.
- Results are dependent on the local hardware and database environment.
- Database contents accumulated across benchmark runs.
- Detailed CPU, memory, lock-wait, and latency percentile measurements were not collected.
- The results do not establish production-level performance or an optimal worker count for every workload.

## 13. Future Improvements

- Repeat benchmark runs and calculate average throughput.
- Benchmark with a larger number of accounts.
- Measure transaction latency percentiles.
- Monitor CPU and memory utilization.
- Analyze database lock contention.
- Evaluate additional worker thread configurations.
- Use isolated and reproducible benchmark datasets.

## 14. Conclusion

The Banking Transaction Processing System successfully processed 150,000 transactions across three full-scale benchmark runs with no reported transaction failures.

The results demonstrate that multithreaded transaction processing can significantly improve throughput while maintaining the tested data integrity conditions.

The five-worker configuration delivered the best observed performance, achieving approximately 1.96 times the throughput of the single-worker baseline.

The benchmark also demonstrates that increasing the number of worker threads does not necessarily result in proportional performance improvements due to shared resource constraints and concurrency overhead.
# Banking Transaction Processing System — SQL Reporting

## 1. Objective

The objective of SQL reporting is to provide meaningful insights into transaction activity, account usage, transaction failures, daily transaction amounts, and customer transaction history.

## 2. Database Environment

- Database: MySQL 8.0
- Database name: banking_transaction_system
- Database engine: InnoDB
- Reporting script: sql/reports.sql
- Verification tool: MySQL Workbench

## 3. Implemented Reports

### Report 1: Top 10 Accounts by Transaction Volume

Identifies the most active accounts based on transaction participation.

**Observed results:**

- Accounts returned: 5
- Transactions per account: 80,040
- Transaction amount per account: 80,040.00
- Execution time: 3.766 seconds

### Report 2: Failed Transactions Grouped by Reason

Groups recorded transaction failures according to their failure reasons.

**Observed results:**

- Failure records returned: 0
- Execution time: 0.031 seconds

No failure records were present in the queried dataset.

### Report 3: Daily Transaction Amounts

Aggregates transaction counts and amounts by transaction date and transaction type.

**Observed results:**

- Transaction date: 2026-11-29
- Transaction type: TRANSFER
- Total transactions: 200,100
- Total amount: 200,100.00
- Execution time: 0.875 seconds

### Report 4: Accounts with More Than N Transactions

Identifies accounts whose successful transaction counts exceed a configurable threshold.

**Observed results:**

- Configured threshold: 100
- Accounts returned: 5
- Transactions per account: 80,040
- Execution time: 4.375 seconds

The threshold can be modified using the @min_transactions session variable, which must be initialized before executing the report.

### Report 5: Customer Transaction History

Retrieves recent transaction history for a selected customer, including transaction direction, amount, status, description, and timestamps.

**Observed results:**

- Customer ID: 1
- Customer name: Rahul Sharma
- Account number: ACC10001
- Records returned: 100
- Transaction directions: CREDIT and DEBIT
- Execution time: 0.532 seconds

The customer can be selected using the @customer_id session variable. The report returns up to 100 recent account-level transaction records.

## 4. Report Verification Summary

| Report | Execution Time (s) | Status |
|---|---:|---|
| Top 10 Accounts | 3.766 | Passed |
| Failed Transactions | 0.031 | Passed |
| Daily Transaction Amounts | 0.875 | Passed |
| Accounts with More Than N Transactions | 4.375 | Passed |
| Customer Transaction History | 0.532 | Passed |

## 5. SQL Concepts Used

- INNER JOIN
- GROUP BY
- HAVING
- ORDER BY
- COUNT()
- SUM()
- CASE expressions
- Session variables
- Date-based aggregation
- LIMIT

## 6. Performance Observations and Limitations

All five reports executed successfully against the current database dataset.

Reports involving transaction aggregation and account participation required comparatively longer execution times.

Execution times represent individual observations and may vary depending on hardware, database size, indexing, caching, and runtime conditions.

The benchmark dataset contains 200,100 successful transfers, including an initial 100-transaction trial and four 50,000-transaction benchmark runs.

A transfer contributes to the activity of both participating accounts. Therefore, account-level transaction counts should not be interpreted as counts of unique system-wide transactions.

Further query execution plan analysis using EXPLAIN is required to evaluate index utilization and identify potential optimization opportunities.

## 7. Conclusion

The SQL reporting module provides useful insights into banking transaction activity, account participation, recorded failures, and customer transaction history.

All five reporting queries were successfully executed and verified using MySQL Workbench.
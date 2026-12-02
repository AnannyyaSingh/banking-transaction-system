# SQL Query Optimization

## Banking Transaction Processing System

## 1. Objective

The objective of database optimization is to improve query
efficiency, reduce unnecessary table scans, and support
efficient transaction retrieval, auditing, and reporting.

MySQL EXPLAIN was used to analyze query execution plans
and identify opportunities for index optimization.

## 2. Existing Database Indexes

| Table | Index | Column |
|---|---|---|
| customer | PRIMARY | customer_id |
| customer | email | email |
| account | PRIMARY | account_id |
| account | account_number | account_number |
| account | idx_account_customer | customer_id |
| bank_transaction | PRIMARY | transaction_id |
| bank_transaction | idempotency_key | idempotency_key |
| bank_transaction | idx_transaction_source | source_account_id |
| bank_transaction | idx_transaction_destination | destination_account_id |
| bank_transaction | idx_transaction_created | created_at |
| failed_transaction | PRIMARY | failed_id |
| failed_transaction | fk_failed_transaction | transaction_id |
| failed_transaction | idx_failed_reason | failure_reason |
| transaction_audit | PRIMARY | audit_id |
| transaction_audit | idx_audit_transaction | transaction_id |

## 3. Identified Optimization Opportunities

The transaction_audit and failed_transaction tables
did not initially contain indexes on idempotency_key.

Queries filtering records using idempotency_key
therefore showed full table scan access plans.

Two non-unique indexes were introduced to improve
these lookup operations.

## 4. Indexes Added

### 4.1 Transaction Audit Index

```sql
CREATE INDEX idx_audit_idempotency_key
ON transaction_audit (idempotency_key);
```

Purpose:

- Improve audit record retrieval.
- Support idempotency-key-based searches.
- Reduce unnecessary table scans.

### 4.2 Failed Transaction Index

```sql
CREATE INDEX idx_failed_idempotency_key
ON failed_transaction (idempotency_key);
```

Purpose:

- Improve failed transaction lookup.
- Support transaction failure investigation.
- Support efficient retrieval as failure records grow.

Both indexes are non-unique because multiple records
may be associated with the same idempotency key.

## 5. Before and After EXPLAIN Analysis

### 5.1 Transaction Audit Lookup

| Metric | Before | After |
|---|---|---|
| Access Type | ALL | ref |
| Selected Index | None | idx_audit_idempotency_key |
| Estimated Rows | 543206 | 3 |
| Filtered | 10% | 100% |

Estimated row examination reduction: 99.9994%.

The execution plan changed from a full table scan
to an indexed lookup.

### 5.2 Failed Transaction Lookup

| Metric | Before | After |
|---|---|---|
| Access Type | ALL | ref |
| Selected Index | None | idx_failed_idempotency_key |
| Estimated Rows | 1 | 1 |
| Filtered | 100% | 100% |

The optimizer successfully selected the newly created
index.

The failed_transaction table contained no records
during this analysis. Therefore, a measurable runtime
improvement could not be established.

## 6. SQL Report Execution Plan Analysis

### Report 1: Top Accounts by Transaction Count

Observations:

- Full table scan access plans were observed.
- Source and destination account indexes were considered.
- Estimated transaction rows: 179018.
- Temporary table and filesort operations were observed.

The OR-based join condition and aggregate sorting
contribute to query complexity.

### Report 2: Failed Transactions by Failure Reason

Observations:

- Access type: index.
- Selected index: idx_failed_reason.
- Covering index access was observed.
- Temporary table and filesort operations were observed.

The existing failure reason index supports the report.

### Report 3: Daily Transaction Summary

Observations:

- Access type: ALL.
- Estimated transaction rows: 179018.
- WHERE filtering, temporary table and filesort
  operations were observed.

Grouping by DATE(created_at) and transaction_type
requires aggregation across matching transactions.

### Report 4: Accounts Above Transaction Threshold

Observations:

- Full table scan access plans were observed.
- Estimated transaction rows: 179018.
- Source and destination indexes were considered.
- Temporary table and filesort operations were observed.

The HAVING clause filters accounts after aggregation.

### Report 5: Customer Transaction History

Observations:

- Customer lookup access type: const.
- Customer lookup index: PRIMARY.
- Account lookup access type: ref.
- Account lookup index: idx_account_customer.
- Transaction access type: ALL.
- Estimated transaction rows: 179018.

Customer and account lookups successfully use indexes.
The OR-based transaction join remains a potential
future optimization opportunity.

## 7. Optimization Summary

| Optimization | Result |
|---|---|
| Audit idempotency lookup | Indexed lookup |
| Failed transaction lookup | Indexed lookup |
| Customer lookup | Primary key access |
| Customer-account lookup | Indexed access |
| Failure reason reporting | Covering index access |
| SQL report analysis | Five reports analyzed |

## 8. Indexing Trade-offs

Indexes improve read efficiency but introduce additional
storage and maintenance overhead during INSERT, UPDATE,
and DELETE operations.

Only targeted indexes were added to avoid unnecessary
write overhead in the transaction processing system.

## 9. Limitations and Future Improvements

- EXPLAIN provides optimizer estimates rather than
  measured execution times.
- Full table scans are not always inefficient,
  particularly for small tables or broad aggregations.
- OR-based joins may be evaluated using alternative
  query structures in future optimization work.
- Composite indexes may be evaluated based on actual
  workload and measured performance.
- Failed transaction lookup performance should be
  evaluated with representative failure records.
- Post-optimization throughput benchmarking would
  be required to quantify the impact on write performance.

## 10. Conclusion

Database indexes were reviewed across all five tables.

Two additional indexes were introduced to improve
idempotency-key-based retrieval.

EXPLAIN analysis demonstrated a significant reduction
in estimated rows examined for transaction audit lookup,
from 543206 to 3.

All five SQL reporting queries were analyzed, and
potential future optimization opportunities were
documented.

The optimization script is available at:

sql/database_optimization.sql
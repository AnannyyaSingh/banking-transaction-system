package com.example.demo.repository;

import com.example.demo.entity.Customer;
import com.example.demo.entity.Account;
import com.example.demo.entity.BankTransaction;
import com.example.demo.entity.FailedTransaction;
import com.example.demo.entity.TransactionAudit;

import org.junit.jupiter.api.BeforeEach;
import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RepositoryIntegrationTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private BankTransactionRepository bankTransactionRepository;

    @Autowired
    private FailedTransactionRepository failedTransactionRepository;

    @Autowired
    private TransactionAuditRepository transactionAuditRepository;

    @Autowired
    private EntityManager entityManager;

    private BankTransaction createTestTransaction(
            String type,
            Account sourceAccount,
            Account destinationAccount,
            BigDecimal amount) {

        BankTransaction transaction = new BankTransaction();

        transaction.setIdempotencyKey(
                "TEST-" + UUID.randomUUID());

        transaction.setTransactionType(type);

        transaction.setSourceAccount(sourceAccount);

        transaction.setDestinationAccount(destinationAccount);

        transaction.setAmount(amount);

        transaction.setStatus("PENDING");

        transaction.setDescription(
                "Temporary repository integration test");

        return bankTransactionRepository.saveAndFlush(transaction);
    }

    private BankTransaction deposit;
    private BankTransaction withdrawal;
    private BankTransaction transfer;

    @BeforeEach
    void setUpTestData() {

        List<Account> accounts = accountRepository.findAll();

        assertTrue(accounts.size() >= 2,
                "At least two sample accounts are required");

        Account account1 = accounts.get(0);
        Account account2 = accounts.get(1);

        // Sample deposit
        deposit = createTestTransaction(
                "DEPOSIT",
                null,
                account1,
                new BigDecimal("500.00"));

        // Sample withdrawal
        withdrawal = createTestTransaction(
                "WITHDRAWAL",
                account1,
                null,
                new BigDecimal("200.00"));

        // Sample transfer
        transfer = createTestTransaction(
                "TRANSFER",
                account1,
                account2,
                new BigDecimal("1000.00"));

        System.out.println(
                "Temporary transaction test data created");

    }
    private TransactionAudit createTestAudit(
            BankTransaction transaction,
            String eventType,
            String previousStatus,
            String newStatus,
            String message) {

        TransactionAudit audit = new TransactionAudit();

        audit.setTransaction(transaction);

        audit.setIdempotencyKey(
                transaction.getIdempotencyKey());

        audit.setEventType(eventType);

        audit.setPreviousStatus(previousStatus);

        audit.setNewStatus(newStatus);

        audit.setMessage(message);

        return transactionAuditRepository.saveAndFlush(audit);
    }

    private FailedTransaction createTestFailure(BankTransaction transaction) {

        FailedTransaction failure = new FailedTransaction();

        failure.setTransaction(transaction);

        failure.setIdempotencyKey(
                transaction.getIdempotencyKey());

        failure.setFailureReason("INSUFFICIENT_BALANCE");

        failure.setFailureDescription(
                "Temporary failure record for integration testing");

        return failedTransactionRepository.saveAndFlush(failure);
    }

    @Test
    void testCustomerRepository() {

        List<Customer> customers =
                customerRepository.findAll();

        assertFalse(customers.isEmpty());
        assertEquals(customerRepository.count(),
                customers.size());

        System.out.println("\n===== CUSTOMERS =====");
        System.out.println("Total customers: "
                + customers.size());

        for (Customer customer : customers) {

            System.out.println(
                    "Customer ID: "
                    + customer.getCustomerId()
            );
        }
    }

    @Test
    void testAccountRepository() {

        List<Account> accounts =
                accountRepository.findAll();

        assertFalse(accounts.isEmpty());
        assertEquals(accountRepository.count(),
                accounts.size());

        System.out.println("\n===== ACCOUNTS =====");
        System.out.println("Total accounts: "
                + accounts.size());

        for (Account account : accounts) {

            System.out.println(
                    "Account ID: "
                    + account.getAccountId()
            );
        }
    }

    @Test
    void testBankTransactionRepository() {
        Long id = deposit.getTransactionId();
        entityManager.clear();
        BankTransaction found = bankTransactionRepository.findById(id).orElseThrow();
        assertEquals(id, found.getTransactionId());
        assertEquals("DEPOSIT", found.getTransactionType());
        assertTrue(bankTransactionRepository.count() >= 3);
        System.out.println("Transaction repository: PASSED");
    }

    @Test
    void testFailedTransactionRepository() {
        Long id = createTestFailure(createFailedFixture()).getFailedId();
        entityManager.clear();
        assertEquals(id, failedTransactionRepository.findById(id).orElseThrow().getFailedId());
        assertTrue(failedTransactionRepository.count() >= 1);
    }

    @Test
    void testTransactionAuditRepository() {
        Long id = createTestAudit(deposit, "TRANSACTION_CREATED", null,
                "PENDING", "Temporary audit").getAuditId();
        entityManager.clear();
        assertEquals(id, transactionAuditRepository.findById(id).orElseThrow().getAuditId());
        assertTrue(transactionAuditRepository.count() >= 1);
    }
    @Test
    void testFindCustomerByEmail() {
        Customer existingCustomer =
                customerRepository.findAll().get(0);

        Customer foundCustomer = customerRepository.findByEmail(existingCustomer.getEmail()).orElseThrow();
        assertEquals(existingCustomer.getCustomerId(),
                foundCustomer.getCustomerId());
        System.out.println("Find customer by email: PASSED");
    }

    @Test
    void testExistsByEmail() {

        Customer existingCustomer =
                customerRepository.findAll().get(0);

        assertTrue(customerRepository.existsByEmail(
                existingCustomer.getEmail()));

        System.out.println("Customer existence check: PASSED");
    }

    @Test
    void testFindNonExistingCustomer() {

        assertTrue(customerRepository
                .findByEmail("nonexistent@example.invalid")
                .isEmpty());

        System.out.println("Nonexistent customer check: PASSED");
    }

    @Test
    void testFindByAccountNumber() {

        Account existingAccount =
                accountRepository.findAll().get(0);

        Account foundAccount = accountRepository
                .findByAccountNumber(
                existingAccount.getAccountNumber())
                .orElseThrow();

        assertEquals(existingAccount.getAccountId(),
                foundAccount.getAccountId());

        System.out.println("Find account by number: PASSED");
    }

    @Test
    void testExistsByAccountNumber() {

        Account existingAccount =
                accountRepository.findAll().get(0);

        assertTrue(accountRepository.existsByAccountNumber(
                existingAccount.getAccountNumber()));

        System.out.println("Account existence check: PASSED");
    }

    @Test
    void testFindAccountsByCustomerId() {

        Account existingAccount =
                accountRepository.findAll().get(0);

        Long customerId =
                existingAccount.getCustomer().getCustomerId();

        List<Account> accounts =
                accountRepository.findByCustomer_CustomerId(
                customerId);

        assertFalse(accounts.isEmpty());

        for (Account account : accounts) {

            assertEquals(customerId,
                    account.getCustomer().getCustomerId());
        }

        assertTrue(accounts.stream().anyMatch(account ->
                account.getAccountId().equals(
                existingAccount.getAccountId())));

        System.out.println("Customer account relationship: PASSED");
    }

    @Test
    void testFindByAccountStatus() {

        Account existingAccount =
                accountRepository.findAll().get(0);

        String status = existingAccount.getAccountStatus();

        List<Account> accounts =
                accountRepository.findByAccountStatus(status);

        assertFalse(accounts.isEmpty());

        for (Account account : accounts) {

            assertEquals(status, account.getAccountStatus());
        }

        System.out.println("Find accounts by status: PASSED");
    }

    @Test
    void testFindByIdempotencyKey() {

        BankTransaction existingTransaction = deposit;

        BankTransaction foundTransaction =
                bankTransactionRepository
                .findByIdempotencyKey(
                existingTransaction.getIdempotencyKey())
                .orElseThrow();

        assertEquals(
                existingTransaction.getTransactionId(),
                foundTransaction.getTransactionId());

        System.out.println("Find by idempotency key: PASSED");
    }

    @Test
    void testExistsByIdempotencyKey() {

        BankTransaction transaction =
                deposit;

        assertTrue(
                bankTransactionRepository.existsByIdempotencyKey(
                transaction.getIdempotencyKey()));

        System.out.println("Idempotency existence check: PASSED");
    }

    @Test
    void testNonExistingIdempotencyKey() {

        String key = java.util.UUID.randomUUID().toString();

        assertFalse(
                bankTransactionRepository.existsByIdempotencyKey(key));

        assertTrue(
                bankTransactionRepository
                .findByIdempotencyKey(key)
                .isEmpty());

        System.out.println("Nonexistent idempotency key: PASSED");
    }

    @Test
    void testFindTransactionsByStatus() {

        BankTransaction existingTransaction =
                deposit;

        String status = existingTransaction.getStatus();

        List<BankTransaction> transactions =
                bankTransactionRepository.findByStatus(status);

        assertFalse(transactions.isEmpty());
        assertTrue(transactions.stream().anyMatch(t -> deposit.getTransactionId().equals(t.getTransactionId())));

        for (BankTransaction transaction : transactions) {

            assertEquals(status, transaction.getStatus());
        }

        System.out.println("Find transactions by status: PASSED");
    }

    @Test
    void testFindByTransactionType() {

        BankTransaction existingTransaction =
                deposit;

        String type = existingTransaction.getTransactionType();

        List<BankTransaction> transactions =
                bankTransactionRepository.findByTransactionType(type);

        assertFalse(transactions.isEmpty());
        assertTrue(transactions.stream().anyMatch(t -> deposit.getTransactionId().equals(t.getTransactionId())));

        for (BankTransaction transaction : transactions) {

            assertEquals(type, transaction.getTransactionType());
        }

        System.out.println("Find transactions by type: PASSED");
    }

    @Test
    void testFindBySourceAccount() {
        Long accountId = withdrawal.getSourceAccount().getAccountId();
        Long expectedId = withdrawal.getTransactionId();
        entityManager.clear();
        List<BankTransaction> transactions = bankTransactionRepository.findBySourceAccount_AccountId(accountId);
        assertTrue(transactions.stream().anyMatch(t -> expectedId.equals(t.getTransactionId())));
        for (BankTransaction transaction : transactions) {
            assertEquals(accountId, transaction.getSourceAccount().getAccountId());
        }
    }

    @Test
    void testFindByDestinationAccount() {
        Long accountId = deposit.getDestinationAccount().getAccountId();
        Long expectedId = deposit.getTransactionId();
        entityManager.clear();
        List<BankTransaction> transactions = bankTransactionRepository.findByDestinationAccount_AccountId(accountId);
        assertTrue(transactions.stream().anyMatch(t -> expectedId.equals(t.getTransactionId())));
        for (BankTransaction transaction : transactions) {
            assertEquals(accountId, transaction.getDestinationAccount().getAccountId());
        }
    }

    @Test
    void testFindByFailureReason() {
        Long id = createTestFailure(createFailedFixture()).getFailedId();
        entityManager.clear();
        List<FailedTransaction> failures = failedTransactionRepository.findByFailureReason("INSUFFICIENT_BALANCE");
        assertTrue(failures.stream().anyMatch(f -> id.equals(f.getFailedId())));
        assertTrue(failures.stream().allMatch(f -> "INSUFFICIENT_BALANCE".equals(f.getFailureReason())));
        assertTrue(failedTransactionRepository.findByFailureReason("NON_EXISTENT_TEST_REASON").isEmpty());
    }

    @Test
    void testFindFailuresByTransactionId() {
        BankTransaction transaction = createFailedFixture();
        Long transactionId = transaction.getTransactionId();
        Long id = createTestFailure(transaction).getFailedId();
        entityManager.clear();
        List<FailedTransaction> failures = failedTransactionRepository.findByTransaction_TransactionId(transactionId);
        assertEquals(1, failures.size());
        assertEquals(id, failures.get(0).getFailedId());
        assertEquals(transactionId, failures.get(0).getTransaction().getTransactionId());
    }

    @Test
    void testFindFailuresByIdempotencyKey() {

        String key = java.util.UUID.randomUUID().toString();

        assertTrue(failedTransactionRepository
                .findByIdempotencyKey(key)
                .isEmpty());

        System.out.println("Failure idempotency lookup: PASSED");
    }

    @Test
    void testFindAuditsByTransactionId() {
        Long transactionId = deposit.getTransactionId();
        Long id = createTestAudit(deposit, "TRANSACTION_CREATED", null, "PENDING", "Temporary audit").getAuditId();
        entityManager.clear();
        List<TransactionAudit> audits = transactionAuditRepository.findByTransaction_TransactionIdOrderByCreatedAtAscAuditIdAsc(transactionId);
        assertEquals(1, audits.size());
        assertEquals(id, audits.get(0).getAuditId());
        assertEquals(transactionId, audits.get(0).getTransaction().getTransactionId());
    }

    @Test
    void testFindByEventType() {
        Long id = createTestAudit(deposit, "VALIDATION_COMPLETED", "PENDING", "PENDING", "Temporary validation").getAuditId();
        entityManager.clear();
        List<TransactionAudit> audits = transactionAuditRepository.findByEventType("VALIDATION_COMPLETED");
        assertTrue(audits.stream().anyMatch(a -> id.equals(a.getAuditId())));
        assertTrue(audits.stream().allMatch(a -> "VALIDATION_COMPLETED".equals(a.getEventType())));
        assertTrue(transactionAuditRepository.findByEventType("NON_EXISTENT_TEST_EVENT").isEmpty());
    }

    @Test
    void testFindAuditsByIdempotencyKey() {

        String key = java.util.UUID.randomUUID().toString();

        assertTrue(transactionAuditRepository
                .findByIdempotencyKey(key)
                .isEmpty());

        System.out.println("Audit idempotency lookup: PASSED");
    }

    @Test
    void testFindExistingFailureByReason() {
        BankTransaction transaction = createFailedFixture();
        FailedTransaction expected = createTestFailure(transaction);
        Long id = expected.getFailedId();
        entityManager.clear();
        List<FailedTransaction> failures = failedTransactionRepository
                .findByFailureReason("INSUFFICIENT_BALANCE");
        assertTrue(failures.stream().anyMatch(f -> id.equals(f.getFailedId())));
        for (FailedTransaction failure : failures) {
            assertEquals("INSUFFICIENT_BALANCE", failure.getFailureReason());
        }
    }

    @Test
    void testFindExistingFailureByTransactionId() {
        BankTransaction transaction = createFailedFixture();
        Long transactionId = transaction.getTransactionId();
        Long id = createTestFailure(transaction).getFailedId();
        entityManager.clear();
        List<FailedTransaction> failures = failedTransactionRepository
                .findByTransaction_TransactionId(transactionId);
        assertTrue(failures.stream().anyMatch(f -> id.equals(f.getFailedId())));
        for (FailedTransaction failure : failures) {
            assertEquals(transactionId, failure.getTransaction().getTransactionId());
        }
    }

    @Test
    void testFindExistingFailureByIdempotencyKey() {
        BankTransaction transaction = createFailedFixture();
        String key = transaction.getIdempotencyKey();
        Long id = createTestFailure(transaction).getFailedId();
        entityManager.clear();
        List<FailedTransaction> failures = failedTransactionRepository
                .findByIdempotencyKey(key);
        assertTrue(failures.stream().anyMatch(f -> id.equals(f.getFailedId())));
        for (FailedTransaction failure : failures) {
            assertEquals(key, failure.getIdempotencyKey());
        }
    }

    @Test
    void testFindExistingAuditByEventType() {
        BankTransaction transaction = createAuditFixture();
        Long id = createTestAudit(transaction, "TRANSACTION_CREATED", null,
                "PENDING", "Transaction request received").getAuditId();
        entityManager.clear();
        List<TransactionAudit> audits = transactionAuditRepository
                .findByEventType("TRANSACTION_CREATED");
        assertTrue(audits.stream().anyMatch(a -> id.equals(a.getAuditId())));
        for (TransactionAudit audit : audits) {
            assertEquals("TRANSACTION_CREATED", audit.getEventType());
        }
    }

    @Test
    void testFindExistingAuditByIdempotencyKey() {
        BankTransaction transaction = createAuditFixture();
        String key = transaction.getIdempotencyKey();
        Long id = createTestAudit(transaction, "TRANSACTION_CREATED", null,
                "PENDING", "Temporary audit record").getAuditId();
        entityManager.clear();
        List<TransactionAudit> audits = transactionAuditRepository.findByIdempotencyKey(key);
        assertTrue(audits.stream().anyMatch(a -> id.equals(a.getAuditId())));
        for (TransactionAudit audit : audits) {
            assertEquals(key, audit.getIdempotencyKey());
        }
    }

    private BankTransaction createAuditFixture() {
        Account account = accountRepository.findAll().get(0);
        return createTestTransaction("DEPOSIT", null, account, new BigDecimal("500.00"));
    }

    private BankTransaction createFailedFixture() {
        Account account = accountRepository.findAll().get(0);
        BankTransaction transaction = createTestTransaction("WITHDRAWAL", account,
                null, account.getBalance().add(new BigDecimal("1.00")));
        transaction.setStatus("FAILED");
        return bankTransactionRepository.saveAndFlush(transaction);
    }

    private void setTestAuditTimestamp(Long auditId, LocalDateTime timestamp) {
        int updated = entityManager.createNativeQuery(
                "UPDATE transaction_audit SET created_at = :timestamp WHERE audit_id = :auditId")
                .setParameter("timestamp", timestamp)
                .setParameter("auditId", auditId)
                .executeUpdate();
        assertEquals(1, updated);
    }

    @Test
    void testAuditChronologicalOrdering() {
        BankTransaction transaction = createAuditFixture();
        Long transactionId = transaction.getTransactionId();
        Long failedId = createTestAudit(transaction, "TRANSACTION_FAILED", "PENDING",
                "FAILED", "Transaction failed").getAuditId();
        Long createdId = createTestAudit(transaction, "TRANSACTION_CREATED", null,
                "PENDING", "Transaction created").getAuditId();
        Long validatedId = createTestAudit(transaction, "VALIDATION_COMPLETED", "PENDING",
                "PENDING", "Validation completed").getAuditId();
        transaction.setStatus("FAILED");
        entityManager.flush();

        LocalDateTime baseTime = LocalDateTime.of(2026, 1, 1, 10, 0);
        setTestAuditTimestamp(failedId, baseTime.plusMinutes(2));
        setTestAuditTimestamp(createdId, baseTime);
        setTestAuditTimestamp(validatedId, baseTime);
        entityManager.flush();
        entityManager.clear();

        List<TransactionAudit> audits = transactionAuditRepository
                .findByTransaction_TransactionIdOrderByCreatedAtAscAuditIdAsc(transactionId);
        assertEquals(3, audits.size());
        assertEquals(createdId, audits.get(0).getAuditId());
        assertEquals(validatedId, audits.get(1).getAuditId());
        assertEquals(failedId, audits.get(2).getAuditId());
        assertEquals(baseTime, audits.get(0).getCreatedAt());
        assertEquals(baseTime, audits.get(1).getCreatedAt());
        assertEquals(baseTime.plusMinutes(2), audits.get(2).getCreatedAt());
    }

}
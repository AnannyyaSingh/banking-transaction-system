
package com.example.demo.service;

import com.example.demo.dto.response.DashboardResponse;

import com.example.demo.enums.AccountStatus;
import com.example.demo.enums.TransactionStatus;

import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.repository.BankTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DashboardService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final BankTransactionRepository transactionRepository;

    public DashboardService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            BankTransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardSummary() {

        // Customer statistics
        long totalCustomers = customerRepository.count();

        // Account statistics
        long totalAccounts = accountRepository.count();

        long activeAccounts =
                accountRepository.countByAccountStatus(
                        AccountStatus.ACTIVE.name()
                );

        long inactiveAccounts =
                accountRepository.countByAccountStatus(
                        AccountStatus.INACTIVE.name()
                );

        long blockedAccounts =
                accountRepository.countByAccountStatus(
                        AccountStatus.BLOCKED.name()
                );

        BigDecimal totalBalance =
                accountRepository.getTotalBalance();

        if (totalBalance == null) {
            totalBalance = BigDecimal.ZERO;
        }

        // Transaction statistics
        long totalTransactions =
                transactionRepository.count();

        long successfulTransactions =
                transactionRepository.countByStatus(
                        TransactionStatus.SUCCESS.name()
                );

        long failedTransactions =
                transactionRepository.countByStatus(
                        TransactionStatus.FAILED.name()
                );

        long rejectedTransactions =
                transactionRepository.countByStatus(
                        TransactionStatus.REJECTED.name()
                );

        long pendingTransactions =
                transactionRepository.countByStatus(
                        TransactionStatus.PENDING.name()
                );

        // Calculate success rate
        BigDecimal successRate = BigDecimal.ZERO;

        if (totalTransactions > 0) {

            successRate = BigDecimal
                    .valueOf(successfulTransactions)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            BigDecimal.valueOf(totalTransactions),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        return new DashboardResponse(
                totalCustomers,
                totalAccounts,
                activeAccounts,
                inactiveAccounts,
                blockedAccounts,
                totalBalance,
                totalTransactions,
                successfulTransactions,
                failedTransactions,
                rejectedTransactions,
                pendingTransactions,
                successRate
        );
    }
}

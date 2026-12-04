
package com.example.demo.dto.response;

import java.math.BigDecimal;

public record DashboardResponse(

    long totalCustomers,

    long totalAccounts,
    long activeAccounts,
    long inactiveAccounts,
    long blockedAccounts,

    BigDecimal totalBalance,

    long totalTransactions,
    long successfulTransactions,
    long failedTransactions,
    long rejectedTransactions,
    long pendingTransactions,

    BigDecimal successRate

) {}

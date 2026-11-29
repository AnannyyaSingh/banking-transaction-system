
package com.example.demo.benchmark;

import com.example.demo.dto.request.BatchTransactionRequest;
import com.example.demo.dto.request.TransferRequest;
import com.example.demo.dto.response.BatchTransactionResponse;
import com.example.demo.service.BatchTransactionService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@ConditionalOnProperty(
        name = "banking.benchmark.enabled",
        havingValue = "true"
)
public class TransactionBenchmarkRunner
        implements CommandLineRunner {

    private static final int BATCH_SIZE = 100;

    private final BatchTransactionService batchService;

    @Value("${banking.benchmark.transactions:100}")
    private int totalTransactions;

    @Value("${banking.executor.workers:5}")
    private int workers;

    public TransactionBenchmarkRunner(
            BatchTransactionService batchService) {

        this.batchService = batchService;
    }

    @Override
    public void run(String... args) {

        if (totalTransactions <= 0) {
            throw new IllegalArgumentException(
                    "Transaction count must be positive"
            );
        }

        String runId = UUID.randomUUID().toString();

        long successful = 0;
        long failed = 0;

        System.out.println("\n================================");
        System.out.println("BANKING TRANSACTION BENCHMARK");
        System.out.println("================================");
        System.out.println("Workers: " + workers);
        System.out.println("Transactions: " + totalTransactions);
        System.out.println("Batch size: " + BATCH_SIZE);
        System.out.println("Run ID: " + runId);

        long startTime = System.nanoTime();

        for (int offset = 0;
                offset < totalTransactions;
                offset += BATCH_SIZE) {

            List<BatchTransactionRequest> batch =
                    new ArrayList<>();

            int currentBatchSize = Math.min(
                    BATCH_SIZE,
                    totalTransactions - offset
            );

            for (int i = 0; i < currentBatchSize; i++) {

                int transactionNumber = offset + i;

                long sourceAccountId =
                        (transactionNumber % 5) + 1L;

                long destinationAccountId =
                        (sourceAccountId % 5) + 1L;

                TransferRequest transfer =
                        new TransferRequest(
                                sourceAccountId,
                                destinationAccountId,
                                new BigDecimal("1.00"),
                                "BENCH-" + runId + "-"
                                        + transactionNumber,
                                "Performance benchmark"
                        );

                batch.add(
                        new BatchTransactionRequest(
                                null,
                                null,
                                transfer
                        )
                );
            }

            BatchTransactionResponse response =
                    batchService.processBatch(batch).join();

            successful += response.successfulTransactions();
            failed += response.failedTransactions();

            int processed = offset + currentBatchSize;

            if (processed % 5000 == 0
                    || processed == totalTransactions) {

                System.out.println(
                        "Processed: " + processed
                                + "/" + totalTransactions
                );
            }
        }

        long endTime = System.nanoTime();

        double executionTime =
                (endTime - startTime) / 1_000_000_000.0;

        double throughput =
                (successful + failed) / executionTime;

        double successRate =
                successful * 100.0 / totalTransactions;

        System.out.println("\n================================");
        System.out.println("BENCHMARK RESULTS");
        System.out.println("================================");

        System.out.println("Workers: " + workers);
        System.out.println("Total transactions: "
                + totalTransactions);
        System.out.println("Successful: " + successful);
        System.out.println("Failed: " + failed);

        System.out.printf(
                "Execution time: %.3f seconds%n",
                executionTime
        );

        System.out.printf(
                "Throughput: %.2f transactions/second%n",
                throughput
        );

        System.out.printf(
                "Success rate: %.2f%%%n",
                successRate
        );

        System.out.println("================================");
    }
}


package com.example.demo.controller;

import com.example.demo.dto.request.BatchTransactionRequest;
import com.example.demo.dto.request.DepositRequest;
import com.example.demo.dto.request.WithdrawalRequest;
import com.example.demo.dto.request.TransferRequest;

import com.example.demo.dto.response.BatchTransactionResponse;
import com.example.demo.dto.response.TransactionResponse;
import com.example.demo.dto.response.TransactionAuditResponse;
import com.example.demo.dto.response.FailedTransactionResponse;

import com.example.demo.service.TransactionService;
import com.example.demo.service.AsyncTransactionService;
import com.example.demo.service.BatchTransactionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AsyncTransactionService asyncTransactionService;
    private final BatchTransactionService batchTransactionService;

    public TransactionController(
            TransactionService transactionService,
            AsyncTransactionService asyncTransactionService,
            BatchTransactionService batchTransactionService) {

        this.transactionService = transactionService;
        this.asyncTransactionService = asyncTransactionService;
        this.batchTransactionService = batchTransactionService;
    }

    // ==========================================
    // SYNCHRONOUS TRANSACTIONS
    // ==========================================

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @Valid @RequestBody DepositRequest request) {

        return ResponseEntity.ok(
                transactionService.deposit(request)
        );
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody WithdrawalRequest request) {

        return ResponseEntity.ok(
                transactionService.withdraw(request)
        );
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransferRequest request) {

        return ResponseEntity.ok(
                transactionService.transfer(request)
        );
    }

    // ==========================================
    // ASYNCHRONOUS TRANSACTIONS
    // ==========================================

    @PostMapping("/async/deposit")
    public CompletableFuture<ResponseEntity<TransactionResponse>>
            depositAsync(
                    @Valid @RequestBody DepositRequest request) {

        return asyncTransactionService.depositAsync(request)
                .thenApply(ResponseEntity::ok);
    }

    @PostMapping("/async/withdraw")
    public CompletableFuture<ResponseEntity<TransactionResponse>>
            withdrawAsync(
                    @Valid @RequestBody WithdrawalRequest request) {

        return asyncTransactionService.withdrawAsync(request)
                .thenApply(ResponseEntity::ok);
    }

    @PostMapping("/async/transfer")
    public CompletableFuture<ResponseEntity<TransactionResponse>>
            transferAsync(
                    @Valid @RequestBody TransferRequest request) {

        return asyncTransactionService.transferAsync(request)
                .thenApply(ResponseEntity::ok);
    }

    // ==========================================
    // BATCH TRANSACTION PROCESSING
    // ==========================================

    @PostMapping("/batch")
    public CompletableFuture<ResponseEntity<BatchTransactionResponse>>
            processBatch(
                    @RequestBody List<BatchTransactionRequest> requests) {

        return batchTransactionService.processBatch(requests)
                .thenApply(ResponseEntity::ok);
    }

    // ==========================================
    // TRANSACTION RETRIEVAL
    // ==========================================

    @GetMapping
    public ResponseEntity<List<TransactionResponse>>
            getAllTransactions() {

        return ResponseEntity.ok(
                transactionService.getAllTransactions()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(
            @PathVariable("id") Long transactionId) {

        return ResponseEntity.ok(
                transactionService.getTransactionById(transactionId)
        );
    }

    @GetMapping("/idempotency/{key}")
    public ResponseEntity<TransactionResponse>
            getTransactionByIdempotencyKey(
                    @PathVariable("key") String idempotencyKey) {

        return ResponseEntity.ok(
                transactionService.getTransactionByIdempotencyKey(
                        idempotencyKey
                )
        );
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionResponse>>
            getTransactionsByAccountId(
                    @PathVariable("accountId") Long accountId) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByAccountId(
                        accountId
                )
        );
    }

    // ==========================================
    // AUDIT HISTORY
    // ==========================================

    @GetMapping("/{id}/audit")
    public ResponseEntity<List<TransactionAuditResponse>>
            getTransactionAuditHistory(
                    @PathVariable("id") Long transactionId) {

        return ResponseEntity.ok(
                transactionService.getTransactionAuditHistory(
                        transactionId
                )
        );
    }

    // ==========================================
    // FAILED TRANSACTIONS
    // ==========================================

    @GetMapping("/failed")
    public ResponseEntity<List<FailedTransactionResponse>>
            getFailedTransactions() {

        return ResponseEntity.ok(
                transactionService.getFailedTransactions()
        );
    }
}

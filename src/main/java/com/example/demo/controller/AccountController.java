
package com.example.demo.controller;

import com.example.demo.dto.request.CreateAccountRequest;
import com.example.demo.dto.request.CreateCustomerRequest;

import com.example.demo.dto.response.AccountResponse;
import com.example.demo.dto.response.CustomerResponse;

import com.example.demo.service.AccountService;
import com.example.demo.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AccountController {

    private final AccountService accountService;
    private final CustomerService customerService;

    public AccountController(
            AccountService accountService,
            CustomerService customerService) {

        this.accountService = accountService;
        this.customerService = customerService;
    }

    // ==========================================
    // ACCOUNT MANAGEMENT
    // ==========================================

    @PostMapping("/accounts")
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(accountService.createAccount(request));
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AccountResponse>>
            getAllAccounts() {

        return ResponseEntity.ok(
                accountService.getAllAccounts()
        );
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable("id") Long accountId) {

        return ResponseEntity.ok(
                accountService.getAccountById(accountId)
        );
    }

    @GetMapping("/accounts/number/{number}")
    public ResponseEntity<AccountResponse> getAccountByNumber(
            @PathVariable("number") String accountNumber) {

        return ResponseEntity.ok(
                accountService.getAccountByNumber(accountNumber)
        );
    }

    @GetMapping("/accounts/customer/{customerId}")
    public ResponseEntity<List<AccountResponse>>
            getAccountsByCustomerId(
                    @PathVariable("customerId") Long customerId) {

        return ResponseEntity.ok(
                accountService.getAccountsByCustomerId(customerId)
        );
    }

    @GetMapping("/accounts/{id}/balance")
    public ResponseEntity<BigDecimal> getAccountBalance(
            @PathVariable("id") Long accountId) {

        return ResponseEntity.ok(
                accountService.getAccountBalance(accountId)
        );
    }

    // ==========================================
    // CUSTOMER MANAGEMENT
    // ==========================================

    @PostMapping("/customers")
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(customerService.createCustomer(request));
    }

    @GetMapping("/customers")
    public ResponseEntity<List<CustomerResponse>>
            getAllCustomers() {

        return ResponseEntity.ok(
                customerService.getAllCustomers()
        );
    }

    @GetMapping("/customers/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable("id") Long customerId) {

        return ResponseEntity.ok(
                customerService.getCustomerById(customerId)
        );
    }

    @GetMapping("/customers/email")
    public ResponseEntity<CustomerResponse> getCustomerByEmail(
            @RequestParam("email") String email) {

        return ResponseEntity.ok(
                customerService.getCustomerByEmail(email)
        );
    }
}

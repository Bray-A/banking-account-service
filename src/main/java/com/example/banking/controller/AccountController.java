package com.example.banking.controller;

import com.example.banking.dto.CreateAccountRequest;
import com.example.banking.dto.CreateAccountResponse;
import com.example.banking.dto.CustomerInquiryResponse;
import com.example.banking.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<CreateAccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        Long customerNumber = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new CreateAccountResponse(customerNumber, HttpStatus.CREATED.value(), "Customer account created"));
    }

    @GetMapping("/{customerNumber}")
    public ResponseEntity<CustomerInquiryResponse> getCustomer(@PathVariable Long customerNumber) {
        return ResponseEntity.status(HttpStatus.FOUND).body(accountService.getCustomer(customerNumber));
    }
}

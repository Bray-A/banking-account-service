package com.example.banking.exception;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long customerNumber) {
        super("Customer not found");
    }
}

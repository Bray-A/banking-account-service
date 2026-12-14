package com.example.banking.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"customerNumber", "transactionStatusCode", "transactionStatusDescription"})
public class CreateAccountResponse extends TransactionStatus {

    private Long customerNumber;

    public CreateAccountResponse(Long customerNumber, int code, String description) {
        super(code, description);
        this.customerNumber = customerNumber;
    }

    public Long getCustomerNumber() { return customerNumber; }
}

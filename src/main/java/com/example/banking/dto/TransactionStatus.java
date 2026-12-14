package com.example.banking.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionStatus {

    private int transactionStatusCode;
    private String transactionStatusDescription;

    public TransactionStatus() { }

    public TransactionStatus(int code, String description) {
        this.transactionStatusCode = code;
        this.transactionStatusDescription = description;
    }

    public int getTransactionStatusCode() { return transactionStatusCode; }
    public void setTransactionStatusCode(int code) { this.transactionStatusCode = code; }
    public String getTransactionStatusDescription() { return transactionStatusDescription; }
    public void setTransactionStatusDescription(String description) { this.transactionStatusDescription = description; }
}

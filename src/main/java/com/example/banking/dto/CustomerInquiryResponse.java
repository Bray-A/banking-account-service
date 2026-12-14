package com.example.banking.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.ArrayList;
import java.util.List;

@JsonPropertyOrder({"customerNumber", "customerName", "customerMobile", "customerEmail", "address1", "address2",
        "savings", "checking", "transactionStatusCode", "transactionStatusDescription"})
public class CustomerInquiryResponse extends TransactionStatus {

    private Long customerNumber;
    private String customerName;
    private String customerMobile;
    private String customerEmail;
    private String address1;
    private String address2;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<AccountSummary> savings = new ArrayList<>();

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<AccountSummary> checking = new ArrayList<>();

    public Long getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(Long customerNumber) { this.customerNumber = customerNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerMobile() { return customerMobile; }
    public void setCustomerMobile(String customerMobile) { this.customerMobile = customerMobile; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getAddress1() { return address1; }
    public void setAddress1(String address1) { this.address1 = address1; }
    public String getAddress2() { return address2; }
    public void setAddress2(String address2) { this.address2 = address2; }
    public List<AccountSummary> getSavings() { return savings; }
    public List<AccountSummary> getChecking() { return checking; }
}

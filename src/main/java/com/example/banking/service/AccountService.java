package com.example.banking.service;

import com.example.banking.dto.AccountSummary;
import com.example.banking.dto.CreateAccountRequest;
import com.example.banking.dto.CustomerInquiryResponse;
import com.example.banking.entity.Account;
import com.example.banking.entity.AccountType;
import com.example.banking.entity.Customer;
import com.example.banking.exception.CustomerNotFoundException;
import com.example.banking.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final CustomerRepository customerRepository;

    public AccountService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }


    @Transactional
    public Long createAccount(CreateAccountRequest request) {
        Customer customer = new Customer();
        customer.setCustomerName(request.getCustomerName());
        customer.setCustomerMobile(request.getCustomerMobile());
        customer.setCustomerEmail(request.getCustomerEmail());
        customer.setAddress1(request.getAddress1());
        customer.setAddress2(request.getAddress2());

        Account account = new Account();
        account.setAccountType(request.getAccountType());
        account.setAvailableBalance(BigDecimal.ZERO);
        customer.addAccount(account);

        return customerRepository.save(customer).getCustomerNumber();
    }

    @Transactional(readOnly = true)
    public CustomerInquiryResponse getCustomer(Long customerNumber) {
        Customer customer = customerRepository.findWithAccountsByCustomerNumber(customerNumber)
                .orElseThrow(() -> new CustomerNotFoundException(customerNumber));
        return toResponse(customer);
    }

    private CustomerInquiryResponse toResponse(Customer customer) {
        CustomerInquiryResponse response = new CustomerInquiryResponse();
        response.setCustomerNumber(customer.getCustomerNumber());
        response.setCustomerName(customer.getCustomerName());
        response.setCustomerMobile(customer.getCustomerMobile());
        response.setCustomerEmail(customer.getCustomerEmail());
        response.setAddress1(customer.getAddress1());
        response.setAddress2(customer.getAddress2());

        for (Account account : customer.getAccounts()) {
            AccountSummary summary = new AccountSummary(account.getAccountNumber(),
                    account.getAccountType().getDescription(), account.getAvailableBalance());
            if (account.getAccountType() == AccountType.S) {
                response.getSavings().add(summary);
            } else {
                response.getChecking().add(summary);
            }
        }
        response.setTransactionStatusCode(HttpStatus.FOUND.value());
        response.setTransactionStatusDescription("Customer Account found");
        return response;
    }
}

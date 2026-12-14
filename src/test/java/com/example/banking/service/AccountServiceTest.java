package com.example.banking.service;

import com.example.banking.dto.CreateAccountRequest;
import com.example.banking.dto.CustomerInquiryResponse;
import com.example.banking.entity.Account;
import com.example.banking.entity.AccountType;
import com.example.banking.entity.Customer;
import com.example.banking.exception.CustomerNotFoundException;
import com.example.banking.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void createAccount_savesCustomerWithOneAccountAndReturnsCustomerNumber() {
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer saved = inv.getArgument(0);
            saved.setCustomerNumber(10000001L);
            return saved;
        });

        CreateAccountRequest request = new CreateAccountRequest();
        request.setCustomerName("Test");
        request.setCustomerMobile("09081234567");
        request.setCustomerEmail("test12345@gmail.com");
        request.setAddress1("test");
        request.setAccountType(AccountType.S);

        Long result = accountService.createAccount(request);

        assertEquals(10000001L, result);
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(captor.capture());
        Customer saved = captor.getValue();
        assertEquals("Test", saved.getCustomerName());
        assertEquals(1, saved.getAccounts().size());
        assertEquals(AccountType.S, saved.getAccounts().get(0).getAccountType());
        assertSame(saved, saved.getAccounts().get(0).getCustomer());
        assertEquals(BigDecimal.ZERO, saved.getAccounts().get(0).getAvailableBalance());
    }

    @Test
    void getCustomer_groupsAccountsByType() {
        Customer customer = new Customer();
        customer.setCustomerNumber(10000001L);
        customer.setCustomerName("Test");
        Account savings = new Account();
        savings.setAccountNumber(10001L);
        savings.setAccountType(AccountType.S);
        savings.setAvailableBalance(new BigDecimal("500"));
        Account checking = new Account();
        checking.setAccountNumber(10002L);
        checking.setAccountType(AccountType.C);
        customer.addAccount(savings);
        customer.addAccount(checking);
        when(customerRepository.findWithAccountsByCustomerNumber(10000001L)).thenReturn(Optional.of(customer));

        CustomerInquiryResponse response = accountService.getCustomer(10000001L);

        assertEquals(302, response.getTransactionStatusCode());
        assertEquals("Customer Account found", response.getTransactionStatusDescription());
        assertEquals(1, response.getSavings().size());
        assertEquals("Savings", response.getSavings().get(0).getAccountType());
        assertEquals(1, response.getChecking().size());
    }

    @Test
    void getCustomer_throwsWhenNotFound() {
        when(customerRepository.findWithAccountsByCustomerNumber(1L)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> accountService.getCustomer(1L));
    }
}

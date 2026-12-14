package com.example.banking.controller;

import com.example.banking.dto.CustomerInquiryResponse;
import com.example.banking.exception.CustomerNotFoundException;
import com.example.banking.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    private static String body(String email, String accountType) {
        return "{\"customerName\":\"Test\",\"customerMobile\":\"09081234567\","
                + (email == null ? "" : "\"customerEmail\":\"" + email + "\",")
                + "\"address1\":\"test\",\"address2\":\"test\""
                + (accountType == null ? "" : ",\"accountType\":\"" + accountType + "\"") + "}";
    }

    @Test
    void create_returns201() throws Exception {
        when(accountService.createAccount(any())).thenReturn(12345678L);

        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON)
                        .content(body("test12345@gmail.com", "S")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerNumber").value(12345678))
                .andExpect(jsonPath("$.transactionStatusCode").value(201))
                .andExpect(jsonPath("$.transactionStatusDescription").value("Customer account created"));
    }

    @Test
    void create_missingEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON).content(body(null, "S")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusCode").value(400))
                .andExpect(jsonPath("$.transactionStatusDescription").value("Email is required field"));
    }

    @Test
    void create_invalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON).content(body("not-an-email", "S")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Email is invalid"));
    }

    @Test
    void create_invalidAccountType_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON).content(body("a@b.com", "X")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Invalid account type. Allowed values: S, C"));
    }

    @Test
    void create_missingAccountType_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON).content(body("a@b.com", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Account type is required field"));
    }

    @Test
    void inquiry_found_returns302() throws Exception {
        CustomerInquiryResponse response = new CustomerInquiryResponse();
        response.setCustomerNumber(12345678L);
        response.setTransactionStatusCode(302);
        response.setTransactionStatusDescription("Customer Account found");
        when(accountService.getCustomer(12345678L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/account/12345678"))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.customerNumber").value(12345678))
                .andExpect(jsonPath("$.transactionStatusCode").value(302));
    }

    @Test
    void inquiry_notFound_returns401() throws Exception {
        when(accountService.getCustomer(1L)).thenThrow(new CustomerNotFoundException(1L));

        mockMvc.perform(get("/api/v1/account/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.transactionStatusCode").value(401))
                .andExpect(jsonPath("$.transactionStatusDescription").value("Customer not found"));
    }
}

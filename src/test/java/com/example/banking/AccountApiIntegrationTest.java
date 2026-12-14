package com.example.banking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AccountApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createThenInquire() throws Exception {
        String json = "{\"customerName\":\"Test\",\"customerMobile\":\"09081234567\","
                + "\"customerEmail\":\"test12345@gmail.com\",\"address1\":\"test\",\"address2\":\"test\","
                + "\"accountType\":\"S\"}";

        MvcResult created = mockMvc.perform(post("/api/v1/account").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();

        String body = created.getResponse().getContentAsString();
        String number = body.replaceAll(".*\"customerNumber\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/v1/account/" + number))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.customerName").value("Test"))
                .andExpect(jsonPath("$.savings[0].accountType").value("Savings"))
                .andExpect(jsonPath("$.savings[0].availableBalance").value(0))
                .andExpect(jsonPath("$.transactionStatusDescription").value("Customer Account found"));
    }

    @Test
    void inquireUnknownCustomer() throws Exception {
        mockMvc.perform(get("/api/v1/account/99999999"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.transactionStatusDescription").value("Customer not found"));
    }
}

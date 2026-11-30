package com.qshop.ecommerce.payment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RazorpayUnconfiguredTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void checkoutRefusesToTakePaymentWithoutRazorpayKeys() throws Exception {
        MvcResult login = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"anita@northline.shop","password":"Customer#12345"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String body = login.getResponse().getContentAsString();
        int start = body.indexOf("\"token\":\"") + 9;
        String token = body.substring(start, body.indexOf('"', start));

        mvc.perform(post("/api/payments/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"redeemPoints":false,"items":[{"productId":1,"quantity":1}]}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Razorpay is not configured"));
    }
}

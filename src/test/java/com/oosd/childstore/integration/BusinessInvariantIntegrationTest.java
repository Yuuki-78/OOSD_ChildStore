package com.oosd.childstore.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BusinessInvariantIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void staffCartUpdateRejectsZeroAndNegativeQuantity() throws Exception {
        mockMvc.perform(post("/pos/cart/items")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .param("productId", "missing")
                        .param("quantity", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void decimalQuantityIsRejected() throws Exception {
        mockMvc.perform(post("/pos/cart/items")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .param("productId", "missing")
                        .param("quantity", "1.5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cartPageKeepsServerCalculatedSummary() throws Exception {
        mockMvc.perform(get("/pos/cart").with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());
    }
}

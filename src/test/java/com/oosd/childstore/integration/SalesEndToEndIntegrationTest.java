package com.oosd.childstore.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SalesEndToEndIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void staffCanOpenCatalogAndCart() throws Exception {
        mockMvc.perform(get("/catalog").with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/pos/cart").with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());
    }

    @Test
    void managerCanOpenInventoryAlerts() throws Exception {
        mockMvc.perform(get("/inventory/alerts").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
    }

    @Test
    void staffCannotOpenManagerCatalogAdmin() throws Exception {
        mockMvc.perform(get("/products").with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden());
    }
}

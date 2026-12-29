package com.oosd.childstore.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessMatrixIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousBusinessRoutesRedirectToLogin() throws Exception {
        mockMvc.perform(get("/catalog")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/products")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/orders")).andExpect(status().is3xxRedirection());
    }

    @Test
    void staffIsForbiddenFromManagerRoutes() throws Exception {
        mockMvc.perform(get("/products").with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/inventory/import")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/inventory/alerts").with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffCanUseStaffRoutes() throws Exception {
        mockMvc.perform(get("/catalog").with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/pos/cart").with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());
    }

    @Test
    void managerCanUseManagerRoutes() throws Exception {
        mockMvc.perform(get("/products").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/inventory/alerts").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
    }

    @Test
    void postWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/pos/cart/items")
                        .with(user("staff").roles("STAFF"))
                        .param("productId", "missing")
                        .param("quantity", "1"))
                .andExpect(status().isForbidden());
    }
}

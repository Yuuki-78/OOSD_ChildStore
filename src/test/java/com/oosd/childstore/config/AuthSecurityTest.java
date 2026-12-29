package com.oosd.childstore.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousLoginPageIsAvailable() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(xpath("//form[@method='post']").exists());
    }

    @Test
    void loginPageIncludesCsrfTokenField() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(xpath("//input[@name='_csrf']").exists());
    }

    @Test
    void authenticatedStaffOpeningLoginRedirectsToCatalog() throws Exception {
        mockMvc.perform(get("/login").with(user("staff").roles("STAFF")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalog"));
    }

    @Test
    void anonymousCatalogRequestRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void staffCannotOpenProductManagement() throws Exception {
        mockMvc.perform(get("/products").with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffCannotImportInventory() throws Exception {
        mockMvc.perform(post("/inventory/import")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void postLoginWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "staff")
                        .param("password", "wrong"))
                .andExpect(status().isForbidden());
    }

    @Test
    void postLogoutWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/logout")
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden());
    }

    @Test
    void postLogoutWithCsrfSucceeds() throws Exception {
        mockMvc.perform(post("/logout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void managerCanOpenProductManagement() throws Exception {
        mockMvc.perform(get("/products").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
    }
}

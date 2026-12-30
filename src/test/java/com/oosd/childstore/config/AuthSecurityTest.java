package com.oosd.childstore.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class AuthSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountManagement userAccountManagement;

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
    void authenticatedStaffOpeningLoginRedirectsToHome() throws Exception {
        mockMvc.perform(get("/login").with(user("staff").roles("STAFF")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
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

    @Test
    void wrongExistingAndGhostUsernameShowSameMessage() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");

        String staffBody = loginFailureBody("staff", "wrong");
        String ghostBody = loginFailureBody("ghost", "wrong");

        assertEquals(extractFailureMessage(staffBody), extractFailureMessage(ghostBody));
        assertTrue(staffBody.contains("Tên đăng nhập hoặc mật khẩu không đúng."));
    }

    @Test
    void successfulLoginChangesSessionId() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        MockHttpSession session = new MockHttpSession();
        String before = session.getId();

        MvcResult result = mockMvc.perform(post("/login")
                        .session(session)
                        .with(csrf())
                        .param("username", "staff")
                        .param("password", "Staff@2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        String after = result.getRequest().getSession(false).getId();
        assertNotEquals(before, after);
    }

    private String loginFailureBody(String username, String password) throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        return mockMvc.perform(get("/login?error"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private void ensureAccount(String username, String password, String role) {
        if (userAccountManagement.findByUsername(username).isPresent()) {
            return;
        }
        userAccountManagement.create(
                username,
                Password.UnencryptedPassword.of(password),
                Role.of(role));
    }

    private String extractFailureMessage(String body) {
        String message = "Tên đăng nhập hoặc mật khẩu không đúng.";
        int start = body.indexOf(message);
        assertTrue(start >= 0);
        return body.substring(start, start + message.length());
    }
}

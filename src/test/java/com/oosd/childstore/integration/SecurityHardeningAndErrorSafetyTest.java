package com.oosd.childstore.integration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityHardeningAndErrorSafetyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountManagement userAccountManagement;

    @Test
    void bcryptHashIsNotPlainPassword() {
        String plain = "local-secret";
        String hash = new BCryptPasswordEncoder().encode(plain);

        assertTrue(hash.startsWith("$2"));
        assertFalse(hash.equals(plain));
    }

    @Test
    void forbiddenRouteDoesNotLeakWhitelabelOrStackTrace() throws Exception {
        var response = mockMvc.perform(get("/products")
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden())
                .andReturn()
                .getResponse();

        String body = response.getContentAsString();
        assertFalse(body.contains("Whitelabel"));
        assertFalse(body.contains("java.lang"));
    }

    @Test
    void unknownRouteDoesNotLeakWhitelabelOrStackTrace() throws Exception {
        var response = mockMvc.perform(get("/route-khong-ton-tai"))
                .andReturn()
                .getResponse();

        String body = response.getContentAsString();
        assertFalse(body.contains("Whitelabel"));
        assertFalse(body.contains("java.lang"));
    }

    @Test
    void seededStaffHashIsBcryptAndNotPlainPassword() {
        UserAccount staff = userAccountManagement.findByUsername("staff")
                .orElseThrow();
        String hash = staff.getPassword().toString();

        assertTrue(hash.startsWith("$2"));
        assertFalse(hash.equals("Staff@2026"));
        assertTrue(new BCryptPasswordEncoder().matches("Staff@2026", hash));
    }
}

package com.oosd.childstore.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oosd.childstore.inventory.InventoryService;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.salespointframework.catalog.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessMatrixIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryService inventoryService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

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

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("routeMatrix")
    void twentyTwoRoutesAreCheckedForAnonymousStaffAndManager(
            String method,
            String url,
            boolean managerOnly) throws Exception {
        MockHttpServletResponse anonymous = perform(method, url, null);
        int anonymousStatus = anonymous.getStatus();
        if (url.equals("/")) {
            assertEquals(200, anonymousStatus);
        } else {
            assertEquals(302, anonymousStatus);
            assertEquals("/login", anonymous.getRedirectedUrl());
        }

        MockHttpServletResponse staffResponse = perform(method, url, "staff");
        int staffStatus = staffResponse.getStatus();
        if (managerOnly) {
            assertEquals(403, staffStatus);
        } else {
            assertTrue(staffStatus != 403);
            if (staffStatus == 302) {
                assertTrue(!"/login".equals(staffResponse.getRedirectedUrl()));
            }
        }

        MockHttpServletResponse managerResponse = perform(method, url, "manager");
        int managerStatus = managerResponse.getStatus();
        assertTrue(managerStatus != 403);
        if (managerStatus == 302) {
            assertTrue(!"/login".equals(managerResponse.getRedirectedUrl()));
        }
    }

    @Test
    void staffCannotCallManagerInventoryServiceDirectly() {
        TestingAuthenticationToken staff =
                new TestingAuthenticationToken("staff", "password", "ROLE_STAFF");
        staff.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(staff);

        assertThrows(AccessDeniedException.class,
                () -> inventoryService.importStock(
                        Product.ProductIdentifier.of("missing"),
                        1,
                        "test",
                        "staff"));
    }

    private MockHttpServletResponse perform(
            String method,
            String url,
            String username) throws Exception {
        MockHttpServletRequestBuilder request =
                request(HttpMethod.valueOf(method), url);
        if (method.equals("POST")) {
            request.with(csrf());
        }
        if (username != null) {
            String role = username.equals("manager") ? "MANAGER" : "STAFF";
            request.with(user(username).roles(role));
        }
        return mockMvc.perform(request)
                .andReturn()
                .getResponse();
    }

    static Stream<Arguments> routeMatrix() {
        return Stream.of(
                Arguments.of("GET", "/", false),
                Arguments.of("GET", "/catalog", false),
                Arguments.of("GET", "/catalog/missing", false),
                Arguments.of("GET", "/products", true),
                Arguments.of("GET", "/products/new", true),
                Arguments.of("POST", "/products", true),
                Arguments.of("GET", "/products/missing/edit", true),
                Arguments.of("POST", "/products/missing", true),
                Arguments.of("POST", "/products/missing/discontinue", true),
                Arguments.of("POST", "/products/missing/reactivate", true),
                Arguments.of("GET", "/inventory", false),
                Arguments.of("GET", "/inventory/import", true),
                Arguments.of("POST", "/inventory/import", true),
                Arguments.of("GET", "/inventory/imports", true),
                Arguments.of("GET", "/inventory/alerts", true),
                Arguments.of("GET", "/pos/cart", false),
                Arguments.of("POST", "/pos/cart/items", false),
                Arguments.of("POST", "/pos/cart/items/missing/quantity", false),
                Arguments.of("POST", "/pos/cart/items/missing/remove", false),
                Arguments.of("POST", "/pos/checkout", false),
                Arguments.of("GET", "/orders", false),
                Arguments.of("GET", "/orders/missing", false));
    }
}

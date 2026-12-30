package com.oosd.childstore.sales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class PosCheckoutHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ToyCatalogRepository catalogRepository;

    @Autowired
    private UniqueInventoryItemRepository inventoryRepository;

    @Autowired
    private UserAccountManagement userAccountManagement;

    @Test
    void cashSuccessRedirectsOrderDecreasesStockOnceAndClearsCart() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ToyProduct product = createProduct("HTTP-001", 10);
        MockHttpSession session = cartSession(product.getId(), 3);

        MvcResult result = mockMvc.perform(post("/pos/checkout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("paymentType", "CASH")
                        .param("cashReceived", "500000"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        assertTrue(result.getResponse().getRedirectedUrl().startsWith("/orders/"));
        assertEquals(7, getStock(product.getId()));
        assertTrue(((Map<?, ?>) session.getAttribute("CHILDSTORE_CART")).isEmpty());
    }

    @Test
    void paymentFailureReturns400KeepsStockAndCart() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ToyProduct product = createProduct("HTTP-002", 10);
        MockHttpSession session = cartSession(product.getId(), 3);

        mockMvc.perform(post("/pos/checkout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("paymentType", "CARD_TRANSFER")
                        .param("simulateFail", "true"))
                .andExpect(status().isBadRequest());

        assertEquals(10, getStock(product.getId()));
        assertEquals(3, cart(session).get(product.getId().toString()));

        mockMvc.perform(get("/pos/cart")
                        .with(user("staff").roles("STAFF"))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    assertTrue(body.contains("value=\"3\""));
                });
    }

    @Test
    void insufficientStockReturns409KeepsWholeCartAndStock() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ToyProduct product = createProduct("HTTP-003", 1);
        MockHttpSession session = cartSession(product.getId(), 3);

        mockMvc.perform(post("/pos/checkout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("paymentType", "CASH")
                        .param("cashReceived", "500000"))
                .andExpect(status().isConflict());

        assertEquals(1, getStock(product.getId()));
        assertEquals(3, cart(session).get(product.getId().toString()));
        assertFalse(cart(session).isEmpty());
    }

    private ToyProduct createProduct(String sku, int stock) {
        ToyProduct product = new ToyProduct(
                sku,
                "HTTP " + sku,
                BigDecimal.valueOf(150000),
                ToyCategory.ASSEMBLY,
                "Test",
                3,
                null,
                5);
        product = catalogRepository.save(product);
        inventoryRepository.save(
                new UniqueInventoryItem(product, Quantity.of(stock)));
        return product;
    }

    private MockHttpSession cartSession(
            Product.ProductIdentifier productId,
            int quantity) {
        MockHttpSession session = new MockHttpSession();
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(productId.toString(), quantity);
        session.setAttribute("CHILDSTORE_CART", cart);
        return session;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Integer> cart(MockHttpSession session) {
        return (Map<String, Integer>) session.getAttribute("CHILDSTORE_CART");
    }

    private int getStock(Product.ProductIdentifier productId) {
        return inventoryRepository.findByProductIdentifier(productId)
                .orElseThrow()
                .getQuantity()
                .getAmount()
                .intValue();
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
}

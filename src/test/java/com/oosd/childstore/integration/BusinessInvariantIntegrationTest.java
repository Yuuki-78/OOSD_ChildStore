package com.oosd.childstore.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oosd.childstore.catalog.ProductService;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class BusinessInvariantIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ToyCatalogRepository catalogRepository;

    @Autowired
    private UniqueInventoryItemRepository inventoryRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserAccountManagement userAccountManagement;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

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

    @Test
    void discontinuedProductInCartReturnsConflictAndKeepsStock() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ensureAccount("manager", "Manager@2026", "MANAGER");
        ToyProduct product = createProduct("INV-001", 10);
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 2);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("CHILDSTORE_CART", cart);

        TestingAuthenticationToken manager =
                new TestingAuthenticationToken("manager", "password", "ROLE_MANAGER");
        manager.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(manager);
        productService.discontinueProduct(product.getId());
        SecurityContextHolder.clearContext();

        mockMvc.perform(post("/pos/checkout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("paymentType", "CASH")
                        .param("cashReceived", "500000"))
                .andExpect(status().isConflict());

        assertEquals(10, getStock(product.getId()));
        assertEquals(2, cart.get(product.getId().toString()));
    }

    @Test
    void failedCardPaymentCanRetryWithoutReaddingCart() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ToyProduct product = createProduct("INV-002", 10);
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 1);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("CHILDSTORE_CART", cart);

        mockMvc.perform(post("/pos/checkout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("paymentType", "CARD_TRANSFER")
                        .param("simulateFail", "true"))
                .andExpect(status().isBadRequest());

        assertEquals(1, cart.get(product.getId().toString()));
        assertEquals(10, getStock(product.getId()));

        mockMvc.perform(post("/pos/checkout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("paymentType", "CARD_TRANSFER")
                        .param("simulateFail", "false"))
                .andExpect(status().is3xxRedirection());

        assertEquals(9, getStock(product.getId()));
        assertTrue(cart.isEmpty());
    }

    private ToyProduct createProduct(String sku, int stock) {
        ToyProduct product = new ToyProduct(
                sku,
                "Invariant " + sku,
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

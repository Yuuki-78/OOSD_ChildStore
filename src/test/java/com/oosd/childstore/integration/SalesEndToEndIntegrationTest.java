package com.oosd.childstore.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.inventory.InventoryService;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import com.oosd.childstore.sales.SalesCheckoutFacade;
import com.oosd.childstore.sales.payment.CardTransferPaymentMethod;
import com.oosd.childstore.sales.payment.CheckoutRequest;
import com.oosd.childstore.sales.payment.PaymentType;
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
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class SalesEndToEndIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ToyCatalogRepository catalogRepository;

    @Autowired
    private UniqueInventoryItemRepository inventoryRepository;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private SalesCheckoutFacade checkoutFacade;

    @Autowired
    private UserAccountManagement userAccountManagement;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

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

    @Test
    void saleAlertImportCycleMovesStockFromSixToFourToFourteen() {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ensureAccount("manager", "Manager@2026", "MANAGER");
        ToyProduct product = createProduct("E2E-001", 6, 5);

        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 2);
        checkoutFacade.checkout(
                cart,
                new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(500000), false),
                "staff");

        assertEquals(4, getStock(product.getId()));
        assertTrue(inventoryService.getLowStockAlerts().stream()
                .anyMatch(alert -> alert.sku().equals("E2E-001")));

        TestingAuthenticationToken manager =
                new TestingAuthenticationToken("manager", "password", "ROLE_MANAGER");
        manager.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(manager);
        inventoryService.importStock(product.getId(), 10, "e2e", "manager");
        SecurityContextHolder.clearContext();

        assertEquals(14, getStock(product.getId()));
        assertFalse(inventoryService.getLowStockAlerts().stream()
                .anyMatch(alert -> alert.sku().equals("E2E-001")));
    }

    @Test
    void cardCheckoutOrderDetailShowsReferenceCode() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ToyProduct product = createProduct("E2E-002", 10, 5);
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 1);

        org.salespointframework.order.Order order = checkoutFacade.checkout(
                cart,
                new CheckoutRequest(PaymentType.CARD_TRANSFER, null, false),
                "staff");

        assertTrue(order.getPaymentMethod() instanceof CardTransferPaymentMethod);
        String reference =
                ((CardTransferPaymentMethod) order.getPaymentMethod()).getReferenceCode();

        mockMvc.perform(get("/orders/" + order.getId())
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    assertTrue(body.contains("Mã tham chiếu"));
                    assertTrue(body.contains(reference));
                });
    }

    @Test
    void fullNineStepSalesCycleRunsCatalogCartCheckoutOrderAlertImportAndOldOrder()
            throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ensureAccount("manager", "Manager@2026", "MANAGER");
        ToyProduct product = createProduct("E2E-009", 6, 5);
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/catalog")
                        .with(user("staff").roles("STAFF"))
                        .param("keyword", "E2E-009")
                        .param("category", "ASSEMBLY"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/catalog/" + product.getId())
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/pos/cart/items")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("productId", product.getId().toString())
                        .param("quantity", "2"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/pos/cart")
                        .with(user("staff").roles("STAFF"))
                        .session(session))
                .andExpect(status().isOk());

        MvcResult checkout = mockMvc.perform(post("/pos/checkout")
                        .with(user("staff").roles("STAFF"))
                        .with(csrf())
                        .session(session)
                        .param("paymentType", "CASH")
                        .param("cashReceived", "500000"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String orderUrl = checkout.getResponse().getRedirectedUrl();
        assertTrue(orderUrl != null && orderUrl.startsWith("/orders/"));
        assertEquals(4, getStock(product.getId()));

        mockMvc.perform(get(orderUrl)
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/inventory/alerts")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/inventory/import")
                        .with(user("manager").roles("MANAGER"))
                        .with(csrf())
                        .param("productId", product.getId().toString())
                        .param("quantity", "10")
                        .param("note", "full e2e"))
                .andExpect(status().is3xxRedirection());

        assertEquals(14, getStock(product.getId()));
        mockMvc.perform(get(orderUrl)
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isOk());
    }

    private ToyProduct createProduct(String sku, int stock, int threshold) {
        ToyProduct product = new ToyProduct(
                sku,
                "E2E " + sku,
                BigDecimal.valueOf(150000),
                ToyCategory.ASSEMBLY,
                "Test",
                3,
                null,
                threshold);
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

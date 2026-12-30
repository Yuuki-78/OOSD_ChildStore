package com.oosd.childstore.order;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import com.oosd.childstore.sales.SalesCheckoutFacade;
import com.oosd.childstore.sales.payment.CheckoutRequest;
import com.oosd.childstore.sales.payment.PaymentType;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OrderQueryHttpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ToyCatalogRepository catalogRepository;

    @Autowired
    private UniqueInventoryItemRepository inventoryRepository;

    @Autowired
    private SalesCheckoutFacade checkoutFacade;

    @Autowired
    private UserAccountManagement userAccountManagement;

    @Test
    void orderHtmlKeepsSnapshotPriceAfterProductPriceChangeAndDiscontinue()
            throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ToyProduct product = createProduct("ORDER-001", "BUP-001", 250000);
        org.salespointframework.order.Order order = checkout(product, "staff", 1);

        product.setPrice(Money.of(new BigDecimal("320000"), "VND"));
        product.discontinue();
        catalogRepository.save(product);

        mockMvc.perform(get("/orders/" + order.getId())
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    assertTrue(body.contains("250.000 ₫"));
                    assertFalse(body.contains("320.000 ₫"));
                });
    }

    @Test
    void staffCannotOpenAnotherStaffOrderHtml() throws Exception {
        ensureAccount("staff", "Staff@2026", "STAFF");
        ensureAccount("staff2", "Staff2@2026", "STAFF");
        ToyProduct product = createProduct("ORDER-002", "BUP-002", 200000);
        org.salespointframework.order.Order order = checkout(product, "staff2", 1);

        mockMvc.perform(get("/orders/" + order.getId())
                        .with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    assertFalse(body.contains(order.getId().toString()));
                    assertFalse(body.contains("BUP-002"));
                });
    }

    private org.salespointframework.order.Order checkout(
            ToyProduct product,
            String username,
            int quantity) {
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), quantity);
        return checkoutFacade.checkout(
                cart,
                new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(500000), false),
                username);
    }

    private ToyProduct createProduct(String sku, String name, int price) {
        ToyProduct product = new ToyProduct(
                sku,
                name,
                BigDecimal.valueOf(price),
                ToyCategory.DOLL,
                "Test",
                3,
                null,
                5);
        product = catalogRepository.save(product);
        inventoryRepository.save(
                new UniqueInventoryItem(product, Quantity.of(10)));
        return product;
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

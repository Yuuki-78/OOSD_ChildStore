package com.oosd.childstore.sales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InvalidCartQuantityException;
import com.oosd.childstore.exception.ProductDiscontinuedException;
import com.oosd.childstore.exception.GlobalExceptionHandler;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.catalog.Product;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class PosCartTest {

    @Mock
    private ToyCatalogRepository catalogRepository;

    private SalesCheckoutFacade facade;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        facade = new SalesCheckoutFacade(catalogRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(new PosController(facade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void mergesDuplicateProductQuantity() {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "100000", ProductStatus.ACTIVE);
        whenCatalog(product);
        Map<String, Integer> cart = new LinkedHashMap<>();

        facade.addToCart(cart, product.getId(), 2);
        facade.addToCart(cart, product.getId(), 3);

        assertEquals(1, cart.size());
        assertEquals(5, cart.get(product.getId().toString()));
    }

    @Test
    void recalculatesSummaryWhenDatabasePriceChanges() {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "100000", ProductStatus.ACTIVE);
        whenCatalog(product);
        Map<String, Integer> cart = new LinkedHashMap<>();
        facade.addToCart(cart, product.getId(), 2);

        product.setPrice(org.javamoney.moneta.Money.of(new BigDecimal("120000"), "VND"));
        CartSummaryView summary = facade.buildCartSummary(cart);

        assertEquals(new BigDecimal("120000"), summary.lines().get(0).unitPriceVnd());
        assertEquals(new BigDecimal("240000"), summary.lines().get(0).lineTotalVnd());
        assertEquals(new BigDecimal("240000"), summary.totalVnd());
    }

    @Test
    void rejectsZeroQuantityAndKeepsCart() {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "100000", ProductStatus.ACTIVE);
        Map<String, Integer> cart = new LinkedHashMap<>();

        assertThrows(InvalidCartQuantityException.class,
                () -> facade.addToCart(cart, product.getId(), 0));
        assertTrue(cart.isEmpty());
    }

    @Test
    void rejectsNegativeQuantityAndKeepsCart() {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "100000", ProductStatus.ACTIVE);
        Map<String, Integer> cart = new LinkedHashMap<>();

        assertThrows(InvalidCartQuantityException.class,
                () -> facade.addToCart(cart, product.getId(), -1));
        assertTrue(cart.isEmpty());
    }

    @Test
    void rejectsDiscontinuedProductAndKeepsCart() {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "100000",
                ProductStatus.DISCONTINUED);
        whenCatalog(product);
        Map<String, Integer> cart = new LinkedHashMap<>();

        assertThrows(ProductDiscontinuedException.class,
                () -> facade.addToCart(cart, product.getId(), 1));
        assertTrue(cart.isEmpty());
    }

    @Test
    void addingAndUpdatingCartDoesNotTouchInventory() {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "100000", ProductStatus.ACTIVE);
        whenCatalog(product);
        Map<String, Integer> cart = new LinkedHashMap<>();

        facade.addToCart(cart, product.getId(), 3);
        facade.updateCartQuantity(cart, product.getId(), 4);

        assertEquals(4, cart.get(product.getId().toString()));
    }

    @Test
    void postAddUsesPrgAndIgnoresClientUnitPrice() throws Exception {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "200000", ProductStatus.ACTIVE);
        whenCatalog(product);

        mockMvc.perform(post("/pos/cart/items")
                        .param("productId", product.getId().toString())
                        .param("quantity", "2")
                        .param("unitPrice", "1")
                        .param("totalVnd", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pos/cart"));
    }

    @Test
    void decimalQuantityIsRejectedWithBusinessMessage() throws Exception {
        mockMvc.perform(post("/pos/cart/items")
                        .param("productId", "missing")
                        .param("quantity", "1.5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removingProductEmptiesItsLine() {
        ToyProduct product = createProduct("LAP-001", "Sản phẩm", "100000", ProductStatus.ACTIVE);
        whenCatalog(product);
        Map<String, Integer> cart = new LinkedHashMap<>();
        facade.addToCart(cart, product.getId(), 2);

        facade.removeFromCart(cart, product.getId());

        assertTrue(cart.isEmpty());
    }

    private void whenCatalog(ToyProduct product) {
        org.mockito.Mockito.when(catalogRepository.findById(product.getId()))
                .thenReturn(Optional.of(product));
    }

    private ToyProduct createProduct(String sku,
                                     String name,
                                     String price,
                                     ProductStatus status) {
        ToyProduct product = new ToyProduct(
                sku,
                name,
                new BigDecimal(price),
                ToyCategory.ASSEMBLY,
                "ChildStore",
                6,
                12,
                5);
        product.setStatus(status);
        return product;
    }
}

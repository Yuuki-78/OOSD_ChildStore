package com.oosd.childstore.sales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InsufficientStockException;
import com.oosd.childstore.exception.PaymentSimulationException;
import com.oosd.childstore.inventory.InventoryService;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import com.oosd.childstore.sales.payment.CardTransferPaymentStrategy;
import com.oosd.childstore.sales.payment.CashPaymentStrategy;
import com.oosd.childstore.sales.payment.CheckoutRequest;
import com.oosd.childstore.sales.payment.PaymentType;
import com.oosd.childstore.sales.payment.SimulatedPaymentStrategy;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;

@ExtendWith(MockitoExtension.class)
class SalesCheckoutTest {

    @Mock
    private ToyCatalogRepository catalogRepository;
    @Mock
    private InventoryService inventoryService;
    @Mock
    private UniqueInventoryItemRepository inventoryRepository;
    @Mock
    private OrderManagement<Order> orderManagement;
    @Mock
    private UserAccountManagement userAccountManagement;
    @Mock
    private UserAccount account;

    private SalesCheckoutFacade facade;
    private List<SimulatedPaymentStrategy> strategies;

    @BeforeEach
    void setUp() {
        strategies = List.of(new CashPaymentStrategy(), new CardTransferPaymentStrategy());
        facade = new SalesCheckoutFacade(
                catalogRepository,
                inventoryService,
                inventoryRepository,
                orderManagement,
                userAccountManagement,
                strategies);
    }

    @Test
    void cashCheckoutDecreasesStockExactlyOnceAndClearsCart() {
        ToyProduct product = createProduct("LAP-001", "150000");
        UniqueInventoryItem item = new UniqueInventoryItem(product, Quantity.of(10));
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 3);
        prepareSuccess(product, item, account);
        when(orderManagement.payOrder(any(Order.class))).thenReturn(true);

        Order order = facade.checkout(cart,
                new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(500000), false),
                "staff");

        assertTrue(order != null);
        assertEquals(10, item.getQuantity().getAmount().intValue());
        assertTrue(cart.isEmpty());
        verify(orderManagement).completeOrder(order);
    }

    @Test
    void simulatedCardFailureKeepsStockAndCart() {
        ToyProduct product = createProduct("LAP-001", "150000");
        UniqueInventoryItem item = new UniqueInventoryItem(product, Quantity.of(10));
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 2);
        prepareSuccess(product, item, account);

        assertThrows(PaymentSimulationException.class,
                () -> facade.checkout(cart,
                        new CheckoutRequest(PaymentType.CARD_TRANSFER, null, true),
                        "staff"));

        assertEquals(10, item.getQuantity().getAmount().intValue());
        assertEquals(2, cart.get(product.getId().toString()));
        verify(orderManagement).cancelOrder(any(Order.class), eq("PAYMENT_FAILED"));
    }

    @Test
    void insufficientStockKeepsStockAndCart() {
        ToyProduct product = createProduct("LAP-001", "150000");
        UniqueInventoryItem item = new UniqueInventoryItem(product, Quantity.of(1));
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 3);
        when(inventoryService.lockAndCheckStock(any()))
                .thenThrow(new InsufficientStockException(product.getSku(), 1, 3));

        assertThrows(InsufficientStockException.class,
                () -> facade.checkout(cart,
                        new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(500000), false),
                        "staff"));

        assertEquals(1, item.getQuantity().getAmount().intValue());
        assertEquals(3, cart.get(product.getId().toString()));
    }

    @Test
    void unsuccessfulPayCancelsOrderAndKeepsCart() {
        ToyProduct product = createProduct("LAP-001", "150000");
        UniqueInventoryItem item = new UniqueInventoryItem(product, Quantity.of(10));
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 2);
        prepareSuccess(product, item, account);
        when(orderManagement.payOrder(any(Order.class))).thenReturn(false);

        assertThrows(PaymentSimulationException.class,
                () -> facade.checkout(cart,
                        new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(500000), false),
                        "staff"));

        assertEquals(10, item.getQuantity().getAmount().intValue());
        assertEquals(2, cart.get(product.getId().toString()));
    }

    @Test
    void checkoutRejectsEmptyCart() {
        assertThrows(com.oosd.childstore.exception.InvalidCartQuantityException.class,
                () -> facade.checkout(new LinkedHashMap<>(),
                        new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(500000), false),
                        "staff"));
    }

    @Test
    void checkoutRejectsMissingPaymentRequest() {
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put("any", 1);

        assertThrows(com.oosd.childstore.exception.InvalidCartQuantityException.class,
                () -> facade.checkout(cart, null, "staff"));
    }

    @Test
    void multipleProductsAreLockedAndCompletedOnceEach() {
        ToyProduct a = createProduct("A-001", "100000");
        ToyProduct b = createProduct("B-001", "200000");
        UniqueInventoryItem itemA = new UniqueInventoryItem(a, Quantity.of(10));
        UniqueInventoryItem itemB = new UniqueInventoryItem(b, Quantity.of(5));
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(a.getId().toString(), 1);
        cart.put(b.getId().toString(), 3);
        whenCatalog(a);
        whenCatalog(b);
        when(userAccountManagement.findByUsername("staff")).thenReturn(Optional.of(account));
        when(inventoryService.lockAndCheckStock(any()))
                .thenReturn(List.of(itemA, itemB));
        when(orderManagement.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(orderManagement.payOrder(any(Order.class))).thenReturn(true);

        facade.checkout(cart,
                new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(1000000), false),
                "staff");

        assertEquals(10, itemA.getQuantity().getAmount().intValue());
        assertEquals(5, itemB.getQuantity().getAmount().intValue());
        assertTrue(cart.isEmpty());
    }

    @Test
    void cardCheckoutCreatesCompletedOrderWithReference() {
        ToyProduct product = createProduct("LAP-001", "150000");
        UniqueInventoryItem item = new UniqueInventoryItem(product, Quantity.of(10));
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put(product.getId().toString(), 2);
        prepareSuccess(product, item, account);
        when(orderManagement.payOrder(any(Order.class))).thenReturn(true);

        Order order = facade.checkout(cart,
                new CheckoutRequest(PaymentType.CARD_TRANSFER, null, false),
                "staff");

        assertTrue(order.getPaymentMethod() != null);
        assertEquals(10, item.getQuantity().getAmount().intValue());
        assertTrue(cart.isEmpty());
    }

    private void prepareSuccess(ToyProduct product,
                                UniqueInventoryItem item,
                                UserAccount userAccount) {
        whenCatalog(product);
        when(userAccountManagement.findByUsername("staff")).thenReturn(Optional.of(userAccount));
        when(inventoryService.lockAndCheckStock(any())).thenReturn(List.of(item));
        when(orderManagement.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void whenCatalog(ToyProduct product) {
        when(catalogRepository.findById(product.getId()))
                .thenReturn(Optional.of(product));
    }

    private ToyProduct createProduct(String sku, String price) {
        ToyProduct product = new ToyProduct(
                sku,
                "Sản phẩm " + sku,
                new BigDecimal(price),
                ToyCategory.ASSEMBLY,
                "ChildStore",
                6,
                12,
                5);
        product.setStatus(ProductStatus.ACTIVE);
        return product;
    }
}

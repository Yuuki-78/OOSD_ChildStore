package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyProduct;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử cảnh báo tồn kho EX-03.
 */
@ExtendWith(MockitoExtension.class)
class LowStockAlertTest {

    @Mock
    private UniqueInventoryItemRepository inventoryRepository;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(inventoryRepository);
    }

    @Test
    void shouldExcludeDiscontinuedAndRankOutOfStockBeforeLowStock() {
        ToyProduct outOfStock = createProduct(
                "OUT-001", ProductStatus.ACTIVE, 5);
        ToyProduct lowStock = createProduct(
                "LOW-001", ProductStatus.ACTIVE, 5);
        ToyProduct ample = createProduct(
                "HAVE-001", ProductStatus.ACTIVE, 5);
        ToyProduct discontinued = createProduct(
                "OLD-001", ProductStatus.DISCONTINUED, 5);

        UniqueInventoryItem outItem =
                new UniqueInventoryItem(outOfStock, Quantity.of(0));
        UniqueInventoryItem lowItem =
                new UniqueInventoryItem(lowStock, Quantity.of(3));
        UniqueInventoryItem ampleItem =
                new UniqueInventoryItem(ample, Quantity.of(20));
        UniqueInventoryItem discontinuedItem =
                new UniqueInventoryItem(discontinued, Quantity.of(0));

        when(inventoryRepository.findAll())
                .thenReturn(Streamable.of(
                        ampleItem, lowItem, discontinuedItem, outItem));

        List<LowStockAlert> alerts =
                inventoryService.getLowStockAlerts();

        assertEquals(2, alerts.size());
        assertEquals(AlertSeverity.OUT_OF_STOCK, alerts.get(0).severity());
        assertEquals(AlertSeverity.LOW_STOCK, alerts.get(1).severity());
    }

    @Test
    void shouldMatchQuantityAtThresholdAsLowStock() {
        ToyProduct product = createProduct(
                "LOW-002", ProductStatus.ACTIVE, 5);
        UniqueInventoryItem item =
                new UniqueInventoryItem(product, Quantity.of(5));
        when(inventoryRepository.findAll()).thenReturn(Streamable.of(item));

        List<LowStockAlert> alerts =
                inventoryService.getLowStockAlerts();

        assertEquals(1, alerts.size());
        assertEquals(AlertSeverity.LOW_STOCK, alerts.get(0).severity());
        assertEquals(5, alerts.get(0).quantity());
    }

    private ToyProduct createProduct(
            String sku,
            ProductStatus status,
            int threshold) {
        ToyProduct product = new ToyProduct(
                sku,
                "Sản phẩm cảnh báo",
                new BigDecimal("100000"),
                ToyCategory.EDUCATIONAL,
                "ChildStore",
                6,
                12,
                threshold);
        product.setStatus(status);
        return product;
    }
}

package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InsufficientStockException;
import com.oosd.childstore.exception.ProductDiscontinuedException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử truy vấn tồn kho và khóa kiểm tra số lượng.
 */
@ExtendWith(MockitoExtension.class)
class InventoryQueryAndLockTest {

    @Mock
    private UniqueInventoryItemRepository inventoryRepository;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(inventoryRepository);
    }

    @Test
    void shouldLockAndCheckStockForRequestedProduct() {
        ToyProduct product = createProduct(
                "LEGO-01", ProductStatus.ACTIVE, 5);
        UniqueInventoryItem item =
                new UniqueInventoryItem(product, Quantity.of(10));
        when(inventoryRepository.lockByProductIds(anyCollection()))
                .thenReturn(List.of(item));

        Map<Product.ProductIdentifier, Integer> request = new LinkedHashMap<>();
        request.put(product.getId(), 3);

        List<UniqueInventoryItem> locked =
                inventoryService.lockAndCheckStock(request);

        assertEquals(1, locked.size());
        assertEquals(10, inventoryService.getQuantity(locked.get(0)));
        verify(inventoryRepository).lockByProductIds(anyCollection());
    }

    @Test
    void shouldRejectInsufficientStock() {
        ToyProduct product = createProduct(
                "LEGO-01", ProductStatus.ACTIVE, 5);
        UniqueInventoryItem item =
                new UniqueInventoryItem(product, Quantity.of(2));
        when(inventoryRepository.lockByProductIds(anyCollection()))
                .thenReturn(List.of(item));

        Map<Product.ProductIdentifier, Integer> request = new LinkedHashMap<>();
        request.put(product.getId(), 3);

        assertThrows(
                InsufficientStockException.class,
                () -> inventoryService.lockAndCheckStock(request));
    }

    @Test
    void shouldRejectDiscontinuedProduct() {
        ToyProduct product = createProduct(
                "DOLL-01", ProductStatus.DISCONTINUED, 5);
        UniqueInventoryItem item =
                new UniqueInventoryItem(product, Quantity.of(10));
        when(inventoryRepository.lockByProductIds(anyCollection()))
                .thenReturn(List.of(item));

        Map<Product.ProductIdentifier, Integer> request = new LinkedHashMap<>();
        request.put(product.getId(), 1);

        assertThrows(
                ProductDiscontinuedException.class,
                () -> inventoryService.lockAndCheckStock(request));
    }

    @Test
    void shouldClassifyStockStatusByThreshold() {
        ToyProduct product = createProduct(
                "PUZZLE-01", ProductStatus.ACTIVE, 5);

        assertEquals(
                StockStatus.OUT_OF_STOCK,
                inventoryService.toStockStatus(product.getStatus(), 0, 5));
        assertEquals(
                StockStatus.LOW_STOCK,
                inventoryService.toStockStatus(product.getStatus(), 3, 5));
        assertEquals(
                StockStatus.IN_STOCK,
                inventoryService.toStockStatus(product.getStatus(), 8, 5));
    }

    private ToyProduct createProduct(
            String sku,
            ProductStatus status,
            int threshold) {
        ToyProduct product = new ToyProduct(
                sku,
                "Sản phẩm kiểm thử",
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

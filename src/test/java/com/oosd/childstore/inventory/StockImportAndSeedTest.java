package com.oosd.childstore.inventory;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.config.CatalogInventoryDataInitializer;
import com.oosd.childstore.exception.InvalidImportQuantityException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử nhập kho, phiếu bất biến và dữ liệu mẫu.
 */
@ExtendWith(MockitoExtension.class)
class StockImportAndSeedTest {

    @Mock
    private UniqueInventoryItemRepository inventoryRepository;

    @Mock
    private ToyCatalogRepository catalogRepository;

    @Mock
    private StockImportRepository stockImportRepository;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(
                inventoryRepository,
                catalogRepository,
                stockImportRepository);
    }

    @Test
    void shouldRejectInvalidImportQuantity() {
        assertThrows(
                InvalidImportQuantityException.class,
                () -> inventoryService.importStock(
                        null, 0, "Kiểm thử", "manager"));
    }

    @Test
    void shouldIncreaseStockAndSaveImmutableRecord() {
        ToyProduct product = new ToyProduct(
                "LEGO-01",
                "Đồ chơi lắp ráp",
                new BigDecimal("250000"),
                ToyCategory.ASSEMBLY,
                "LEGO",
                6,
                12,
                5);
        product.setStatus(ProductStatus.ACTIVE);
        UniqueInventoryItem item =
                new UniqueInventoryItem(product, Quantity.of(10));

        when(catalogRepository.findById(product.getId()))
                .thenReturn(Optional.of(product));
        when(inventoryRepository.findByProductIdentifier(product.getId()))
                .thenReturn(Optional.of(item));
        when(stockImportRepository.save(any(StockImportRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockImportRecord record = inventoryService.importStock(
                product.getId(), 5, "Nhập bổ sung", "manager");

        assert record.getQuantity() == 5;
        assert record.getImportedBy().equals("manager");
        verify(inventoryRepository).save(item);
        verify(stockImportRepository).save(any(StockImportRecord.class));
    }

    @Test
    void shouldSeedExactly18Products() {
        when(catalogRepository.findBySkuIgnoreCase(any()))
                .thenReturn(Optional.empty());
        when(catalogRepository.save(any(ToyProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CatalogInventoryDataInitializer initializer =
                new CatalogInventoryDataInitializer(
                        catalogRepository,
                        inventoryRepository);
        initializer.initialize();

        verify(catalogRepository, times(18)).save(any(ToyProduct.class));
        verify(inventoryRepository, times(18))
                .save(any(UniqueInventoryItem.class));
    }

    @Test
    void shouldCreateMissingInventoryForAnExistingProduct() {
        ToyProduct existingProduct = new ToyProduct(
                "ASM-001",
                "Bộ Lego Thành phố",
                new BigDecimal("350000"),
                ToyCategory.ASSEMBLY,
                "LEGO",
                6,
                12,
                5);
        when(catalogRepository.findBySkuIgnoreCase(any()))
                .thenAnswer(invocation -> "ASM-001".equals(invocation.getArgument(0))
                        ? Optional.of(existingProduct)
                        : Optional.empty());
        when(catalogRepository.save(any(ToyProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(inventoryRepository.findByProductIdentifier(existingProduct.getId()))
                .thenReturn(Optional.empty());

        new CatalogInventoryDataInitializer(catalogRepository, inventoryRepository)
                .initialize();

        verify(catalogRepository, times(17)).save(any(ToyProduct.class));
        verify(inventoryRepository, times(18)).save(any(UniqueInventoryItem.class));
    }

    @Test
    void shouldNotResetInventoryForAnExistingProduct() {
        ToyProduct existingProduct = new ToyProduct(
                "ASM-001",
                "Bộ Lego Thành phố",
                new BigDecimal("350000"),
                ToyCategory.ASSEMBLY,
                "LEGO",
                6,
                12,
                5);
        UniqueInventoryItem existingInventory =
                new UniqueInventoryItem(existingProduct, Quantity.of(7));
        when(catalogRepository.findBySkuIgnoreCase(any()))
                .thenAnswer(invocation -> "ASM-001".equals(invocation.getArgument(0))
                        ? Optional.of(existingProduct)
                        : Optional.empty());
        when(catalogRepository.save(any(ToyProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(inventoryRepository.findByProductIdentifier(existingProduct.getId()))
                .thenReturn(Optional.of(existingInventory));

        new CatalogInventoryDataInitializer(catalogRepository, inventoryRepository)
                .initialize();

        verify(catalogRepository, times(17)).save(any(ToyProduct.class));
        verify(inventoryRepository, times(17)).save(any(UniqueInventoryItem.class));
    }
}

package com.oosd.childstore.catalog;

import com.oosd.childstore.exception.DuplicateSkuException;
import com.oosd.childstore.exception.InvalidProductException;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.inventory.UniqueInventoryItem;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử nghiệp vụ của ProductService.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ToyCatalogRepository catalogRepository;

    @Mock
    private UniqueInventoryItemRepository inventoryRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(catalogRepository, inventoryRepository);
    }

    @Test
    void shouldCreateProductAndInitialInventoryInOneServiceCall() {
        ProductForm form = validForm();
        when(catalogRepository.findBySkuIgnoreCase("LEGO-01")).thenReturn(Optional.empty());
        when(catalogRepository.save(any(ToyProduct.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ToyProduct product = productService.createProduct(form);

        org.mockito.Mockito.verify(catalogRepository).save(any(ToyProduct.class));
        verify(inventoryRepository).save(any(UniqueInventoryItem.class));
        org.junit.jupiter.api.Assertions.assertEquals("LEGO-01", product.getSku());
    }

    @Test
    void shouldRejectDuplicateSku() {
        ProductForm form = validForm();
        ToyProduct existing = new ToyProduct(
                "LEGO-01",
                "Sản phẩm cũ",
                new BigDecimal("100000"),
                ToyCategory.ASSEMBLY,
                "LEGO",
                6,
                12,
                5);
        when(catalogRepository.findBySkuIgnoreCase("LEGO-01"))
                .thenReturn(Optional.of(existing));

        assertThrows(DuplicateSkuException.class, () -> productService.createProduct(form));
    }

    @Test
    void shouldRejectNegativeInitialStock() {
        ProductForm form = validForm();
        form.setInitialStock(-1);

        assertThrows(InvalidProductException.class, () -> productService.createProduct(form));
    }

    @Test
    void discontinueUsesSoftDeleteAndNeverDeletesProduct() {
        ToyProduct product = new ToyProduct(
                "LEGO-01",
                "Sản phẩm",
                new BigDecimal("250000"),
                ToyCategory.ASSEMBLY,
                "LEGO",
                6,
                12,
                5);
        when(catalogRepository.findById(product.getId()))
                .thenReturn(Optional.of(product));
        when(catalogRepository.save(product)).thenReturn(product);

        ToyProduct result = productService.discontinueProduct(product.getId());

        org.junit.jupiter.api.Assertions.assertFalse(result.isActive());
        verify(catalogRepository).save(product);
        verify(catalogRepository, never()).delete(any(ToyProduct.class));
    }

    private ProductForm validForm() {
        ProductForm form = new ProductForm();
        form.setSku(" lego-01 ");
        form.setName("Đồ chơi lắp ráp");
        form.setPriceVnd(new BigDecimal("250000"));
        form.setCategory(ToyCategory.ASSEMBLY);
        form.setBrand("LEGO");
        form.setMinAge(6);
        form.setMaxAge(12);
        form.setLowStockThreshold(5);
        form.setInitialStock(10);
        return form;
    }
}

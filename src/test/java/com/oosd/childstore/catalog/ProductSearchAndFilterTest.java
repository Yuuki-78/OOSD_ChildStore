package com.oosd.childstore.catalog;

import com.oosd.childstore.exception.InvalidAgeFilterException;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Streamable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử tìm kiếm và bộ lọc đa tiêu chí EX-04.
 */
@ExtendWith(MockitoExtension.class)
class ProductSearchAndFilterTest {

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
    void shouldCombineKeywordCategoryBrandAndTargetAgeWithAndLogic() {
        ToyProduct lego = createProduct(
                "LEGO-01", "Bộ Lego Thành phố", ToyCategory.ASSEMBLY, "LEGO", 6, 12);
        ToyProduct doll = createProduct(
                "DOLL-01", "Búp bê công chúa", ToyCategory.DOLL, "Princess", 3, 8);
        when(catalogRepository.findByStatus(ProductStatus.ACTIVE))
                .thenReturn(Streamable.of(lego, doll));

        ToyFilter filter = new ToyFilter();
        filter.setKeyword("lego");
        filter.setCategory(ToyCategory.ASSEMBLY);
        filter.setBrand("lego");
        filter.setTargetAge(10);

        List<ToyProduct> result = productService.searchActiveProducts(filter);

        assertEquals(List.of(lego), result);
    }

    @Test
    void shouldSupportOpenEndedTwelvePlusAgeRange() {
        ToyProduct openEnded = createProduct(
                "PUZZLE-12", "Câu đố người lớn", ToyCategory.EDUCATIONAL, "Fun", 12, null);
        when(catalogRepository.findByStatus(ProductStatus.ACTIVE))
                .thenReturn(Streamable.of(openEnded));

        ToyFilter filter = new ToyFilter();
        filter.setFilterMinAge(12);
        filter.setFilterMaxAge(15);

        List<ToyProduct> result = productService.searchActiveProducts(filter);

        assertEquals(List.of(openEnded), result);
    }

    @Test
    void shouldRejectInvalidAgeRange() {
        ToyFilter filter = new ToyFilter();
        filter.setFilterMinAge(10);
        filter.setFilterMaxAge(5);

        assertThrows(
                InvalidAgeFilterException.class,
                () -> productService.searchActiveProducts(filter));
    }

    private ToyProduct createProduct(
            String sku,
            String name,
            ToyCategory category,
            String brand,
            int minAge,
            Integer maxAge) {
        return new ToyProduct(
                sku,
                name,
                new BigDecimal("100000"),
                category,
                brand,
                minAge,
                maxAge,
                5);
    }
}

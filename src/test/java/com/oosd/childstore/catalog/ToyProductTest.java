package com.oosd.childstore.catalog;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử các phương thức miền của ToyProduct.
 */
class ToyProductTest {

    @Test
    void shouldNormalizeSkuAndSupportAgeRange() {
        ToyProduct product = createProduct(6, 12);

        assertEquals("LEGO-01", product.getSku(), "Một mã SKU đã được chuẩn hóa sai");
        assertTrue(product.isSuitableForAge(12));
        assertFalse(product.isSuitableForAge(5));
        assertEquals("6–12 tuổi", product.getAgeRangeDisplay());
    }

    @Test
    void shouldSupportOpenEndedAgeAndSoftStatusChanges() {
        ToyProduct product = createProduct(12, null);

        assertTrue(product.isSuitableForAge(15));
        assertEquals("12+ tuổi", product.getAgeRangeDisplay());

        product.discontinue();
        assertEquals(ProductStatus.DISCONTINUED, product.getStatus());
        assertFalse(product.isActive());

        product.reactivate();
        assertTrue(product.isActive());
    }

    private ToyProduct createProduct(int minAge, Integer maxAge) {
        ToyProduct product = new ToyProduct(
                " Lego-01 ",
                "Đồ chơi lắp ráp",
                new BigDecimal("250000"),
                ToyCategory.ASSEMBLY,
                "LEGO",
                minAge,
                maxAge,
                5);
        product.setSku(" Lego-01 ");
        return product;
    }
}

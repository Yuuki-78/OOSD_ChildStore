package com.oosd.childstore.catalog;

import java.math.BigDecimal;

/**
 * Dữ liệu sản phẩm tối giản dùng để hiển thị trong danh mục công khai.
 */
public record CatalogProductView(
        org.salespointframework.catalog.Product.ProductIdentifier id,
        String sku,
        String name,
        BigDecimal priceVnd,
        ToyCategory category,
        String brand,
        int minAge,
        Integer maxAge,
        String ageRangeDisplay,
        String material,
        String safetyWarning,
        String description) {
}
